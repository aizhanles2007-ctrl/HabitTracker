package com.example.habittracker.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.habittracker.ui.theme.strong
import java.time.YearMonth

// Виджетте Compose Canvas жоқ, сондықтан шеңбер мен торды суретке саламыз.

class WidgetColors(isDark: Boolean) {
    val background = if (isDark) Color(0xFF2D1A22) else Color(0xFFFFF5F8)
    val text = if (isDark) Color(0xFFFFE9EF) else Color(0xFF3A1524)
    val muted = if (isDark) Color(0xFFD0A6B4) else Color(0xFF86596A)
    val accent = if (isDark) Color(0xFFFF8FB3) else Color(0xFFD62B66)
    val track = if (isDark) Color(0xFF47303A) else Color(0xFFFBE0E8)
}

/** Күн шеңбері: әр әдет өз түсімен бір бөлік. */
fun drawDayRing(data: WidgetData, size: Int): Bitmap = draw(size, size) { canvas, paint ->
    val stroke = size * 0.11f
    val box = RectF(stroke / 2, stroke / 2, size - stroke / 2, size - stroke / 2)
    val track = WidgetColors(data.isDark).track.toArgb()
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = stroke
    val count = data.habits.size.coerceAtLeast(1)
    val step = 360f / count
    val gap = if (count == 1) 0f else step * 0.12f
    repeat(count) { index ->
        val start = -90f + index * step + gap / 2
        paint.color = track
        canvas.drawArc(box, start, step - gap, false, paint)
        val habit = data.habits.getOrNull(index) ?: return@repeat
        paint.color = habit.color.strong(data.isDark).toArgb()
        val progress = habit.logOn(data.today).progress
        canvas.drawArc(box, start, (step - gap) * progress, false, paint)
    }
}

/** Осы айдың торы: ұяшық неғұрлым қанық болса, сол күні көбірек әдет орындалған. */
fun drawMonth(data: WidgetData, width: Int, height: Int): Bitmap =
    draw(width, height) { canvas, paint ->
        val colors = WidgetColors(data.isDark)
        val month = YearMonth.from(data.today)
        val offset = month.atDay(1).dayOfWeek.value - 1
        val rows = (offset + month.lengthOfMonth() + 6) / 7
        val cellWidth = width / 7f
        val cellHeight = height / rows.toFloat()
        val radius = minOf(cellWidth, cellHeight) * 0.46f
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = radius * 0.95f

        for (day in 1..month.lengthOfMonth()) {
            val date = month.atDay(day)
            val index = offset + day - 1
            val x = (index % 7 + 0.5f) * cellWidth
            val y = (index / 7 + 0.5f) * cellHeight
            val active = data.habits.filter { it.isActiveOn(date) }
            val share = when {
                date > data.today || active.isEmpty() -> 0f
                else -> active.count { it.isDoneOn(date) } / active.size.toFloat()
            }
            paint.style = Paint.Style.FILL
            paint.color = if (share == 0f) {
                colors.track.copy(alpha = if (date > data.today) 0.4f else 1f).toArgb()
            } else {
                colors.accent.copy(alpha = 0.25f + 0.75f * share).toArgb()
            }
            canvas.drawCircle(x, y, radius, paint)
            paint.color = when {
                share > 0.6f -> if (data.isDark) Color(0xFF3A1524).toArgb() else Color.White.toArgb()
                date > data.today -> colors.muted.toArgb()
                else -> colors.text.toArgb()
            }
            paint.isFakeBoldText = date == data.today
            canvas.drawText("$day", x, y - (paint.ascent() + paint.descent()) / 2, paint)
        }
    }

private inline fun draw(width: Int, height: Int, block: (Canvas, Paint) -> Unit): Bitmap {
    val bitmap = Bitmap.createBitmap(
        width.coerceAtLeast(1),
        height.coerceAtLeast(1),
        Bitmap.Config.ARGB_8888
    )
    block(Canvas(bitmap), Paint(Paint.ANTI_ALIAS_FLAG))
    return bitmap
}
