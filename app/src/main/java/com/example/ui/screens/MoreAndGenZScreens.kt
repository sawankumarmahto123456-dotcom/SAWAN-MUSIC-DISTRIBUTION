package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.repository.AppPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.SawanStrings
import com.example.ui.components.*
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.LocalSawanColors
import com.example.ui.theme.ThemeMode
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MoreScreen(
    user: UserAccountEntity,
    strings: SawanStrings,
    prefs: AppPreferences,
    onToggleDemoMode: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onSetSoundsEnabled: (Boolean) -> Unit,
    onSetAnimationsEnabled: (Boolean) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onUpdateProfile: (String, String, String, String, String, String, Int) -> Unit,
    onVerifyEmail: (String) -> Unit,
    onChangePassword: (String, String) -> Unit,
    onOpenSocialConnect: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenSawanAi: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit
) {
    val ext = LocalSawanColors.current
    var showProfileDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.navMore, style = MaterialTheme.typography.headlineMedium)
        }

        // Artist Banner & Profile Card
        item {
            val bannerGradients = listOf(
                listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED)),
                listOf(Color(0xFF0F766E), Color(0xFF2563EB)),
                listOf(Color(0xFFBE185D), Color(0xFF7C3AED))
            )
            val grad = bannerGradients[user.bannerGradientIndex % bannerGradients.size]
            GlassCard(contentPadding = PaddingValues(0.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(Brush.horizontalGradient(grad))
                )
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArtworkImage(user.avatarKey, user.artistName, modifier = Modifier.size(56.dp), cornerRadius = 28.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(user.artistName, style = MaterialTheme.typography.titleMedium)
                            StatusBadge(user.role)
                        }
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        Text(
                            if (user.emailVerified) "Verified Creator" else "Email unverified (Code: ${user.verificationCode})",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (user.emailVerified) ext.success else ext.warning
                        )
                    }
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                    }
                }
            }
        }

        // Admin Panel Entry (Strictly Role-Gated)
        if (user.role == "ADMIN") {
            item {
                GradientButton(
                    text = "Open Admin Command Panel",
                    onClick = onOpenAdminPanel,
                    modifier = Modifier.fillMaxWidth().testTag("open_admin_panel_btn"),
                    icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color.White) }
                )
            }
        }

        // Core Menu Links
        item {
            GlassCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                MoreRow("My Profile & Artist Banner", Icons.Default.Person) { showProfileDialog = true }
                MoreRow("Account Security & Verification", Icons.Default.Security) { showAccountDialog = true }
                MoreRow("Social Connect (OAuth)", Icons.Default.Share, onClick = onOpenSocialConnect)
                MoreRow("Payment Settings & Royalties", Icons.Default.AccountBalanceWallet, onClick = onOpenEarnings)
                MoreRow("Notifications", Icons.Default.Notifications, onClick = onOpenNotifications)
                MoreRow("SAWAN AI Assistant", Icons.Default.AutoAwesome, onClick = onOpenSawanAi)
                MoreRow("Achievements, Card & Wrapped", Icons.Default.EmojiEvents, onClick = onOpenAchievements)
                MoreRow("Help Center & Support", Icons.Default.SupportAgent, onClick = onOpenSupport)
            }
        }

        // Theme Studio & Gen Z Customization
        item {
            GlassCard {
                Text("Theme Studio & Preferences", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Text("Interface Mode", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { m ->
                        FilterChip(selected = prefs.themeMode == m, onClick = { onSetThemeMode(m) }, label = { Text(m.label) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Accent Palette", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                    items(AccentPreset.entries) { preset ->
                        val selected = prefs.accentPreset == preset
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(preset.primary, preset.secondary)))
                                .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else ext.cardBorder, CircleShape)
                                .clickable { onSetAccentPreset(preset) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Demo Mode (Sample Data)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = prefs.demoModeEnabled, onCheckedChange = onToggleDemoMode)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("UI Sound Effects", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = prefs.soundsEnabled, onCheckedChange = onSetSoundsEnabled)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Smooth Animations & Particles", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = prefs.animationsEnabled, onCheckedChange = onSetAnimationsEnabled)
                }
                Spacer(Modifier.height(6.dp))
                Text("Language / भाषा", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(selected = prefs.language == lang, onClick = { onSetLanguage(lang) }, label = { Text(lang.label) })
                    }
                }
            }
        }

        // Legal & About
        item {
            GlassCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                MoreRow("Privacy Policy", Icons.Default.PrivacyTip) { infoDialogTitle = "Privacy Policy" }
                MoreRow("Terms & Conditions", Icons.Default.Description) { infoDialogTitle = "Terms & Conditions" }
                MoreRow("About Sawan Music Distribution", Icons.Default.Info) { infoDialogTitle = "About Sawan Music" }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.danger),
                border = BorderStroke(1.dp, ext.danger.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.logout)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showProfileDialog) {
        var displayName by remember { mutableStateOf(user.displayName) }
        var artistName by remember { mutableStateOf(user.artistName) }
        var bio by remember { mutableStateOf(user.bio) }
        var country by remember { mutableStateOf(user.country) }
        var genre by remember { mutableStateOf(user.primaryGenre) }
        var bannerIdx by remember { mutableIntStateOf(user.bannerGradientIndex) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Edit Artist Profile & Banner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = artistName, onValueChange = { artistName = it }, label = { Text("Artist Name") }, singleLine = true)
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3)
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true)
                    OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Primary Genre") }, singleLine = true)
                    Text("Profile Banner Theme", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Sapphire", 1 to "Ocean", 2 to "Magenta").forEach { (idx, lbl) ->
                            FilterChip(selected = bannerIdx == idx, onClick = { bannerIdx = idx }, label = { Text(lbl) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(displayName, artistName, bio, country, genre, user.avatarKey, bannerIdx)
                    showProfileDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showProfileDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAccountDialog) {
        var verCode by remember { mutableStateOf("") }
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text("Account & Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!user.emailVerified) {
                        Text("Verify Email (Use code: ${user.verificationCode})", style = MaterialTheme.typography.bodySmall, color = ext.warning)
                        OutlinedTextField(value = verCode, onValueChange = { verCode = it }, label = { Text("6-Digit Verification Code") }, singleLine = true)
                        Button(onClick = { onVerifyEmail(verCode) }) { Text("Verify Email") }
                        HorizontalDivider()
                    } else {
                        Text("Email Verified ✓", style = MaterialTheme.typography.labelMedium, color = ext.success)
                    }
                    Text("Change Password", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(value = oldPass, onValueChange = { oldPass = it }, label = { Text("Current Password") }, singleLine = true)
                    OutlinedTextField(value = newPass, onValueChange = { newPass = it }, label = { Text("New Password") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPass.isNotBlank()) onChangePassword(oldPass, newPass)
                    showAccountDialog = false
                }) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showAccountDialog = false }) { Text("Close") } }
        )
    }

    infoDialogTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(title) },
            text = {
                Text(
                    when (title) {
                        "Privacy Policy" -> "Sawan Music Distribution keeps every creator's catalog, analytics, and royalty ledger isolated per account. Geographic listener analytics are strictly aggregated by country and city without exposing individual listeners."
                        "Terms & Conditions" -> "Artists retain 100% ownership of original master recordings submitted to Sawan Music Distribution. Demo Mode displays clearly labeled sample datasets for evaluation."
                        else -> "Sawan Music Distribution v2026.1 — Modern artist catalog, WAV/FLAC release manager, royalty reporting, and AI creator studio."
                    }
                )
            },
            confirmButton = { TextButton(onClick = { infoDialogTitle = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun MoreRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = LocalSawanColors.current.gradientStart, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = LocalSawanColors.current.textMuted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorFeaturesScreen(
    user: UserAccountEntity,
    releases: List<ReleaseEntity>,
    tracks: List<TrackEntity>,
    earnings: List<EarningRecordEntity>,
    achievements: List<AchievementEntity>,
    demoModeEnabled: Boolean,
    onBack: () -> Unit,
    onTriggerCelebration: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalSawanColors.current
    val totalStreams = tracks.sumOf { it.streams }
    val totalRev = earnings.sumOf { it.amountUsd }
    val topTrack = tracks.maxByOrNull { it.streams }
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Creator Card, Badges & Wrapped") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Shareable Creator Profile & Analytics Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(ext.gradientStart, ext.gradientEnd)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ArtworkImage(user.avatarKey, user.artistName, modifier = Modifier.size(62.dp), cornerRadius = 31.dp)
                            Column {
                                Text("SAWAN CREATOR PASS • 2026", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                Text(user.artistName, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("${user.primaryGenre} • ${user.country}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("RELEASES", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("${releases.size}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Column {
                                Text("STREAMS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text(formatCompact(totalStreams), style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Column {
                                Text("STREAK", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                                Text("${user.streakDays} Days", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = {
                                val summary = "SAWAN MUSIC 2026 — ${user.artistName}\nReleases: ${releases.size} | Streams: ${formatCompact(totalStreams)} | Revenue: ${fmt.format(totalRev)}${if (demoModeEnabled) " [DEMO SAMPLE]" else ""}"
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                }
                                context.startActivity(Intent.createChooser(send, "Share Creator Card"))
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share Creator & Analytics Card")
                        }
                    }
                }
            }

            // 2026 Music Wrapped
            item {
                GlassCard(borderColor = ext.gradientEnd.copy(alpha = 0.5f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("2026 Music Wrapped", style = MaterialTheme.typography.titleLarge)
                        if (demoModeEnabled) StatusBadge("DEMO")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Top Track: ${topTrack?.title ?: "No tracks yet"} (${formatCompact(topTrack?.streams ?: 0L)} streams)", style = MaterialTheme.typography.bodyMedium)
                    Text("Total Catalog Earnings: ${fmt.format(totalRev)}", style = MaterialTheme.typography.bodyMedium, color = ext.success)
                    Text("Active Studio Streak: ${user.streakDays} days", style = MaterialTheme.typography.bodyMedium, color = ext.warning)
                    Spacer(Modifier.height(10.dp))
                    GradientButton(text = "Celebrate Milestones", onClick = onTriggerCelebration, modifier = Modifier.fillMaxWidth())
                }
            }

            // Achievement Badges
            item { Text("Achievement Badges (${achievements.count { it.unlocked }}/${achievements.size})", style = MaterialTheme.typography.titleMedium) }
            items(achievements, key = { it.id }) { badge ->
                GlassCard(borderColor = if (badge.unlocked) ext.success.copy(alpha = 0.5f) else ext.cardBorder) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(
                            if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (badge.unlocked) ext.warning else ext.textMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.title, style = MaterialTheme.typography.titleSmall)
                            Text(badge.description, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        }
                        StatusBadge(if (badge.unlocked) "UNLOCKED" else "${badge.progress}/${badge.target}")
                    }
                }
            }
        }
    }
}
