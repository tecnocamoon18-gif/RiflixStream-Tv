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
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.example.R
import com.example.model.MediaItem

@SuppressLint("ViewConstructor")
class HeroBannerView(
  context: Context,
  private val mediaItem: MediaItem,
  private var isFavorite: Boolean,
  private val onPlayClick: (MediaItem) -> Unit,
  private val onFavoriteToggle: (MediaItem) -> Unit,
) : FrameLayout(context) {

  private val favButton = Button(context)

  init {
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(310))

    val bgGradient = GradientDrawable(
      GradientDrawable.Orientation.TOP_BOTTOM,
      intArrayOf(
        mediaItem.colorGradientStart.toInt(),
        mediaItem.colorGradientEnd.toInt(),
        0xFF0B0D14.toInt()
      )
    )
    background = bgGradient

    buildLayout()
  }

  private fun buildLayout() {
    val content = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.BOTTOM
      setPadding(dp(18), dp(24), dp(18), dp(20))
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    // Tag Hero
    if (mediaItem.tagHero.isNotEmpty()) {
      val tagView = TextView(context).apply {
        text = mediaItem.tagHero
        setTextColor(0xFFFF3344.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.08f
      }
      content.addView(tagView)
    }

    // Title
    val titleView = TextView(context).apply {
      text = mediaItem.title
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
      typeface = Typeface.DEFAULT_BOLD
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(4)
      }
    }
    content.addView(titleView)

    // Meta chips (Genres & Rating)
    val metaView = TextView(context).apply {
      val genresText = mediaItem.genres.joinToString(" • ")
      text = "$genresText • ★ ${mediaItem.rating} • ${mediaItem.badge}"
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(4)
      }
    }
    content.addView(metaView)

    // Synopsis
    val synopsisView = TextView(context).apply {
      text = mediaItem.synopsis
      setTextColor(0xFFD1D5DB.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      maxLines = 2
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(6)
      }
    }
    content.addView(synopsisView)

    // Action Buttons Row
    val buttonsRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(14)
      }
    }

    val playBtnBackground = RippleDrawable(
      ColorStateList.valueOf(0x40FFFFFF.toInt()),
      GradientDrawable().apply {
        setColor(0xFFE50914.toInt())
        cornerRadius = dp(10).toFloat()
      },
      null
    )

    val playButton = Button(context).apply {
      text = "  Regarder"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
      typeface = Typeface.DEFAULT_BOLD
      isAllCaps = false
      background = playBtnBackground
      minHeight = dp(44)
      setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0)
      setPadding(dp(20), dp(10), dp(20), dp(10))
      setOnClickListener { onPlayClick(mediaItem) }
      layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
    }

    updateFavButtonState()
    favButton.apply {
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      typeface = Typeface.DEFAULT_BOLD
      isAllCaps = false
      minHeight = dp(44)
      setPadding(dp(16), dp(10), dp(16), dp(10))
      setOnClickListener {
        isFavorite = !isFavorite
        updateFavButtonState()
        onFavoriteToggle(mediaItem)
      }
      layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
        marginStart = dp(12)
      }
    }

    buttonsRow.addView(playButton)
    buttonsRow.addView(favButton)
    content.addView(buttonsRow)

    addView(content)
  }

  private fun updateFavButtonState() {
    val bg = RippleDrawable(
      ColorStateList.valueOf(0x30FFFFFF.toInt()),
      GradientDrawable().apply {
        setColor(0x33FFFFFF.toInt())
        cornerRadius = dp(10).toFloat()
        setStroke(dp(1), if (isFavorite) 0xFFFFB800.toInt() else 0x44FFFFFF.toInt())
      },
      null
    )
    favButton.background = bg
    if (isFavorite) {
      favButton.text = "  Dans Ma Liste"
      favButton.setTextColor(0xFFFFB800.toInt())
      favButton.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_bookmark, 0, 0, 0)
    } else {
      favButton.text = "  + Ma Liste"
      favButton.setTextColor(Color.WHITE)
      favButton.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_bookmark_border, 0, 0, 0)
    }
  }

  fun setFavoriteState(fav: Boolean) {
    isFavorite = fav
    updateFavButtonState()
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
