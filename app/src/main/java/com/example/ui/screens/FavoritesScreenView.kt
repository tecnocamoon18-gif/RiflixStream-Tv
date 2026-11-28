package com.example.ui.screens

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
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.R
import com.example.data.MediaRepository
import com.example.model.MediaItem
import com.example.ui.components.MediaCardView

@SuppressLint("ViewConstructor")
class FavoritesScreenView(
  context: Context,
  private val repository: MediaRepository,
  private val onMediaSelected: (MediaItem) -> Unit,
  private val onExploreRequested: () -> Unit,
) : FrameLayout(context) {

  private val content = LinearLayout(context)

  init {
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

    val scrollView = ScrollView(context).apply {
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
      isVerticalScrollBarEnabled = false
    }

    content.apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(16), dp(20), dp(16), dp(80))
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    scrollView.addView(content)
    addView(scrollView)

    refresh()
  }

  fun refresh() {
    content.removeAllViews()

    val title = TextView(context).apply {
      text = "Ma Liste de Lecture"
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
      typeface = Typeface.DEFAULT_BOLD
    }
    content.addView(title)

    val favorites = repository.getFavorites()

    val subtitle = TextView(context).apply {
      text = if (favorites.isNotEmpty()) {
        "${favorites.size} programme(s) enregistré(s)"
      } else {
        "Vos films et séries enregistrés apparaîtront ici."
      }
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(4)
        bottomMargin = dp(16)
      }
    }
    content.addView(subtitle)

    if (favorites.isEmpty()) {
      val emptyLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(24), dp(48), dp(24), dp(24))
      }

      val icon = ImageView(context).apply {
        setImageResource(R.drawable.ic_bookmark_border)
        imageTintList = ColorStateList.valueOf(0xFF4A5568.toInt())
        layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
      }

      val emptyText = TextView(context).apply {
        text = "Votre liste est vide"
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        typeface = Typeface.DEFAULT_BOLD
        layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          topMargin = dp(12)
        }
      }

      val emptySub = TextView(context).apply {
        text = "Ajoutez des films et séries pour les retrouver facilement à tout moment."
        setTextColor(0xFFA0A7B8.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
          topMargin = dp(6)
        }
      }

      val exploreButton = Button(context).apply {
        text = "Explorer le catalogue"
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        typeface = Typeface.DEFAULT_BOLD
        isAllCaps = false
        background = RippleDrawable(
          ColorStateList.valueOf(0x40FFFFFF),
          GradientDrawable().apply {
            setColor(0xFFE50914.toInt())
            cornerRadius = dp(10).toFloat()
          },
          null
        )
        setPadding(dp(20), dp(10), dp(20), dp(10))
        setOnClickListener { onExploreRequested() }
        layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          topMargin = dp(20)
        }
      }

      emptyLayout.addView(icon)
      emptyLayout.addView(emptyText)
      emptyLayout.addView(emptySub)
      emptyLayout.addView(exploreButton)
      content.addView(emptyLayout)
      return
    }

    // Grid 2 items
    for (i in favorites.indices step 2) {
      val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
      }

      val first = favorites[i]
      val firstCard = MediaCardView(context, first, isWide = false) { onMediaSelected(it) }.apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
          setMargins(dp(4), dp(4), dp(4), dp(4))
        }
      }
      row.addView(firstCard)

      if (i + 1 < favorites.size) {
        val second = favorites[i + 1]
        val secondCard = MediaCardView(context, second, isWide = false) { onMediaSelected(it) }.apply {
          layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
            setMargins(dp(4), dp(4), dp(4), dp(4))
          }
        }
        row.addView(secondCard)
      } else {
        val placeholder = FrameLayout(context).apply {
          layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
            setMargins(dp(4), dp(4), dp(4), dp(4))
          }
        }
        row.addView(placeholder)
      }

      content.addView(row)
    }
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
