package com.example.ui.screens

import android.content.Intent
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
import com.example.data.local.EarningRecordEntity
import com.example.data.local.PaymentTransactionEntity
import com.example.data.local.PayoutSettingsEntity
import com.example.ui.components.*
import com.example.ui.theme.LocalSawanColors
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsScreen(
    demoModeEnabled: Boolean,
    animationsEnabled: Boolean,
    earnings: List<EarningRecordEntity>,
    payments: List<PaymentTransactionEntity>,
    payoutSettings: PayoutSettingsEntity?,
    onBack: () -> Unit,
    onDisableDemo: () -> Unit,
    onSavePayoutSettings: (String, String, String, String, Double) -> Unit,
    onExportCsv: ((android.net.Uri) -> Unit) -> Unit,
    onExportPdf: ((android.net.Uri) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val ext = LocalSawanColors.current
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale.US) }

    val lifetimeUsd = remember(earnings) { earnings.sumOf { it.amountUsd } }
    val paidUsd = remember(payments) { payments.filter { it.status == "PAID" }.sumOf { it.amountUsd } }
    val pendingUsd = remember(earnings) { earnings.filter { it.status == "PENDING" }.sumOf { it.amountUsd } }
    val estimatedUsd = remember(earnings) { earnings.filter { it.status == "ESTIMATED" }.sumOf { it.amountUsd } }
    val availableBalance = (lifetimeUsd - paidUsd - pendingUsd - estimatedUsd).coerceAtLeast(0.0)
    val monthlyUsd = earnings.firstOrNull()?.amountUsd ?: 0.0

    var showPayoutEditor by remember { mutableStateOf(false) }
    var method by remember(payoutSettings) { mutableStateOf(payoutSettings?.method ?: "Bank Wire / SWIFT") }
    var holder by remember(payoutSettings) { mutableStateOf(payoutSettings?.accountHolder ?: "") }
    var accountMasked by remember(payoutSettings) { mutableStateOf(payoutSettings?.bankOrUpiMasked ?: "") }
    var routing by remember(payoutSettings) { mutableStateOf(payoutSettings?.routingOrIfsc ?: "") }
    var threshold by remember(payoutSettings) { mutableStateOf((payoutSettings?.minimumThresholdUsd ?: 50.0).toInt().toString()) }

    val chartBars = remember(earnings) {
        earnings.sortedBy { it.createdAt }.map { ChartPoint(it.monthLabel.take(3), it.amountUsd.toFloat()) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Earnings & Royalties") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (demoModeEnabled) {
                item { DemoModeBanner(onDisableDemo = onDisableDemo) }
            }

            // Summary Balance Cards
            item {
                GlassCard(borderColor = ext.gradientStart.copy(alpha = 0.5f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = ext.textMuted)
                            Text(fmt.format(availableBalance), style = MaterialTheme.typography.displaySmall, color = ext.success)
                        }
                        if (demoModeEnabled) StatusBadge("DEMO SAMPLE")
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Lifetime", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(fmt.format(lifetimeUsd), style = MaterialTheme.typography.titleSmall)
                        }
                        Column {
                            Text("Pending", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(fmt.format(pendingUsd), style = MaterialTheme.typography.titleSmall, color = ext.warning)
                        }
                        Column {
                            Text("Paid", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(fmt.format(paidUsd), style = MaterialTheme.typography.titleSmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Est. Revenue", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            Text(fmt.format(estimatedUsd), style = MaterialTheme.typography.titleSmall, color = ext.gradientStart)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Latest Month: ${fmt.format(monthlyUsd)} • Minimum Payout Threshold: ${fmt.format(payoutSettings?.minimumThresholdUsd ?: 50.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                }
            }

            // Export Royalty Statements (CSV & PDF)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onExportCsv { uri ->
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(share, "Export CSV Royalty Statement"))
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_csv_btn")
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV")
                    }
                    OutlinedButton(
                        onClick = {
                            onExportPdf { uri ->
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(share, "Export PDF Royalty Statement"))
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("export_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export PDF")
                    }
                }
            }

            // Animated Revenue Chart
            item {
                GlassCard {
                    Text("Monthly Revenue Chart (USD)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    AnimatedBarChart(bars = chartBars, animationsEnabled = animationsEnabled)
                }
            }

            // Payment Method & Bank Details
            item {
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Payment Method & Bank Details", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showPayoutEditor = !showPayoutEditor }) {
                            Text(if (showPayoutEditor) "Close" else "Edit")
                        }
                    }
                    Text(
                        "${payoutSettings?.method ?: "Bank Wire / SWIFT"} • ${payoutSettings?.bankOrUpiMasked ?: "Not configured"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                    if (showPayoutEditor) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = method, onValueChange = { method = it }, label = { Text("Payment Method") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = holder, onValueChange = { holder = it }, label = { Text("Account Holder Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = accountMasked, onValueChange = { accountMasked = it }, label = { Text("Bank Account / UPI / PayPal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = routing, onValueChange = { routing = it }, label = { Text("IFSC / SWIFT") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = threshold, onValueChange = { threshold = it }, label = { Text("Min Threshold $") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        GradientButton(
                            text = "Save Payout Settings",
                            onClick = {
                                onSavePayoutSettings(method, holder, accountMasked, routing, threshold.toDoubleOrNull() ?: 50.0)
                                showPayoutEditor = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Payment History
            item { Text("Payment History", style = MaterialTheme.typography.titleMedium) }
            if (payments.isEmpty()) {
                item {
                    GlassCard {
                        Text("No payouts processed yet", style = MaterialTheme.typography.titleSmall)
                        Text("Verified payouts will appear here once threshold is met.", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    }
                }
            } else {
                items(payments, key = { it.id }) { pay ->
                    GlassCard(contentPadding = PaddingValues(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("${pay.statementPeriod} • ${pay.method}", style = MaterialTheme.typography.titleSmall)
                                Text("${pay.referenceCode} • ${pay.accountSummary}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(fmt.format(pay.amountUsd), style = MaterialTheme.typography.titleSmall, color = ext.success)
                                StatusBadge(pay.status)
                            }
                        }
                    }
                }
            }

            // Royalty Statements Breakdown
            item { Text("Royalty Statements (${earnings.size})", style = MaterialTheme.typography.titleMedium) }
            items(earnings, key = { it.id }) { e ->
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${e.releaseTitle} (${e.platform})", style = MaterialTheme.typography.titleSmall)
                            Text("${e.monthLabel} • ${formatCompact(e.streams)} streams • ${e.downloads} DL", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(fmt.format(e.amountUsd), style = MaterialTheme.typography.titleSmall)
                            StatusBadge(e.status)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
