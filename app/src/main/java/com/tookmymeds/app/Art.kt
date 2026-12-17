package com.tookmymeds.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * Draws the pill: a tilted capsule in two shades, red when the meds are not
 * taken, green with a white tick when they are.
 */
object Art {
    private val cache = HashMap<String, Bitmap>()

    @Synchronized
    fun bitmap(taken: Boolean, size: Int): Bitmap {
        val key = "$taken/$size"
        cache[key]?.let { return it }

        val color = if (taken) Config.GREEN else Config.RED
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cx = size / 2f
        val cy = size / 2f

        // The capsule, lying along the diagonal.
        val length = size * 0.86f
        val thickness = size * 0.40f
        val round = thickness / 2f
        val left = cx - length / 2f
        val right = cx + length / 2f
        val top = cy - thickness / 2f
        val bottom = cy + thickness / 2f

        canvas.save()
        canvas.rotate(-38f, cx, cy)

        // Two halves: the full color and a darker shade of it.
        val darkHalf = Path()
        darkHalf.addRoundRect(
            RectF(cx - 1f, top, right, bottom),
            floatArrayOf(0f, 0f, round, round, round, round, 0f, 0f),
            Path.Direction.CW
        )
        paint.color = mix(color, Color.BLACK, 0.26f)
        canvas.drawPath(darkHalf, paint)

        val lightHalf = Path()
        lightHalf.addRoundRect(
            RectF(left, top, cx, bottom),
            floatArrayOf(round, round, 0f, 0f, 0f, 0f, round, round),
            Path.Direction.CW
        )
        paint.color = color
        canvas.drawPath(lightHalf, paint)

        // A soft highlight along the upper edge, so it reads as rounded.
        paint.color = Color.argb(0x3D, 255, 255, 255)
        val shine = thickness * 0.17f
        canvas.drawRoundRect(
            RectF(left + round * 0.7f, top + thickness * 0.14f, right - round * 0.7f, top + thickness * 0.14f + shine),
            shine / 2f, shine / 2f, paint
        )
        canvas.restore()

        if (taken) {
            // A white tick, upright, over the middle.
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = size * 0.065f
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeJoin = Paint.Join.ROUND
            paint.color = Color.WHITE
            val unit = size * 0.16f
            val tick = Path()
            tick.moveTo(cx - unit * 0.95f, cy + unit * 0.05f)
            tick.lineTo(cx - unit * 0.25f, cy + unit * 0.72f)
            tick.lineTo(cx + unit * 1.0f, cy - unit * 0.72f)
            canvas.drawPath(tick, paint)
        }

        cache[key] = bitmap
        return bitmap
    }

    /** Blends `color` towards `other` by `amount` (0..1). */
    private fun mix(color: Int, other: Int, amount: Float): Int {
        fun channel(a: Int, b: Int) = (a + (b - a) * amount).toInt()
        return Color.rgb(
            channel(Color.red(color), Color.red(other)),
            channel(Color.green(color), Color.green(other)),
            channel(Color.blue(color), Color.blue(other))
        )
    }
}
