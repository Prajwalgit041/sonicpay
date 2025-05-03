package com.example.sonicpayupi.scribble

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class ScribbleView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val paint: Paint = Paint()
    private val path: Path = Path()
    private lateinit var bitmap: Bitmap
    private lateinit var canvas: Canvas

    init {
        paint.color = 0xFF000000.toInt()
        paint.strokeWidth = 40f
        paint.style = Paint.Style.STROKE
        paint.strokeJoin = Paint.Join.ROUND
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        canvas = Canvas(bitmap)
    }

    override fun onDraw(c: Canvas) {
        c.drawBitmap(bitmap, 0f, 0f, null)
        c.drawPath(path, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y
        when (event.action) {
            MotionEvent.ACTION_DOWN -> path.moveTo(x, y)
            MotionEvent.ACTION_MOVE -> path.lineTo(x, y)
            MotionEvent.ACTION_UP -> {
                canvas.drawPath(path, paint)
                path.reset()
            }
        }
        invalidate()
        return true
    }

    fun clear() {
        bitmap.eraseColor(0xFFFFFFFF.toInt())
        invalidate()
    }

    fun getBitmap(): Bitmap {
        return Bitmap.createScaledBitmap(bitmap, bitmap.width, bitmap.height, false)
    }
}
