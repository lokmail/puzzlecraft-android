package com.puzzlecraft.client

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private companion object {
        const val HOST = "43.136.73.210"
        const val HOME = "http://$HOST/public/chess/"
        const val WEB_STATE = "web_state"
    }

    private lateinit var root: FrameLayout
    private var web: WebView? = null
    private var errorPanel: View? = null

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        root = FrameLayout(this).apply { setBackgroundColor(getColor(R.color.puzzle_green)) }
        setContentView(root)
        createWeb(state?.getBundle(WEB_STATE))
    }

    private fun allowed(uri: Uri): Boolean {
        if (uri.host != HOST || uri.userInfo != null) return false
        return when (uri.scheme) {
            "http" -> uri.port == -1 || uri.port == 80
            "https" -> uri.port == -1 || uri.port == 443
            else -> false
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWeb(restored: Bundle? = null) {
        val view = try {
            WebView(this)
        } catch (_: RuntimeException) {
            showError(getString(R.string.webview_error))
            return
        }
        web = view
        view.setBackgroundColor(getColor(R.color.puzzle_green))
        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(view, false)
        }
        view.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) = request.deny()
        }
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                request.isForMainFrame && !allowed(request.url)

            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                if (!allowed(Uri.parse(url))) {
                    view.stopLoading()
                    showError(getString(R.string.navigation_error))
                }
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) showError(getString(R.string.load_error))
            }

            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
                if (request.isForMainFrame) showError(getString(R.string.http_error, response.statusCode))
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                releaseWeb()
                showError(getString(R.string.renderer_error))
                return true
            }
        }
        root.addView(view, 0, FrameLayout.LayoutParams(-1, -1))
        if (restored == null || view.restoreState(restored) == null) view.loadUrl(HOME)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun clearError() {
        errorPanel?.let(root::removeView)
        errorPanel = null
        web?.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        clearError()
        web?.visibility = View.INVISIBLE
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(getColor(R.color.puzzle_green))
            setPadding(dp(24), dp(16), dp(24), dp(16))
            addView(ImageView(context).apply {
                setImageResource(R.drawable.king_foreground)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(82), dp(82)))
            addView(TextView(context).apply {
                text = message
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.puzzle_ivory))
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })
            addView(Button(context).apply {
                setText(R.string.retry)
                backgroundTintList = ColorStateList.valueOf(getColor(R.color.puzzle_ivory))
                setTextColor(getColor(R.color.puzzle_green))
                setOnClickListener {
                    clearError()
                    web?.loadUrl(HOME) ?: createWeb()
                }
            })
        }
        errorPanel = panel
        root.addView(panel, FrameLayout.LayoutParams(-1, -1))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (errorPanel == null) {
            val state = Bundle()
            if (web?.saveState(state) != null) outState.putBundle(WEB_STATE, state)
        }
    }

    override fun onPause() {
        web?.let {
            it.onPause()
            it.pauseTimers()
            CookieManager.getInstance().flush()
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        web?.let {
            it.resumeTimers()
            it.onResume()
        }
    }

    @Deprecated("Use the platform Back dispatcher when predictive Back is enabled")
    override fun onBackPressed() {
        val view = web
        if (view != null && view.canGoBack()) {
            clearError()
            view.goBack()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.exit_title)
            .setNegativeButton(R.string.stay, null)
            .setPositiveButton(R.string.exit) { _, _ -> finish() }
            .show()
    }

    private fun releaseWeb() {
        val view = web ?: return
        web = null
        root.removeView(view)
        view.destroy()
    }

    override fun onDestroy() {
        releaseWeb()
        super.onDestroy()
    }
}
