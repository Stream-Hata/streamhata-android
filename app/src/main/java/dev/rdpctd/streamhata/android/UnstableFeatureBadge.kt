package dev.rdpctd.streamhata.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun UnstableFeatureBadge(status: String?) {
    if (status == null) return
    val isRussian = Locale.getDefault().language == "ru"
    val label = when (status) {
        "untested" -> if (isRussian) "Не протестировано" else "Not tested"
        "unstable" -> if (isRussian) "Может работать нестабильно" else "May be unstable"
        "experimental" -> if (isRussian) "Экспериментальная функция" else "Experimental"
        "maintenance" -> if (isRussian) "На обслуживании" else "Under maintenance"
        else -> return
    }
    Text(
        text = label,
        color = Color(0xFFFFE7A3),
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .background(Color(0xFF594314), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    )
}

@Composable
fun FeatureStatusNotice(featureId: String, statuses: Map<String, List<String>>) {
    val values = statuses[featureId].orEmpty()
    if (values.isEmpty()) return
    val isRussian = Locale.getDefault().language == "ru"
    val names = mapOf(
        "viewer-playlists" to if (isRussian) "Плейлисты зрителей" else "Viewer playlists",
        "streamer-playlists" to if (isRussian) "Плейлист стримера" else "Streamer playlist",
        "yandex-music" to if (isRussian) "Интеграция Яндекс Музыки" else "Yandex Music integration",
        "tui-editor-plugins" to if (isRussian) "Плагины TUI Editor" else "TUI Editor plugins",
        "android-tui-editor" to if (isRussian) "Android TUI Editor" else "Android TUI Editor"
    )
    val labels = values.mapNotNull { status -> when (status) {
        "untested" -> if (isRussian) "не протестировано" else "untested"
        "unstable" -> if (isRussian) "может работать нестабильно" else "may be unstable"
        "experimental" -> if (isRussian) "экспериментальная функция" else "experimental"
        "maintenance" -> if (isRussian) "на обслуживании" else "under maintenance"
        else -> null
    } }
    if (labels.isEmpty()) return
    Text(
        text = (names[featureId] ?: featureId) + ": " + labels.joinToString(),
        color = Color(0xFFFFE7A3),
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.background(Color(0x22594314), RoundedCornerShape(8.dp)).padding(10.dp)
    )
}
