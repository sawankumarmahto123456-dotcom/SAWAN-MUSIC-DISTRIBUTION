package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlayerState
import com.example.ui.theme.LocalSawanColors

@Composable
fun MiniMusicPlayerBar(
    playerState: PlayerState,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val ext = LocalSawanColors.current
    val progress = if (track.durationSeconds > 0) {
        (playerState.positionSeconds.toFloat() / track.durationSeconds).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onExpand() }
            .testTag("mini_player_bar"),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArtworkImage(
                    artworkKey = track.artworkKey,
                    contentDescription = track.title,
                    modifier = Modifier.size(42.dp),
                    cornerRadius = 10.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} • ${formatTime(playerState.positionSeconds)} / ${formatTime(track.durationSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlay, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pause" else "Play"
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next Track")
                }
                IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Close, contentDescription = "Close Player")
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = ext.gradientStart,
                trackColor = ext.cardBorder
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenPlayerModal(
    playerState: PlayerState,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSelectQueueIndex: (Int) -> Unit
) {
    val track = playerState.currentTrack ?: return
    val ext = LocalSawanColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NOW PLAYING — ${track.releaseTitle.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = ext.gradientStart
            )
            Spacer(Modifier.height(16.dp))
            ArtworkImage(
                artworkKey = track.artworkKey,
                contentDescription = track.title,
                modifier = Modifier
                    .size(220.dp)
                    .border(2.dp, ext.gradientStart.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                cornerRadius = 24.dp
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = track.title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            playerState.statusMessage?.let { msg ->
                Spacer(Modifier.height(4.dp))
                Text(msg, style = MaterialTheme.typography.labelSmall, color = ext.warning)
            }
            Spacer(Modifier.height(16.dp))
            Slider(
                value = playerState.positionSeconds.toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..track.durationSeconds.coerceAtLeast(1).toFloat()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTime(playerState.positionSeconds), style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                Text(formatTime(track.durationSeconds), style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                IconButton(onClick = onPrev, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(32.dp))
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ext.gradientStart, ext.gradientEnd)))
                        .clickable { onTogglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Volume", tint = ext.textMuted)
                Slider(
                    value = playerState.volume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f)
                )
            }
            if (playerState.queue.size > 1) {
                Spacer(Modifier.height(8.dp))
                Text("Up Next (${playerState.queue.size} tracks)", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                Spacer(Modifier.height(6.dp))
                playerState.queue.take(4).forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectQueueIndex(idx) }
                            .padding(vertical = 6.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${idx + 1}. ${item.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (idx == playerState.currentIndex) ext.gradientStart else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(formatTime(item.durationSeconds), style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
