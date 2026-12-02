package com.xcprinter.app.features.web

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetBehavior
import dev.hotwire.core.turbo.errors.VisitError
import dev.hotwire.navigation.destinations.HotwireDestinationDeepLink
import dev.hotwire.navigation.fragments.HotwireWebBottomSheetFragment

/**
 * 底部半屏弹窗版本的 Web Fragment，行为与 [WebFragment] 一致。
 */
@HotwireDestinationDeepLink(uri = "hotwire://fragment/web/modal/sheet")
class WebBottomSheetFragment : HotwireWebBottomSheetFragment() {

  override fun onStart() {
    // 跨域导航前强制 cold boot，必须在 super.onStart() 触发 visit 之前执行
    WebViewBehavior.resetSessionIfCrossOrigin(this)
    super.onStart()
    showAsHalfScreen()
  }

  private fun showAsHalfScreen() {
    val metrics = resources.displayMetrics
    val sheetHeight = (metrics.heightPixels * SHEET_HEIGHT_FRACTION).toInt()
    val cornerRadius = SHEET_CORNER_RADIUS_DP * metrics.density

    dialog?.window?.apply {
      setLayout(ViewGroup.LayoutParams.MATCH_PARENT, sheetHeight)
      setGravity(Gravity.BOTTOM)
      setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
      attributes = attributes.apply { dimAmount = SHEET_DIM_AMOUNT }
    }
    dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.let {
      BottomSheetBehavior.from(it).apply {
        peekHeight = sheetHeight
        state = BottomSheetBehavior.STATE_COLLAPSED
      }
    }
    view?.apply {
      background = GradientDrawable().apply {
        setColor(Color.WHITE)
        setCornerRadii(floatArrayOf(cornerRadius, cornerRadius, cornerRadius, cornerRadius, 0f, 0f, 0f, 0f))
      }
      clipToOutline = true
    }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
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

  private companion object {
    const val SHEET_HEIGHT_FRACTION = 0.5f
    const val SHEET_CORNER_RADIUS_DP = 20f
    const val SHEET_DIM_AMOUNT = 0.45f
  }
}
