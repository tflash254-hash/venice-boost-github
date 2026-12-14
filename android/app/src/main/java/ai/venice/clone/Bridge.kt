package ai.venice.clone

import android.webkit.JavascriptInterface

class Bridge(private val callback: (String) -> Unit) {
    @JavascriptInterface
    fun onBoost(url: String) {
        callback(url)
    }
}
