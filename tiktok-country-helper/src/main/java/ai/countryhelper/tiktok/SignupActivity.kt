package ai.countryhelper.tiktok

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

private data class SignupCountry(val name: String, val code: String, val callingCode: String)

class SignupActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var regionButton: TextView
    private lateinit var selectedCountryText: TextView
    private var countries: List<SignupCountry> = emptyList()
    private var selectedCountry: SignupCountry = SignupCountry("Pakistan", "PK", "+92")
    private var pageLoaded = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        selectedCountry = SignupCountry(
            intent.getStringExtra(EXTRA_COUNTRY_NAME) ?: "Pakistan",
            intent.getStringExtra(EXTRA_COUNTRY_CODE) ?: "PK",
            intent.getStringExtra(EXTRA_CALLING_CODE) ?: "+92"
        )
        countries = (intent.getStringArrayListExtra(EXTRA_COUNTRIES) ?: arrayListOf())
            .mapNotNull { raw ->
                val p = raw.split("|", limit = 3)
                if (p.size == 3) SignupCountry(p[0], p[1], p[2]) else null
            }.ifEmpty { listOf(selectedCountry) }.sortedBy { it.name.lowercase() }

        // TikTok remains the full-screen page. Our small control floats above it.
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) { pageLoaded = true }
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val scheme = request.url.scheme?.lowercase()
                    return scheme != "http" && scheme != "https"
                }
            }
        }
        frame.addView(webView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(10))
            setBackgroundColor(Color.argb(242, 255, 255, 255))
            elevation = dp(8).toFloat()
        }
        val title = TextView(this).apply {
            text = "TikTok sign-up"
            textSize = 17f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
        }
        selectedCountryText = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(3), 0, dp(7))
        }
        regionButton = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(11), dp(12), dp(11))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(12).toFloat()
            }
            setOnClickListener { tapTikTokAccountLocation() }
        }
        overlay.addView(title)
        overlay.addView(selectedCountryText)
        overlay.addView(regionButton)
        frame.addView(overlay, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP
        ))

        val browserFallback = TextView(this).apply {
            text = "Open in browser"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(9), dp(10), dp(9))
            setBackgroundColor(Color.BLACK)
            setOnClickListener {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/signup"))) }
                catch (_: Exception) { Toast.makeText(this@SignupActivity, "No browser available.", Toast.LENGTH_SHORT).show() }
            }
        }
        frame.addView(browserFallback, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ))

        setContentView(frame)
        updateCountryControls()
        webView.loadUrl("https://www.tiktok.com/signup")
    }

    private fun tapTikTokAccountLocation() {
        if (!pageLoaded) {
            Toast.makeText(this, "TikTok is still loading.", Toast.LENGTH_SHORT).show()
            return
        }
        // Scroll the actual TikTok page to its "account located in ..." footer,
        // then send a click to that page element. No country/region is spoofed.
        val script = """
          (function() {
            const norm = s => (s || '').replace(/\\s+/g, ' ').trim().toLowerCase();
            const all = Array.from(document.querySelectorAll('body *'));
            const candidates = all.filter(e => {
              const t = norm(e.innerText || e.textContent);
              return t.includes('account located in') || t.includes('located in pakistan') ||
                     t.includes('located in bangladesh') || t.includes('account location');
            }).filter(e => e.children.length < 5);
            if (!candidates.length) {
              window.scrollTo({top: document.documentElement.scrollHeight, behavior:'smooth'});
              return 'not-found';
            }
            const target = candidates.sort((a,b) =>
              (a.innerText || a.textContent).length - (b.innerText || b.textContent).length
            )[0];
            target.scrollIntoView({behavior:'smooth', block:'center'});
            setTimeout(() => {
              let node = target;
              for (let i=0; i<6 && node; i++, node=node.parentElement) {
                const role = (node.getAttribute('role') || '').toLowerCase();
                const tag = node.tagName.toLowerCase();
                if (tag === 'button' || tag === 'a' || role === 'button' || node.onclick) {
                  node.click();
                  return;
                }
              }
              target.click();
              target.dispatchEvent(new MouseEvent('click', {bubbles:true, cancelable:true, view:window}));
            }, 500);
            return 'found';
          })();
        """.trimIndent()
        webView.evaluateJavascript(script) { result ->
            val msg = if (result?.contains("found") == true && !result.contains("not-found")) {
                "TikTok ke country/region text par tap kiya. Agar list na khule to neeche Pakistan par khud tap karein."
            } else {
                "TikTok ka footer neeche scroll kiya gaya. Neeche Pakistan / account location par tap karein."
            }
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        }
    }

    private fun updateCountryControls() {
        val code = selectedCountry.callingCode.ifBlank { selectedCountry.code }
        selectedCountryText.text = "Country you want to choose: ${selectedCountry.name} ($code)"
        regionButton.text = "SELECT TIKTOK ACCOUNT COUNTRY  ·  ${selectedCountry.name}"
    }

    @Deprecated("Deprecated for broad Android compatibility")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_COUNTRY_NAME = "country_name"
        const val EXTRA_COUNTRY_CODE = "country_code"
        const val EXTRA_CALLING_CODE = "calling_code"
        const val EXTRA_COUNTRIES = "countries"
    }
}
