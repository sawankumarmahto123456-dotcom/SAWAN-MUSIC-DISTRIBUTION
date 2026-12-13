package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.EarningRecordEntity
import com.example.data.local.GeoStatEntity
import com.example.data.local.ReleaseEntity
import com.example.data.local.TrackEntity
import com.example.i18n.SawanStrings
import com.example.ui.components.*
import com.example.ui.theme.LocalSawanColors
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    strings: SawanStrings,
    demoModeEnabled: Boolean,
    animationsEnabled: Boolean,
    releases: List<ReleaseEntity>,
    tracks: List<TrackEntity>,
    earnings: List<EarningRecordEntity>,
    geoStats: List<GeoStatEntity>,
    onDisableDemo: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenFanMap: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenShareCard: () -> Unit,
    onPlayTrack: (TrackEntity) -> Unit
) {
    val ext = LocalSawanColors.current
    var granularity by remember { mutableStateOf("Monthly") }
    var inspectedTrack by remember { mutableStateOf<TrackEntity?>(null) }

    val totalStreams = remember(tracks) { tracks.sumOf { it.streams } }
    val totalDownloads = remember(tracks) { tracks.sumOf { it.downloads } }
    val totalRev = remember(earnings) { earnings.sumOf { it.amountUsd } }
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale.US) }

    val platformBars = remember(earnings) {
        earnings.groupBy { it.platform }
            .map { (plat, rows) -> ChartPoint(plat, rows.sumOf { it.streams }.toFloat()) }
            .sortedByDescending { it.value }
            .take(6)
    }

    val trendPoints = remember(earnings, granularity) {
        val sorted = earnings.sortedBy { it.createdAt }
        sorted.mapIndexed { idx, e ->
            val factor = when (granularity) {
                "Daily" -> 0.04f
                "Weekly" -> 0.25f
                else -> 1f
            }
            val label = when (granularity) {
                "Daily" -> "D${idx + 1}"
                "Weekly" -> "W${idx + 1}"
                else -> e.monthLabel.take(3)
            }
            ChartPoint(label, e.streams * factor)
        }
    }

    val topSongs = remember(tracks) { tracks.sortedByDescending { it.streams } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.navStatistics, style = MaterialTheme.typography.headlineMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalIconButton(onClick = onOpenFanMap, modifier = Modifier.testTag("stats_fan_map_btn")) {
                        Icon(Icons.Default.Public, contentDescription = "Fan Map")
                    }
                    FilledTonalIconButton(onClick = onOpenEarnings, modifier = Modifier.testTag("stats_earnings_btn")) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Earnings")
                    }
                    FilledTonalIconButton(onClick = onOpenShareCard) {
                        Icon(Icons.Default.Share, contentDescription = "Share Analytics Card")
                    }
                }
            }
        }

        if (demoModeEnabled) {
            item { DemoModeBanner(onDisableDemo = onDisableDemo) }
        }

        // Sub-navigation Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    AssistChip(onClick = onOpenEarnings, label = { Text("Earnings & Royalties") }, leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) })
                }
                item {
                    AssistChip(onClick = onOpenFanMap, label = { Text("Fan Location Map") }, leadingIcon = { Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp)) })
                }
                item {
                    AssistChip(onClick = onOpenWrapped, label = { Text("2026 Music Wrapped") }, leadingIcon = { Icon(Icons.Default.Celebration, contentDescription = null, modifier = Modifier.size(16.dp)) })
                }
            }
        }

        // Totals Card
        item {
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Streams", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                        Text(formatCompact(totalStreams), style = MaterialTheme.typography.headlineSmall)
                    }
                    Column {
                        Text("Downloads", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                        Text(formatCompact(totalDownloads), style = MaterialTheme.typography.headlineSmall)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Recorded Revenue", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                        Text(fmt.format(totalRev), style = MaterialTheme.typography.headlineSmall, color = ext.success)
                    }
                }
            }
        }

        // Daily / Weekly / Monthly Audience Growth Chart
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Audience & Stream Trend", style = MaterialTheme.typography.titleMedium)
                    if (demoModeEnabled) StatusBadge("DEMO")
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Daily", "Weekly", "Monthly").forEach { g ->
                        FilterChip(selected = granularity == g, onClick = { granularity = g }, label = { Text(g) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                AnimatedSparklineChart(points = trendPoints, animationsEnabled = animationsEnabled)
            }
        }

        // Platform-wise Performance Bar Chart
        item {
            GlassCard {
                Text("Platform-wise Performance", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("Streams distributed across DSPs", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                Spacer(Modifier.height(10.dp))
                AnimatedBarChart(bars = platformBars, animationsEnabled = animationsEnabled)
            }
        }

        // Album / Release Performance Summary
        item {
            Text("Release Performance (${releases.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (releases.isEmpty()) {
            item {
                GlassCard {
                    Text("No catalog analytics yet", style = MaterialTheme.typography.titleSmall)
                    Text("Submit a release or enable Demo Mode to inspect stream performance.", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                }
            }
        } else {
            items(releases.take(5), key = { it.releaseId }) { rel ->
                val relTracks = tracks.filter { it.releaseId == rel.releaseId }
                val relStreams = relTracks.sumOf { it.streams }
                val relRev = relTracks.sumOf { it.revenueUsd }
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ArtworkImage(rel.artworkKey, rel.title, modifier = Modifier.size(52.dp), cornerRadius = 10.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rel.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${relTracks.size} track(s) • ${rel.genre}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${formatCompact(relStreams)} streams", style = MaterialTheme.typography.labelMedium, color = ext.gradientStart)
                            Text(fmt.format(relRev), style = MaterialTheme.typography.labelSmall, color = ext.success)
                        }
                    }
                }
            }
        }

        // Top Performing Songs (Interactive Song Inspector)
        item {
            Text("Top Performing Songs (Tap to inspect)", style = MaterialTheme.typography.titleMedium)
        }
        items(topSongs, key = { it.id }) { track ->
            GlassCard(
                onClick = { inspectedTrack = track },
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = { onPlayTrack(track) }) {
                        Icon(Icons.Default.PlayCircle, contentDescription = "Play ${track.title}", tint = ext.gradientStart)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${track.artist} • ${track.audioFormat}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatCompact(track.streams), style = MaterialTheme.typography.labelLarge)
                        Text("${track.downloads} DL", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                    }
                }
            }
        }

        // Top Countries Quick Card
        if (geoStats.isNotEmpty()) {
            item {
                GlassCard(onClick = onOpenFanMap) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Top Audience Countries", style = MaterialTheme.typography.titleMedium)
                        Text("Open Map →", style = MaterialTheme.typography.labelMedium, color = ext.gradientStart)
                    }
                    Spacer(Modifier.height(8.dp))
                    geoStats.take(4).forEach { g ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${g.countryName} (${g.topCity})", style = MaterialTheme.typography.bodySmall)
                            Text("${formatCompact(g.listeners)} listeners", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Song Performance Inspector Sheet
    inspectedTrack?.let { t ->
        ModalBottomSheet(onDismissRequest = { inspectedTrack = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(t.title, style = MaterialTheme.typography.headlineSmall)
                Text("Artist: ${t.artist} • Format: ${t.audioFormat}", style = MaterialTheme.typography.bodyMedium, color = ext.textMuted)
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Streams", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(t.streams.toString(), style = MaterialTheme.typography.titleLarge)
                        }
                        Column {
                            Text("Downloads", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(t.downloads.toString(), style = MaterialTheme.typography.titleLarge)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Revenue", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(fmt.format(t.revenueUsd), style = MaterialTheme.typography.titleLarge, color = ext.success)
                        }
                    }
                }
                Text("Credits: Songwriter (${t.songwriter.ifBlank { "Artist" }}), Composer (${t.composer.ifBlank { "Artist" }}), Producer (${t.producer.ifBlank { "Artist" }})", style = MaterialTheme.typography.bodySmall)
                GradientButton(
                    text = "Play Track Preview",
                    onClick = { onPlayTrack(t); inspectedTrack = null },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
