package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.R
import com.example.data.MediaRepository
import com.example.model.MediaItem
import com.example.ui.components.MediaCardView

@SuppressLint("ViewConstructor")
class SearchScreenView(
  context: Context,
  private val repository: MediaRepository,
  private val onMediaSelected: (MediaItem) -> Unit,
) : FrameLayout(context) {

  private val resultsContainer = LinearLayout(context)
  private var currentQuery = ""
  private var currentGenreFilter = "Tous"
  private val genres = listOf("Tous", "Action", "Aventure", "Sci-Fi", "Animation", "Série TV", "Actualités", "Sport")

  init {
    layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

    val mainContainer = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    // Search Input Bar
    val searchBarContainer = FrameLayout(context).apply {
      background = GradientDrawable().apply {
        setColor(0xFF131722.toInt())
        cornerRadius = dp(14).toFloat()
        setStroke(dp(1), 0x33FFFFFF.toInt())
      }
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(48)).apply {
        setMargins(dp(16), dp(16), dp(16), dp(8))
      }
    }

    val searchIcon = ImageView(context).apply {
      setImageResource(R.drawable.ic_search)
      imageTintList = ColorStateList.valueOf(0xFFA0A7B8.toInt())
      layoutParams = LayoutParams(dp(22), dp(22), Gravity.CENTER_VERTICAL or Gravity.START).apply {
        marginStart = dp(14)
      }
    }

    val searchEditText = EditText(context).apply {
      hint = "Rechercher films, séries, animés…"
      setHintTextColor(0xFF6B7280.toInt())
      setTextColor(Color.WHITE)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
      background = null
      setPadding(dp(44), 0, dp(40), 0)
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
      addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
          currentQuery = s?.toString().orEmpty()
          updateResults()
        }
        override fun afterTextChanged(s: Editable?) {}
      })
    }

    searchBarContainer.addView(searchIcon)
    searchBarContainer.addView(searchEditText)
    mainContainer.addView(searchBarContainer)

    // Genre filter pills
    buildGenreChips(mainContainer)

    // Results ScrollView
    val scrollView = ScrollView(context).apply {
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
      isVerticalScrollBarEnabled = false
    }

    resultsContainer.apply {
      orientation = LinearLayout.VERTICAL
      setPadding(dp(12), dp(8), dp(12), dp(80))
      layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    scrollView.addView(resultsContainer)
    mainContainer.addView(scrollView)

    addView(mainContainer)

    updateResults()
  }

  private fun buildGenreChips(parent: LinearLayout) {
    val scroll = HorizontalScrollView(context).apply {
      isHorizontalScrollBarEnabled = false
      setPadding(dp(12), dp(4), dp(12), dp(8))
      layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }

    for (genre in genres) {
      val pill = TextView(context).apply {
        text = genre
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        val isSelected = genre == currentGenreFilter
        setTextColor(if (isSelected) Color.WHITE else 0xFFA0A7B8.toInt())
        typeface = if (isSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        background = RippleDrawable(
          ColorStateList.valueOf(0x30FFFFFF.toInt()),
          GradientDrawable().apply {
            setColor(if (isSelected) 0xFFE50914.toInt() else 0xFF181C28.toInt())
            cornerRadius = dp(14).toFloat()
            if (!isSelected) setStroke(dp(1), 0x22FFFFFF.toInt())
          },
          null
        )
        setPadding(dp(14), dp(6), dp(14), dp(6))
        layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          marginEnd = dp(6)
        }
        setOnClickListener {
          currentGenreFilter = genre
          buildGenreChips(parent)
          updateResults()
        }
      }
      row.addView(pill)
    }

    scroll.addView(row)

    if (parent.childCount > 1) {
      parent.removeViewAt(1)
    }
    parent.addView(scroll, 1)
  }

  private fun updateResults() {
    resultsContainer.removeAllViews()

    val rawResults = repository.search(currentQuery)
    val filtered = if (currentGenreFilter == "Tous") {
      rawResults
    } else {
      rawResults.filter { item ->
        item.genres.any { it.contains(currentGenreFilter, ignoreCase = true) } ||
          item.category.label.contains(currentGenreFilter, ignoreCase = true)
      }
    }

    val header = TextView(context).apply {
      text = if (currentQuery.isNotEmpty()) {
        "${filtered.size} résultat(s) pour « $currentQuery »"
      } else {
        "Catalogue Riflix (${filtered.size} titres)"
      }
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      setPadding(dp(6), dp(4), dp(6), dp(8))
    }
    resultsContainer.addView(header)

    if (filtered.isEmpty()) {
      val emptyLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(24), dp(48), dp(24), dp(24))
      }

      val emptyIcon = ImageView(context).apply {
        setImageResource(R.drawable.ic_search)
        imageTintList = ColorStateList.valueOf(0xFF4A5568.toInt())
        layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
      }

      val emptyText = TextView(context).apply {
        text = "Aucun programme trouvé"
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        typeface = Typeface.DEFAULT_BOLD
        layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          topMargin = dp(12)
        }
      }

      val emptySub = TextView(context).apply {
        text = "Essayez un autre titre, acteur ou genre."
        setTextColor(0xFFA0A7B8.toInt())
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        layoutParams = LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
          topMargin = dp(4)
        }
      }

      emptyLayout.addView(emptyIcon)
      emptyLayout.addView(emptyText)
      emptyLayout.addView(emptySub)
      resultsContainer.addView(emptyLayout)
      return
    }

    // Grid 2 columns
    for (i in filtered.indices step 2) {
      val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
      }

      val first = filtered[i]
      val firstCard = MediaCardView(context, first, isWide = false) { onMediaSelected(it) }.apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(210), 1f).apply {
          setMargins(dp(4), dp(4), dp(4), dp(4))
        }
      }
      row.addView(firstCard)

      if (i + 1 < filtered.size) {
        val second = filtered[i + 1]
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

      resultsContainer.addView(row)
    }
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
