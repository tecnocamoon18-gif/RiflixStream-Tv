package com.example

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.MediaRepository
import com.example.model.Episode
import com.example.model.MediaItem
import com.example.ui.components.BottomNavBar
import com.example.ui.components.MediaDetailView
import com.example.ui.components.NavTab
import com.example.ui.player.CustomVideoPlayerView
import com.example.ui.screens.FavoritesScreenView
import com.example.ui.screens.HomeScreenView
import com.example.ui.screens.LiveTvScreenView
import com.example.ui.screens.SearchScreenView
import com.example.webview.NetworkConnectivityMonitor
import com.example.webview.OptimizedWebViewFactory

class MainActivity : Activity() {

  private lateinit var rootLayout: FrameLayout
  private lateinit var contentContainer: FrameLayout
  private lateinit var bottomNavBar: BottomNavBar
  private lateinit var topBar: LinearLayout
  private lateinit var modeWebButton: LinearLayout
  private lateinit var modeWebText: TextView
  private lateinit var modeWebIcon: ImageView

  private lateinit var repository: MediaRepository
  private lateinit var connectivityMonitor: NetworkConnectivityMonitor

  // Screens
  private lateinit var homeScreen: HomeScreenView
  private lateinit var liveTvScreen: LiveTvScreenView
  private lateinit var searchScreen: SearchScreenView
  private lateinit var favoritesScreen: FavoritesScreenView

  // Overlays
  private var activePlayerView: CustomVideoPlayerView? = null
  private var activeDetailView: MediaDetailView? = null
  private var webViewContainer: FrameLayout? = null
  private var webView: WebView? = null
  private var isWebMode = false

  private var currentTab = NavTab.HOME
  private var backCallback33: OnBackInvokedCallback? = null
  private var backCallbackRegistered = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureEdgeToEdge()

    repository = MediaRepository(this)
    connectivityMonitor = NetworkConnectivityMonitor(this) { isOnline ->
      webView?.let { OptimizedWebViewFactory.updateCacheMode(it, isOnline) }
    }
    connectivityMonitor.register()

    buildUi()
    setContentView(rootLayout)
    syncBackHandling()
  }

  private fun configureEdgeToEdge() {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    @Suppress("DEPRECATION")
    window.statusBarColor = Color.TRANSPARENT
    @Suppress("DEPRECATION")
    window.navigationBarColor = Color.TRANSPARENT
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.isAppearanceLightStatusBars = false
    controller.isAppearanceLightNavigationBars = false
  }

  private fun buildUi() {
    rootLayout = FrameLayout(this).apply {
      setBackgroundColor(COLOR_BG_DARK)
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    }

    val mainLayout = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    }

    ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { view, windowInsets ->
      val insets = windowInsets.getInsets(
        WindowInsetsCompat.Type.systemBars() or
          WindowInsetsCompat.Type.displayCutout()
      )
      view.setPadding(insets.left, insets.top, insets.right, 0)
      windowInsets
    }

    // Top App Bar
    buildTopBar()
    mainLayout.addView(topBar)

    // Content Container (Hosts current tab screen)
    val bodyLayout = FrameLayout(this).apply {
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        0,
        1f
      )
    }

    contentContainer = FrameLayout(this).apply {
      layoutParams = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
      )
    }

    // Instantiate screens
    homeScreen = HomeScreenView(
      context = this,
      repository = repository,
      onMediaSelected = { openMediaDetails(it) },
      onPlayRequested = { playMedia(it) }
    )

    liveTvScreen = LiveTvScreenView(
      context = this,
      repository = repository,
      onMediaSelected = { openMediaDetails(it) }
    )

    searchScreen = SearchScreenView(
      context = this,
      repository = repository,
      onMediaSelected = { openMediaDetails(it) }
    )

    favoritesScreen = FavoritesScreenView(
      context = this,
      repository = repository,
      onMediaSelected = { openMediaDetails(it) },
      onExploreRequested = { switchTab(NavTab.HOME) }
    )

    contentContainer.addView(homeScreen)
    bodyLayout.addView(contentContainer)

    // Bottom Navigation Bar
    bottomNavBar = BottomNavBar(
      context = this,
      currentTab = NavTab.HOME,
      onTabSelected = { tab ->
        switchTab(tab)
      }
    )
    bodyLayout.addView(bottomNavBar)

    mainLayout.addView(bodyLayout)
    rootLayout.addView(mainLayout)
  }

  private fun buildTopBar() {
    topBar = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      setBackgroundColor(COLOR_BG_DARK)
      setPadding(dp(16), dp(10), dp(16), dp(10))
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      )
    }

    // Logo & App Name
    val brandContainer = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val logoBadge = ImageView(this).apply {
      setImageResource(R.drawable.ic_riflix_foreground_1795813322783)
      contentDescription = getString(R.string.cd_app_logo)
      background = GradientDrawable().apply {
        setColor(0xFF131722.toInt())
        cornerRadius = dp(8).toFloat()
      }
      setPadding(dp(2), dp(2), dp(2), dp(2))
      layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
    }

    val titleView = TextView(this).apply {
      text = "RIFLIX"
      setTextColor(COLOR_CRIMSON)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
      typeface = Typeface.DEFAULT_BOLD
      letterSpacing = 0.08f
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      ).apply {
        marginStart = dp(10)
      }
    }

    val livePill = TextView(this).apply {
      text = "STREAM"
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
      typeface = Typeface.DEFAULT_BOLD
      background = GradientDrawable().apply {
        setColor(0xFF1C2233.toInt())
        cornerRadius = dp(4).toFloat()
      }
      setPadding(dp(6), dp(2), dp(6), dp(2))
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      ).apply {
        marginStart = dp(8)
      }
    }

    brandContainer.addView(logoBadge)
    brandContainer.addView(titleView)
    brandContainer.addView(livePill)
    topBar.addView(brandContainer)

    // Web Mode Toggle Button
    modeWebButton = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      isClickable = true
      isFocusable = true
      background = RippleDrawable(
        ColorStateList.valueOf(0x30FFFFFF.toInt()),
        GradientDrawable().apply {
          setColor(0xFF181C28.toInt())
          cornerRadius = dp(12).toFloat()
          setStroke(dp(1), 0x33FFFFFF.toInt())
        },
        null
      )
      setPadding(dp(10), dp(6), dp(10), dp(6))
      setOnClickListener { toggleWebMode() }
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      )
    }

    modeWebIcon = ImageView(this).apply {
      setImageResource(R.drawable.ic_web)
      imageTintList = ColorStateList.valueOf(0xFFA0A7B8.toInt())
      layoutParams = LinearLayout.LayoutParams(dp(16), dp(16))
    }

    modeWebText = TextView(this).apply {
      text = "Mode Web"
      setTextColor(0xFFA0A7B8.toInt())
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
      typeface = Typeface.DEFAULT_BOLD
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
      ).apply {
        marginStart = dp(6)
      }
    }

    modeWebButton.addView(modeWebIcon)
    modeWebButton.addView(modeWebText)
    topBar.addView(modeWebButton)
  }

  private fun switchTab(tab: NavTab) {
    if (isWebMode) {
      exitWebMode()
    }
    closeMediaDetails()
    currentTab = tab
    bottomNavBar.setSelectedTab(tab)
    contentContainer.removeAllViews()

    val targetScreen: View = when (tab) {
      NavTab.HOME -> {
        homeScreen.refreshFavorites()
        homeScreen
      }
      NavTab.LIVE_TV -> liveTvScreen
      NavTab.SEARCH -> searchScreen
      NavTab.FAVORITES -> {
        favoritesScreen.refresh()
        favoritesScreen
      }
    }

    contentContainer.addView(targetScreen)
    syncBackHandling()
  }

  private fun openMediaDetails(item: MediaItem) {
    closeMediaDetails()
    val detail = MediaDetailView(
      context = this,
      mediaItem = item,
      isFavorite = repository.isFavorite(item.id),
      onPlayRequested = { media, episode ->
        closeMediaDetails()
        playMedia(media, episode)
      },
      onFavoriteToggled = {
        repository.toggleFavorite(it.id)
        homeScreen.refreshFavorites()
        favoritesScreen.refresh()
      },
      onCloseRequested = {
        closeMediaDetails()
      }
    )
    activeDetailView = detail
    rootLayout.addView(detail)
    syncBackHandling()
  }

  private fun closeMediaDetails(): Boolean {
    val detail = activeDetailView ?: return false
    rootLayout.removeView(detail)
    activeDetailView = null
    syncBackHandling()
    return true
  }

  private fun playMedia(item: MediaItem, episode: Episode? = null) {
    closePlayer()

    val streamItem = if (episode != null) {
      item.copy(
        title = "${item.title} - Épisode ${episode.number}: ${episode.title}",
        videoUrl = episode.videoUrl,
        durationOrSeasons = episode.duration
      )
    } else {
      item
    }

    val savedPos = repository.getWatchProgress(streamItem.id)
    val player = CustomVideoPlayerView(
      context = this,
      mediaItem = streamItem,
      startPositionMs = savedPos,
      onCloseRequested = { closePlayer() },
      onProgressUpdate = { posMs ->
        repository.saveWatchProgress(streamItem.id, posMs)
      }
    )

    activePlayerView = player
    rootLayout.addView(player)
    setFullscreenSystemBars(true)
    syncBackHandling()
  }

  private fun closePlayer(): Boolean {
    val player = activePlayerView ?: return false
    player.release()
    rootLayout.removeView(player)
    activePlayerView = null
    setFullscreenSystemBars(false)
    syncBackHandling()
    return true
  }

  private fun toggleWebMode() {
    if (isWebMode) {
      exitWebMode()
    } else {
      enterWebMode()
    }
  }

  private fun enterWebMode() {
    isWebMode = true
    modeWebText.text = "Catalogue"
    modeWebText.setTextColor(COLOR_CRIMSON)
    modeWebIcon.imageTintList = ColorStateList.valueOf(COLOR_CRIMSON)

    if (webViewContainer == null) {
      val container = FrameLayout(this).apply {
        setBackgroundColor(COLOR_BG_DARK)
        layoutParams = FrameLayout.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT
        )
      }
      val wv = OptimizedWebViewFactory.create(
        context = this,
        isOnline = connectivityMonitor.isCurrentlyOnline()
      )
      webView = wv
      wv.loadUrl(ENTRY_ENDPOINT)
      container.addView(wv)
      webViewContainer = container
    }

    contentContainer.removeAllViews()
    contentContainer.addView(webViewContainer)
    syncBackHandling()
  }

  private fun exitWebMode() {
    isWebMode = false
    modeWebText.text = "Mode Web"
    modeWebText.setTextColor(0xFFA0A7B8.toInt())
    modeWebIcon.imageTintList = ColorStateList.valueOf(0xFFA0A7B8.toInt())
    switchTab(currentTab)
  }

  private fun setFullscreenSystemBars(fullscreen: Boolean) {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    if (fullscreen) {
      controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      controller.hide(WindowInsetsCompat.Type.systemBars())
    } else {
      controller.show(WindowInsetsCompat.Type.systemBars())
    }
  }

  private fun handleBackAction(): Boolean {
    if (activePlayerView != null) {
      return closePlayer()
    }
    if (activeDetailView != null) {
      return closeMediaDetails()
    }
    if (isWebMode) {
      if (webView?.canGoBack() == true) {
        webView?.goBack()
        return true
      }
      exitWebMode()
      return true
    }
    if (currentTab != NavTab.HOME) {
      switchTab(NavTab.HOME)
      return true
    }
    return false
  }

  private fun syncBackHandling() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val shouldIntercept = activePlayerView != null || activeDetailView != null || isWebMode || currentTab != NavTab.HOME
    if (shouldIntercept && !backCallbackRegistered) {
      val callback = backCallback33 ?: OnBackInvokedCallback { handleBackAction() }.also { backCallback33 = it }
      onBackInvokedDispatcher.registerOnBackInvokedCallback(
        OnBackInvokedDispatcher.PRIORITY_DEFAULT,
        callback
      )
      backCallbackRegistered = true
    } else if (!shouldIntercept && backCallbackRegistered) {
      backCallback33?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
      backCallbackRegistered = false
    }
  }

  @Deprecated("Deprecated in Java")
  override fun onBackPressed() {
    if (!handleBackAction()) {
      @Suppress("DEPRECATION")
      super.onBackPressed()
    }
  }

  override fun onPause() {
    super.onPause()
    activePlayerView?.pause()
    webView?.onPause()
    CookieManager.getInstance().flush()
  }

  override fun onResume() {
    super.onResume()
    activePlayerView?.resume()
    webView?.onResume()
  }

  override fun onDestroy() {
    connectivityMonitor.unregister()
    activePlayerView?.release()
    webView?.let {
      it.stopLoading()
      it.destroy()
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backCallbackRegistered) {
      backCallback33?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
      backCallbackRegistered = false
    }
    super.onDestroy()
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      resources.displayMetrics
    ).toInt()

  companion object {
    private const val ENTRY_ENDPOINT = "https://cloudstream-fr.ai.studio"
    private const val COLOR_BG_DARK = 0xFF0B0D14.toInt()
    private const val COLOR_CRIMSON = 0xFFE50914.toInt()
  }
}
