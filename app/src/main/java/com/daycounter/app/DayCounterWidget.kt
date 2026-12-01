package com.daycounter.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.widget.RemoteViews

class DayCounterWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val SIZE = 256

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = AppPreferences(context)
            val days = prefs.getDaysElapsed()
            val goal = prefs.getGoal()
            val reached = goal > 0 && days >= goal

            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setImageViewBitmap(R.id.widget_image, render(days, reached))

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        // Draws a perfect circle with only the day number, independent of the cell's aspect ratio.
        private fun render(days: Int, reached: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            val mid = SIZE / 2f

            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.parseColor(if (reached) "#1E5B47" else "#1B2B4B")
            }
            c.drawCircle(mid, mid, mid - 2f, fill)

            val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = Color.parseColor("#80D9BF8C")
            }
            c.drawCircle(mid, mid, mid - 14f, ring)

            val text = days.toString()
            val textSize = when (text.length) {
                1, 2 -> 112f
                3 -> 88f
                4 -> 68f
                else -> 54f
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F7F3EA")
                this.textSize = textSize
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            val fm = paint.fontMetrics
            val baseline = mid - (fm.ascent + fm.descent) / 2f
            c.drawText(text, mid, baseline, paint)
            return bmp
        }
    }
}
