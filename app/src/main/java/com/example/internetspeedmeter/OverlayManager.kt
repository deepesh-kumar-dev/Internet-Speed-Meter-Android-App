package com.example.internetspeedmeter

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView

class OverlayManager(private val context: Context) {
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null

    init {
        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    fun showOverlay() {
        if (overlayView != null) return

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            // Move to the right side (near battery/networks) to avoid the center camera
            gravity = Gravity.TOP or Gravity.END
            x = 20 // Move closer to the right edge
            y = 0   // Vertical position
        }

        overlayView = TextView(context).apply {
            text = "↓ 0.0 KB/s ↑ 0.0 KB/s"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT) // Make background transparent for cleaner look
            setPadding(10, 0, 10, 0)
            textSize = 10f // Smaller text to match status bar
            // Optional: set a shadow to make it readable on white backgrounds
            setShadowLayer(2f, 1f, 1f, Color.BLACK)
        }

        try {
            windowManager?.addView(overlayView, params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateSpeed(download: String, upload: String) {
        (overlayView as? TextView)?.text = "↓ $download ↑ $upload"
    }

    fun hideOverlay() {
        if (overlayView != null) {
            try {
                windowManager?.removeView(overlayView)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            overlayView = null
        }
    }
}
