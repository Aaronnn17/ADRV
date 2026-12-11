package com.example.adrv.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.adrv.MainActivity
import com.example.adrv.R
import com.example.adrv.data.RayoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MiniStandingsWidgetProvider : AppWidgetProvider() {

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
            val componentName = ComponentName(context, MiniStandingsWidgetProvider::class.java)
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
                val views = RemoteViews(context.packageName, R.layout.widget_mini_standings)
                val isPremium = com.example.adrv.data.PremiumManager.getInstance(context).isPremium()

                val intent = Intent(context, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = android.net.Uri.parse("adrv://standings/$appWidgetId")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    if (!isPremium) {
                        putExtra("open_premium_dialog", true)
                    }
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    2000 + appWidgetId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

                if (!isPremium) {
                    views.setViewVisibility(R.id.layout_content, View.GONE)
                    views.setViewVisibility(R.id.layout_locked, View.VISIBLE)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                    return@launch
                }

                views.setViewVisibility(R.id.layout_content, View.VISIBLE)
                views.setViewVisibility(R.id.layout_locked, View.GONE)

                try {
                    val standingsData = RayoRepository.fetchStandingsData()
                    val standings = standingsData?.standings ?: emptyList()

                    val rayoIndex = standings.indexOfFirst {
                        it.teamName.contains("Rayo", ignoreCase = true) || it.shortName.contains("Rayo", ignoreCase = true)
                    }

                    if (rayoIndex >= 0) {
                        val rayoStanding = standings[rayoIndex]
                        val above2Standing = standings.getOrNull(rayoIndex - 2)
                        val above1Standing = standings.getOrNull(rayoIndex - 1)
                        val below1Standing = standings.getOrNull(rayoIndex + 1)
                        val below2Standing = standings.getOrNull(rayoIndex + 2)

                        // Row Above 2
                        if (above2Standing != null) {
                            views.setViewVisibility(R.id.row_above_2, View.VISIBLE)
                            views.setTextViewText(R.id.tv_above_2_pos, "${above2Standing.position}º")
                            views.setTextViewText(R.id.tv_above_2_team, above2Standing.shortName.ifBlank { above2Standing.teamName })
                            views.setTextViewText(R.id.tv_above_2_pj, above2Standing.playedGames.toString())
                            views.setTextViewText(R.id.tv_above_2_pts, above2Standing.points.toString())
                        } else {
                            views.setViewVisibility(R.id.row_above_2, View.GONE)
                        }

                        // Row Above 1
                        if (above1Standing != null) {
                            views.setViewVisibility(R.id.row_above_1, View.VISIBLE)
                            views.setTextViewText(R.id.tv_above_1_pos, "${above1Standing.position}º")
                            views.setTextViewText(R.id.tv_above_1_team, above1Standing.shortName.ifBlank { above1Standing.teamName })
                            views.setTextViewText(R.id.tv_above_1_pj, above1Standing.playedGames.toString())
                            views.setTextViewText(R.id.tv_above_1_pts, above1Standing.points.toString())
                        } else {
                            views.setViewVisibility(R.id.row_above_1, View.GONE)
                        }

                        // Row Rayo
                        views.setTextViewText(R.id.tv_rayo_pos, "${rayoStanding.position}º")
                        views.setTextViewText(R.id.tv_rayo_team, "⚡ ${rayoStanding.shortName.ifBlank { rayoStanding.teamName }}")
                        views.setTextViewText(R.id.tv_rayo_pj, rayoStanding.playedGames.toString())
                        views.setTextViewText(R.id.tv_rayo_pts, rayoStanding.points.toString())

                        // Row Below 1
                        if (below1Standing != null) {
                            views.setViewVisibility(R.id.row_below_1, View.VISIBLE)
                            views.setTextViewText(R.id.tv_below_1_pos, "${below1Standing.position}º")
                            views.setTextViewText(R.id.tv_below_1_team, below1Standing.shortName.ifBlank { below1Standing.teamName })
                            views.setTextViewText(R.id.tv_below_1_pj, below1Standing.playedGames.toString())
                            views.setTextViewText(R.id.tv_below_1_pts, below1Standing.points.toString())
                        } else {
                            views.setViewVisibility(R.id.row_below_1, View.GONE)
                        }

                        // Row Below 2
                        if (below2Standing != null) {
                            views.setViewVisibility(R.id.row_below_2, View.VISIBLE)
                            views.setTextViewText(R.id.tv_below_2_pos, "${below2Standing.position}º")
                            views.setTextViewText(R.id.tv_below_2_team, below2Standing.shortName.ifBlank { below2Standing.teamName })
                            views.setTextViewText(R.id.tv_below_2_pj, below2Standing.playedGames.toString())
                            views.setTextViewText(R.id.tv_below_2_pts, below2Standing.points.toString())
                        } else {
                            views.setViewVisibility(R.id.row_below_2, View.GONE)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}