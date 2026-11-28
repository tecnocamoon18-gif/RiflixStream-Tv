package com.example

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.webview.NetworkConnectivityMonitor
import com.example.webview.OptimizedWebViewFactory

class MainActivity : Activity() {

  private lateinit var rootLayout: FrameLayout
  private lateinit var contentLayout: FrameLayout
  private lateinit var fullscreenContainer: FrameLayout
  private lateinit var webView: WebView
  private lateinit var progressBar: ProgressBar
  private lateinit var errorOverlay: FrameLayout

  private lateinit var connectivityMonitor: NetworkConnectivityMonitor

  private var customFullscreenView: View? = null
  private var customFullscreenCallback: WebChromeClient.CustomViewCallback? = null
  private var pendingFileCallback: ValueCallback<Array<Uri>>? = null
  private var hasMainFrameError = false

  private var backCallback33: OnBackInvokedCallback? = null
  private var backCallbackRegistered = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    configureEdgeToEdge()

    connectivityMonitor =
      NetworkConnectivityMonitor(this) { isOnline ->
        OptimizedWebViewFactory.updateCacheMode(webView, isOnline)
        if (isOnline && hasMainFrameError) {
          retryLoading()
        }
      }

    buildUi()
    setContentView(rootLayout)
    connectivityMonitor.register()
    webView.loadUrl(ENTRY_ENDPOINT)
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
    rootLayout =
      FrameLayout(this).apply {
        setBackgroundColor(COLOR_SURFACE_DARK)
        layoutParams =
          ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
      }

    contentLayout =
      FrameLayout(this).apply {
        setBackgroundColor(COLOR_SURFACE_DARK)
        layoutParams =
          FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
      }

    ViewCompat.setOnApplyWindowInsetsListener(contentLayout) { view, windowInsets ->
      val insets =
        windowInsets.getInsets(
          WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout() or
            WindowInsetsCompat.Type.ime()
        )
      view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
      windowInsets
    }

    webView =
      OptimizedWebViewFactory.create(
          context = this,
          isOnline = connectivityMonitor.isCurrentlyOnline(),
        )
        .apply {
          contentDescription = getString(R.string.app_name)
          webViewClient = createWebViewClient()
          webChromeClient = createWebChromeClient()
        }

    progressBar = createProgressBar()
    errorOverlay = createErrorOverlay()

    contentLayout.addView(webView)
    contentLayout.addView(progressBar)
    contentLayout.addView(errorOverlay)

    fullscreenContainer =
      FrameLayout(this).apply {
        setBackgroundColor(Color.BLACK)
        visibility = View.GONE
        layoutParams =
          FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
      }

    rootLayout.addView(contentLayout)
    rootLayout.addView(fullscreenContainer)
  }

  private fun createProgressBar(): ProgressBar {
    val trackDrawable = ColorDrawable(COLOR_TRACK_SUBTLE)
    val progressDrawable = ClipDrawable(ColorDrawable(COLOR_CRIMSON), Gravity.START, ClipDrawable.HORIZONTAL)
    val layers =
      LayerDrawable(arrayOf(trackDrawable, progressDrawable)).apply {
        setId(0, android.R.id.background)
        setId(1, android.R.id.progress)
      }

    return ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
      max = 100
      progress = 0
      this.progressDrawable = layers
      visibility = View.GONE
      layoutParams =
        FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2), Gravity.TOP)
    }
  }

  private fun createErrorOverlay(): FrameLayout {
    val overlay =
      FrameLayout(this).apply {
        setBackgroundColor(COLOR_SURFACE_DARK)
        visibility = View.GONE
        isClickable = true
        isFocusable = true
        layoutParams =
          FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          )
      }

    val container =
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(24), dp(24), dp(24), dp(24))
        layoutParams =
          FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER,
          )
      }

    val iconBadge =
      FrameLayout(this).apply {
        background =
          GradientDrawable().apply {
            setColor(COLOR_SURFACE_CARD)
            cornerRadius = dp(20).toFloat()
          }
        layoutParams = LinearLayout.LayoutParams(dp(72), dp(72))
      }

    val iconView =
      ImageView(this).apply {
        setImageResource(R.drawable.ic_wifi_off)
        contentDescription = getString(R.string.cd_offline_icon)
        layoutParams = FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER)
      }
    iconBadge.addView(iconView)

    val titleView =
      TextView(this).apply {
        text = getString(R.string.error_offline_title)
        setTextColor(COLOR_TEXT_PRIMARY)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        layoutParams =
          LinearLayout.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            .apply { topMargin = dp(20) }
      }

    val messageView =
      TextView(this).apply {
        text = getString(R.string.error_offline_message)
        setTextColor(COLOR_TEXT_MUTED)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        gravity = Gravity.CENTER
        setLineSpacing(dp(4).toFloat(), 1f)
        layoutParams =
          LinearLayout.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            .apply { topMargin = dp(8) }
      }

    val buttonBackground =
      RippleDrawable(
        ColorStateList.valueOf(0x40FFFFFF),
        GradientDrawable().apply {
          setColor(COLOR_CRIMSON)
          cornerRadius = dp(14).toFloat()
        },
        null,
      )

    val retryButton =
      Button(this).apply {
        text = getString(R.string.action_retry)
        contentDescription = getString(R.string.cd_retry)
        setTextColor(Color.WHITE)
        isAllCaps = false
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        typeface = Typeface.DEFAULT_BOLD
        background = buttonBackground
        minHeight = dp(48)
        setPadding(dp(24), dp(12), dp(24), dp(12))
        setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_refresh, 0, 0, 0)
        compoundDrawablePadding = dp(8)
        setOnClickListener { retryLoading() }
        layoutParams =
          LinearLayout.LayoutParams(
              ViewGroup.LayoutParams.WRAP_CONTENT,
              ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            .apply { topMargin = dp(24) }
      }

    container.addView(iconBadge)
    container.addView(titleView)
    container.addView(messageView)
    container.addView(retryButton)
    overlay.addView(container)
    return overlay
  }

  private fun createWebViewClient(): WebViewClient =
    object : WebViewClient() {
      override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?,
      ): Boolean {
        val uri = request?.url ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        return when (scheme) {
          "http",
          "https",
          "about",
          "blob",
          "data" -> false
          "mailto",
          "tel" -> {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            true
          }
          "intent" -> {
            runCatching {
              val parsedIntent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
              parsedIntent.addCategory(Intent.CATEGORY_BROWSABLE)
              parsedIntent.component = null
              parsedIntent.selector = null
              if (parsedIntent.resolveActivity(packageManager) != null) {
                startActivity(parsedIntent)
              }
            }
            true
          }
          else -> true
        }
      }

      override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        hasMainFrameError = false
        errorOverlay.visibility = View.GONE
        progressBar.visibility = View.VISIBLE
        if (progressBar.progress < 10) {
          progressBar.progress = 10
        }
        syncBackHandling()
      }

      override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
        super.doUpdateVisitedHistory(view, url, isReload)
        syncBackHandling()
      }

      override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        CookieManager.getInstance().flush()
        if (!hasMainFrameError) {
          progressBar.visibility = View.GONE
        }
        syncBackHandling()
      }

      override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?,
      ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
          showConnectionError()
        }
      }

      override fun onReceivedSslError(
        view: WebView?,
        handler: SslErrorHandler?,
        error: android.net.http.SslError?,
      ) {
        handler?.cancel()
        showConnectionError()
      }

      override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
        showConnectionError()
        return true
      }
    }

  private fun createWebChromeClient(): WebChromeClient =
    object : WebChromeClient() {
      override fun onProgressChanged(view: WebView?, newProgress: Int) {
        if (hasMainFrameError) return
        if (newProgress >= 100) {
          progressBar.progress = 100
          progressBar.visibility = View.GONE
        } else {
          progressBar.visibility = View.VISIBLE
          progressBar.progress = newProgress
        }
      }

      override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        if (view == null || customFullscreenView != null) {
          callback?.onCustomViewHidden()
          return
        }
        customFullscreenView = view
        customFullscreenCallback = callback
        (view.parent as? ViewGroup)?.removeView(view)
        fullscreenContainer.removeAllViews()
        fullscreenContainer.addView(
          view,
          FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
          ),
        )
        fullscreenContainer.visibility = View.VISIBLE
        setFullscreenSystemBars(true)
        syncBackHandling()
      }

      override fun onHideCustomView() {
        exitFullscreenVideo(notifyCallback = false)
      }

      override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?,
      ): Boolean {
        pendingFileCallback?.onReceiveValue(null)
        pendingFileCallback = filePathCallback
        val intent =
          runCatching { fileChooserParams?.createIntent() }.getOrNull()
            ?: Intent(Intent.ACTION_GET_CONTENT).apply {
              addCategory(Intent.CATEGORY_OPENABLE)
              type = "*/*"
            }
        return runCatching {
            @Suppress("DEPRECATION")
            startActivityForResult(intent, REQUEST_FILE_CHOOSER)
            true
          }
          .getOrElse {
            pendingFileCallback = null
            false
          }
      }
    }

  @Deprecated("Deprecated in Java")
  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    if (requestCode == REQUEST_FILE_CHOOSER) {
      val result = WebChromeClient.FileChooserParams.parseResult(resultCode, data)
      pendingFileCallback?.onReceiveValue(result)
      pendingFileCallback = null
    }
  }

  private fun showConnectionError() {
    hasMainFrameError = true
    progressBar.visibility = View.GONE
    errorOverlay.visibility = View.VISIBLE
    syncBackHandling()
  }

  private fun retryLoading() {
    hasMainFrameError = false
    errorOverlay.visibility = View.GONE
    progressBar.progress = 5
    progressBar.visibility = View.VISIBLE
    if (webView.url.isNullOrBlank()) {
      webView.loadUrl(ENTRY_ENDPOINT)
    } else {
      webView.reload()
    }
  }

  private fun exitFullscreenVideo(notifyCallback: Boolean) {
    if (notifyCallback) {
      customFullscreenCallback?.onCustomViewHidden()
    }
    customFullscreenCallback = null
    customFullscreenView = null
    fullscreenContainer.removeAllViews()
    fullscreenContainer.visibility = View.GONE
    setFullscreenSystemBars(false)
    syncBackHandling()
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
    if (customFullscreenView != null) {
      exitFullscreenVideo(notifyCallback = true)
      return true
    }
    if (webView.canGoBack()) {
      webView.goBack()
      return true
    }
    return false
  }

  private fun syncBackHandling() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val shouldIntercept = customFullscreenView != null || webView.canGoBack()
    if (shouldIntercept && !backCallbackRegistered) {
      val callback =
        backCallback33
          ?: OnBackInvokedCallback { handleBackAction() }.also { backCallback33 = it }
      onBackInvokedDispatcher.registerOnBackInvokedCallback(
        OnBackInvokedDispatcher.PRIORITY_DEFAULT,
        callback,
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

  override fun onResume() {
    super.onResume()
    webView.onResume()
    webView.resumeTimers()
  }

  override fun onPause() {
    webView.onPause()
    CookieManager.getInstance().flush()
    super.onPause()
  }

  override fun onDestroy() {
    connectivityMonitor.unregister()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backCallbackRegistered) {
      backCallback33?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
      backCallbackRegistered = false
    }
    pendingFileCallback?.onReceiveValue(null)
    pendingFileCallback = null
    customFullscreenCallback?.onCustomViewHidden()
    customFullscreenCallback = null
    customFullscreenView = null
    webView.stopLoading()
    webView.webChromeClient = null
    (webView.parent as? ViewGroup)?.removeView(webView)
    webView.destroy()
    super.onDestroy()
  }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics,
      )
      .toInt()

  companion object {
    private const val ENTRY_ENDPOINT = "https://cloudstream-fr.ai.studio"
    private const val REQUEST_FILE_CHOOSER = 1001

    private const val COLOR_SURFACE_DARK = 0xFF0B0D14.toInt()
    private const val COLOR_SURFACE_CARD = 0xFF131722.toInt()
    private const val COLOR_CRIMSON = 0xFFE50914.toInt()
    private const val COLOR_TEXT_PRIMARY = 0xFFF3F4F8.toInt()
    private const val COLOR_TEXT_MUTED = 0xFFA0A7B8.toInt()
    private const val COLOR_TRACK_SUBTLE = 0xFF1D2233.toInt()
  }
}
