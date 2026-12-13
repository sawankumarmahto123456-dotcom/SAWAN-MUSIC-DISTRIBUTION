package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.*
import com.example.i18n.SawanStrings
import com.example.ui.components.*
import com.example.ui.theme.LocalSawanColors
import java.text.NumberFormat
import java.util.Locale

private val TIME_PERIODS = listOf("7 Days", "30 Days", "90 Days", "6 Months", "1 Year", "All Time")

@Composable
fun HomeScreen(
    user: UserAccountEntity,
    strings: SawanStrings,
    demoModeEnabled: Boolean,
    animationsEnabled: Boolean,
    releases: List<ReleaseEntity>,
    tracks: List<TrackEntity>,
    earnings: List<EarningRecordEntity>,
    notifications: List<NotificationEntity>,
    announcements: List<AnnouncementEntity>,
    onQuickUpload: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSawanAi: () -> Unit,
    onOpenFanMap: () -> Unit,
    onOpenDiscography: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenCreatorCard: () -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onPlayRelease: (ReleaseEntity) -> Unit
) {
    val ext = LocalSawanColors.current
    var selectedPeriod by remember { mutableStateOf("All Time") }

    val totalStreams = remember(tracks) { tracks.sumOf { it.streams } }
    val totalDownloads = remember(tracks) { tracks.sumOf { it.downloads } }
    val totalEarningsUsd = remember(earnings) { earnings.sumOf { it.amountUsd } }
    val pendingUsd = remember(earnings) { earnings.filter { it.status == "PENDING" || it.status == "ESTIMATED" }.sumOf { it.amountUsd } }
    val monthlyUsd = remember(earnings) { earnings.firstOrNull()?.amountUsd ?: 0.0 }
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    // Real chart series derived strictly from stored earning/track records filtered by selectedPeriod
    val chartPoints = remember(earnings, selectedPeriod) {
        val sorted = earnings.sortedBy { it.createdAt }
        val limit = when (selectedPeriod) {
            "7 Days" -> 2
            "30 Days" -> 3
            "90 Days" -> 4
            "6 Months" -> 6
            "1 Year" -> 12
            else -> sorted.size
        }
        sorted.takeLast(limit).map { ChartPoint(it.monthLabel.take(6), it.streams.toFloat()) }
    }

    val currencyFmt = remember { NumberFormat.getCurrencyInstance(Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ArtworkImage(
                        artworkKey = user.avatarKey,
                        contentDescription = user.artistName,
                        modifier = Modifier.size(48.dp),
                        cornerRadius = 24.dp
                    )
                    Column {
                        Text(
                            text = "${strings.welcomeBack},",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textMuted
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = user.artistName,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (user.emailVerified) {
                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = ext.gradientStart, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Streak chip
                    Surface(
                        color = ext.warning.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = ext.warning, modifier = Modifier.size(15.dp))
                            Text("${user.streakDays}d", style = MaterialTheme.typography.labelSmall, color = ext.warning)
                        }
                    }
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge { Text(unreadCount.toString()) }
                            }
                        }
                    ) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_btn")
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                        }
                    }
                }
            }
        }

        // Demo Mode Banner or Switch
        item {
            if (demoModeEnabled) {
                DemoModeBanner(onDisableDemo = { onToggleDemoMode(false) })
            } else if (releases.isEmpty()) {
                GlassCard(borderColor = ext.gradientStart.copy(alpha = 0.4f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ext.gradientStart)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Your studio ledger is ready", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Submit a real release or enable Demo Mode to inspect sample analytics.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted
                            )
                        }
                        OutlinedButton(onClick = { onToggleDemoMode(true) }) {
                            Text("Demo Mode")
                        }
                    }
                }
            }
        }

        // Studio Hero Card with Quick Upload CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_studio),
                    contentDescription = "Studio Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE6060C24), Color(0x99060C24))
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (demoModeEnabled) "SAWAN STUDIO • DEMO PREVIEW" else "SAWAN STUDIO • LIVE LOCAL LEDGER",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.gradientStart
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Distribute Masters & Track Real Royalties",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientButton(
                            text = strings.quickUpload,
                            onClick = onQuickUpload,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_quick_upload_btn"),
                            icon = { Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        )
                        OutlinedButton(
                            onClick = onOpenCreatorCard,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Card")
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item { QuickActionPill("Earnings", Icons.Default.AccountBalanceWallet, onOpenEarnings) }
                item { QuickActionPill("SAWAN AI", Icons.Default.AutoAwesome, onOpenSawanAi) }
                item { QuickActionPill("Fan Map", Icons.Default.Public, onOpenFanMap) }
                item { QuickActionPill("2026 Wrapped", Icons.Default.Celebration, onOpenWrapped) }
                item { QuickActionPill("Stats", Icons.AutoMirrored.Filled.TrendingUp, onOpenStats) }
            }
        }

        // Animated KPI Grid (2 rows of cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = strings.totalReleases,
                        valueInt = releases.size,
                        formatter = { it.toString() },
                        icon = Icons.Default.Album,
                        animationsEnabled = animationsEnabled,
                        isDemo = demoModeEnabled && releases.any { it.isDemoData },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = strings.totalTracks,
                        valueInt = tracks.size,
                        formatter = { it.toString() },
                        icon = Icons.Default.LibraryMusic,
                        animationsEnabled = animationsEnabled,
                        isDemo = demoModeEnabled && tracks.any { it.isDemoData },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = strings.totalStreams,
                        valueInt = totalStreams.toInt().coerceAtMost(Int.MAX_VALUE),
                        formatter = { formatCompact(it.toLong()) },
                        icon = Icons.Default.GraphicEq,
                        animationsEnabled = animationsEnabled,
                        isDemo = demoModeEnabled && tracks.any { it.isDemoData },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = strings.totalDownloads,
                        valueInt = totalDownloads.toInt(),
                        formatter = { formatCompact(it.toLong()) },
                        icon = Icons.Default.Download,
                        animationsEnabled = animationsEnabled,
                        isDemo = demoModeEnabled && tracks.any { it.isDemoData },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiStatCard(
                        title = strings.totalEarnings,
                        valueInt = (totalEarningsUsd * 100).toInt(),
                        formatter = { currencyFmt.format(it / 100.0) },
                        icon = Icons.Default.Payments,
                        animationsEnabled = animationsEnabled,
                        isDemo = demoModeEnabled && earnings.any { it.isDemoData },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "${strings.pendingEarnings} / ${strings.monthlyEarnings}",
                        valueInt = (pendingUsd * 100).toInt(),
                        formatter = { "${currencyFmt.format(it / 100.0)} / ${currencyFmt.format(monthlyUsd)}" },
                        icon = Icons.Default.Schedule,
                        animationsEnabled = animationsEnabled,
                        isDemo = demoModeEnabled && earnings.any { it.isDemoData },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Interactive Streaming Chart with Selectable Time Periods
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Streaming Velocity", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (demoModeEnabled) "Demo sample ledger ($selectedPeriod)" else "Verified local records ($selectedPeriod)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.textMuted
                        )
                    }
                    if (demoModeEnabled) StatusBadge("DEMO SAMPLE")
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TIME_PERIODS) { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                AnimatedSparklineChart(
                    points = chartPoints,
                    animationsEnabled = animationsEnabled
                )
            }
        }

        // Upcoming Release Countdown (Gen Z Feature)
        val upcoming = releases.firstOrNull { it.status == "IN_REVIEW" }
        if (upcoming != null) {
            item {
                GlassCard(borderColor = ext.gradientEnd.copy(alpha = 0.5f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ArtworkImage(upcoming.artworkKey, upcoming.title, modifier = Modifier.size(54.dp), cornerRadius = 12.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("RELEASE COUNTDOWN", style = MaterialTheme.typography.labelSmall, color = ext.gradientEnd)
                            Text(upcoming.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Target Date: ${upcoming.releaseDate} • ${upcoming.releaseId}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        }
                        StatusBadge("IN REVIEW")
                    }
                }
            }
        }

        // Distribution Status Summary
        item {
            val approvedCount = releases.count { it.status == "APPROVED" }
            val reviewCount = releases.count { it.status == "IN_REVIEW" }
            val removedCount = releases.count { it.status == "REMOVED" }
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Distribution Status", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onOpenDiscography) { Text("Discography") }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatusMiniMetric("Approved", approvedCount, ext.success)
                    StatusMiniMetric("In Review", reviewCount, ext.warning)
                    StatusMiniMetric("Removed", removedCount, ext.danger)
                }
            }
        }

        // Latest Releases Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.latestReleases, style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onOpenDiscography) { Text("See All") }
            }
        }
        if (releases.isEmpty()) {
            item {
                GlassCard {
                    Text("No releases yet", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text("Tap Quick Upload above to submit your first WAV/FLAC release.", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(releases.take(6), key = { it.releaseId }) { rel ->
                        GlassCard(
                            modifier = Modifier.width(196.dp),
                            onClick = { onPlayRelease(rel) },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Box {
                                ArtworkImage(
                                    artworkKey = rel.artworkKey,
                                    contentDescription = rel.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(132.dp),
                                    cornerRadius = 12.dp
                                )
                                IconButton(
                                    onClick = { onPlayRelease(rel) },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(6.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.65f))
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(rel.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${rel.releaseType} • ${rel.releaseDate}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted, maxLines = 1)
                            Spacer(Modifier.height(6.dp))
                            StatusBadge(rel.status)
                        }
                    }
                }
            }
        }

        // Recent Activity & Announcements
        item {
            Text(strings.recentActivity, style = MaterialTheme.typography.titleMedium)
        }
        items(notifications.take(4), key = { it.id }) { notif ->
            GlassCard(contentPadding = PaddingValues(12.dp), onClick = onOpenNotifications) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = ext.gradientStart, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(notif.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(notif.body, style = MaterialTheme.typography.bodySmall, color = ext.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (announcements.isNotEmpty()) {
            item {
                val ann = announcements.first()
                GlassCard(borderColor = ext.gradientStart.copy(alpha = 0.35f)) {
                    Text("PLATFORM ANNOUNCEMENT", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                    Spacer(Modifier.height(4.dp))
                    Text(ann.title, style = MaterialTheme.typography.titleSmall)
                    Text(ann.message, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickActionPill(label: String, icon: ImageVector, onClick: () -> Unit) {
    val ext = LocalSawanColors.current
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = ext.gradientStart, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    valueInt: Int,
    formatter: (Int) -> String,
    icon: ImageVector,
    animationsEnabled: Boolean,
    isDemo: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalSawanColors.current
    GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = ext.gradientStart, modifier = Modifier.size(20.dp))
            if (isDemo) {
                Text("DEMO", style = MaterialTheme.typography.labelSmall, color = ext.warning)
            }
        }
        Spacer(Modifier.height(8.dp))
        AnimatedCounterText(
            targetValue = valueInt,
            animationsEnabled = animationsEnabled,
            formatter = formatter,
            style = MaterialTheme.typography.titleLarge
        )
        Text(title, style = MaterialTheme.typography.bodySmall, color = ext.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StatusMiniMetric(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

fun formatCompact(value: Long): String {
    return when {
        value >= 1_000_000 -> "%.1fM".format(value / 1_000_000.0)
        value >= 1_000 -> "%.1fK".format(value / 1_000.0)
        else -> value.toString()
    }
}
