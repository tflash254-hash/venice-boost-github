package ai.venice.clone

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ai.venice.clone.ui.*

class MainActivity : ComponentActivity() {

    private var pendingUrl by mutableStateOf<String?>(null)
    private var tab by mutableStateOf(0)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        ai.venice.clone.net.Api.init(applicationContext)
        WebView.setWebContentsDebuggingEnabled(false)
        setContent {
            VeniceTheme {
                Scaffold(bottomBar = {
                    NavigationBar {
                        NavigationBarItem(tab == 0, { tab = 0 }, { Text("Feed") })
                        NavigationBarItem(tab == 1, { tab = 1 }, { Text("Dashboard") })
                    }
                }) { pad ->
                    Box(Modifier.padding(pad)) {
                        if (tab == 0) {
                            FeedWebView(onBoost = { pendingUrl = it })
                        } else {
                            Dashboard(onBoost = { pendingUrl = it })
                        }
                    }
                }
                pendingUrl?.let { url ->
                    BoostSheet(url, onDismiss = { pendingUrl = null })
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
fun configureTikTokWebView(
    webView: WebView,
    onBoost: (String) -> Unit,
    onUrlChanged: (String) -> Unit = {},
    onProgress: (Int) -> Unit = {}
) {
    webView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        mediaPlaybackRequiresUserGesture = false
        useWideViewPort = true
        loadWithOverviewMode = true
        cacheMode = WebSettings.LOAD_DEFAULT
        offscreenPreRaster = true
        javaScriptCanOpenWindowsAutomatically = true
        setSupportMultipleWindows(false)
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        userAgentString = userAgentString
            .replace("; wv", "")
            .replace(Regex("Version/[0-9.]+ ?"), "")
    }
    CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(webView, true)
    }
    webView.addJavascriptInterface(Bridge(onBoost), "BoostBridge")
    webView.webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            onProgress(newProgress)
        }
    }
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val url = request.url.toString()
            if (url.startsWith("http://") || url.startsWith("https://")) {
                return false
            }
            // Block intent://, snssdk*://, tiktok:// deep-link redirects that cause ERR_UNKNOWN_URL_SCHEME
            return true
        }

        override fun onPageFinished(v: WebView, url: String) {
            onUrlChanged(url)
            CookieManager.getInstance().flush()
            runCatching {
                v.evaluateJavascript(
                    v.context.assets.open("inject.js").bufferedReader().readText(),
                    null
                )
            }
        }
    }
}

@Composable
fun FeedWebView(onBoost: (String) -> Unit) {
    var web by remember { mutableStateOf<WebView?>(null) }
    var currentUrl by remember { mutableStateOf("https://www.tiktok.com/login") }
    var progress by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        Surface(tonalElevation = 3.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = { web?.loadUrl("https://www.tiktok.com/login") },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) { Text("Connect / Login") }
                OutlinedButton(
                    onClick = { web?.loadUrl("https://www.tiktok.com/foryou") },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) { Text("For You") }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { web?.reload() }) { Text("Refresh") }
                TextButton(onClick = {
                    val w = web
                    if (w != null && w.canGoBack()) w.goBack()
                    else w?.loadUrl("https://www.tiktok.com/foryou")
                }) { Text("Close") }
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { ctx ->
                WebView(ctx).apply {
                    configureTikTokWebView(
                        webView = this,
                        onBoost = onBoost,
                        onUrlChanged = { currentUrl = it },
                        onProgress = { progress = it }
                    )
                    loadUrl(currentUrl)
                    web = this
                }
            }
        )
    }
    DisposableEffect(Unit) { onDispose { web?.destroy() } }
}
