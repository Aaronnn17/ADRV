package com.example.adrv

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.adrv.ui.screens.MainScreen
import com.example.adrv.ui.theme.ADRVTheme
import java.util.concurrent.TimeUnit
import com.example.adrv.ui.components.AppIntroContainer
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

val LocalThemeController = staticCompositionLocalOf<ThemeController> {
    error("No ThemeController provided")
}

interface ThemeController {
    val isDarkTheme: Boolean
    val isAmoledTheme: Boolean
    fun toggleTheme()
    fun toggleAmoledTheme()
}

// Variable global temporal para saber si la app se abrió desde una notificación o acceso directo
object NotificationNavigator {
    var pendingTargetType: String? = null
    var pendingTargetData: String? = null
    var pendingOpenTorno: Boolean = false
    var pendingOpenPremium: Boolean = false
}

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) { startBackgroundWorker() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            splashScreenView.remove()
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIntentExtras(intent)

        val sharedPrefs = getSharedPreferences("adrv_prefs", Context.MODE_PRIVATE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                startBackgroundWorker()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            startBackgroundWorker()
        }

        setContent {
            val systemTheme = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(sharedPrefs.getBoolean("is_dark_theme", systemTheme)) }
            var isAmoledTheme by remember { mutableStateOf(sharedPrefs.getBoolean("is_amoled_theme", false)) }

            val themeController = remember {
                object : ThemeController {
                    override val isDarkTheme: Boolean get() = isDarkTheme
                    override val isAmoledTheme: Boolean get() = isAmoledTheme
                    override fun toggleTheme() {
                        isDarkTheme = !isDarkTheme
                        sharedPrefs.edit().putBoolean("is_dark_theme", isDarkTheme).apply()
                    }
                    override fun toggleAmoledTheme() {
                        isAmoledTheme = !isAmoledTheme
                        sharedPrefs.edit().putBoolean("is_amoled_theme", isAmoledTheme).apply()
                    }
                }
            }

            CompositionLocalProvider(LocalThemeController provides themeController) {
                ADRVTheme(darkTheme = isDarkTheme, amoledTheme = isAmoledTheme) {
                    AppIntroContainer {
                        MainScreen()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentExtras(intent)
    }

    private fun handleIntentExtras(intent: Intent?) {
        intent?.let {
            if (it.getBooleanExtra("open_torno", false)) {
                NotificationNavigator.pendingOpenTorno = true
            }
            if (it.getBooleanExtra("open_premium_dialog", false)) {
                NotificationNavigator.pendingOpenPremium = true
            }
            val type = it.getStringExtra("target_type")
            val data = it.getStringExtra("target_data")
            if (!type.isNullOrEmpty()) {
                NotificationNavigator.pendingTargetType = type
                NotificationNavigator.pendingTargetData = data
                it.removeExtra("target_type")
            }
        }
    }

    private fun startBackgroundWorker() {
        val workRequest = PeriodicWorkRequestBuilder<AdrvUpdateWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "AdrvUpdates",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}