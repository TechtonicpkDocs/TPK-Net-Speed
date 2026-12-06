package pk.techtonic.netspeed

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("netspeed", Context.MODE_PRIVATE)

    var speedEnabled: Boolean
        get() = sp.getBoolean("speed_enabled", true)
        set(v) = sp.edit().putBoolean("speed_enabled", v).apply()

    var speedToShow: String
        get() = sp.getString("speed_to_show", "total") ?: "total"
        set(v) = sp.edit().putString("speed_to_show", v).apply()

    var indicatorSize: String
        get() = sp.getString("indicator_size", "large") ?: "large"
        set(v) = sp.edit().putString("indicator_size", v).apply()

    var hideWhenDisconnected: Boolean
        get() = sp.getBoolean("hide_disconnected", false)
        set(v) = sp.edit().putBoolean("hide_disconnected", v).apply()

    var speedUnits: String
        get() = sp.getString("speed_units", "bytes") ?: "bytes"
        set(v) = sp.edit().putString("speed_units", v).apply()

    var dataUnits: String
        get() = sp.getString("data_units", "mib") ?: "mib"
        set(v) = sp.edit().putString("data_units", v).apply()

    var notificationStyle: String
        get() = sp.getString("notification_style", "full") ?: "full"
        set(v) = sp.edit().putString("notification_style", v).apply()

    var showDailyMobile: Boolean
        get() = sp.getBoolean("show_daily_mobile", true)
        set(v) = sp.edit().putBoolean("show_daily_mobile", v).apply()

    var showDailyWifi: Boolean
        get() = sp.getBoolean("show_daily_wifi", true)
        set(v) = sp.edit().putBoolean("show_daily_wifi", v).apply()

    var showDownUp: Boolean
        get() = sp.getBoolean("show_down_up", true)
        set(v) = sp.edit().putBoolean("show_down_up", v).apply()

    var showSettingsButton: Boolean
        get() = sp.getBoolean("show_settings_button", false)
        set(v) = sp.edit().putBoolean("show_settings_button", v).apply()

    var startOnBoot: Boolean
        get() = sp.getBoolean("start_on_boot", true)
        set(v) = sp.edit().putBoolean("start_on_boot", v).apply()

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
