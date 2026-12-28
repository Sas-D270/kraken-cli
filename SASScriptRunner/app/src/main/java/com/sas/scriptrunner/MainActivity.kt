package com.sas.scriptrunner

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val gold = Color.rgb(212, 175, 55)
    private val bg = Color.rgb(15, 15, 17)
    private val panel = Color.rgb(29, 29, 32)
    private lateinit var editor: EditText
    private lateinit var output: TextView
    private lateinit var runtime: WebView
    private val prefs by lazy { getSharedPreferences("sas_runner", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
        runtime = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.domStorageEnabled = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = android.webkit.WebViewClient()
            loadDataWithBaseURL(null, "<html><head><meta charset='utf-8'></head><body></body></html>", "text/html", "UTF-8", null)
        }
        editor.setText(prefs.getString("draft", defaultScript))
    }

    private val defaultScript = "console.log('Hello from SAS Script Runner!');\nconst total = 12 + 30;\nconsole.log('Total:', total);"

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(18, 18, 18, 12)
        }
        val title = TextView(this).apply {
            text = "SAS SCRIPT RUNNER"
            textSize = 23f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title)
        val subtitle = TextView(this).apply {
            text = "LOCAL JAVASCRIPT WORKSPACE"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 16)
        }
        root.addView(subtitle)
        editor = EditText(this).apply {
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setHint("Write JavaScript here…")
            textSize = 14f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            setPadding(12, 12, 12, 12)
            setBackgroundColor(panel)
            minLines = 10
            maxLines = 18
        }
        root.addView(editor, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 12, 0, 12) }
        actions.addView(makeButton("RUN", gold, Color.BLACK) { runScript() }, weighted())
        actions.addView(makeButton("SAVE", panel, Color.WHITE) { saveDraft() }, weighted())
        actions.addView(makeButton("IMPORT", panel, Color.WHITE) { importScript() }, weighted())
        actions.addView(makeButton("CLEAR", panel, Color.WHITE) { output.text = "Console cleared." }, weighted())
        root.addView(actions)
        val consoleTitle = TextView(this).apply {
            text = "CONSOLE"
            setTextColor(gold)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(consoleTitle)
        output = TextView(this).apply {
            text = "Ready. Run a JavaScript snippet to see its output."
            setTextColor(Color.rgb(220, 220, 220))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setPadding(12, 12, 12, 12)
            setBackgroundColor(panel)
            minLines = 5
        }
        root.addView(output, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 150))
        val note = TextView(this).apply {
            text = "Scripts run locally. No network, file-system bridge, game injection, or access to other apps."
            textSize = 10f
            setTextColor(Color.GRAY)
            setPadding(0, 10, 0, 0)
        }
        root.addView(note)
        setContentView(root)
    }

    private fun weighted() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = 5 }
    private fun makeButton(label: String, color: Int, textColor: Int, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 10f
        setTextColor(textColor)
        setBackgroundColor(color)
        setOnClickListener { action() }
    }

    private fun saveDraft() {
        prefs.edit().putString("draft", editor.text.toString()).apply()
        Toast.makeText(this, "Draft saved on this phone", Toast.LENGTH_SHORT).show()
    }

    private fun importScript() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/*"
        }
        startActivityForResult(intent, 41)
    }

    @Deprecated("Deprecated by Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    contentResolver.openInputStream(uri)?.bufferedReader()?.use { editor.setText(it.readText()) }
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not open that text file", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun runScript() {
        val source = editor.text.toString()
        val encoded = org.json.JSONObject.quote(source)
        val js = """
            (function() {
              const lines = [];
              const oldLog = console.log;
              const oldWarn = console.warn;
              const oldError = console.error;
              const fmt = v => {
                if (typeof v === 'string') return v;
                try { return JSON.stringify(v); } catch (_) { return String(v); }
              };
              console.log = (...a) => lines.push(a.map(fmt).join(' '));
              console.warn = (...a) => lines.push('WARN: ' + a.map(fmt).join(' '));
              console.error = (...a) => lines.push('ERROR: ' + a.map(fmt).join(' '));
              try {
                const result = (new Function($encoded))();
                if (result !== undefined) lines.push('=> ' + fmt(result));
              } catch (e) {
                lines.push('ERROR: ' + (e && e.message ? e.message : String(e)));
              } finally {
                console.log = oldLog; console.warn = oldWarn; console.error = oldError;
              }
              JSON.stringify(lines.length ? lines : ['Finished. No console output.']);
            })();
        """.trimIndent()
        runtime.evaluateJavascript(js) { value ->
            val decoded = try {
                val raw = org.json.JSONArray(value ?: "[]")
                (0 until raw.length()).joinToString("\n") { raw.optString(it) }
            } catch (_: Exception) { value ?: "No output" }
            output.text = decoded
        }
    }

    override fun onDestroy() {
        if (::runtime.isInitialized) runtime.destroy()
        super.onDestroy()
    }
}
