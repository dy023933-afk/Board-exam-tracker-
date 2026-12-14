package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.HscDatabase
import com.example.model.ChapterStatus
import com.example.model.HscDefaults
import com.example.model.StudentProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class HscCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAllWidgetsAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, HscCountdownWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                updateAllWidgetsAsync(context, manager, ids)
            }
        }
    }

    private fun updateAllWidgetsAsync(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val views = buildRemoteViews(context)
                appWidgetIds.forEach { widgetId ->
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_WIDGET_REFRESH = "com.example.widget.ACTION_WIDGET_REFRESH"

        fun requestWidgetRefresh(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, HscCountdownWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return

            CoroutineScope(Dispatchers.IO).launch {
                val views = buildRemoteViews(appContext)
                ids.forEach { id ->
                    manager.updateAppWidget(id, views)
                }
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val appWidgetManager = AppWidgetManager.getInstance(context)
            if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, HscCountdownWidgetProvider::class.java)
            return appWidgetManager.requestPinAppWidget(provider, null, null)
        }

        private suspend fun buildRemoteViews(context: Context): RemoteViews {
            val dao = HscDatabase.getInstance(context).hscDao()
            val configs = dao.getAllExamConfigsOnce()
            val chapters = dao.getAllChaptersOnce()

            val primaryConfig = configs.firstOrNull { it.studentId == StudentProfile.MANISHA.id }
                ?: configs.firstOrNull()

            val now = System.currentTimeMillis()
            val oralMillis = primaryConfig?.oralExamEpochMillis ?: HscDefaults.defaultOralExamMillis()
            val writtenMillis = primaryConfig?.writtenExamEpochMillis ?: HscDefaults.defaultWrittenExamMillis()

            val oralDisplay = formatCountdownShort(oralMillis - now)
            val writtenDisplay = formatCountdownShort(writtenMillis - now)

            val manishaChapters = chapters.filter { it.studentId == StudentProfile.MANISHA.id }
            val kanishkaChapters = chapters.filter { it.studentId == StudentProfile.KANISHKA.id }

            val manishaSummary = formatStudentProgress(manishaChapters.size, manishaChapters.count {
                ChapterStatus.fromRaw(it.status) == ChapterStatus.COMPLETED
            })
            val kanishkaSummary = formatStudentProgress(kanishkaChapters.size, kanishkaChapters.count {
                ChapterStatus.fromRaw(it.status) == ChapterStatus.COMPLETED
            })

            val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date(now))

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                101,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val refreshIntent = Intent(context, HscCountdownWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_REFRESH
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                102,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            return RemoteViews(context.packageName, R.layout.widget_hsc_countdown).apply {
                setTextViewText(R.id.widget_oral_days, oralDisplay)
                setTextViewText(R.id.widget_written_days, writtenDisplay)
                setTextViewText(R.id.widget_oral_sub, HscDefaults.formatShortDate(oralMillis))
                setTextViewText(R.id.widget_written_sub, HscDefaults.formatShortDate(writtenMillis))
                setTextViewText(R.id.widget_manisha_progress, manishaSummary)
                setTextViewText(R.id.widget_kanishka_progress, kanishkaSummary)
                setTextViewText(R.id.widget_updated_label, timeLabel)
                setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)
                setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)
            }
        }

        private fun formatCountdownShort(diffMillis: Long): String {
            if (diffMillis <= 0L) return "Started"
            val totalHours = diffMillis / 3600000L
            val days = totalHours / 24L
            val hours = totalHours % 24L
            return "${days}d ${hours}h"
        }

        private fun formatStudentProgress(total: Int, done: Int): String {
            val safeTotal = if (total > 0) total else HscDefaults.syllabusSeed.size
            val pct = ((done * 100.0) / safeTotal).roundToInt()
            return "$pct% ($done/$safeTotal)"
        }
    }
}
