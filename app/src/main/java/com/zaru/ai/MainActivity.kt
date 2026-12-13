package com.zaru.ai

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("zaru_settings", MODE_PRIVATE) }
    private lateinit var transcript: LinearLayout
    private lateinit var input: EditText
    private lateinit var send: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18,18,18,18); setBackgroundColor(0xFF101522.toInt()) }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply { text = "ZARU AI"; textSize = 25f; setTextColor(0xFF7BDFF2.toInt()); setTypeface(null, 1) }
        val settings = Button(this).apply { text = "Settings"; setOnClickListener { showSettings() } }
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f)); top.addView(settings); root.addView(top)
        root.addView(TextView(this).apply { text = "Online API mode • Offline model engine not installed"; textSize = 12f; setTextColor(0xFFFFD166.toInt()); setPadding(0,8,0,12) })
        val scroll = ScrollView(this)
        transcript = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(4,8,4,8) }
        scroll.addView(transcript); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        input = EditText(this).apply { hint = "ZARU se baat karein..."; setTextColor(-1); setHintTextColor(0xFF9AA4B2.toInt()); maxLines = 3 }
        send = Button(this).apply { text = "Send"; setOnClickListener { sendMessage() } }
        row.addView(input, LinearLayout.LayoutParams(0,-2,1f)); row.addView(send); root.addView(row)
        setContentView(root)
        addBubble("ZARU", "Assalam-o-alaikum! Main ZARU AI hoon. Online AI chalane ke liye Settings mein API endpoint, model aur key set karein.")
    }

    private fun addBubble(who: String, message: String) {
        val tv = TextView(this).apply {
            text = "$who\n$message"; textSize = 16f; setTextColor(-1); setPadding(14,12,14,12)
            setBackgroundColor(if (who == "You") 0xFF25334A.toInt() else 0xFF1B2638.toInt())
        }
        transcript.addView(tv, LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,6,0,6) })
    }

    private fun showSettings() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,4,20,4) }
        fun field(hintText: String, key: String, secret: Boolean = false): EditText {
            val e = EditText(this).apply { hint = hintText; setSingleLine(true); setText(prefs.getString(key, "")) }
            if (secret) e.inputType = 129
            box.addView(e); return e
        }
        val endpoint = field("API URL e.g. https://api.openai.com/v1/chat/completions", "endpoint")
        val model = field("Model e.g. gpt-4o-mini", "model")
        val apiKey = field("API key", "api_key", true)
        AlertDialog.Builder(this).setTitle("ZARU AI • API Settings").setView(box)
            .setPositiveButton("Save") { _, _ ->
                prefs.edit().putString("endpoint", endpoint.text.toString().trim()).putString("model", model.text.toString().trim()).putString("api_key", apiKey.text.toString()).apply()
                addBubble("System", "Settings saved on this phone.")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return
        val endpoint = prefs.getString("endpoint", "") ?: ""
        val model = prefs.getString("model", "") ?: ""
        val key = prefs.getString("api_key", "") ?: ""
        if (endpoint.isBlank() || model.isBlank() || key.isBlank()) {
            addBubble("System", "Pehle Settings mein API endpoint, model aur key set karein. API optional hai; offline AI engine abhi is build mein shamil nahi.")
            return
        }
        input.setText(""); addBubble("You", prompt); send.isEnabled = false
        thread {
            val answer = try {
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; connectTimeout = 20000; readTimeout = 60000; doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer $key")
                }
                val messages = JSONArray()
                    .put(JSONObject().put("role","system").put("content","You are ZARU AI, a helpful assistant. Reply naturally in Urdu when the user writes Urdu or Roman Urdu."))
                    .put(JSONObject().put("role","user").put("content",prompt))
                conn.outputStream.use { it.write(JSONObject().put("model",model).put("messages",messages).toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val raw = stream.bufferedReader().use { it.readText() }
                if (code !in 200..299) "API error $code: ${raw.take(500)}"
                else JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
            } catch (e: Exception) { "Connection error: ${e.message ?: "Unknown error"}" }
            runOnUiThread { addBubble("ZARU", answer); send.isEnabled = true }
        }
    }
}
