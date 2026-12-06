package pk.techtonic.netspeed

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.TrafficStats
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatSpeed(bps: Long): String {
    return when {
        bps < 1024 -> "$bps B/s"
        bps < 1024 * 1024 -> String.format(Locale.US, "%.1f KB/s", bps / 1024.0)
        else -> String.format(Locale.US, "%.2f MB/s", bps / (1024.0 * 1024.0))
    }
}

fun formatBytes(n: Long): String {
    return when {
        n < 1024 -> "$n B"
        n < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", n / 1024.0)
        n < 1024 * 1024 * 1024 -> String.format(Locale.US, "%.2f MB", n / (1024.0 * 1024.0))
        else -> String.format(Locale.US, "%.2f GB", n / (1024.0 * 1024.0 * 1024.0))
    }
}

class SpeedService : Service() {

    companion object {
        const val ACTION_SPEED_UPDATE = "pk.techtonic.netspeed.SPEED_UPDATE"
        const val EXTRA_DOWN = "down"
        const val EXTRA_UP = "up"
        const val EXTRA_DAY_TOTAL = "day_total"
        const val EXTRA_DAY_MOBILE = "day_mobile"
        const val EXTRA_DAY_WIFI = "day_wifi"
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
        startForeground(NOTIF_ID, buildNotification(0, 0, 0, 0, 0))
        handler.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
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

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(down, up, dayTotal, dayMobile, dayWifi))

        sendBroadcast(
            Intent(ACTION_SPEED_UPDATE)
                .putExtra(EXTRA_DOWN, down)
                .putExtra(EXTRA_UP, up)
                .putExtra(EXTRA_DAY_TOTAL, dayTotal)
                .putExtra(EXTRA_DAY_MOBILE, dayMobile)
                .putExtra(EXTRA_DAY_WIFI, dayWifi)
        )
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

    private fun buildNotification(
        down: Long,
        up: Long,
        dayTotal: Long,
        dayMobile: Long,
        dayWifi: Long
    ): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("\u2193 " + formatSpeed(down) + "   \u2191 " + formatSpeed(up))
            .setContentText(
                "Today: " + formatBytes(dayTotal) +
                    "  (Mobile " + formatBytes(dayMobile) +
                    " \u2022 Wi-Fi " + formatBytes(dayWifi) + ")"
            )
            .setContentIntent(pending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }
}
