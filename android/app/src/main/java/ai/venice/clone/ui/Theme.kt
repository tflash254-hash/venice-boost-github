package ai.venice.clone.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VeniceColors = darkColorScheme(
    primary = Color(0xFFFE2C55),
    secondary = Color(0xFF8A2BE2),
    background = Color(0xFF0E0E12),
    surface = Color(0xFF18181F),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun VeniceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VeniceColors,
        content = content,
    )
}
