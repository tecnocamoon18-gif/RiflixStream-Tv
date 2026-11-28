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
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.data.MediaRepository
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.ui.components.HeroBannerView
import com.example.ui.components.MediaCardView

@SuppressLint("ViewConstructor")
class HomeScreenView(
  context: Context,
  private val repository: MediaRepository,
  private val onMediaSelected: (MediaItem) -> Unit,
  private val onPlayRequested: (MediaItem) -> Unit,
) : FrameLayout(context) {

  private val contentLayout = LinearLayout(context)
  private var selectedCategory = MediaCategory.ALL
  private val categoryPillsLayout = LinearLayout(context)
  private var heroBanner: HeroBannerView? = null

  init {
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

    val scrollView = ScrollView(context).apply {
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
      isVerticalScrollBarEnabled = false
    }

    contentLayout.apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    scrollView.addView(contentLayout)
    addView(scrollView)

    render()
  }

  fun refreshFavorites() {
    val featured = repository.getFeaturedItem()
    heroBanner?.setFavoriteState(repository.isFavorite(featured.id))
  }

  private fun render() {
    contentLayout.removeAllViews()

    // 1. Featured Hero Banner
    val featured = repository.getFeaturedItem()
    heroBanner = HeroBannerView(
      context = context,
      mediaItem = featured,
      isFavorite = repository.isFavorite(featured.id),
      onPlayClick = { onPlayRequested(it) },
      onFavoriteToggle = {
        repository.toggleFavorite(it.id)
      }
    )
    contentLayout.addView(heroBanner)

    // 2. Category Filter Pills
    buildCategoryPills()
    contentLayout.addView(categoryPillsLayout)

    // 3. Content Sections based on category or home
    if (selectedCategory == MediaCategory.ALL) {
      // Trending Row
      addMediaRow("🔥 Tendances Actuelles", repository.getTrending(), isWide = false)

      // Live TV Preview Row
      addMediaRow("🔴 En Direct Maintenant", repository.getLiveChannels(), isWide = true)

      // Films Row
      addMediaRow("🎬 Films Populaires", repository.getByCategory(MediaCategory.FILM), isWide = false)

      // Series Row
      addMediaRow("📺 Séries TV & Saisons", repository.getByCategory(MediaCategory.SERIE), isWide = false)

      // Animés Row
      addMediaRow("⚡ Animés & Manga", repository.getByCategory(MediaCategory.ANIME), isWide = false)

      // Sports Row
      addMediaRow("🏆 Sports & Compétitions", repository.getByCategory(MediaCategory.SPORT), isWide = true)
    } else {
      // Filtered view
      val items = repository.getByCategory(selectedCategory)
      addMediaGrid(selectedCategory.label, items)
    }

    // Bottom Spacer for BottomNav
    val spacer = FrameLayout(context).apply {
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(80))
    }
    contentLayout.addView(spacer)
  }

  private fun buildCategoryPills() {
    categoryPillsLayout.removeAllViews()
    categoryPillsLayout.orientation = LinearLayout.HORIZONTAL
    categoryPillsLayout.layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

    val horizontalScroll = HorizontalScrollView(context).apply {
      isHorizontalScrollBarEnabled = false
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
      setPadding(dp(12), dp(12), dp(12), dp(8))
    }

    val pillsContainer = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
    }

    for (cat in MediaCategory.values()) {
      val isSelected = cat == selectedCategory
      val pill = TextView(context).apply {
        text = cat.label
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        typeface = if (isSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        setTextColor(if (isSelected) Color.WHITE else 0xFFA0A7B8.toInt())
        background = RippleDrawable(
          ColorStateList.valueOf(0x30FFFFFF.toInt()),
          GradientDrawable().apply {
            setColor(if (isSelected) 0xFFE50914.toInt() else 0xFF181C28.toInt())
            cornerRadius = dp(16).toFloat()
            if (!isSelected) {
              setStroke(dp(1), 0x33FFFFFF.toInt())
            }
          },
          null
        )
        setPadding(dp(16), dp(8), dp(16), dp(8))
        layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          marginEnd = dp(8)
        }
        setOnClickListener {
          selectedCategory = cat
          render()
        }
      }
      pillsContainer.addView(pill)
    }

    horizontalScroll.addView(pillsContainer)
    categoryPillsLayout.addView(horizontalScroll)
  }

  private fun addMediaRow(title: String, items: List<MediaItem>, isWide: Boolean) {
    if (items.isEmpty()) return

    val sectionHeader = TextView(context).apply {
      text = title
      setTextColor(0xFFF3F4F8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
      typeface = Typeface.DEFAULT_BOLD
      setPadding(dp(16), dp(16), dp(16), dp(4))
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }
    contentLayout.addView(sectionHeader)

    val rowScroll = HorizontalScrollView(context).apply {
      isHorizontalScrollBarEnabled = false
      setPadding(dp(10), 0, dp(10), 0)
      clipToPadding = false
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    val cardsContainer = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
    }

    for (item in items) {
      val card = MediaCardView(context, item, isWide = isWide) { selected ->
        onMediaSelected(selected)
      }
      cardsContainer.addView(card)
    }

    rowScroll.addView(cardsContainer)
    contentLayout.addView(rowScroll)
  }

  private fun addMediaGrid(title: String, items: List<MediaItem>) {
    val sectionHeader = TextView(context).apply {
      text = "$title (${items.size})"
      setTextColor(0xFFF3F4F8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
      typeface = Typeface.DEFAULT_BOLD
      setPadding(dp(16), dp(16), dp(16), dp(8))
    }
    contentLayout.addView(sectionHeader)

    val gridLayout = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(8), dp(4), dp(8), dp(8))
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    // Two cards per row
    for (i in items.indices step 2) {
      val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
      }

      val first = items[i]
      val firstCard = MediaCardView(context, first, isWide = false) { onMediaSelected(it) }.apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
          setMargins(dp(6), dp(6), dp(6), dp(6))
        }
      }
      row.addView(firstCard)

      if (i + 1 < items.size) {
        val second = items[i + 1]
        val secondCard = MediaCardView(context, second, isWide = false) { onMediaSelected(it) }.apply {
          layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
            setMargins(dp(6), dp(6), dp(6), dp(6))
          }
        }
        row.addView(secondCard)
      } else {
        val placeholder = FrameLayout(context).apply {
          layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
            setMargins(dp(6), dp(6), dp(6), dp(6))
          }
        }
        row.addView(placeholder)
      }

      gridLayout.addView(row)
    }

    contentLayout.addView(gridLayout)
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
