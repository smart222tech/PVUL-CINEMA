package com.smart222tech.pvulcinema

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.net.Uri
import android.view.inputmethod.EditorInfo
import java.util.HashMap
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Native WebView bridge for authorized public providers.
 * Detects explicit HLS/DASH manifest requests only on allowlisted provider pages.
 * It does not inspect protected embeds, decrypt DRM, or bypass authentication/access controls.
 */
class StreamBrowserActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var status: TextView
    @Volatile private var providerPageAllowed = false
    @Volatile private var activePage = ""
    private val offered = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(9,10,16)); setPadding(16,12,16,8) }
        root.addView(TextView(this).apply { text = "PVUL CINEMA · WEB PLAYER"; setTextColor(Color.WHITE); textSize = 20f })
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        address = EditText(this).apply { setSingleLine(true); hint = "https://www.ardmediathek.de/"; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); imeOptions = EditorInfo.IME_ACTION_GO }
        row.addView(address, LinearLayout.LayoutParams(0, 54, 1f))
        row.addView(Button(this).apply { text = "ÖFFNEN"; setOnClickListener { loadAddress() } }, LinearLayout.LayoutParams(-2,54))
        root.addView(row)
        status = TextView(this).apply { text = "Offizielle öffentliche Anbieter: ARD, ZDF, ARTE, 3sat, phoenix, KiKA, media.ccc.de und Internet Archive."; setTextColor(Color.LTGRAY); textSize = 12f }
        root.addView(status)
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val u = request.url
                    if (u.scheme != "https" || !StreamCapturePolicy.isAllowedPage(u.host)) {
                        status.text = "Navigation blockiert: nur HTTPS-Seiten freigegebener Anbieter."
                        return true
                    }
                    return false
                }
                override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                    activePage = url
                    providerPageAllowed = StreamCapturePolicy.isAllowedPage(Uri.parse(url).host)
                    offered.set(false)
                    status.text = if (providerPageAllowed) "Anbieter geladen. Suche nach HLS/DASH …" else "Anbieter nicht freigegeben."
                }
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): android.webkit.WebResourceResponse? {
                    if (!providerPageAllowed) return null
                    val url = request.url.toString()
                    val mime = StreamCapturePolicy.manifestMime(url) ?: return null
                    val headers = HashMap<String,String>()
                    request.requestHeaders.forEach { (k,v) -> if (k.equals("Referer",true) || k.equals("Origin",true) || k.equals("User-Agent",true)) headers[k] = v }
                    if (!headers.containsKey("Referer")) headers["Referer"] = activePage
                    if (!headers.containsKey("User-Agent")) headers["User-Agent"] = web.settings.userAgentString
                    runOnUiThread { if (offered.compareAndSet(false,true)) offerStream(url,mime,headers) }
                    return null
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: android.os.Message?): Boolean {
                    status.text = "Pop-up blockiert."
                    return false
                }
            }
        }
        root.addView(web, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        address.setText("https://www.ardmediathek.de/")
        address.setOnEditorActionListener { _, action, event ->
            if (action == EditorInfo.IME_ACTION_GO || event?.keyCode == KeyEvent.KEYCODE_ENTER) { loadAddress(); true } else false
        }
        web.loadUrl(address.text.toString())
    }

    private fun loadAddress() {
        var value = address.text.toString().trim()
        if (!value.startsWith("https://", true)) value = "https://$value"
        val host = runCatching { Uri.parse(value).host }.getOrNull()
        if (!StreamCapturePolicy.isAllowedPage(host)) {
            status.text = "Nicht freigegeben. Erlaubt: ARD, ZDF, ARTE, 3sat, phoenix, KiKA, media.ccc.de, Internet Archive."
            return
        }
        address.setText(value)
        web.loadUrl(value)
    }

    private fun offerStream(url: String, mime: String, headers: HashMap<String,String>) {
        status.text = "Direkter Stream erkannt. Bereit für native Wiedergabe."
        AlertDialog.Builder(this).setTitle("PVUL CINEMA · Stream erkannt")
            .setMessage("Ein direkter HLS/DASH-Stream wurde auf einer freigegebenen Anbieterseite gefunden. Im nativen Media3-Player öffnen?")
            .setNegativeButton("IM BROWSER BLEIBEN", null)
            .setPositiveButton("NATIV ABSPIELEN") { _, _ -> startActivity(PlayerActivity.intent(this,url,mime,headers)) }
            .show()
    }

    override fun onDestroy() { if (::web.isInitialized) { web.stopLoading(); web.destroy() }; super.onDestroy() }
}
