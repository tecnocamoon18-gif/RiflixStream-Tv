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
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.R

enum class NavTab {
  HOME,
  LIVE_TV,
  SEARCH,
  FAVORITES,
}

@SuppressLint("ViewConstructor")
class BottomNavBar(
  context: Context,
  private var currentTab: NavTab = NavTab.HOME,
  private val onTabSelected: (NavTab) -> Unit,
) : LinearLayout(context) {

  private val tabViews = mutableMapOf<NavTab, LinearLayout>()

  init {
    orientation = HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    setBackgroundColor(0xFF07090F.toInt())
    setPadding(dp(8), dp(6), dp(8), dp(6))
    layoutParams = FrameLayout.LayoutParams(
      FrameLayout.LayoutParams.MATCH_PARENT,
      dp(62),
      Gravity.BOTTOM
    )

    createTab(NavTab.HOME, "Accueil", R.drawable.ic_home)
    createTab(NavTab.LIVE_TV, "Direct TV", R.drawable.ic_live_tv)
    createTab(NavTab.SEARCH, "Recherche", R.drawable.ic_search)
    createTab(NavTab.FAVORITES, "Ma Liste", R.drawable.ic_bookmark)

    updateTabSelection()
  }

  private fun createTab(tab: NavTab, label: String, iconRes: Int) {
    val tabLayout = LinearLayout(context).apply {
      orientation = VERTICAL
      gravity = Gravity.CENTER
      isClickable = true
      isFocusable = true
      setPadding(dp(4), dp(4), dp(4), dp(4))
      layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
      background = RippleDrawable(
        ColorStateList.valueOf(0x20FFFFFF.toInt()),
        GradientDrawable().apply { cornerRadius = dp(12).toFloat() },
        null
      )
      setOnClickListener {
        if (currentTab != tab) {
          currentTab = tab
          updateTabSelection()
          onTabSelected(tab)
        }
      }
    }

    val iconView = ImageView(context).apply {
      id = View.generateViewId()
      setImageResource(iconRes)
      layoutParams = LayoutParams(dp(22), dp(22))
    }

    val labelView = TextView(context).apply {
      id = View.generateViewId()
      text = label
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(2)
      }
    }

    tabLayout.addView(iconView)
    tabLayout.addView(labelView)
    tabViews[tab] = tabLayout
    addView(tabLayout)
  }

  fun setSelectedTab(tab: NavTab) {
    currentTab = tab
    updateTabSelection()
  }

  private fun updateTabSelection() {
    for ((tab, container) in tabViews) {
      val isSelected = tab == currentTab
      val iconView = container.getChildAt(0) as ImageView
      val labelView = container.getChildAt(1) as TextView

      if (isSelected) {
        iconView.imageTintList = ColorStateList.valueOf(0xFFE50914.toInt())
        labelView.setTextColor(0xFFE50914.toInt())
        labelView.typeface = Typeface.DEFAULT_BOLD
      } else {
        iconView.imageTintList = ColorStateList.valueOf(0xFF8890A0.toInt())
        labelView.setTextColor(0xFF8890A0.toInt())
        labelView.typeface = Typeface.DEFAULT
      }
    }
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()
}
