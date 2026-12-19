package ai.countryhelper.tiktok

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.ImageView
import android.content.ActivityNotFoundException
import java.text.SimpleDateFormat
import java.util.Date
import android.text.Editable
import android.text.TextWatcher
import java.util.Locale

private data class SignupCountry(val name: String, val code: String, val callingCode: String)

class SignupActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var statusTitle: TextView
    private lateinit var statusCountry: TextView
    private lateinit var chooseButton: TextView
    private lateinit var pageRoot: FrameLayout
    private lateinit var topPanel: LinearLayout
    private lateinit var footerAction: TextView
    private lateinit var profilePanel: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private var countries: List<SignupCountry> = emptyList()
    private var selectedCountry: SignupCountry = SignupCountry("Pakistan", "PK", "+92")
    private var pageLoaded = false
    private var firstPickerShown = false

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
            }.ifEmpty { listOf(selectedCountry) }.sortedBy { it.name.lowercase(Locale.ROOT) }

        pageRoot = FrameLayout(this).apply { setBackgroundColor(Color.WHITE) }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    pageLoaded = true
                    applyEmailOnlyMode()
                    if (!firstPickerShown) {
                        firstPickerShown = true
                        showCountryPicker()
                    }
                }
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val scheme = request.url.scheme?.lowercase()
                    return scheme != "http" && scheme != "https"
                }
            }
        }
        pageRoot.addView(webView, FrameLayout.LayoutParams(-1, -1))

        topPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setBackgroundColor(Color.WHITE)
            elevation = dp(8).toFloat()
        }
        statusTitle = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.rgb(20, 120, 65))
            setTypeface(null, Typeface.BOLD)
        }
        statusCountry = TextView(this).apply {
            textSize = 20f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(8))
        }
        chooseButton = TextView(this).apply {
            text = "CHANGE COUNTRY"
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(Color.BLACK, 14)
            setOnClickListener { showCountryPicker() }
        }
        topPanel.addView(statusTitle)
        topPanel.addView(statusCountry)
        topPanel.addView(chooseButton)
        pageRoot.addView(topPanel, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        footerAction = TextView(this).apply {
            text = "OPEN TIKTOK ACCOUNT COUNTRY LIST"
            textSize = 13f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(12), dp(10), dp(12))
            background = rounded(Color.BLACK, 12)
            setOnClickListener { tapTikTokAccountLocation() }
        }
        pageRoot.addView(footerAction, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { bottomMargin = dp(62) })
        bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(dp(12), dp(7), dp(12), dp(7)); setBackgroundColor(Color.WHITE); elevation = dp(12).toFloat()
        }
        bottomBar.addView(navItem("＋", "CREATE ACCOUNT", true) { showCreateTab() }, LinearLayout.LayoutParams(0, dp(52), 1f))
        bottomBar.addView(navItem("●", "ME", false) { showProfile() }, LinearLayout.LayoutParams(0, dp(52), 1f))
        pageRoot.addView(bottomBar, FrameLayout.LayoutParams(-1, dp(66), Gravity.BOTTOM))
        profilePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(22), dp(22), dp(18))
            setBackgroundColor(Color.rgb(248, 249, 252)); visibility = View.GONE
        }
        pageRoot.addView(profilePanel, FrameLayout.LayoutParams(-1, -1).apply { bottomMargin = dp(66) })
        setContentView(pageRoot)
        updateSelectedState()
        webView.loadUrl("https://www.tiktok.com/signup")
    }

    private fun showCountryPicker() {
        val overlay = FrameLayout(this).apply {
            setBackgroundColor(Color.argb(155, 0, 0, 0))
            isClickable = true
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(16))
            background = rounded(Color.WHITE, 22)
            elevation = dp(20).toFloat()
        }
        val heading = TextView(this).apply {
            text = "SELECT A COUNTRY"
            textSize = 22f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
        }
        val subheading = TextView(this).apply {
            text = "Choose the country you want to use for your TikTok account."
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(5), 0, dp(12))
        }
        val search = EditText(this).apply {
            hint = "Search country"
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(Color.rgb(245,245,245), 10)
        }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { isFillViewport = false }
        scroll.addView(list)
        val done = TextView(this).apply {
            text = "DONE"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(14), dp(12), dp(14))
            background = rounded(Color.BLACK, 14)
            setOnClickListener {
                pageRoot.removeView(overlay)
                if (Build.VERSION.SDK_INT >= 31) webView.setRenderEffect(null)
                updateSelectedState()
                updateTikTokCountryLabel()
            }
        }
        card.addView(heading)
        card.addView(subheading)
        card.addView(search)
        card.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(10); bottomMargin = dp(12)
        })
        card.addView(done)
        overlay.addView(card, FrameLayout.LayoutParams(-1, dp(520), Gravity.CENTER).apply {
            leftMargin = dp(18); rightMargin = dp(18)
        })
        pageRoot.addView(overlay, FrameLayout.LayoutParams(-1, -1))
        if (Build.VERSION.SDK_INT >= 31) {
            webView.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(14f, 14f, android.graphics.Shader.TileMode.CLAMP))
        }
        overlay.bringToFront()

        fun render(query: String) {
            list.removeAllViews()
            countries.filter { it.name.contains(query, true) || it.code.contains(query, true) }
                .forEach { country ->
                    val row = TextView(this).apply {
                        val code = country.callingCode.ifBlank { country.code }
                        text = countryFlag(country.code) + "  " +
                            (if (country.code == selectedCountry.code) "✓  " else "") +
                            country.name + "   $code"
                        textSize = 15f
                        setTextColor(Color.BLACK)
                        setPadding(dp(12), dp(13), dp(12), dp(13))
                        setOnClickListener {
                            selectedCountry = country
                            render(search.text?.toString().orEmpty())
                        }
                    }
                    list.addView(row)
                    val line = View(this).apply { setBackgroundColor(Color.rgb(235,235,235)) }
                    list.addView(line, LinearLayout.LayoutParams(-1, dp(1)))
                }
        }
        render("")
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        overlay.setOnClickListener { /* Keep modal open; outside tap does not dismiss */ }
    }

    // Keep TikTok's own email flow; hide alternate provider/phone entry points where the page exposes them.
    private fun applyEmailOnlyMode() {
        val js = """
          (function(){
            const hideAlternatives = () => {
              const nodes = Array.from(document.querySelectorAll('button,[role="button"],a,[data-e2e]'));
              if (!window.__karabozEmailEntryOpened) {
                const combined = nodes.find(el => /phone\\s*(or|\\/)\\s*email|use phone or email/i.test(el.innerText || ''));
                if (combined) {
                  window.__karabozEmailEntryOpened = true;
                  combined.click();
                }
              }
              nodes.forEach(el => {
                const label = (el.innerText || el.getAttribute('aria-label') || '').trim().toLowerCase();
                if (!label || label.length > 100) return;
                const isEmail = label.includes('email');
                const isAlternate = /google|facebook|apple|qr code|phone number|sign up with phone|continue with phone|^phone$/.test(label);
                if (isAlternate && !isEmail) el.style.setProperty('display','none','important');
              });
            };
            hideAlternatives();
            if (!window.__karabozEmailOnlyObserver) {
              window.__karabozEmailOnlyObserver = new MutationObserver(hideAlternatives);
              window.__karabozEmailOnlyObserver.observe(document.documentElement,{childList:true,subtree:true});
            }
          })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    private fun updateSelectedState() {
        val code = selectedCountry.callingCode.ifBlank { selectedCountry.code }
        statusTitle.text = "YOUR COUNTRY IS SELECTED FOR TIKTOK ACCOUNT"
        statusCountry.text = "${countryFlag(selectedCountry.code)}  ${selectedCountry.name}  ·  $code"
        getSharedPreferences("country_helper", MODE_PRIVATE).edit()
            .putString("selected_country", selectedCountry.code).apply()
    }

    private fun countryFlag(countryCode: String): String {
        val code = countryCode.uppercase(Locale.ROOT)
        if (code.length != 2 || code.any { it !in 'A'..'Z' }) return "🌐"
        return String(Character.toChars(
            0x1F1E6 + (code[0] - 'A')
        )) + String(Character.toChars(
            0x1F1E6 + (code[1] - 'A')
        ))
    }

    // This updates only the visible signup-page wording; TikTok remains responsible
    // for determining and accepting the account's actual region.
    private fun updateTikTokCountryLabel() {
        if (!pageLoaded) return
        val countryName = org.json.JSONObject.quote(selectedCountry.name)
        val js = """
          (function(){
            const wanted = $countryName;
            const all = Array.from(document.querySelectorAll('body *'));
            const candidates = all.filter(e => {
              const t = (e.innerText || '').replace(/\\s+/g, ' ').trim();
              return /account located in/i.test(t) && t.length < 180;
            }).sort((a,b) => (a.innerText || '').length - (b.innerText || '').length);
            if (!candidates.length) return 'not-found';
            const target = candidates[0];
            const walker = document.createTreeWalker(target, NodeFilter.SHOW_TEXT);
            let node, changed = false;
            while ((node = walker.nextNode())) {
              if (/Pakistan/i.test(node.nodeValue || '')) {
                node.nodeValue = node.nodeValue.replace(/Pakistan/ig, wanted);
                changed = true;
              }
            }
            return changed ? 'updated' : 'not-found';
          })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    private fun navItem(symbol: String, title: String, selected: Boolean, action: () -> Unit): TextView =
        TextView(this).apply {
            text = "$symbol\n$title"; gravity = Gravity.CENTER; textSize = 12f
            setTextColor(if (selected) Color.rgb(20, 105, 220) else Color.DKGRAY)
            typeface = Typeface.DEFAULT_BOLD; setOnClickListener { action() }
        }

    private fun showCreateTab() {
        profilePanel.visibility = View.GONE; webView.visibility = View.VISIBLE
        topPanel.visibility = View.VISIBLE; footerAction.visibility = View.VISIBLE
        bottomBar.visibility = View.VISIBLE
        if (Build.VERSION.SDK_INT >= 31 && pageLoaded) webView.setRenderEffect(null)
    }

    private fun showProfile() {
        webView.visibility = View.GONE; topPanel.visibility = View.GONE
        footerAction.visibility = View.GONE; profilePanel.visibility = View.VISIBLE
        profilePanel.removeAllViews()
        profilePanel.addView(TextView(this).apply {
            text = "K  KARABOZ  /  ACCOUNT HUB"; textSize = 21f
            typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.rgb(20, 28, 48))
            setPadding(0, 0, 0, dp(20))
        })
        val avatar = ImageView(this).apply {
            val uri = getSharedPreferences("country_helper", MODE_PRIVATE).getString("profile_photo", null)
            if (uri != null) try { setImageURI(Uri.parse(uri)) } catch (_: Exception) { setImageResource(android.R.drawable.sym_def_app_icon) }
            else setImageResource(android.R.drawable.sym_def_app_icon)
            scaleType = ImageView.ScaleType.CENTER_CROP; background = rounded(Color.WHITE, 60); clipToOutline = true
            setOnClickListener { chooseProfilePhoto() }
        }
        profilePanel.addView(avatar, LinearLayout.LayoutParams(dp(92), dp(92)))
        profilePanel.addView(TextView(this).apply {
            text = "TAP PHOTO TO CHANGE PROFILE PICTURE"; textSize = 11f
            setTextColor(Color.GRAY); setPadding(0, dp(8), 0, dp(18))
        })
        val prefs = getSharedPreferences("country_helper", MODE_PRIVATE)
        val records = prefs.getStringSet("created_accounts", emptySet())?.toList().orEmpty().sortedDescending()
        val countryCounts = records.mapNotNull { it.split("|").firstOrNull() }.distinct()
        val selected = prefs.getString("selected_country", "PK") ?: "PK"
        profilePanel.addView(TextView(this).apply {
            text = "G  SIGN IN WITH GOOGLE"; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setTextColor(Color.rgb(30, 70, 140))
            setPadding(dp(12), dp(14), dp(12), dp(14)); background = rounded(Color.WHITE, 14)
            setOnClickListener {
                AlertDialog.Builder(this@SignupActivity)
                    .setTitle("Google sign-in setup required")
                    .setMessage("The Google login screen is ready to be connected, but real sign-in needs this app's Firebase google-services.json or Google OAuth Web Client ID. No Google account credentials should be entered into TikTok's page.")
                    .setPositiveButton("OK", null).show()
            }
        }, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(10) })
        profilePanel.addView(profileCard("YOUR PROFILE", "Karaboz Account Hub"))
        profilePanel.addView(profileCard("ACCOUNTS YOU LOGGED", records.size.toString()))
        profilePanel.addView(profileCard("COUNTRIES USED", countryCounts.ifEmpty { listOf("No records yet") }.joinToString(", ")))
        profilePanel.addView(profileCard("CURRENT COUNTRY", "$selected  ${countryFlag(selected)}"))
        profilePanel.addView(TextView(this).apply {
            text = "＋  I CREATED A TIKTOK ACCOUNT"; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setTextColor(Color.WHITE); setPadding(dp(12), dp(15), dp(12), dp(15))
            background = rounded(Color.rgb(20, 105, 220), 14)
            setOnClickListener {
                val code = prefs.getString("selected_country", "PK") ?: "PK"
                val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val updated = (prefs.getStringSet("created_accounts", emptySet()) ?: emptySet()).toMutableSet()
                updated.add("$code|$stamp")
                prefs.edit().putStringSet("created_accounts", updated).apply()
                showProfile()
                Toast.makeText(this@SignupActivity, "Account record saved on this device.", Toast.LENGTH_SHORT).show()
            }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(12) })
        profilePanel.addView(TextView(this).apply {
            text = "ACCOUNT HISTORY"; textSize = 12f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.GRAY); setPadding(0, dp(18), 0, dp(8))
        })
        val history = ScrollView(this)
        val items = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        records.forEach { record ->
            val parts = record.split("|", limit = 2)
            items.addView(profileCard(parts.getOrElse(0) { "?" }, parts.getOrElse(1) { "" }))
        }
        if (records.isEmpty()) items.addView(profileCard("No records yet", "Tap the button above after creating an account."))
        history.addView(items); profilePanel.addView(history, LinearLayout.LayoutParams(-1, 0, 1f))
    }

    private fun profileCard(title: String, value: String): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(Color.WHITE, 14); elevation = dp(1).toFloat()
            addView(TextView(this@SignupActivity).apply {
                text = title; textSize = 11f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.GRAY)
            })
            addView(TextView(this@SignupActivity).apply {
                text = value; textSize = 16f; typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(25, 32, 45)); setPadding(0, dp(4), 0, 0)
            })
        }.also { it.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) } }

    private fun chooseProfilePhoto() {
        try { startActivityForResult(Intent.createChooser(Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }, "Choose profile photo"), 701) }
        catch (_: ActivityNotFoundException) { Toast.makeText(this, "No photo picker available.", Toast.LENGTH_SHORT).show() }
    }

    @Deprecated("Legacy result API used for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 701 && resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            getSharedPreferences("country_helper", MODE_PRIVATE).edit().putString("profile_photo", uri.toString()).apply()
            if (profilePanel.visibility == View.VISIBLE) showProfile()
        }
    }

    private fun tapTikTokAccountLocation() {
        if (!pageLoaded) {
            Toast.makeText(this, "TikTok is still loading.", Toast.LENGTH_SHORT).show()
            return
        }
        val js = """
          (function(){
            const norm=s=>(s||'').replace(/\\s+/g,' ').trim().toLowerCase();
            const nodes=Array.from(document.querySelectorAll('body *')).filter(e=>{
              const t=norm(e.innerText||e.textContent);
              return t.includes('account located in') && t.length<500;
            }).sort((a,b)=>(a.innerText||a.textContent).length-(b.innerText||b.textContent).length);
            if(!nodes.length){window.scrollTo({top:document.documentElement.scrollHeight,behavior:'smooth'});return 'not-found';}
            const block=nodes[0]; block.scrollIntoView({behavior:'smooth',block:'center'});
            let n=block;
            for(let i=0;i<8&&n;i++,n=n.parentElement){
              const tag=n.tagName.toLowerCase(), role=norm(n.getAttribute('role'));
              if(tag==='button'||tag==='a'||role==='button'||n.onclick||getComputedStyle(n).cursor==='pointer'){n.click();return 'clicked';}
            }
            block.click(); return 'clicked';
          })();
        """.trimIndent()
        webView.evaluateJavascript(js) { result ->
            if (result?.contains("clicked") != true) {
                Toast.makeText(this, "TikTok's country control could not be detected. Tap the country text on the page.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated for broad Android compatibility")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            if (Build.VERSION.SDK_INT >= 31) webView.setRenderEffect(null)
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_COUNTRY_NAME = "country_name"
        const val EXTRA_COUNTRY_CODE = "country_code"
        const val EXTRA_CALLING_CODE = "calling_code"
        const val EXTRA_COUNTRIES = "countries"
    }
}
