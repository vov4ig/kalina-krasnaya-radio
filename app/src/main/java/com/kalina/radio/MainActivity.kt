package com.kalina.radio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.kalina.radio.ui.theme.KalinaRadioTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build().apply {
            setMediaItem(MediaItem.fromUri("https://icecast-studio21.cdnvideo.ru/KalynaK_1a"))
            prepare()
        }

        mediaSession = MediaSession.Builder(this, player).build()

        setContent {
            KalinaRadioTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainScreen(player)
                }
            }
        }
    }

    override fun onDestroy() {
        mediaSession?.release()
        player.release()
        super.onDestroy()
    }
}

@Composable
fun MainScreen(player: ExoPlayer) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Эфир", "Программы", "Подкасты", "Ещё")

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                when (index) {
                                    0 -> Icons.Default.Radio
                                    1 -> Icons.Default.Schedule
                                    2 -> Icons.Default.Mic
                                    else -> Icons.Default.MoreHoriz
                                },
                                contentDescription = title
                            )
                        },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> PlayerScreen(player)
                1 -> ProgramsScreen()
                2 -> Text("Подкасты (скоро)", modifier = Modifier.fillMaxSize().wrapContentSize())
                else -> SettingsScreen(player)
            }
        }
    }
}

@Composable
fun PlayerScreen(player: ExoPlayer) {
    var isPlaying by remember { mutableStateOf(false) }
    var trackTitle by remember { mutableStateOf("Прямой эфир") }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onMediaMetadataChanged(metadata: androidx.media3.common.MediaMetadata) {
                trackTitle = metadata.title?.toString() ?: "Калина Красная"
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "КАЛИНА КРАСНАЯ",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Музыка русской души", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(32.dp))

        Surface(
            modifier = Modifier.size(220.dp).clip(CircleShape),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🎸", style = MaterialTheme.typography.displayLarge)
            }
        }

        Spacer(Modifier.height(32.dp))
        Text("(•) Сейчас играет", color = MaterialTheme.colorScheme.primary)
        Text(
            trackTitle,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(Modifier.height(24.dp))
        FloatingActionButton(
            onClick = {
                if (player.isPlaying) player.pause() else player.play()
            },
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
fun ProgramsScreen() {
    val programs = listOf(
        "Дорогая передача" to "12:00–13:00",
        "Как здорово..." to "17:00–18:00",
        "проЧТЕНИЕ" to "17:00–18:00",
        "Скатертью дорога" to "17:00–18:00",
        "Кинопанорама" to "19:15"
    )

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Программа передач", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        programs.forEach { (name, time) ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, modifier = Modifier.weight(1f))
                    Text(time, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(player: ExoPlayer) {
    var sleepMinutes by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Настройки", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(24.dp))
        Text("Таймер сна")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { sleepMinutes = 15 }) { Text("15 мин") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { sleepMinutes = 30 }) { Text("30 мин") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { sleepMinutes = 60 }) { Text("60 мин") }
        }
        if (sleepMinutes > 0) {
            Spacer(Modifier.height(16.dp))
            Text("Таймер установлен на $sleepMinutes мин")
            LaunchedEffect(sleepMinutes) {
                delay(sleepMinutes * 60_000L)
                player.pause()
                sleepMinutes = 0
            }
        }
    }
}
