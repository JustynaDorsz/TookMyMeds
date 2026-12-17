package com.tookmymeds.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader

/** Draws the circle: red when the meds are not taken, green with a tick when they are. */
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
        val radius = size * 0.4f

        // A soft glow, then the disc: lighter in the middle, the full color at the edge.
        paint.shader = RadialGradient(
            cx, cy, size / 2f,
            intArrayOf(alpha(color, 0x80), alpha(color, 0x80), alpha(color, 0)),
            floatArrayOf(0f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, size / 2f, paint)
        paint.shader = RadialGradient(
            cx, cy - radius * 0.25f, radius * 1.3f,
            intArrayOf(mix(color, Color.WHITE, 0.38f), color, mix(color, Color.BLACK, 0.16f)),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null

        if (taken) {
            // A white tick.
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = size * 0.07f
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeJoin = Paint.Join.ROUND
            paint.color = Color.WHITE
            val tick = Path()
            tick.moveTo(cx - radius * 0.44f, cy + radius * 0.04f)
            tick.lineTo(cx - radius * 0.1f, cy + radius * 0.38f)
            tick.lineTo(cx + radius * 0.48f, cy - radius * 0.34f)
            canvas.drawPath(tick, paint)
        }

        cache[key] = bitmap
        return bitmap
    }

    private fun alpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    private fun mix(color: Int, other: Int, amount: Float): Int {
        fun channel(a: Int, b: Int) = (a + (b - a) * amount).toInt()
        return Color.rgb(
            channel(Color.red(color), Color.red(other)),
            channel(Color.green(color), Color.green(other)),
            channel(Color.blue(color), Color.blue(other))
        )
    }
}
