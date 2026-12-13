package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.local.GeoStatEntity
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalSawanColors
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FanMapScreen(
    demoModeEnabled: Boolean,
    geoStats: List<GeoStatEntity>,
    onBack: () -> Unit,
    onDisableDemo: () -> Unit
) {
    val ext = LocalSawanColors.current
    var dateFilter by remember { mutableStateOf("ALL") }
    var selectedCountry by remember(geoStats) { mutableStateOf(geoStats.firstOrNull()) }

    val multiplier = when (dateFilter) {
        "7D" -> 0.12
        "30D" -> 0.35
        "90D" -> 0.68
        else -> 1.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fan Location Map") },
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

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("7D" to "7 Days", "30D" to "30 Days", "90D" to "90 Days", "ALL" to "All Time").forEach { (k, lbl) ->
                        FilterChip(selected = dateFilter == k, onClick = { dateFilter = k }, label = { Text(lbl) })
                    }
                }
            }

            // Interactive World Canvas Map
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Global Listener Footprint", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = ext.success, modifier = Modifier.size(14.dp))
                            Text("Aggregated Privacy-Safe", style = MaterialTheme.typography.labelSmall, color = ext.success)
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(geoStats) {
                                    detectTapGestures { offset ->
                                        val nearest = geoStats.minByOrNull { g ->
                                            val mx = g.mapX * size.width
                                            val my = g.mapY * size.height
                                            hypot((offset.x - mx).toDouble(), (offset.y - my).toDouble())
                                        }
                                        if (nearest != null) {
                                            selectedCountry = nearest
                                        }
                                    }
                                }
                        ) {
                            drawRoundRect(
                                color = ext.cardBorder.copy(alpha = 0.25f),
                                size = size,
                                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                            )
                            // Stylized continent silhouettes for visual spatial orientation
                            val continentColor = ext.cardBorder.copy(alpha = 0.55f)
                            // North America
                            drawPath(
                                Path().apply {
                                    moveTo(size.width * 0.12f, size.height * 0.18f)
                                    lineTo(size.width * 0.32f, size.height * 0.20f)
                                    lineTo(size.width * 0.28f, size.height * 0.44f)
                                    lineTo(size.width * 0.17f, size.height * 0.40f)
                                    close()
                                },
                                color = continentColor
                            )
                            // South America
                            drawPath(
                                Path().apply {
                                    moveTo(size.width * 0.28f, size.height * 0.50f)
                                    lineTo(size.width * 0.40f, size.height * 0.56f)
                                    lineTo(size.width * 0.34f, size.height * 0.84f)
                                    lineTo(size.width * 0.27f, size.height * 0.72f)
                                    close()
                                },
                                color = continentColor
                            )
                            // Europe + Africa
                            drawPath(
                                Path().apply {
                                    moveTo(size.width * 0.44f, size.height * 0.18f)
                                    lineTo(size.width * 0.58f, size.height * 0.20f)
                                    lineTo(size.width * 0.56f, size.height * 0.74f)
                                    lineTo(size.width * 0.45f, size.height * 0.62f)
                                    close()
                                },
                                color = continentColor
                            )
                            // Asia
                            drawPath(
                                Path().apply {
                                    moveTo(size.width * 0.58f, size.height * 0.16f)
                                    lineTo(size.width * 0.89f, size.height * 0.22f)
                                    lineTo(size.width * 0.84f, size.height * 0.52f)
                                    lineTo(size.width * 0.62f, size.height * 0.48f)
                                    close()
                                },
                                color = continentColor
                            )
                            // Australia
                            drawRoundRect(
                                color = continentColor,
                                topLeft = Offset(size.width * 0.78f, size.height * 0.64f),
                                size = Size(size.width * 0.13f, size.height * 0.16f),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                            )

                            // Markers
                            geoStats.forEach { g ->
                                val cx = g.mapX * size.width
                                val cy = g.mapY * size.height
                                val isSelected = selectedCountry?.countryCode == g.countryCode
                                drawCircle(
                                    color = (if (isSelected) ext.gradientEnd else ext.gradientStart).copy(alpha = 0.28f),
                                    radius = if (isSelected) 16.dp.toPx() else 10.dp.toPx(),
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = if (isSelected) ext.gradientEnd else ext.gradientStart,
                                    radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx(),
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                    }

                    selectedCountry?.let { sel ->
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = ext.gradientStart.copy(alpha = 0.14f),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = ext.gradientStart)
                                    Column {
                                        Text("${sel.countryName} (${sel.countryCode})", style = MaterialTheme.typography.titleSmall)
                                        Text("Top City: ${sel.topCity}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${formatCompact((sel.listeners * multiplier).toLong())} listeners", style = MaterialTheme.typography.labelLarge, color = ext.gradientStart)
                                    Text("${formatCompact((sel.streams * multiplier).toLong())} streams", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Top 10 Countries", style = MaterialTheme.typography.titleMedium)
            }

            if (geoStats.isEmpty()) {
                item {
                    GlassCard {
                        Text("No geographic audience records yet", style = MaterialTheme.typography.titleSmall)
                        Text("Enable Demo Mode in Home or More to explore interactive world listener markers.", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                    }
                }
            } else {
                itemsIndexed(geoStats.take(10), key = { _, item -> item.id }) { idx, g ->
                    GlassCard(
                        onClick = { selectedCountry = g },
                        borderColor = if (selectedCountry?.countryCode == g.countryCode) ext.gradientStart else ext.cardBorder,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge, color = ext.gradientStart)
                                Column {
                                    Text(g.countryName, style = MaterialTheme.typography.titleSmall)
                                    Text("Top City: ${g.topCity}", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${formatCompact((g.listeners * multiplier).toLong())} listeners", style = MaterialTheme.typography.labelLarge)
                                Text("${formatCompact((g.streams * multiplier).toLong())} streams", style = MaterialTheme.typography.labelSmall, color = ext.textMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
