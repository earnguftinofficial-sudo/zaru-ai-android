package ai.countryhelper.tiktok

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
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

private data class SignupCountry(val name: String, val code: String, val callingCode: String)

class SignupActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var selectedCountryText: TextView
    private lateinit var changeCountryButton: TextView
    private var countries: List<SignupCountry> = emptyList()
    private var selectedCountry: SignupCountry = SignupCountry("Pakistan", "PK", "+92")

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
                val parts = raw.split("|", limit = 3)
                if (parts.size == 3) SignupCountry(parts[0], parts[1], parts[2]) else null
            }
            .ifEmpty { listOf(selectedCountry) }
            .sortedBy { it.name.lowercase() }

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
            textSize = 20f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        selectedCountryText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.rgb(25, 25, 25))
            setPadding(0, dp(7), 0, dp(8))
        }
        changeCountryButton = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(13), dp(14), dp(13))
            setBackgroundColor(Color.BLACK)
            setOnClickListener { showCountryPicker() }
        }
        val note = TextView(this).apply {
            text = "This button changes the country remembered by this helper. TikTok's own country/account-region label is controlled by TikTok and may still show Pakistan or another region. For phone sign-up, select the matching calling code in TikTok's own menu."
            textSize = 12f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(8), 0, 0)
        }
        header.addView(title)
        header.addView(selectedCountryText)
        header.addView(changeCountryButton)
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
                    val scheme = request.url.scheme?.lowercase()
                    return scheme != "http" && scheme != "https"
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
        updateCountryControls()
        webView.loadUrl("https://www.tiktok.com/signup")
    }

    private fun showCountryPicker() {
        val labels = countries.map { country ->
            val code = country.callingCode.ifBlank { country.code }
            "${country.name} ($code)"
        }.toTypedArray()
        val selectedIndex = countries.indexOfFirst { it.code == selectedCountry.code }.coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Choose country for phone sign-up")
            .setSingleChoiceItems(labels, selectedIndex) { dialog, which ->
                selectedCountry = countries[which]
                getSharedPreferences("country_helper", MODE_PRIVATE)
                    .edit()
                    .putString("selected_country", selectedCountry.code)
                    .apply()
                updateCountryControls()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateCountryControls() {
        val code = selectedCountry.callingCode.ifBlank { selectedCountry.code }
        selectedCountryText.text = "Selected country: ${selectedCountry.name} ($code)"
        changeCountryButton.text = "CHANGE COUNTRY  ·  ${selectedCountry.name} ($code)"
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
        const val EXTRA_COUNTRIES = "countries"
    }
}
