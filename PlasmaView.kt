package com.example.mysimpleapp

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.*
import kotlin.random.Random

class PlasmaView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val points = mutableListOf<PointF>()
    private val velocities = mutableListOf<PointF>()
    private var touchX = -1f
    private var touchY = -1f
    private var animator: ValueAnimator? = null
    private var intensity = 1.0f

    init {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.maskFilter = BlurMaskFilter(6f, BlurMaskFilter.Blur.NORMAL)
        startAnimationLoop()
    }

    fun setIntensity(v: Float) {
        intensity = v.coerceIn(0.1f, 3f)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // create random points
        points.clear(); velocities.clear()
        val n = 40
        for (i in 0 until n) {
            val px = Random.nextFloat() * w
            val py = Random.nextFloat() * h
            points.add(PointF(px, py))
            velocities.add(PointF((Random.nextFloat()-0.5f)*4f, (Random.nextFloat()-0.5f)*4f))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.TRANSPARENT)

        // faint dark overlay
        canvas.drawColor(Color.argb(20, 0, 0, 0))

        // draw lines between near points
        for (i in points.indices) {
            val a = points[i]
            for (j in i+1 until points.size) {
                val b = points[j]
                val dx = a.x - b.x
                val dy = a.y - b.y
                val d2 = dx*dx + dy*dy
                val maxDist = 150f * intensity
                if (d2 < maxDist*maxDist) {
                    val alpha = ((1.0 - sqrt(d2)/maxDist) * 255).toInt().coerceIn(0,255)
                    paint.shader = null
                    paint.color = Color.argb(alpha, 200, 220, 255)
                    paint.strokeWidth = (1f + 2f*(1 - sqrt(d2)/maxDist))
                    canvas.drawLine(a.x, a.y, b.x, b.y, paint)
                }
            }
        }

        // draw glowing points
        for (p in points) {
            val r = 6f + 4f*abs(sin((p.x+p.y)/50f))
            val shader = RadialGradient(p.x, p.y, r*4, Color.argb(200, 160, 200, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            paint.shader = shader
            paint.style = Paint.Style.FILL
            canvas.drawCircle(p.x, p.y, r*2, paint)
        }
    }

    private fun startAnimationLoop() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f,1f).apply {
            duration = 16L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                updatePhysics()
                invalidate()
            }
            start()
        }
    }

    private fun updatePhysics() {
        val w = width.toFloat(); val h = height.toFloat()
        for (i in points.indices) {
            val p = points[i]
            val v = velocities[i]

            // basic movement and bounce
            p.x += v.x
            p.y += v.y
            if (p.x < 0 || p.x > w) v.x = -v.x
            if (p.y < 0 || p.y > h) v.y = -v.y

            // force from touch if present
            if (touchX >= 0) {
                val dx = p.x - touchX
                val dy = p.y - touchY
                val dist2 = dx*dx + dy*dy
                val force = (20000f / (dist2 + 1000f)) * intensity
                v.x += (dx/ (sqrt(dist2)+1f)) * force * 0.0005f
                v.y += (dy/ (sqrt(dist2)+1f)) * force * 0.0005f
            }

            // damping
            v.x *= 0.995f
            v.y *= 0.995f
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                touchX = event.x
                touchY = event.y
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                touchX = -1f; touchY = -1f
            }
        }
        return true
    }
}
