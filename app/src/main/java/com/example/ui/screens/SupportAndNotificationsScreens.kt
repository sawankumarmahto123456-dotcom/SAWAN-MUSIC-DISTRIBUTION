package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationEntity
import com.example.data.local.SocialConnectionEntity
import com.example.data.local.SupportTicketEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalSawanColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    pushEnabled: Boolean,
    notifSoundsEnabled: Boolean,
    onBack: () -> Unit,
    onMarkRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit,
    onTogglePush: (Boolean) -> Unit,
    onToggleNotifSounds: (Boolean) -> Unit
) {
    val ext = LocalSawanColors.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    TextButton(onClick = onMarkAllRead) { Text("Mark All Read") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GlassCard {
                    Text("Notification Preferences", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Push Alerts (Releases & Payouts)", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = pushEnabled, onCheckedChange = onTogglePush)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Notification Sound Cue", style = MaterialTheme.typography.bodySmall)
                        Switch(checked = notifSoundsEnabled, onCheckedChange = onToggleNotifSounds)
                    }
                }
            }
            if (notifications.isEmpty()) {
                item {
                    GlassCard {
                        Text("All caught up!", style = MaterialTheme.typography.titleSmall)
                        Text("Release approvals, royalty reports, and announcements appear here.", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    }
                }
            } else {
                items(notifications, key = { it.id }) { n ->
                    GlassCard(
                        onClick = { onMarkRead(n.id) },
                        borderColor = if (!n.isRead) ext.gradientStart else ext.cardBorder
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(n.category)
                            if (!n.isRead) Text("NEW", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(n.title, style = MaterialTheme.typography.titleSmall)
                        Text(n.body, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportCenterScreen(
    tickets: List<SupportTicketEntity>,
    onBack: () -> Unit,
    onSubmitTicket: (String, String, String, String, () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val ext = LocalSawanColors.current
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Release Review") }
    var description by remember { mutableStateOf("") }
    var attachmentName by remember { mutableStateOf("") }
    var expandedFaq by remember { mutableStateOf<Int?>(null) }

    val faqs = remember {
        listOf(
            "What audio formats are accepted?" to "Sawan Music supports lossless 16-bit or 24-bit WAV and FLAC files (44.1kHz or higher).",
            "How long does release review take?" to "Local submissions enter IN REVIEW immediately. Live partner DSP delivery takes 2–5 business days once partner APIs are linked.",
            "What is the minimum payout threshold?" to "Standard payouts unlock at $50.00 USD via Bank Wire, SWIFT, or configured payout method.",
            "How do I enable Demo Mode?" to "Open Home or More → Studio Settings and toggle Demo Mode to preview sample analytics and royalties."
        )
    }

    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            attachmentName = runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) c.getString(idx) else null
                }
            }.getOrNull() ?: "attachment_file"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help & Support Center") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Frequently Asked Questions", style = MaterialTheme.typography.titleMedium) }
            items(faqs.indices.toList()) { idx ->
                val (q, a) = faqs[idx]
                GlassCard(onClick = { expandedFaq = if (expandedFaq == idx) null else idx }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(q, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Icon(if (expandedFaq == idx) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                    }
                    AnimatedVisibility(visible = expandedFaq == idx) {
                        Text(a, style = MaterialTheme.typography.bodySmall, color = ext.textMuted, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            item { Text("Submit Support Ticket / Report a Problem", style = MaterialTheme.typography.titleMedium) }
            item {
                GlassCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Release Review", "Royalties", "Technical", "Rights").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ticket_subject_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Describe your issue or request") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("ticket_desc_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { attachmentPicker.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (attachmentName.isBlank()) "Attach Screenshot / Document" else attachmentName)
                    }
                    Spacer(Modifier.height(10.dp))
                    GradientButton(
                        text = "Submit Ticket",
                        onClick = {
                            onSubmitTicket(subject, category, description, attachmentName) {
                                subject = ""
                                description = ""
                                attachmentName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("submit_ticket_btn")
                    )
                }
            }

            item { Text("My Support Tickets (${tickets.size})", style = MaterialTheme.typography.titleMedium) }
            items(tickets, key = { it.id }) { t ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${t.ticketCode} • ${t.category}", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                        StatusBadge(t.status)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(t.subject, style = MaterialTheme.typography.titleSmall)
                    Text(t.description, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    if (t.attachmentName.isNotBlank()) {
                        Text("Attachment: ${t.attachmentName}", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                    }
                    if (t.adminReply.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Support Reply: ${t.adminReply}", style = MaterialTheme.typography.bodySmall, color = ext.success)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialConnectScreen(
    connections: List<SocialConnectionEntity>,
    onBack: () -> Unit
) {
    val ext = LocalSawanColors.current
    var setupDialogPlatform by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Social Connect") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(borderColor = ext.gradientStart.copy(alpha = 0.4f)) {
                    Text("Official OAuth Integrations Only", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Sawan Music never asks for your social passwords. Connections below reflect live OAuth client status.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                }
            }
            items(connections, key = { it.id }) { conn ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                when (conn.platform) {
                                    "YOUTUBE" -> Icons.Default.SmartDisplay
                                    "INSTAGRAM" -> Icons.Default.PhotoCamera
                                    "FACEBOOK" -> Icons.Default.Public
                                    else -> Icons.Default.AccountCircle
                                },
                                contentDescription = conn.platform,
                                tint = ext.gradientStart,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(conn.platform, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (conn.connected) conn.accountName else "Not Connected",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textMuted
                                )
                            }
                        }
                        StatusBadge(if (conn.connected) "CONNECTED" else "UNAVAILABLE")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(conn.statusNote, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { setupDialogPlatform = conn.platform },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Configure ${conn.platform} OAuth")
                    }
                }
            }
        }
    }

    setupDialogPlatform?.let { plat ->
        AlertDialog(
            onDismissRequest = { setupDialogPlatform = null },
            title = { Text("$plat OAuth Setup") },
            text = {
                Text(
                    "To connect $plat securely without passwords, configure an official $plat OAuth Client ID in your cloud console / Secrets panel and enable Firebase/OAuth redirect URIs for this app package."
                )
            },
            confirmButton = {
                TextButton(onClick = { setupDialogPlatform = null }) { Text("Got It") }
            }
        )
    }
}
