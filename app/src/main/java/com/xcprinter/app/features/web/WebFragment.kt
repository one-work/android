package com.xcprinter.app.features.web

import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import dev.hotwire.core.turbo.errors.VisitError
import dev.hotwire.navigation.destinations.HotwireDestinationDeepLink
import dev.hotwire.navigation.fragments.HotwireWebFragment

/**
 * 自定义 Web Fragment（对照 iOS Lib/WebViewController.swift）：
 * - 冷启动完成后注入 assets 中的 init_turbo.js / init.js
 * - /bluetooth/menus 页面离开时刷新下层页面
 * - 401 错误路由到登录页
 */
@HotwireDestinationDeepLink(uri = "hotwire://fragment/web")
open class WebFragment : HotwireWebFragment() {

  override fun onStart() {
    // 跨域导航前强制 cold boot，必须在 super.onStart() 触发 visit 之前执行
    WebViewBehavior.resetSessionIfCrossOrigin(this)
    super.onStart()
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    toolbarForNavigation()?.visibility = View.GONE
    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
      val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
      v.updatePadding(top = statusBars.top)
      insets
    }
    WebViewBehavior.addModalCloseButtonIfNeeded(this)
  }

  override fun onDestroyView() {
    super.onDestroyView()
    WebViewBehavior.refreshUnderlyingDestinationOnLeave(this)
  }

  override fun onColdBootPageCompleted(location: String) {
    super.onColdBootPageCompleted(location)
    WebViewBehavior.injectScripts(navigator.session.webView)
  }

  override fun onVisitErrorReceived(location: String, error: VisitError) {
    if (WebViewBehavior.handleVisitError(this, error)) return
    super.onVisitErrorReceived(location, error)
  }
}
