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

        // TikTok signup stays underneath. The large branded control is our app's
        // only prominent top action and forwards the tap to TikTok's real footer selector.
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    pageLoaded = true
                }
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val scheme = request.url.scheme?.lowercase()
                    return scheme != "http" && scheme != "https"
                }
            }
        }
        frame.addView(webView, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))

        val topPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(14))
            setBackgroundColor(Color.WHITE)
            elevation = dp(10).toFloat()
        }
        val title = TextView(this).apply {
            text = "Choose TikTok account country"
            textSize = 21f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        }
        selectedCountryText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, 0, 0, dp(12))
        }
        regionButton = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(19), dp(16), dp(19))
            background = GradientDrawable().apply {
                setColor(Color.rgb(0, 0, 0))
                cornerRadius = dp(16).toFloat()
            }
            setOnClickListener { tapTikTokAccountLocation() }
        }
        topPanel.addView(title)
        topPanel.addView(selectedCountryText)
        topPanel.addView(regionButton)
        frame.addView(topPanel, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP
        ))

        val browserFallback = TextView(this).apply {
            text = "Open in browser"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setBackgroundColor(Color.BLACK)
            setOnClickListener {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/signup")))
                } catch (_: Exception) {
                    Toast.makeText(this@SignupActivity, "No browser available.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        frame.addView(browserFallback, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM
        ))

        setContentView(frame)
        updateCountryControls()
        webView.loadUrl("https://www.tiktok.com/signup")
    }

    private fun tapTikTokAccountLocation() {
        if (!pageLoaded) {
            Toast.makeText(this, "TikTok is still loading. Try again in a moment.", Toast.LENGTH_SHORT).show()
            return
        }

        // Find the real footer sentence and click the country-name element inside it,
        // rather than clicking a helper-owned country label or merely scrolling there.
        val script = """
          (function() {
            const norm = s => (s || '').replace(/\\s+/g, ' ').trim().toLowerCase();
            const all = Array.from(document.querySelectorAll('body *'));
            const blocks = all.filter(e => {
              const t = norm(e.innerText || e.textContent);
              return t.includes('account located in') && t.length < 500;
            }).sort((a,b) =>
              (a.innerText || a.textContent).length - (b.innerText || b.textContent).length
            );
            if (!blocks.length) {
              window.scrollTo({top: document.documentElement.scrollHeight, behavior:'smooth'});
              return 'footer-not-found';
            }

            const block = blocks[0];
            block.scrollIntoView({behavior:'smooth', block:'center'});

            const words = Array.from(block.querySelectorAll('*')).filter(e => {
              const t = norm(e.innerText || e.textContent);
              return t.length > 0 && t.length < 80 &&
                !Array.from(e.children).some(c => norm(c.innerText || c.textContent) === t);
            }).sort((a,b) =>
              (a.innerText || a.textContent).length - (b.innerText || b.textContent).length
            );

            let countryNode = words.find(e => {
              const t = norm(e.innerText || e.textContent);
              return t && !t.includes('by continuing') && !t.includes('account located in') &&
                !t.includes('terms of service') && !t.includes('privacy policy') &&
                !t.includes('you agree') && !t.includes('acknowledge');
            });

            if (!countryNode) countryNode = block;
            let clickable = countryNode;
            for (let i = 0; i < 7 && clickable; i++, clickable = clickable.parentElement) {
              const role = norm(clickable.getAttribute('role'));
              const tag = clickable.tagName.toLowerCase();
              const style = window.getComputedStyle(clickable);
              if (tag === 'button' || tag === 'a' || role === 'button' ||
                  clickable.onclick || style.cursor === 'pointer') {
                setTimeout(() => clickable.click(), 350);
                return 'country-control-clicked';
              }
            }
            setTimeout(() => {
              countryNode.click();
              countryNode.dispatchEvent(new MouseEvent('click', {
                bubbles:true, cancelable:true, view:window
              }));
            }, 350);
            return 'country-text-clicked';
          })();
        """.trimIndent()

        webView.evaluateJavascript(script) { result ->
            when {
                result?.contains("clicked") == true ->
                    Toast.makeText(this, "TikTok ke asli account-country option ko tap kiya gaya.", Toast.LENGTH_LONG).show()
                else ->
                    Toast.makeText(this, "TikTok ka country wala footer nahi mila. Page neeche le jaya gaya; wahan country text par tap karein.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateCountryControls() {
        val code = selectedCountry.callingCode.ifBlank { selectedCountry.code }
        selectedCountryText.text = "Your chosen country: ${selectedCountry.name} ($code)"
        regionButton.text = "SELECT COUNTRY  ·  ${selectedCountry.name.uppercase()}"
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
