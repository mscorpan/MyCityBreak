package md.scorpan.mycitybreak

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.app.AlertDialog
import android.text.InputType
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.JavascriptInterface
import android.widget.EditText
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var web: WebView
    private lateinit var updater: Updater
    private val appHost: String = Uri.parse(BuildConfig.APP_URL).host ?: ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true      // PIN-ul, formularul și preferințele rămân salvate
            @Suppress("DEPRECATION")
            databaseEnabled = true
            setSupportMultipleWindows(false)
            userAgentString = "$userAgentString MyCityBreakApp/${BuildConfig.VERSION_NAME}"
        }
        web.setBackgroundColor(0xFF0F0F11.toInt())

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val u = request.url
                if (u.scheme == "https" && u.host == appHost) return false
                if (u.scheme == "about" || u.scheme == "data") return false
                // Bilete, Booking, hărți etc. se deschid în aplicația potrivită / browser
                try { startActivity(Intent(Intent.ACTION_VIEW, u)) } catch (_: Exception) {}
                return true
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame && request.url.scheme == "https") showOffline()
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onJsAlert(view: WebView, url: String?, message: String?, result: JsResult): Boolean {
                AlertDialog.Builder(this@MainActivity).setMessage(message)
                    .setPositiveButton("OK") { _, _ -> result.confirm() }
                    .setOnCancelListener { result.confirm() }.show()
                return true
            }
            override fun onJsConfirm(view: WebView, url: String?, message: String?, result: JsResult): Boolean {
                AlertDialog.Builder(this@MainActivity).setMessage(message)
                    .setPositiveButton("Da") { _, _ -> result.confirm() }
                    .setNegativeButton("Nu") { _, _ -> result.cancel() }
                    .setOnCancelListener { result.cancel() }.show()
                return true
            }
            override fun onJsPrompt(view: WebView, url: String?, message: String?, defaultValue: String?, result: JsPromptResult): Boolean {
                val input = EditText(this@MainActivity).apply {
                    val isPin = Regex("""\bPIN\b""", RegexOption.IGNORE_CASE).containsMatchIn(message.orEmpty())
                    val variation = if (isPin) InputType.TYPE_TEXT_VARIATION_PASSWORD
                        else InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    inputType = InputType.TYPE_CLASS_TEXT or variation
                    setText(defaultValue.orEmpty())
                    setSelection(text.length)
                }
                AlertDialog.Builder(this@MainActivity).setMessage(message).setView(input)
                    .setPositiveButton("OK") { _, _ -> result.confirm(input.text.toString()) }
                    .setNegativeButton("Anulează") { _, _ -> result.cancel() }
                    .setOnCancelListener { result.cancel() }.show()
                return true
            }
        }

        updater = Updater(this)
        web.addJavascriptInterface(Bridge(), "MyCityBreakApp")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) web.goBack() else finish()
            }
        })

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(BuildConfig.APP_URL)
        }

        updater.check(silent = true)
    }

    private fun showOffline() {
        val html = """
            <html><head><meta name="viewport" content="width=device-width,initial-scale=1"></head>
            <body style="font-family:sans-serif;background:#f6f4ef;color:#1d2433;display:flex;align-items:center;justify-content:center;height:100vh;margin:0;text-align:center">
            <div><h2 style="margin:0 0 8px">Fără conexiune</h2><p style="color:#6b7280">My Travel Planner are nevoie de internet pentru căutări.</p>
            <button onclick="location.href='${BuildConfig.APP_URL}'" style="background:#0f766e;color:#fff;border:0;border-radius:10px;padding:12px 18px;font-size:16px">Încearcă din nou</button></div>
            </body></html>""".trimIndent()
        web.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    inner class Bridge {
        @JavascriptInterface fun version(): String = BuildConfig.VERSION_NAME
        @JavascriptInterface fun checkUpdates() = updater.check(silent = false)
    }
}
