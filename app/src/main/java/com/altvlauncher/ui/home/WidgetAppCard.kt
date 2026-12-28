package com.altvlauncher.ui.home

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.altvlauncher.R
import com.altvlauncher.domain.model.AppInfo

/**
 * Standalone app card widget (not Leanback-dependent) for use in custom layouts.
 * Shows icon + name with focus feedback for D-pad navigation.
 */
class WidgetAppCard : FrameLayout {

    private val icon: ImageView
    private val name: TextView

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        inflate(context, R.layout.item_app_card, this)
        icon = findViewById(R.id.app_icon)
        name = findViewById(R.id.app_name)
        isFocusable = true
        isClickable = true
    }

    fun bind(app: AppInfo) {
        name.text = app.displayName
        app.iconBytes?.let { bytes ->
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bitmap != null) icon.setImageBitmap(bitmap)
        } ?: run {
            icon.setImageResource(R.mipmap.ic_launcher)
        }
    }

    override fun onFocusChanged(focused: Boolean, direction: Int, previouslyFocused: Rect?) {
        super.onFocusChanged(focused, direction, previouslyFocused)
        val scale = if (focused) 1.1f else 1.0f
        animate().scaleX(scale).scaleY(scale).setDuration(150).start()
    }
}