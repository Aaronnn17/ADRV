package com.example.adrv.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class AppIconOption(
    val id: String,
    val title: String,
    val aliasClassName: String,
    val drawableName: String,
    val isPremium: Boolean
) {
    DEFAULT("default", "Escudo ADRV", "com.example.adrv.MainActivityAliasDefault", "logo_adrv", false),
    LOGO_2009("logo_2009", "Escudo 2009", "com.example.adrv.MainActivityAlias2009", "logo_2009", true),
    LOGO_1995("logo_1995", "Escudo 1995", "com.example.adrv.MainActivityAlias1995", "logo_1995", true),
    LOGO_1992("logo_1992", "Escudo 1992", "com.example.adrv.MainActivityAlias1992", "logo_1992", true),
    LOGO_1984("logo_1984", "Escudo 1984", "com.example.adrv.MainActivityAlias1984", "logo_1984", true),
    LOGO_1977("logo_1977", "Escudo 1977", "com.example.adrv.MainActivityAlias1977", "logo_1977", true),
    LOGO_1965("logo_1965", "Escudo 1965", "com.example.adrv.MainActivityAlias1965", "logo_1965", true),
    LOGO_1955("logo_1955", "Escudo 1955", "com.example.adrv.MainActivityAlias1955", "logo_1955", true),
    LOGO_1947("logo_1947", "Escudo 1947", "com.example.adrv.MainActivityAlias1947", "logo_1947", true),
    LOGO_1931("logo_1931", "Escudo 1931", "com.example.adrv.MainActivityAlias1931", "logo_1931", true),
    LOGO_1924("logo_1924", "Escudo Fundacional (1924)", "com.example.adrv.MainActivityAlias1924", "logo_1924", true)
}

object AppIconManager {

    private const val PREFS_NAME = "adrv_icon_prefs"
    private const val KEY_CURRENT_ICON = "current_icon_id"
    private const val KEY_ICON_ENABLED = "custom_icon_enabled"

    fun isCustomIconEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ICON_ENABLED, false)
    }

    fun setCustomIconEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ICON_ENABLED, enabled)
            .apply()

        if (!enabled) {
            setAppIcon(context, AppIconOption.DEFAULT)
        }
    }

    fun getCurrentIcon(context: Context): AppIconOption {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedId = prefs.getString(KEY_CURRENT_ICON, AppIconOption.DEFAULT.id)
        return AppIconOption.entries.find { it.id == savedId } ?: AppIconOption.DEFAULT
    }

    fun setAppIcon(context: Context, option: AppIconOption) {
        val packageManager = context.packageManager

        AppIconOption.entries.forEach { opt ->
            val state = if (opt == option) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }

            try {
                packageManager.setComponentEnabledSetting(
                    ComponentName(context, opt.aliasClassName),
                    state,
                    PackageManager.DONT_KILL_APP
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CURRENT_ICON, option.id)
            .apply()
    }
}