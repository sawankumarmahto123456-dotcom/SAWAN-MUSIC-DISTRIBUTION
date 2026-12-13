package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalSawanColors
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    currentUser: UserAccountEntity,
    users: List<UserAccountEntity>,
    releases: List<ReleaseEntity>,
    tickets: List<SupportTicketEntity>,
    payments: List<PaymentTransactionEntity>,
    platforms: List<PlatformConfigEntity>,
    onBack: () -> Unit,
    onUpdateReleaseStatus: (String, String, String) -> Unit,
    onReplyTicket: (Long, String, String) -> Unit,
    onTogglePlatform: (String, Boolean) -> Unit,
    onPostAnnouncement: (String, String) -> Unit,
    onUpdatePaymentStatus: (Long, String) -> Unit
) {
    val ext = LocalSawanColors.current
    if (currentUser.role != "ADMIN") {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Restricted Access") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
                )
            }
        ) { p ->
            Box(Modifier.fillMaxSize().padding(p).padding(20.dp), contentAlignment = Alignment.Center) {
                GlassCard {
                    Text("Admin Role Required", style = MaterialTheme.typography.titleLarge, color = ext.danger)
                    Text("Normal artist accounts cannot access administrator moderation tools.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Releases", "Tickets", "Users", "Ops")
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale.US) }

    val pendingCount = releases.count { it.status == "IN_REVIEW" }
    val approvedCount = releases.count { it.status == "APPROVED" }
    val removedCount = releases.count { it.status == "REMOVED" }

    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = ext.gradientStart)
                        Text("Admin Command")
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Admin KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminMiniStat("Users", users.size, Modifier.weight(1f))
                AdminMiniStat("Releases", releases.size, Modifier.weight(1f))
                AdminMiniStat("Pending", pendingCount, Modifier.weight(1f))
                AdminMiniStat("Approved", approvedCount, Modifier.weight(1f))
                AdminMiniStat("Removed", removedCount, Modifier.weight(1f))
            }

            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, lbl ->
                    Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(lbl) })
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        items(releases, key = { it.releaseId }) { rel ->
                            var note by remember(rel.releaseId) { mutableStateOf(rel.reviewNotes) }
                            GlassCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rel.title} (${rel.releaseId})", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    StatusBadge(rel.status)
                                }
                                Text("Artist: ${rel.primaryArtist} • ${rel.genre}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = note,
                                    onValueChange = { note = it },
                                    label = { Text("Moderator Note") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onUpdateReleaseStatus(rel.releaseId, "APPROVED", note.ifBlank { "Approved by Admin" }) },
                                        modifier = Modifier.weight(1f).testTag("admin_approve_${rel.releaseId}")
                                    ) { Text("Approve") }
                                    OutlinedButton(
                                        onClick = { onUpdateReleaseStatus(rel.releaseId, "REMOVED", note.ifBlank { "Rejected / Removed by Admin" }) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Reject") }
                                }
                            }
                        }
                    }

                    1 -> {
                        items(tickets, key = { it.id }) { t ->
                            var reply by remember(t.id) { mutableStateOf(t.adminReply) }
                            GlassCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${t.ticketCode} • ${t.category}", style = MaterialTheme.typography.labelSmall, color = ext.gradientStart)
                                    StatusBadge(t.status)
                                }
                                Text(t.subject, style = MaterialTheme.typography.titleSmall)
                                Text(t.description, style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Admin Reply") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onReplyTicket(t.id, "IN_PROGRESS", reply) }, modifier = Modifier.weight(1f)) { Text("In Progress") }
                                    Button(onClick = { onReplyTicket(t.id, "RESOLVED", reply) }, modifier = Modifier.weight(1f)) { Text("Resolve") }
                                }
                            }
                        }
                    }

                    2 -> {
                        items(users, key = { it.uid }) { u ->
                            GlassCard {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("${u.artistName} (${u.displayName})", style = MaterialTheme.typography.titleSmall)
                                        Text("${u.email} • ${u.country}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                    }
                                    StatusBadge(u.role)
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            GlassCard {
                                Text("Publish Global Announcement", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                GradientButton(
                                    text = "Publish Announcement",
                                    onClick = { onPostAnnouncement(annTitle, annBody); annTitle = ""; annBody = "" },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        item { Text("Platform Store Management", style = MaterialTheme.typography.titleMedium) }
                        items(platforms, key = { it.id }) { p ->
                            GlassCard(contentPadding = PaddingValues(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall)
                                        Text(p.apiStatus, style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                    }
                                    Switch(checked = p.enabledByAdmin, onCheckedChange = { onTogglePlatform(p.id, it) })
                                }
                            }
                        }
                        item { Text("Payment Records (${payments.size})", style = MaterialTheme.typography.titleMedium) }
                        items(payments, key = { it.id }) { pay ->
                            GlassCard(contentPadding = PaddingValues(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("${pay.referenceCode} • ${fmt.format(pay.amountUsd)}", style = MaterialTheme.typography.titleSmall)
                                        Text("${pay.statementPeriod} • ${pay.accountSummary}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(pay.status)
                                        if (pay.status != "PAID") {
                                            TextButton(onClick = { onUpdatePaymentStatus(pay.id, "PAID") }) { Text("Mark Paid") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMiniStat(label: String, count: Int, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, contentPadding = PaddingValues(8.dp)) {
        Text(count.toString(), style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalSawanColors.current.textMuted)
    }
}
