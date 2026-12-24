package com.tarjomak.app.capture

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.tarjomak.app.R
import kotlin.math.abs

/** Spring-animated suggestion bubble drawn with SYSTEM_ALERT_WINDOW. */
class SuggestionBubbleOverlay(
    context: Context,
    private val reducedMotion: Boolean = false,
    private val onTranslate: () -> Unit,
    private val onPauseToday: () -> Unit,
    private val onDismiss: () -> Unit,
) {
    private val appContext = context.applicationContext
    private val windowManager = appContext.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var view: View? = null

    fun show() {
        if (!Settings.canDrawOverlays(appContext) || view != null) return
        val density = appContext.resources.displayMetrics.density
        val paddingH = (14 * density).toInt()
        val paddingV = (9 * density).toInt()
        val layout = LinearLayout(appContext).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(paddingH, paddingV, paddingH, paddingV)
            elevation = 10 * density
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24 * density
                setColor(Color.parseColor("#E600695C"))
            }
        }
        val icon = ImageView(appContext).apply {
            setImageResource(R.drawable.ic_stat_tarjomak)
            setColorFilter(Color.WHITE)
        }
        val label = TextView(appContext).apply {
            text = appContext.getString(R.string.suggestion_bubble_text)
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding((8 * density).toInt(), 0, 0, 0)
        }
        layout.addView(icon, LinearLayout.LayoutParams((22 * density).toInt(), (22 * density).toInt()))
        layout.addView(label)
        layout.setOnClickListener {
            dismiss()
            onTranslate()
        }
        layout.setOnLongClickListener {
            dismiss()
            onPauseToday()
            true
        }
        var downX = 0f
        layout.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(event.rawX - downX) > 64 * density) {
                        dismiss()
                        onDismiss()
                        true
                    } else {
                        false
                    }
                }
                else -> false
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = (12 * density).toInt()
            y = (120 * density).toInt()
        }
        if (reducedMotion) {
            layout.scaleX = 1f
            layout.scaleY = 1f
        } else {
            layout.scaleX = 0.72f
            layout.scaleY = 0.72f
        }
        layout.alpha = 0f
        try {
            windowManager.addView(layout, params)
            view = layout
            val animation = layout.animate().alpha(1f)
            if (!reducedMotion) {
                animation.scaleX(1f).scaleY(1f).setInterpolator(OvershootInterpolator(1.2f))
            }
            animation.setDuration(if (reducedMotion) 120L else 350L).start()
            handler.postDelayed({ dismiss() }, AUTO_DISMISS_MS)
        } catch (_: RuntimeException) {
            view = null
        }
    }

    fun dismiss() {
        handler.removeCallbacksAndMessages(null)
        view?.let { current ->
            try {
                windowManager.removeView(current)
            } catch (_: RuntimeException) {
                // Already removed.
            }
        }
        view = null
    }

    companion object {
        const val AUTO_DISMISS_MS = 8_000L
    }
}
