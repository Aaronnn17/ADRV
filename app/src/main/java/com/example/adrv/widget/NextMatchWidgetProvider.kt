package com.example.adrv.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.adrv.MainActivity
import com.example.adrv.R
import com.example.adrv.data.RayoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class NextMatchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, NextMatchWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (id in appWidgetIds) {
                updateWidget(context, appWidgetManager, id)
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                val views = RemoteViews(context.packageName, R.layout.widget_next_match)
                val isPremium = com.example.adrv.data.PremiumManager.getInstance(context).isPremium()

                val intent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = android.net.Uri.parse("adrv://match/$appWidgetId")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    if (!isPremium) {
                        putExtra("open_premium_dialog", true)
                    }
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    1000 + appWidgetId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

                if (!isPremium) {
                    views.setViewVisibility(R.id.layout_content, android.view.View.GONE)
                    views.setViewVisibility(R.id.layout_locked, android.view.View.VISIBLE)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                    return@launch
                }

                views.setViewVisibility(R.id.layout_content, android.view.View.VISIBLE)
                views.setViewVisibility(R.id.layout_locked, android.view.View.GONE)

                try {
                    val rayoData = RayoRepository.fetchRayoData()
                    val weatherData = RayoRepository.fetchWeatherData()

                    val today = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        LocalDate.now(ZoneId.of("Europe/Madrid"))
                    } else null

                    val nextMatch = rayoData?.partidos?.firstOrNull { match ->
                        if (today != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            try {
                                val matchDate = ZonedDateTime.parse(match.dateText)
                                    .withZoneSameInstant(ZoneId.of("Europe/Madrid"))
                                    .toLocalDate()
                                !matchDate.isBefore(today)
                            } catch (e: Exception) {
                                false
                            }
                        } else true
                    } ?: rayoData?.partidos?.lastOrNull()

                    if (nextMatch != null) {
                        views.setTextViewText(R.id.tv_home_team, shortenTeamName(nextMatch.homeTeam))
                        views.setTextViewText(R.id.tv_away_team, shortenTeamName(nextMatch.awayTeam))

                        val dateStr = formatWidgetDate(nextMatch.dateText)

                        views.setTextViewText(R.id.tv_match_date, dateStr)
                        views.setTextViewText(R.id.tv_competition, nextMatch.competition.uppercase())
                        views.setTextViewText(R.id.tv_round, nextMatch.round.ifBlank { "JORNADA 16" })

                        val venueName = when {
                            !nextMatch.venue.isNullOrBlank() && nextMatch.venue != "Estadio por confirmar" -> nextMatch.venue
                            weatherData?.partido?.estadio?.isNotBlank() == true -> weatherData.partido.estadio
                            nextMatch.homeTeam.contains("Rayo", ignoreCase = true) -> "Estadio de Vallecas"
                            else -> "Estadio Rival"
                        }

                        views.setTextViewText(R.id.tv_venue, "🏟️ $venueName")
                    } else {
                        views.setTextViewText(R.id.tv_home_team, "Rayo Vallecano")
                        views.setTextViewText(R.id.tv_away_team, "Próximo Partido")
                        views.setTextViewText(R.id.tv_match_date, "Consultando calendario...")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun shortenTeamName(name: String): String {
            return when {
                name.contains("Rayo", ignoreCase = true) -> "Rayo Vallecano"
                name.contains("Real Madrid", ignoreCase = true) -> "R. Madrid"
                name.contains("Atlético", ignoreCase = true) -> "Atlético"
                name.contains("Barcelona", ignoreCase = true) -> "FC Barcelona"
                name.contains("Athletic", ignoreCase = true) -> "Athletic Club"
                name.contains("Real Sociedad", ignoreCase = true) -> "R. Sociedad"
                name.contains("Betis", ignoreCase = true) -> "Real Betis"
                name.contains("Villarreal", ignoreCase = true) -> "Villarreal CF"
                else -> name
            }
        }

        private fun formatWidgetDate(dateText: String): String {
            return try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val utcDate = ZonedDateTime.parse(dateText)
                    val madridDate = utcDate.withZoneSameInstant(ZoneId.of("Europe/Madrid"))
                    madridDate.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM · HH:mm", Locale("es", "ES"))).replaceFirstChar { it.uppercase() }
                } else {
                    dateText
                }
            } catch (e: Exception) {
                dateText
            }
        }
    }
}