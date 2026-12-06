package pk.techtonic.netspeed

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("netspeed", Context.MODE_PRIVATE)

    var speedEnabled: Boolean
        get() = sp.getBoolean("speed_enabled", true)
        set(v) = sp.edit().putBoolean("speed_enabled", v).apply()

    var day: String
        get() = sp.getString("day", "") ?: ""
        set(v) = sp.edit().putString("day", v).apply()

    var rx0: Long
        get() = sp.getLong("rx0", 0L)
        set(v) = sp.edit().putLong("rx0", v).apply()

    var tx0: Long
        get() = sp.getLong("tx0", 0L)
        set(v) = sp.edit().putLong("tx0", v).apply()

    var mobileRx0: Long
        get() = sp.getLong("mobile_rx0", 0L)
        set(v) = sp.edit().putLong("mobile_rx0", v).apply()

    var mobileTx0: Long
        get() = sp.getLong("mobile_tx0", 0L)
        set(v) = sp.edit().putLong("mobile_tx0", v).apply()
}
