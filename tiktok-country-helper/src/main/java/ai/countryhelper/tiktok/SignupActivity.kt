package ai.countryhelper.tiktok

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class SignupActivity : Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val countryName = intent.getStringExtra(EXTRA_COUNTRY_NAME) ?: "Selected country"
        val countryCode = intent.getStringExtra(EXTRA_COUNTRY_CODE) ?: ""
        val callingCode = intent.getStringExtra(EXTRA_CALLING_CODE) ?: ""

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(Color.rgb(248, 248, 248))
        }
        val title = TextView(this).apply {
            text = "TikTok sign-up"
            textSize = 18f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val selected = TextView(this).apply {
            text = "Your selected country: $countryName ($callingCode)"
            textSize = 14f
            setTextColor(Color.rgb(25, 25, 25))
            setPadding(0, dp(6), 0, dp(2))
        }
        val note = TextView(this).apply {
            text = "On TikTok's phone sign-up form, open its country-code menu and choose $countryName ($callingCode). TikTok controls that form; this app cannot set its selection automatically."
            textSize = 12f
            setTextColor(Color.DKGRAY)
        }
        header.addView(title)
        header.addView(selected)
        header.addView(note)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val scheme = uri.scheme?.lowercase()
                    if (scheme == "http" || scheme == "https") return false
                    return true
                }
            }
            setBackgroundColor(Color.WHITE)
        }

        val footer = TextView(this).apply {
            text = "Open in browser"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.BLACK)
            setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/signup")))
                } catch (_: Exception) {
                    Toast.makeText(this@SignupActivity, "No browser available.", Toast.LENGTH_LONG).show()
                }
            }
        }

        root.addView(header, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(footer, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        setContentView(root)

        webView.loadUrl("https://www.tiktok.com/signup")
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_COUNTRY_NAME = "country_name"
        const val EXTRA_COUNTRY_CODE = "country_code"
        const val EXTRA_CALLING_CODE = "calling_code"
    }
}
