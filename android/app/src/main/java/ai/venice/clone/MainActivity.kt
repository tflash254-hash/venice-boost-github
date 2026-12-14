package ai.venice.clone

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import ai.venice.clone.ui.*

class MainActivity : ComponentActivity() {

    private var pendingUrl by mutableStateOf<String?>(null)
    private var tab by mutableStateOf(0)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        WebView.setWebContentsDebuggingEnabled(true)
        setContent {
            VeniceTheme {
                Scaffold(bottomBar = {
                    NavigationBar {
                        NavigationBarItem(tab == 0, { tab = 0 }, { Text("Feed") })
                        NavigationBarItem(tab == 1, { tab = 1 }, { Text("Dashboard") })
                    }
                }) { pad ->
                    Box(Modifier.padding(pad)) {
                        if (tab == 0) FeedWebView { pendingUrl = it } else Dashboard()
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
@Composable
fun FeedWebView(onBoost: (String) -> Unit) {
    var web by remember { mutableStateOf<WebView?>(null) }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    userAgentString = userAgentString.replace("; wv", "")
                }
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                addJavascriptInterface(Bridge(onBoost), "BoostBridge")
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(v: WebView, url: String) {
                        v.evaluateJavascript(
                            ctx.assets.open("inject.js").bufferedReader().readText(), null
                        )
                    }
                }
                loadUrl("https://www.tiktok.com/foryou")
                web = this
            }
        }
    )
    DisposableEffect(Unit) { onDispose { web?.destroy() } }
}
