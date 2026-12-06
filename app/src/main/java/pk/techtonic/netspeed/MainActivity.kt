package pk.techtonic.netspeed

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var tvDown: TextView
    private lateinit var tvUp: TextView
    private lateinit var tvDayMobile: TextView
    private lateinit var tvDayWifi: TextView
    private lateinit var tvDayTotal: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnToggle: Button

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == SpeedService.ACTION_SPEED_UPDATE) {
                tvDown.text = "\u2193 " + formatSpeed(intent.getLongExtra(SpeedService.EXTRA_DOWN, 0))
                tvUp.text = "\u2191 " + formatSpeed(intent.getLongExtra(SpeedService.EXTRA_UP, 0))
                tvDayMobile.text = "Mobile: " + formatBytes(intent.getLongExtra(SpeedService.EXTRA_DAY_MOBILE, 0))
                tvDayWifi.text = "Wi-Fi: " + formatBytes(intent.getLongExtra(SpeedService.EXTRA_DAY_WIFI, 0))
                tvDayTotal.text = "Today: " + formatBytes(intent.getLongExtra(SpeedService.EXTRA_DAY_TOTAL, 0))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs(this)

        tvDown = findViewById(R.id.tvDown)
        tvUp = findViewById(R.id.tvUp)
        tvDayMobile = findViewById(R.id.tvDayMobile)
        tvDayWifi = findViewById(R.id.tvDayWifi)
        tvDayTotal = findViewById(R.id.tvDayTotal)
        tvStatus = findViewById(R.id.tvStatus)
        btnToggle = findViewById(R.id.btnToggle)

        btnToggle.setOnClickListener {
            if (prefs.speedEnabled) {
                SpeedService.stop(this)
                prefs.speedEnabled = false
            } else {
                SpeedService.start(this)
                prefs.speedEnabled = true
            }
            updateButton()
        }
        updateButton()
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(receiver, IntentFilter(SpeedService.ACTION_SPEED_UPDATE))
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
        if (prefs.speedEnabled) {
            SpeedService.start(this)
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(receiver)
        } catch (e: IllegalArgumentException) {
            // Receiver was not registered.
        }
    }

    private fun updateButton() {
        if (prefs.speedEnabled) {
            btnToggle.text = "Stop Speed Indicator"
            tvStatus.text = "Running — live speed is in the notification bar."
        } else {
            btnToggle.text = "Start Speed Indicator"
            tvStatus.text = "Stopped."
        }
    }
}
