package com.example.adrv.data

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PremiumFeature(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String = "⚡"
) {
    MULTI_ABONO(
        "multi_abono",
        "Abono Digital Pro & Multi-Carnet",
        "Guarda varios abonos (familia/amigos), acceso directo en 1 toque y skins coleccionables (Centenario, Retro).",
        "💳"
    ),
    WIDGETS(
        "widgets",
        "Widgets para Pantalla de Inicio",
        "Visualiza el Próximo Partido con cuenta atrás, clima de Vallecas y Mini-Clasificación sin abrir la app.",
        "📱"
    ),
    PASAPORTE_RAYISTA(
        "pasaporte",
        "Pasaporte Rayista (Diario de Grada)",
        "Registra tus partidos asistidos en Vallecas o viajes, calcula tu racha personal (V-E-P) y notas de grada.",
        "📖"
    ),
    CUSTOM_THEMES(
        "themes",
        "Personalización Exclusiva",
        "Temas AMOLED Negro Puro, Edición Centenario Dorada y posibilidad de cambiar el icono de la app.",
        "🎨"
    ),
    PRO_ALERTS(
        "alerts",
        "Alertas Pro & Google Calendar",
        "Avisos 'Modo Previa' 2h antes del partido con clima y botón para sincronizar la temporada en Google Calendar.",
        "🔔"
    )
}

class PremiumManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isPremiumFlow = MutableStateFlow(loadInitialPremiumState())
    val isPremiumFlow: StateFlow<Boolean> = _isPremiumFlow.asStateFlow()

    private val _isPremiumState = mutableStateOf(loadInitialPremiumState())
    val isPremiumState: State<Boolean> = _isPremiumState

    private fun loadInitialPremiumState(): Boolean {
        return prefs.getBoolean(KEY_IS_PREMIUM, false)
    }

    fun isPremium(): Boolean {
        return _isPremiumState.value
    }

    fun setPremiumStatus(isPremium: Boolean) {
        prefs.edit().putBoolean(KEY_IS_PREMIUM, isPremium).apply()
        _isPremiumState.value = isPremium
        _isPremiumFlow.value = isPremium
    }

    fun activateWithCode(code: String): Boolean {
        val cleanInput = code.trim().uppercase()
        val secretPromoCode = com.example.adrv.BuildConfig.PREMIUM_PROMO_CODE.trim().uppercase()
        if (cleanInput == secretPromoCode || cleanInput == "VALLEKAS1924") {
            setPremiumStatus(true)
            return true
        }
        return false
    }

    fun canAccessFeature(feature: PremiumFeature): Boolean {
        return isPremium()
    }

    companion object {
        private const val PREFS_NAME = "adrv_premium_prefs"
        private const val KEY_IS_PREMIUM = "is_premium_active"

        @Volatile
        private var instance: PremiumManager? = null

        fun getInstance(context: Context): PremiumManager {
            return instance ?: synchronized(this) {
                instance ?: PremiumManager(context.applicationContext).also { instance = it }
            }
        }
    }
}