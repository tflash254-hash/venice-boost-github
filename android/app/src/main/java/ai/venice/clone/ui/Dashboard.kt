package ai.venice.clone.ui

import android.webkit.WebView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ai.venice.clone.configureTikTokWebView
import ai.venice.clone.net.Api
import kotlinx.coroutines.launch

private fun isValidTikTokLink(input: String): Boolean {
    val trimmed = input.trim().lowercase()
    return (trimmed.startsWith("http://") || trimmed.startsWith("https://")) &&
        trimmed.contains("tiktok.com")
}

@Composable
fun Dashboard(onBoost: (String) -> Unit = {}) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var backendUrl by remember { mutableStateOf(Api.getBaseUrl()) }
    var link by remember { mutableStateOf("") }
    var viewingUrl by remember { mutableStateOf<String?>(null) }
    var viewerWeb by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("") }
    var pushing by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf(emptyList<String>()) }

    LaunchedEffect(Unit) {
        log = runCatching { Api.queue() }.getOrDefault(emptyList())
    }

    val activeUrl = viewingUrl
    if (activeUrl != null) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                Surface(tonalElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                pushing = true
                                scope.launch {
                                    status = runCatching { Api.push(activeUrl) }
                                        .fold(
                                            { "Pushed. Hook: ${it.hooks.first()}" },
                                            { "Failed: ${it.message}" }
                                        )
                                    log = runCatching { Api.queue() }.getOrDefault(log)
                                    pushing = false
                                }
                            },
                            enabled = !pushing
                        ) { Text(if (pushing) "Pushing…" else "Push") }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { viewerWeb?.reload() }) { Text("Refresh") }
                        TextButton(onClick = {
                            viewerWeb?.destroy()
                            viewerWeb = null
                            viewingUrl = null
                        }) { Text("Close") }
                    }
                }

                if (status.isNotBlank()) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            status,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                        )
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
                    factory = { c ->
                        WebView(c).apply {
                            configureTikTokWebView(
                                webView = this,
                                onBoost = onBoost,
                                onProgress = { progress = it }
                            )
                            loadUrl(activeUrl)
                            viewerWeb = this
                        }
                    }
                )
            }

            FloatingActionButton(
                onClick = {
                    if (!pushing) {
                        pushing = true
                        scope.launch {
                            status = runCatching { Api.push(activeUrl) }
                                .fold(
                                    { "Pushed. Hook: ${it.hooks.first()}" },
                                    { "Failed: ${it.message}" }
                                )
                            log = runCatching { Api.queue() }.getOrDefault(log)
                            pushing = false
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Text(if (pushing) "…" else "Push", modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
        DisposableEffect(activeUrl) {
            onDispose {
                viewerWeb?.destroy()
                viewerWeb = null
            }
        }
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Backend Server", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                backendUrl,
                { backendUrl = it },
                label = { Text("http://<PC-LAN-IP>:8000/") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(onClick = {
                Api.setBaseUrl(ctx, backendUrl)
                status = "Backend saved: ${Api.getBaseUrl()}"
                scope.launch { log = runCatching { Api.queue() }.getOrDefault(log) }
            }) { Text("Save") }
        }

        HorizontalDivider()
        Text("View & Push", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Paste any TikTok link (full, vm.tiktok.com, or /t/ short link). View the post first, then tap Push.",
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
            link,
            { link = it },
            label = { Text("https://www.tiktok.com/... or https://vm.tiktok.com/...") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2
        )
        Button(
            onClick = {
                status = ""
                viewingUrl = link.trim()
            },
            enabled = isValidTikTokLink(link),
            modifier = Modifier.fillMaxWidth()
        ) { Text("View") }

        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Queue", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = {
                scope.launch { log = runCatching { Api.queue() }.getOrDefault(log) }
            }) { Text("Refresh") }
        }
        log.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
