package dev.vaozee.kitab

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.webkit.*
import android.widget.FrameLayout
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var root: FrameLayout
    private var fullView: View? = null
    private var fullCallback: WebChromeClient.CustomViewCallback? = null
    private var filePicker: ValueCallback<Array<Uri>>? = null

    private fun online(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo?.isConnected == true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        root = FrameLayout(this)
        root.setBackgroundColor(0xFF042220.toInt())
        root.addView(webView)
        // Android 15: halaman tidak boleh tertutup status bar, navigasi, atau keyboard
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener { v, insets ->
                val i = insets.getInsets(WindowInsets.Type.systemBars() or
                    WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
                v.setPadding(i.left, i.top, i.right, i.bottom)
                WindowInsets.CONSUMED
            }
        }
        setContentView(root)

        webView.setBackgroundColor(0xFF042220.toInt())
        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true        // tema, bahasa, dan indeks tersimpan
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
            // tanpa internet: pakai salinan tersimpan bila ada
            cacheMode = if (online()) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url ?: return false
                // seluruh situs (dashboard, kitab, terjemahan) tetap di dalam aplikasi
                if (url.scheme == "https" || url.scheme == "http") return false
                try { startActivity(Intent(Intent.ACTION_VIEW, url)) } catch (_: Exception) {}
                return true
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                if (fullView != null) { callback.onCustomViewHidden(); return }
                fullView = view; fullCallback = callback
                root.addView(view, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                webView.visibility = View.GONE
                systemBars(false)
            }
            override fun onHideCustomView() = exitFullscreen()

            // dibutuhkan fitur "Indeks kitab" di Pengaturan (pilih file .html)
            override fun onShowFileChooser(w: WebView?, cb: ValueCallback<Array<Uri>>?, p: FileChooserParams?): Boolean {
                filePicker?.onReceiveValue(null)
                filePicker = cb
                return try {
                    startActivityForResult(p!!.createIntent(), PICK_FILE); true
                } catch (_: Exception) {
                    filePicker = null; false
                }
            }
        }

        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            try {
                val name = URLUtil.guessFileName(url, contentDisposition, mimeType)
                val req = DownloadManager.Request(Uri.parse(url))
                    .setMimeType(mimeType)
                    .addRequestHeader("User-Agent", userAgent)
                    .setTitle(name)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
                (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
                Toast.makeText(this, "Unduhan dimulai", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Tidak dapat mengunduh file", Toast.LENGTH_SHORT).show()
            }
        }

        if (savedInstanceState == null) webView.loadUrl(START_URL) else webView.restoreState(savedInstanceState)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == PICK_FILE) {
            filePicker?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            filePicker = null
        } else super.onActivityResult(requestCode, resultCode, data)
    }

    private fun exitFullscreen() {
        val view = fullView ?: return
        root.removeView(view); fullView = null
        webView.visibility = View.VISIBLE
        systemBars(true)
        fullCallback?.onCustomViewHidden(); fullCallback = null
    }

    @Suppress("DEPRECATION")
    private fun systemBars(show: Boolean) {
        window.decorView.systemUiVisibility = if (show) 0 else
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    override fun onSaveInstanceState(outState: Bundle) { webView.saveState(outState); super.onSaveInstanceState(outState) }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (fullView != null) exitFullscreen()
        else if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() { if (::webView.isInitialized) webView.destroy(); super.onDestroy() }

    companion object {
        private const val START_URL = "https://kitab.vaozee.workers.dev/"
        private const val PICK_FILE = 4103
    }
}
