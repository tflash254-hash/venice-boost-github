package ai.venice.clone.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.venice.clone.net.Api
import kotlinx.coroutines.launch

@Composable
fun Dashboard() {
    val scope = rememberCoroutineScope()
    var link by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var log by remember { mutableStateOf(emptyList<String>()) }

    LaunchedEffect(Unit) {
        log = runCatching { Api.queue() }.getOrDefault(emptyList())
    }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Push without login", style = MaterialTheme.typography.headlineSmall)
        Text("Paste any TikTok link. The server posts it.", style = MaterialTheme.typography.bodySmall)

        OutlinedTextField(
            link,
            { link = it },
            label = { Text("https://tiktok.com/@…/video/…") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2
        )
        Button(
            onClick = {
                scope.launch {
                    status = runCatching { Api.push(link) }
                        .fold({ "Pushed. Hook: ${it.hooks.first()}" }, { "Failed: ${it.message}" })
                    log = runCatching { Api.queue() }.getOrDefault(log)
                }
            },
            enabled = link.contains("/video/"),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Push") }

        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Text("Queue", style = MaterialTheme.typography.titleMedium)
        log.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
