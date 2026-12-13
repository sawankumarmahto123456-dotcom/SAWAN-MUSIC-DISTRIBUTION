package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ReleaseEntity
import com.example.data.local.TrackEntity
import com.example.i18n.SawanStrings
import com.example.ui.components.ArtworkImage
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalSawanColors

private enum class DiscographySort(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    TITLE_AZ("Title A-Z")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscographyScreen(
    strings: SawanStrings,
    demoModeEnabled: Boolean,
    releases: List<ReleaseEntity>,
    tracks: List<TrackEntity>,
    onDisableDemo: () -> Unit,
    onPlayTrackList: (ReleaseEntity, List<TrackEntity>, Int) -> Unit,
    onGoUpload: () -> Unit
) {
    val ext = LocalSawanColors.current
    val tabs = listOf("APPROVED" to strings.approved, "IN_REVIEW" to strings.inReview, "REMOVED" to strings.removed)
    var selectedTab by remember { mutableStateOf("APPROVED") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("All") }
    var selectedYear by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf(DiscographySort.NEWEST) }
    var isGridView by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(0) }
    var inspectedRelease by remember { mutableStateOf<ReleaseEntity?>(null) }

    val availableGenres = remember(releases) { listOf("All") + releases.map { it.genre }.distinct().sorted() }
    val availableYears = remember(releases) { listOf("All") + releases.map { it.releaseDate.take(4) }.distinct().sortedDescending() }

    val filtered = remember(releases, selectedTab, searchQuery, selectedGenre, selectedYear, sortBy) {
        releases.filter { rel ->
            rel.status == selectedTab &&
                (searchQuery.isBlank() ||
                    rel.title.contains(searchQuery, true) ||
                    rel.primaryArtist.contains(searchQuery, true) ||
                    rel.releaseId.contains(searchQuery, true)) &&
                (selectedGenre == "All" || rel.genre == selectedGenre) &&
                (selectedYear == "All" || rel.releaseDate.startsWith(selectedYear))
        }.let { list ->
            when (sortBy) {
                DiscographySort.NEWEST -> list.sortedByDescending { it.createdAt }
                DiscographySort.OLDEST -> list.sortedBy { it.createdAt }
                DiscographySort.TITLE_AZ -> list.sortedBy { it.title.lowercase() }
            }
        }
    }

    val pageSize = 6
    val totalPages = ((filtered.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = currentPage.coerceIn(0, totalPages - 1)
    val pageItems = remember(filtered, safePage) {
        filtered.drop(safePage * pageSize).take(pageSize)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.navDiscography, style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { isGridView = !isGridView }, modifier = Modifier.testTag("discography_view_toggle")) {
                    Icon(
                        if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                        contentDescription = "Toggle Grid/List"
                    )
                }
                IconButton(onClick = onGoUpload) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = "New Release")
                }
            }
        }

        if (demoModeEnabled) {
            Spacer(Modifier.height(8.dp))
            DemoModeBanner(onDisableDemo = onDisableDemo)
        }

        Spacer(Modifier.height(10.dp))

        // 3 Main Tabs: APPROVED / IN REVIEW / REMOVED
        TabRow(
            selectedTabIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0),
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            tabs.forEach { (key, label) ->
                val count = releases.count { it.status == key }
                Tab(
                    selected = selectedTab == key,
                    onClick = { selectedTab = key; currentPage = 0 },
                    text = {
                        Text("$label ($count)", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
                    }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it; currentPage = 0 },
            placeholder = { Text("Search title, artist, or Release ID...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("discography_search_input")
        )

        Spacer(Modifier.height(8.dp))

        // Filters & Sort Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(DiscographySort.entries) { s ->
                FilterChip(
                    selected = sortBy == s,
                    onClick = { sortBy = s },
                    label = { Text(s.label) }
                )
            }
            items(availableGenres) { g ->
                FilterChip(
                    selected = selectedGenre == g,
                    onClick = { selectedGenre = g; currentPage = 0 },
                    label = { Text(if (g == "All") "All Genres" else g) }
                )
            }
            items(availableYears) { y ->
                FilterChip(
                    selected = selectedYear == y,
                    onClick = { selectedYear = y; currentPage = 0 },
                    label = { Text(if (y == "All") "All Dates" else y) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (pageItems.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No releases in ${selectedTab.replace("_", " ")}", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Upload a new release or adjust your search and genre filters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = onGoUpload) { Text("Create New Release") }
                }
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(pageItems, key = { it.releaseId }) { rel ->
                    ReleaseGridCard(
                        release = rel,
                        strings = strings,
                        onOpenDetails = { inspectedRelease = rel }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(pageItems, key = { it.releaseId }) { rel ->
                    ReleaseListCard(
                        release = rel,
                        strings = strings,
                        onOpenDetails = { inspectedRelease = rel }
                    )
                }
            }
        }

        // Pagination Controls
        if (filtered.size > pageSize) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = { if (safePage > 0) currentPage = safePage - 1 }, enabled = safePage > 0) {
                    Text("Prev")
                }
                Text("Page ${safePage + 1} of $totalPages", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = { if (safePage < totalPages - 1) currentPage = safePage + 1 }, enabled = safePage < totalPages - 1) {
                    Text("Next")
                }
            }
        }
    }

    // Complete Release Detail Modal
    inspectedRelease?.let { rel ->
        val relTracks = remember(tracks, rel.releaseId) { tracks.filter { it.releaseId == rel.releaseId } }
        ModalBottomSheet(
            onDismissRequest = { inspectedRelease = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkImage(rel.artworkKey, rel.title, modifier = Modifier.size(84.dp), cornerRadius = 14.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(rel.status)
                                if (rel.isDemoData) StatusBadge("DEMO")
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(rel.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                buildString {
                                    append(rel.primaryArtist)
                                    if (rel.featuredArtists.isNotBlank()) append(" feat. ${rel.featuredArtists}")
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textMuted
                            )
                            Text("ID: ${rel.releaseId}", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                        }
                    }
                }
                item {
                    GlassCard(contentPadding = PaddingValues(12.dp)) {
                        Text("Metadata & Rights", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        DetailLine("Type / Genre", "${rel.releaseType} • ${rel.genre} / ${rel.subgenre}")
                        DetailLine("Language", rel.language)
                        DetailLine("Release Date", "${rel.releaseDate} (Orig: ${rel.originalReleaseDate})")
                        DetailLine("Copyright", rel.copyrightInfo)
                        DetailLine("Recording", rel.recordingInfo)
                        DetailLine("Content Flags", "${if (rel.explicitContent) "Explicit" else "Clean"} • ${if (rel.instrumental) "Instrumental" else "Vocal"}")
                        DetailLine("Target Stores", rel.selectedPlatforms)
                        if (rel.reviewNotes.isNotBlank()) {
                            DetailLine("Status Notes", rel.reviewNotes)
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tracks (${relTracks.size})", style = MaterialTheme.typography.titleMedium)
                        if (relTracks.isNotEmpty()) {
                            FilledTonalButton(onClick = { onPlayTrackList(rel, relTracks, 0) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play All")
                            }
                        }
                    }
                }
                items(relTracks.indices.toList()) { idx ->
                    val t = relTracks[idx]
                    GlassCard(
                        contentPadding = PaddingValues(12.dp),
                        onClick = { onPlayTrackList(rel, relTracks, idx) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.PlayCircle, contentDescription = "Play track", tint = ext.gradientStart)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${t.trackNumber}. ${t.title}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${t.audioFormat} • Producer: ${t.producer.ifBlank { "Artist" }} • Composer: ${t.composer.ifBlank { "Artist" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textMuted
                                )
                            }
                            Text(formatCompact(t.streams), style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseListCard(
    release: ReleaseEntity,
    strings: SawanStrings,
    onOpenDetails: () -> Unit
) {
    val ext = LocalSawanColors.current
    GlassCard(onClick = onOpenDetails) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ArtworkImage(release.artworkKey, release.title, modifier = Modifier.size(72.dp), cornerRadius = 12.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(release.status)
                    if (release.isDemoData) StatusBadge("DEMO")
                }
                Spacer(Modifier.height(4.dp))
                Text(release.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${release.primaryArtist} • ${release.releaseDate}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted, maxLines = 1)
                Text("ID: ${release.releaseId}", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                Text(
                    "Stores: ${release.selectedPlatforms}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(onClick = onOpenDetails, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                Text(strings.viewDetails, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun ReleaseGridCard(
    release: ReleaseEntity,
    strings: SawanStrings,
    onOpenDetails: () -> Unit
) {
    val ext = LocalSawanColors.current
    GlassCard(onClick = onOpenDetails, contentPadding = PaddingValues(12.dp)) {
        ArtworkImage(release.artworkKey, release.title, modifier = Modifier.fillMaxWidth().height(120.dp), cornerRadius = 12.dp)
        Spacer(Modifier.height(8.dp))
        Text(release.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(release.primaryArtist, style = MaterialTheme.typography.bodySmall, color = ext.textMuted, maxLines = 1)
        Text(release.releaseId, style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            StatusBadge(release.status)
            TextButton(onClick = onOpenDetails, contentPadding = PaddingValues(horizontal = 6.dp)) {
                Text("Details", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    val ext = LocalSawanColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
