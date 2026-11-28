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
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.R
import com.example.model.Episode
import com.example.model.MediaItem

@SuppressLint("ViewConstructor")
class MediaDetailView(
  context: Context,
  private val mediaItem: MediaItem,
  private var isFavorite: Boolean,
  private val onPlayRequested: (MediaItem, Episode?) -> Unit,
  private val onFavoriteToggled: (MediaItem) -> Unit,
  private val onCloseRequested: () -> Unit,
) : FrameLayout(context) {

  private val favButton = Button(context)

  init {
    isClickable = true
    isFocusable = true
    setBackgroundColor(0xF0080A10.toInt())
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

    val scrollView = ScrollView(context).apply {
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
      isVerticalScrollBarEnabled = false
    }

    val contentLayout = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    buildHeader(contentLayout)
    buildDetails(contentLayout)
    buildEpisodes(contentLayout)

    scrollView.addView(contentLayout)
    addView(scrollView)
  }

  private fun buildHeader(parent: LinearLayout) {
    val headerContainer = FrameLayout(context).apply {
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(230))
      background = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(mediaItem.colorGradientStart.toInt(), mediaItem.colorGradientEnd.toInt())
      )
    }

    val closeButton = ImageView(context).apply {
      setImageResource(R.drawable.ic_close)
      contentDescription = "Fermer"
      background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(0x88000000.toInt())
      }
      setPadding(dp(8), dp(8), dp(8), dp(8))
      setOnClickListener { onCloseRequested() }
      layoutParams = LayoutParams(dp(40), dp(40), Gravity.TOP or Gravity.END).apply {
        setMargins(0, dp(24), dp(16), 0)
      }
    }
    headerContainer.addView(closeButton)

    val playCircle = ImageView(context).apply {
      setImageResource(R.drawable.ic_play)
      background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(0xE6E50914.toInt())
      }
      setPadding(dp(14), dp(14), dp(14), dp(14))
      setOnClickListener { onPlayRequested(mediaItem, null) }
      layoutParams = LayoutParams(dp(64), dp(64), Gravity.CENTER)
    }
    headerContainer.addView(playCircle)

    parent.addView(headerContainer)
  }

  private fun buildDetails(parent: LinearLayout) {
    val infoLayout = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(20), dp(16), dp(20), dp(16))
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    val titleView = TextView(context).apply {
      text = mediaItem.title
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
      typeface = Typeface.DEFAULT_BOLD
    }
    infoLayout.addView(titleView)

    val metaRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(6)
      }
    }

    val ratingView = TextView(context).apply {
      text = "★ ${mediaItem.rating}  "
      setTextColor(0xFFFFB800.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      typeface = Typeface.DEFAULT_BOLD
    }

    val yearDuration = TextView(context).apply {
      text = "${mediaItem.year} • ${mediaItem.durationOrSeasons} • "
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
    }

    val badgeView = TextView(context).apply {
      text = mediaItem.badge
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
      typeface = Typeface.DEFAULT_BOLD
      background = GradientDrawable().apply {
        setColor(if (mediaItem.isLive) 0xFFE50914.toInt() else 0xFF2D3748.toInt())
        cornerRadius = dp(4).toFloat()
      }
      setPadding(dp(6), dp(2), dp(6), dp(2))
    }

    metaRow.addView(ratingView)
    metaRow.addView(yearDuration)
    metaRow.addView(badgeView)
    infoLayout.addView(metaRow)

    // Genres chips
    val genresText = TextView(context).apply {
      text = mediaItem.genres.joinToString("  •  ")
      setTextColor(0xFF818CF8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      typeface = Typeface.DEFAULT_BOLD
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(8)
      }
    }
    infoLayout.addView(genresText)

    // Action buttons row
    val btnRow = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(16)
      }
    }

    val playBtn = Button(context).apply {
      text = if (mediaItem.isLive) "  Regarder le Direct" else "  Regarder Maintenant"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
      typeface = Typeface.DEFAULT_BOLD
      isAllCaps = false
      setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_play, 0, 0, 0)
      background = RippleDrawable(
        ColorStateList.valueOf(0x40FFFFFF),
        GradientDrawable().apply {
          setColor(0xFFE50914.toInt())
          cornerRadius = dp(10).toFloat()
        },
        null
      )
      minHeight = dp(46)
      setPadding(dp(20), dp(10), dp(20), dp(10))
      setOnClickListener { onPlayRequested(mediaItem, null) }
      layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
    }

    updateFavButtonState()
    favButton.apply {
      minHeight = dp(46)
      isAllCaps = false
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      typeface = Typeface.DEFAULT_BOLD
      setPadding(dp(16), dp(10), dp(16), dp(10))
      setOnClickListener {
        isFavorite = !isFavorite
        updateFavButtonState()
        onFavoriteToggled(mediaItem)
      }
      layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
        marginStart = dp(12)
      }
    }

    btnRow.addView(playBtn)
    btnRow.addView(favButton)
    infoLayout.addView(btnRow)

    // Synopsis
    val synopsisTitle = TextView(context).apply {
      text = "Synopsis"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
      typeface = Typeface.DEFAULT_BOLD
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(20)
      }
    }
    infoLayout.addView(synopsisTitle)

    val synopsisBody = TextView(context).apply {
      text = mediaItem.synopsis
      setTextColor(0xFFD1D5DB.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      setLineSpacing(dp(4).toFloat(), 1.1f)
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(6)
      }
    }
    infoLayout.addView(synopsisBody)

    parent.addView(infoLayout)
  }

  private fun buildEpisodes(parent: LinearLayout) {
    if (mediaItem.episodes.isEmpty()) return

    val episodesContainer = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(20), dp(8), dp(20), dp(32))
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    val episodesTitle = TextView(context).apply {
      text = "Épisodes (${mediaItem.episodes.size})"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
      typeface = Typeface.DEFAULT_BOLD
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(12)
      }
    }
    episodesContainer.addView(episodesTitle)

    for (ep in mediaItem.episodes) {
      val epRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
        isFocusable = true
        background = RippleDrawable(
          ColorStateList.valueOf(0x30FFFFFF),
          GradientDrawable().apply {
            setColor(0xFF131722.toInt())
            cornerRadius = dp(8).toFloat()
          },
          null
        )
        setPadding(dp(14), dp(12), dp(14), dp(12))
        layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
          bottomMargin = dp(8)
        }
        setOnClickListener { onPlayRequested(mediaItem, ep) }
      }

      val numView = TextView(context).apply {
        text = "${ep.number}"
        setTextColor(0xFFE50914.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        typeface = Typeface.DEFAULT_BOLD
        layoutParams = LinearLayout.LayoutParams(dp(28), LayoutParams.WRAP_CONTENT)
      }

      val epInfo = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
          marginStart = dp(8)
        }
      }

      val epTitle = TextView(context).apply {
        text = ep.title
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        typeface = Typeface.DEFAULT_BOLD
      }

      val epDur = TextView(context).apply {
        text = ep.duration
        setTextColor(0xFFA0A7B8.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      }

      epInfo.addView(epTitle)
      epInfo.addView(epDur)

      val epPlayIcon = ImageView(context).apply {
        setImageResource(R.drawable.ic_play)
        layoutParams = LinearLayout.LayoutParams(dp(20), dp(20))
      }

      epRow.addView(numView)
      epRow.addView(epInfo)
      epRow.addView(epPlayIcon)
      episodesContainer.addView(epRow)
    }

    parent.addView(episodesContainer)
  }

  private fun updateFavButtonState() {
    favButton.background = RippleDrawable(
      ColorStateList.valueOf(0x30FFFFFF.toInt()),
      GradientDrawable().apply {
        setColor(0x33FFFFFF.toInt())
        cornerRadius = dp(10).toFloat()
        setStroke(dp(1), if (isFavorite) 0xFFFFB800.toInt() else 0x44FFFFFF.toInt())
      },
      null
    )
    if (isFavorite) {
      favButton.text = "★ Ma Liste"
      favButton.setTextColor(0xFFFFB800.toInt())
    } else {
      favButton.text = "+ Ma Liste"
      favButton.setTextColor(Color.WHITE)
    }
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
