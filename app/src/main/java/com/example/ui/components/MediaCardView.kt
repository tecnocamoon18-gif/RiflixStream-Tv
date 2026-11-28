package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.R
import com.example.model.MediaItem

@SuppressLint("ViewConstructor")
class MediaCardView(
  context: Context,
  private val mediaItem: MediaItem,
  private val isWide: Boolean = false,
  private val onClick: (MediaItem) -> Unit,
) : FrameLayout(context) {

  init {
    isClickable = true
    isFocusable = true
    val cardWidth = if (isWide) dp(240) else dp(140)
    val cardHeight = if (isWide) dp(150) else dp(210)
    layoutParams = ViewGroup.MarginLayoutParams(cardWidth, cardHeight).apply {
      setMargins(dp(6), dp(6), dp(6), dp(6))
    }

    val cardBg = GradientDrawable(
      GradientDrawable.Orientation.TL_BR,
      intArrayOf(mediaItem.colorGradientStart.toInt(), mediaItem.colorGradientEnd.toInt())
    ).apply {
      cornerRadius = dp(12).toFloat()
    }
    background = RippleDrawable(ColorStateList.valueOf(0x33FFFFFF.toInt()), cardBg, null)

    setOnClickListener { onClick(mediaItem) }

    buildLayout()
  }

  private fun buildLayout() {
    // Badge at top start (e.g. "4K", "DIRECT")
    val badgeView = TextView(context).apply {
      text = mediaItem.badge
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
      typeface = Typeface.DEFAULT_BOLD
      background = GradientDrawable().apply {
        setColor(if (mediaItem.isLive) 0xFFE50914.toInt() else 0xCC111827.toInt())
        cornerRadius = dp(6).toFloat()
      }
      setPadding(dp(6), dp(2), dp(6), dp(2))
      layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START).apply {
        setMargins(dp(8), dp(8), 0, 0)
      }
    }
    addView(badgeView)

    // Center Play Icon Circle
    val playCircle = ImageView(context).apply {
      setImageResource(R.drawable.ic_play)
      background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(0x88000000.toInt())
      }
      setPadding(dp(8), dp(8), dp(8), dp(8))
      layoutParams = LayoutParams(dp(36), dp(36), Gravity.CENTER)
    }
    addView(playCircle)

    // Bottom Info Overlay with gradient
    val bottomInfo = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(8), dp(16), dp(8), dp(8))
      background = GradientDrawable(
        GradientDrawable.Orientation.BOTTOM_TOP,
        intArrayOf(0xF00B0D14.toInt(), 0x00000000)
      )
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
    }

    val titleView = TextView(context).apply {
      text = mediaItem.title
      setTextColor(0xFFF3F4F8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      typeface = Typeface.DEFAULT_BOLD
      maxLines = 2
    }

    val metaRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(2)
      }
    }

    val starIcon = ImageView(context).apply {
      setImageResource(R.drawable.ic_star)
      layoutParams = LinearLayout.LayoutParams(dp(12), dp(12))
    }

    val ratingText = TextView(context).apply {
      text = " ${mediaItem.rating}"
      setTextColor(0xFFFFB800.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      typeface = Typeface.DEFAULT_BOLD
    }

    val durationText = TextView(context).apply {
      text = " • ${mediaItem.durationOrSeasons}"
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
      maxLines = 1
    }

    metaRow.addView(starIcon)
    metaRow.addView(ratingText)
    metaRow.addView(durationText)

    bottomInfo.addView(titleView)
    bottomInfo.addView(metaRow)

    addView(bottomInfo)
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
