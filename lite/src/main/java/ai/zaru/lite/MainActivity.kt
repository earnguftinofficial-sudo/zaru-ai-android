package ai.zaru.lite

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.graphics.Typeface
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var transcript: LinearLayout
    private lateinit var input: EditText
    private lateinit var send: Button
    private lateinit var status: TextView
    private val messages = JSONArray()
    private var busy = false
    private val prefs by lazy { getSharedPreferences("zaru_lite", MODE_PRIVATE) }
    private fun endpoint() = prefs.getString("endpoint", "") ?: ""
    private fun token() = prefs.getString("token", "") ?: ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xff101827.toInt()
        window.navigationBarColor = 0xff101827.toInt()
        buildUi()
        addBubble("السلام علیکم! میں ZARU ہوں۔ آپ مجھ سے اردو یا انگریزی میں بات کر سکتے ہیں۔", false)
        if (endpoint().isBlank()) showSetup()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xfff4f6fa.toInt())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(0xff101827.toInt())
        }
        val title = TextView(this).apply {
            text = "ZARU"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(-1)
        }
        val settings = Button(this).apply {
            text = "سرور"
            setOnClickListener { showSetup() }
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(settings)
        root.addView(header)

        status = TextView(this).apply {
            text = "اپنے ZARU سرور سے رابطہ کریں"
            textSize = 12f
            setTextColor(0xff5d6878.toInt())
            setPadding(16, 8, 16, 8)
        }
        root.addView(status)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        transcript = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 8, 12, 12)
        }
        scroll.addView(transcript)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 8, 8, 8)
            setBackgroundColor(-1)
        }
        input = EditText(this).apply {
            hint = "اپنا پیغام لکھیں..."
            textSize = 16f
            minLines = 1
            maxLines = 4
            setPadding(12, 8, 12, 8)
        }
        send = Button(this).apply {
            text = "بھیجیں"
            setOnClickListener { sendMessage() }
        }
        composer.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        composer.addView(send)
        root.addView(composer)
        setContentView(root)
    }

    private fun addBubble(text: String, user: Boolean) {
        val bubble = TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(if (user) -1 else 0xff172033.toInt())
            setPadding(14, 11, 14, 11)
            setBackgroundColor(if (user) 0xff2457a7.toInt() else -1)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (user) Gravity.START else Gravity.END
            setPadding(0, 5, 0, 5)
            addView(bubble, LinearLayout.LayoutParams(-2, -2).apply { width = (resources.displayMetrics.widthPixels * .82f).toInt() })
        }
        transcript.addView(row)
    }

    private fun showSetup() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 8, 20, 0)
        }
        val url = EditText(this).apply {
            hint = "مثال: https://your-secure-zaru-host"
            setSingleLine(true)
            setText(endpoint())
        }
        val key = EditText(this).apply {
            hint = "اختیاری: رسائی کی کلید"
            setSingleLine(true)
            setText(token())
        }
        box.addView(TextView(this).apply { text = "آپ کے ZARU سرور کا پتہ" })
        box.addView(url)
        box.addView(TextView(this).apply { text = "سرور کی خفیہ کلید (اگر ہو)" })
        box.addView(key)
        AlertDialog.Builder(this)
            .setTitle("ZARU سرور سیٹ کریں")
            .setView(box)
            .setPositiveButton("محفوظ کریں") { _, _ ->
                prefs.edit().putString("endpoint", url.text.toString().trim().trimEnd('/'))
                    .putString("token", key.text.toString().trim()).apply()
                status.text = if (endpoint().isBlank()) "سرور کا پتہ درکار ہے" else "سرور محفوظ ہو گیا"
            }
            .setNegativeButton("بعد میں", null)
            .show()
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty() || busy) return
        if (endpoint().isBlank()) { showSetup(); return }
        addBubble(prompt, true)
        input.setText("")
        messages.put(JSONObject().put("role", "user").put("content", prompt))
        busy = true
        send.isEnabled = false
        status.text = "ZARU جواب تیار کر رہا ہے..."
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(input.windowToken, 0)
        thread {
            var answer: String? = null
            var error: String? = null
            try {
                val conn = (URL(endpoint() + "/v1/chat/completions").openConnection() as HttpURLConnection)
                conn.requestMethod = "POST"
                conn.connectTimeout = 20000
                conn.readTimeout = 120000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                if (token().isNotBlank()) conn.setRequestProperty("Authorization", "Bearer " + token())
                val payload = JSONObject()
                    .put("model", "zaru")
                    .put("messages", messages)
                    .put("temperature", 0.7)
                    .put("stream", false)
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                if (code !in 200..299) throw Exception("سرور نے HTTP $code دیا: $body")
                answer = JSONObject(body).getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content")
                messages.put(JSONObject().put("role", "assistant").put("content", answer))
                conn.disconnect()
            } catch (e: Exception) {
                error = e.message ?: "رابطہ نہیں ہو سکا"
                // Do not keep a failed turn in the conversation history.
                if (messages.length() > 0) messages.remove(messages.length() - 1)
            }
            runOnUiThread {
                if (answer != null) addBubble(answer!!, false)
                else addBubble("رابطے میں مسئلہ: $error\nسرور کا پتہ اور انٹرنیٹ چیک کریں۔", false)
                status.text = if (answer != null) "منسلک" else "سرور سے رابطہ نہیں ہوا"
                busy = false
                send.isEnabled = true
            }
        }
    }
}
