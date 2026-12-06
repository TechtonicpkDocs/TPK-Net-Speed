package pk.techtonic.netspeed

import android.graphics.Color
import android.net.TrafficStats
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment() {

    private lateinit var prefs: Prefs
    private lateinit var downText: TextView
    private lateinit var upText: TextView
    private lateinit var mobileText: TextView
    private lateinit var wifiText: TextView
    private lateinit var totalText: TextView
    private lateinit var statusText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val updater = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)
        prefs = Prefs(requireContext())
        downText = view.findViewById(R.id.down_value)
        upText = view.findViewById(R.id.up_value)
        mobileText = view.findViewById(R.id.day_mobile)
        wifiText = view.findViewById(R.id.day_wifi)
        totalText = view.findViewById(R.id.day_total)
        statusText = view.findViewById(R.id.status_text)
        view.findViewById<Button>(R.id.reset_button).setOnClickListener {
            confirmReset()
        }
        return view
    }

    override fun onResume() {
        super.onResume()
        handler.post(updater)
    }

    override fun onPause() {
        handler.removeCallbacks(updater)
        super.onPause()
    }

    private fun refresh() {
        val units = prefs.speedUnits
        downText.text = "↓ " + formatSpeed(SpeedState.down, units)
        downText.setTextColor(Color.parseColor(speedColorHex(displayedKbps(SpeedState.down, units))))
        upText.text = "↑ " + formatSpeed(SpeedState.up, units)
        upText.setTextColor(Color.parseColor(speedColorHex(displayedKbps(SpeedState.up, units))))
        mobileText.text = "Mobile: " + formatBytes(SpeedState.dayMobile, prefs.dataUnits)
        wifiText.text = "Wi-Fi: " + formatBytes(SpeedState.dayWifi, prefs.dataUnits)
        totalText.text = "Aaj total: " + formatBytes(SpeedState.dayTotal, prefs.dataUnits)
        statusText.text = if (SpeedState.running) {
            "Indicator chal raha hai"
        } else {
            "Indicator band hai — Settings mein Enable indicator on karein"
        }
    }

    private fun confirmReset() {
        AlertDialog.Builder(requireContext())
            .setTitle("Aaj ka hisab reset karein?")
            .setMessage("Aaj ki Mobile, Wi-Fi aur total usage zero ho jayegi. Kal ka hisab is se nahi badlega.")
            .setPositiveButton("Reset karein") { _, _ -> resetToday() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetToday() {
        val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val mobileRx = TrafficStats.getMobileRxBytes().coerceAtLeast(0L)
        val mobileTx = TrafficStats.getMobileTxBytes().coerceAtLeast(0L)
        prefs.day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        prefs.rx0 = rx
        prefs.tx0 = tx
        prefs.mobileRx0 = mobileRx
        prefs.mobileTx0 = mobileTx
    }
}
