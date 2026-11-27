package com.example.webview

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ServiceWorkerController
import android.webkit.WebSettings
import android.webkit.WebView

object OptimizedWebViewFactory {

  private const val SURFACE_DARK_HEX = 0xFF0B0D14.toInt()

  @SuppressLint("SetJavaScriptEnabled")
  fun create(context: Context, isOnline: Boolean): WebView {
    return WebView(context).apply {
      layoutParams =
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      setBackgroundColor(SURFACE_DARK_HEX)
      setLayerType(View.LAYER_TYPE_HARDWARE, null)
      overScrollMode = View.OVER_SCROLL_NEVER
      isVerticalScrollBarEnabled = false
      isHorizontalScrollBarEnabled = false
      isScrollbarFadingEnabled = true

      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        cacheMode =
          if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
        loadsImagesAutomatically = true
        blockNetworkImage = false
        useWideViewPort = true
        loadWithOverviewMode = true
        mediaPlaybackRequiresUserGesture = false
        setSupportMultipleWindows(false)
        javaScriptCanOpenWindowsAutomatically = false
        setSupportZoom(false)
        builtInZoomControls = false
        displayZoomControls = false
        textZoom = 100
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        allowFileAccess = false
        allowContentAccess = false
        offscreenPreRaster = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          safeBrowsingEnabled = true
        }
      }

      val webView = this
      CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(webView, true)
      }

      configureServiceWorkerCache(isOnline)
    }
  }

  fun updateCacheMode(webView: WebView, isOnline: Boolean) {
    val targetMode =
      if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
    if (webView.settings.cacheMode != targetMode) {
      webView.settings.cacheMode = targetMode
    }
    configureServiceWorkerCache(isOnline)
  }

  private fun configureServiceWorkerCache(isOnline: Boolean) {
    runCatching {
      ServiceWorkerController.getInstance().serviceWorkerWebSettings.apply {
        allowContentAccess = false
        allowFileAccess = false
        cacheMode =
          if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
      }
    }
  }
}
