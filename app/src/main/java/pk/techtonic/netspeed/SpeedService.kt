package pk.techtonic.netspeed

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.text.Html
import android.text.Spanned
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatSpeed(bps: Long, units: String): String {
    if (units == "bits") {
        val bits = bps * 8
        return when {
            bits < 1000 -> "$bits b/s"
            bits < 1_000_000 -> String.format(Locale.US, "%.1f Kb/s", bits / 1000.0)
            else -> String.format(Locale.US, "%.2f Mb/s", bits / 1_000_000.0)
        }
    }
    // Speed is NEVER shown in bytes: the smallest unit is K/s.
    // Below 1 KB/s it shows as a decimal, e.g. 0.5 K/s.
    return when {
        bps < 1024 * 1024 -> String.format(Locale.US, "%.1f KB/s", bps / 1024.0)
        else -> String.format(Locale.US, "%.2f MB/s", bps / (1024.0 * 1024.0))
    }
}

fun formatBytes(n: Long, units: String): String {
    val base = if (units == "mb") 1000.0 else 1024.0
    return when {
        n < base -> "$n B"
        n < base * base -> String.format(Locale.US, "%.1f KB", n / base)
        n < base * base * base -> String.format(Locale.US, "%.2f MB", n / (base * base))
        else -> String.format(Locale.US, "%.2f GB", n / (base * base * base))
    }
}

fun formatIconParts(bps: Long, units: String): Pair<String, String> {
    // Two-row icon parts: the number on top, the unit ("K/s",
    // "M/s") below. One row of 6 chars ("80K/s") forces Android to
    // shrink the whole icon to fit its slot, so the text stays tiny.
    // Two short rows keep the bitmap near-square, so the number stays big.
    // Bytes are NEVER shown: the smallest unit is K/s.
    if (units == "bits") {
        val bits = bps * 8
        return when {
            bits < 1000 -> "$bits" to "b/s"
            bits < 100_000 -> "${bits / 1000}" to "Kb/s"
            else -> "${(bits / 1_000_000.0).toInt()}" to "Mb/s"
        }
    }
    val k = bps / 1024.0
    return when {
        k < 10 -> String.format(Locale.US, "%.1f", k) to "K/s"
        k < 1024 -> "${k.toInt()}" to "K/s"
        bps / (1024.0 * 1024.0) < 10 ->
            String.format(Locale.US, "%.1f", bps / (1024.0 * 1024.0)) to "M/s"
        else -> "${(bps / (1024.0 * 1024.0)).toInt()}" to "M/s"
    }
}

fun displayedKbps(bps: Long, units: String): Double {
    return if (units == "bits") bps * 8.0 / 1000.0 else bps / 1024.0
}

fun speedColorHex(kbps: Double): String {
    return when {
        kbps < 20 -> "#FF4444"
        kbps < 500 -> "#FF9800"
        else -> "#4CAF50"
    }
}

class SpeedService : Service() {

    companion object {
        private const val NOTIF_ID = 1
        private const val CHANNEL_ID = "netspeed"

        fun start(context: Context) {
            val i = Intent(context, SpeedService::class.java)
            ContextCompat.startForegroundService(context, i)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SpeedService::class.java))
        }
    }

    private lateinit var prefs: Prefs
    private val handler = Handler(Looper.getMainLooper())
    private var lastRx = -1L
    private var lastTx = -1L
    private var lastTime = 0L

    private val tick = object : Runnable {
        override fun run() {
            sample()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        createChannel()
        startForeground(NOTIF_ID, buildNotification(0, 0, 0, 0, 0, true))
        handler.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        SpeedState.running = false
        handler.removeCallbacks(tick)
        super.onDestroy()
    }

    private fun sample() {
        val now = SystemClock.elapsedRealtime()
        val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val mobileRx = TrafficStats.getMobileRxBytes().coerceAtLeast(0L)
        val mobileTx = TrafficStats.getMobileTxBytes().coerceAtLeast(0L)

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (prefs.day != today) {
            prefs.day = today
            prefs.rx0 = rx
            prefs.tx0 = tx
            prefs.mobileRx0 = mobileRx
            prefs.mobileTx0 = mobileTx
        }

        var down = 0L
        var up = 0L
        if (lastRx >= 0 && lastTime > 0) {
            val dt = (now - lastTime) / 1000.0
            if (dt > 0) {
                down = ((rx - lastRx) / dt).toLong().coerceAtLeast(0L)
                up = ((tx - lastTx) / dt).toLong().coerceAtLeast(0L)
            }
        }
        lastRx = rx
        lastTx = tx
        lastTime = now

        val dayTotal = (rx - prefs.rx0) + (tx - prefs.tx0)
        val dayMobile = (mobileRx - prefs.mobileRx0) + (mobileTx - prefs.mobileTx0)
        val dayWifi = (dayTotal - dayMobile).coerceAtLeast(0L)

        SpeedState.down = down
        SpeedState.up = up
        SpeedState.dayTotal = dayTotal
        SpeedState.dayMobile = dayMobile
        SpeedState.dayWifi = dayWifi
        SpeedState.running = true

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(down, up, dayTotal, dayMobile, dayWifi, isConnected()))
    }

    private fun isConnected(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Net Speed",
            NotificationManager.IMPORTANCE_LOW
        )
        channel.setShowBadge(false)
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun openMainPendingIntent(): PendingIntent {
        val openIntent = Intent(this, MainActivity::class.java)
        return PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun indicatorIcon(value: String, unit: String): IconCompat {
        // TWO rows: the number big on top, the unit below. A single row
        // ("80K/s", 6 chars) is so wide that Android shrinks the whole
        // icon to fit its slot — that is why the text stayed tiny even
        // with a fixed-width canvas. Two short rows keep the bitmap
        // near-square, so the number renders about twice as tall. The
        // size comes from Settings ("Indicator size"): Small / Medium /
        // Large — it applies on the next second, no restart needed.
        // Each entry: number text size, unit text size, number band
        // top/bottom, unit band top/bottom (fractions of the height).
        val density = resources.displayMetrics.density
        val h = (48 * density).toInt()
        val size = when (prefs.indicatorSize) {
            "small" -> floatArrayOf(0.50f, 0.28f, 0.02f, 0.52f, 0.56f, 0.98f)
            "large" -> floatArrayOf(0.74f, 0.30f, 0.00f, 0.74f, 0.76f, 0.98f)
            else -> floatArrayOf(0.62f, 0.33f, 0.02f, 0.64f, 0.66f, 0.98f)
        }
        val valuePaint = Paint().apply {
            color = Color.WHITE
            textSize = h * size[0]
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        val unitPaint = Paint().apply {
            color = Color.WHITE
            textSize = h * size[1]
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        val w = (maxOf(
            valuePaint.measureText("999"),
            unitPaint.measureText("M/s")
        ) + h * 0.16f).toInt()
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawCentred(canvas, valuePaint, value, w, h * size[2], h * size[3])
        drawCentred(canvas, unitPaint, unit, w, h * size[4], h * size[5])
        return IconCompat.createWithBitmap(bitmap)
    }

    private fun drawCentred(
        canvas: Canvas,
        paint: Paint,
        text: String,
        w: Int,
        top: Float,
        bottom: Float
    ) {
        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        val x = (w - bounds.width()) / 2f - bounds.left
        val y = (top + bottom + bounds.height()) / 2f - bounds.bottom
        canvas.drawText(text, x, y, paint)
    }

    private fun transparentIcon(): IconCompat {
        val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        return IconCompat.createWithBitmap(bitmap)
    }

    private fun coloredTitle(down: Long, up: Long): Spanned {
        // Coloured live speeds in the notification title, so the colours
        // show in BOTH styles — Compact never had the coloured lines.
        val units = prefs.speedUnits
        val downColor = speedColorHex(displayedKbps(down, units))
        val upColor = speedColorHex(displayedKbps(up, units))
        val html = "<font color='$downColor'>↓ ${formatSpeed(down, units)}</font>" +
            "   <font color='$upColor'>↑ ${formatSpeed(up, units)}</font>"
        return Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY)
    }

    private fun buildBigText(
        down: Long,
        up: Long,
        dayTotal: Long,
        dayMobile: Long,
        dayWifi: Long
    ): Spanned {
        val units = prefs.speedUnits
        val parts = mutableListOf<String>()
        if (prefs.showDownUp) {
            val downColor = speedColorHex(displayedKbps(down, units))
            val upColor = speedColorHex(displayedKbps(up, units))
            parts.add("<font color='$downColor'>↓ ${formatSpeed(down, units)}</font>")
            parts.add("<font color='$upColor'>↑ ${formatSpeed(up, units)}</font>")
        }
        if (prefs.showDailyMobile) {
            parts.add("Mobile: " + formatBytes(dayMobile, prefs.dataUnits))
        }
        if (prefs.showDailyWifi) {
            parts.add("Wi-Fi: " + formatBytes(dayWifi, prefs.dataUnits))
        }
        parts.add("Today: " + formatBytes(dayTotal, prefs.dataUnits))
        return Html.fromHtml(parts.joinToString("<br>"), Html.FROM_HTML_MODE_LEGACY)
    }

    private fun buildCompactText(dayTotal: Long, dayMobile: Long, dayWifi: Long): String {
        val parts = mutableListOf<String>()
        if (prefs.showDailyMobile) {
            parts.add("Mobile: " + formatBytes(dayMobile, prefs.dataUnits))
        }
        if (prefs.showDailyWifi) {
            parts.add("Wi-Fi: " + formatBytes(dayWifi, prefs.dataUnits))
        }
        parts.add("Today: " + formatBytes(dayTotal, prefs.dataUnits))
        return parts.joinToString("  •  ")
    }

    private fun buildNotification(
        down: Long,
        up: Long,
        dayTotal: Long,
        dayMobile: Long,
        dayWifi: Long,
        connected: Boolean
    ): Notification {
        val hidden = !connected && prefs.hideWhenDisconnected
        val units = prefs.speedUnits

        val (iconValue, iconUnit) = formatIconParts(
            when (prefs.speedToShow) {
                "down" -> down
                "up" -> up
                else -> down + up
            }, units
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(if (hidden) transparentIcon() else indicatorIcon(iconValue, iconUnit))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openMainPendingIntent())

        if (hidden) {
            builder.setContentTitle("")
            builder.setContentText("")
        } else {
            if (prefs.showDownUp) {
                builder.setContentTitle(coloredTitle(down, up))
            } else {
                builder.setContentTitle("TECHTONICPK Net Speed")
            }
            if (prefs.notificationStyle == "full") {
                builder.setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(buildBigText(down, up, dayTotal, dayMobile, dayWifi))
                )
                builder.setContentText("Today: " + formatBytes(dayTotal, prefs.dataUnits))
            } else {
                builder.setContentText(buildCompactText(dayTotal, dayMobile, dayWifi))
            }
            if (prefs.showSettingsButton) {
                builder.addAction(0, "Settings", openMainPendingIntent())
            }
        }
        return builder.build()
    }
}
