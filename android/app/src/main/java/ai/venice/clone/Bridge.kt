package ai.venice.clone

import android.webkit.JavascriptInterface

class Bridge(private val onBoost: (String) -> Unit) {
    @JavascriptInterface
    fun onBoost(url: String) = onBoost(url)
}
