package ai.venice.clone.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.venice.clone.net.Api
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoostSheet(url: String, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    var topic by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Boost this post", style = MaterialTheme.typography.titleLarge)
            Text(url, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            OutlinedTextField(
                topic,
                { topic = it },
                label = { Text("What is it about?") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    busy = true
                    scope.launch {
                        result = runCatching { Api.boost(topic) }
                            .fold(
                                { "Queued at ${it.hour}:00\nHook: ${it.hooks.first()}" },
                                { "Failed: ${it.message}" }
                            )
                        busy = false
                    }
                },
                enabled = topic.length > 2 && !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (busy) "Queuing…" else "Push to algorithm") }
            result?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            Spacer(Modifier.height(24.dp))
        }
    }
}
