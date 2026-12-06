package pk.techtonic.netspeed

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        preferenceManager.sharedPreferencesName = "netspeed"
        setPreferencesFromResource(R.xml.preferences, rootKey)

        findPreference<SwitchPreferenceCompat>("speed_enabled")
            ?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                if (enabled) {
                    SpeedService.start(requireContext())
                } else {
                    SpeedService.stop(requireContext())
                }
                true
            }

        findPreference<Preference>("notification_settings")
            ?.setOnPreferenceClickListener {
                openChannelSettings()
                true
            }

        findPreference<Preference>("notification_settings_disconnected")
            ?.setOnPreferenceClickListener {
                openChannelSettings()
                true
            }

        findPreference<Preference>("disable_battery_opt")
            ?.setOnPreferenceClickListener {
                val pkg = requireContext().packageName
                try {
                    startActivity(
                        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                            .apply { data = Uri.parse("package:$pkg") }
                    )
                } catch (e: Exception) {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
                true
            }
    }

    private fun openChannelSettings() {
        val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
            putExtra(Settings.EXTRA_CHANNEL_ID, "netspeed")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .apply { data = Uri.parse("package:" + requireContext().packageName) }
            )
        }
    }
}
