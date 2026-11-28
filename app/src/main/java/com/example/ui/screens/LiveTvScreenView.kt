package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.data.MediaRepository
import com.example.model.MediaItem
import com.example.ui.components.MediaCardView

@SuppressLint("ViewConstructor")
class LiveTvScreenView(
  context: Context,
  private val repository: MediaRepository,
  private val onMediaSelected: (MediaItem) -> Unit,
) : FrameLayout(context) {

  init {
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

    val scrollView = ScrollView(context).apply {
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
      isVerticalScrollBarEnabled = false
    }

    val content = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(16), dp(20), dp(16), dp(80))
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    // Title Section with Live Pulse
    val titleRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
    }

    val liveBadge = TextView(context).apply {
      text = "● DIRECT"
      setTextColor(0xFFFF3344.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      typeface = Typeface.DEFAULT_BOLD
      background = GradientDrawable().apply {
        setColor(0x33FF0000.toInt())
        cornerRadius = dp(6).toFloat()
        setStroke(dp(1), 0x88FF0000.toInt())
      }
      setPadding(dp(8), dp(4), dp(8), dp(4))
      layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
        marginEnd = dp(10)
      }
    }

    val title = TextView(context).apply {
      text = "Chaînes TV & Événements"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
      typeface = Typeface.DEFAULT_BOLD
    }

    titleRow.addView(liveBadge)
    titleRow.addView(title)
    content.addView(titleRow)

    val subtitle = TextView(context).apply {
      text = "Flux en continu 24/7 haute définition sans interruption."
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(4)
        bottomMargin = dp(16)
      }
    }
    content.addView(subtitle)

    // Channel list
    val channels = repository.getLiveChannels()
    for (channel in channels) {
      val card = MediaCardView(context, channel, isWide = true) {
        onMediaSelected(it)
      }.apply {
        layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(150)).apply {
          bottomMargin = dp(12)
        }
      }
      content.addView(card)
    }

    scrollView.addView(content)
    addView(scrollView)
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
