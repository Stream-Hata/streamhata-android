package dev.rdpctd.streamhata.android

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.rdpctd.streamhata.core.AlertSummary
import dev.rdpctd.streamhata.core.ApiClient
import dev.rdpctd.streamhata.core.MusicTrack
import dev.rdpctd.streamhata.core.ui.StreamHataBorder
import dev.rdpctd.streamhata.core.ui.StreamHataMuted
import dev.rdpctd.streamhata.core.ui.StreamHataPink
import dev.rdpctd.streamhata.core.ui.StreamHataSurface

@Composable
fun NotificationsScreen(api: ApiClient, onBack: () -> Unit) {
    var alerts by remember { mutableStateOf<List<AlertSummary>>(emptyList()) }
    LaunchedEffect(Unit) { api.alerts { alerts = it } }

    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Уведомления", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onBack) { Text("Назад") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(alerts) { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = StreamHataSurface),
                    border = BorderStroke(1.dp, StreamHataBorder)
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(alert.type.replace('_', ' '), color = StreamHataPink, style = MaterialTheme.typography.labelLarge)
                        Text(alert.username.ifBlank { alert.message }, style = MaterialTheme.typography.titleMedium)
                        if (alert.username.isNotBlank()) Text(alert.message, color = StreamHataMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun MusicScreen(api: ApiClient, onBack: () -> Unit) {
    var tracks by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var featureStatuses by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(Unit) {
        api.music { tracks = it }
        while (true) {
            api.featureStatus { featureStatuses = it.statuses }
            delay(10_000)
        }
    }

    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Музыка", style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    UnstableFeatureBadge(featureStatuses.let { statuses ->
                        listOf("viewer-playlists", "streamer-playlists", "yandex-music")
                            .mapNotNull(statuses::get)
                            .let { values -> listOf("maintenance", "unstable", "experimental", "untested").firstOrNull(values::contains) }
                    })
                }
            }
            TextButton(onClick = onBack) { Text("Назад") }
        }
        FeatureStatusNotice(listOf("viewer-playlists", "streamer-playlists", "yandex-music").mapNotNull(featureStatuses::get).toSet())
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(tracks) { track ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = StreamHataSurface),
                    border = BorderStroke(1.dp, StreamHataBorder)
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(track.title.ifBlank { track.videoId }, style = MaterialTheme.typography.titleMedium)
                        Text(track.author, color = StreamHataMuted)
                    }
                }
            }
        }
    }
}
