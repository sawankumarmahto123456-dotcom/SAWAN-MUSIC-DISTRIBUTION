package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.LocalSawanColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalSawanColors.current
    val shape = RoundedCornerShape(20.dp)
    val baseModifier = modifier
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    ext.cardGlass,
                    ext.cardGlass.copy(alpha = 0.72f)
                )
            )
        )
        .border(
            BorderStroke(1.dp, borderColor ?: ext.cardBorder),
            shape = shape
        )
        .let { m -> if (onClick != null) m.clickable { onClick() } else m }
        .padding(contentPadding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    val ext = LocalSawanColors.current
    val shape = RoundedCornerShape(14.dp)
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(ext.gradientStart, ext.gradientEnd))
    } else {
        Brush.horizontalGradient(listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.4f)))
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) icon()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ArtworkImage(
    artworkKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    scale: Float = 1f
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (artworkKey.startsWith("content://") || artworkKey.startsWith("file://") || artworkKey.startsWith("http")) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(artworkKey))
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val resId = when (artworkKey) {
                "cover_midnight" -> R.drawable.img_cover_midnight
                "cover_monsoon" -> R.drawable.img_cover_monsoon
                "hero_studio" -> R.drawable.img_hero_studio
                "default_avatar", "artist_avatar" -> R.drawable.img_artist_avatar
                else -> R.drawable.ic_sawan_logo
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val ext = LocalSawanColors.current
    val (bg, fg) = when (status.uppercase()) {
        "APPROVED", "PAID", "RESOLVED", "CONNECTED" -> ext.success.copy(alpha = 0.16f) to ext.success
        "IN_REVIEW", "IN_PROGRESS", "PENDING", "PROCESSING", "ESTIMATED" -> ext.warning.copy(alpha = 0.16f) to ext.warning
        "REMOVED", "REJECTED", "FAILED", "UNAVAILABLE" -> ext.danger.copy(alpha = 0.16f) to ext.danger
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) to MaterialTheme.colorScheme.primary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Text(
            text = status.replace("_", " "),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun DemoModeBanner(
    onDisableDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalSawanColors.current
    Surface(
        color = ext.warning.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.Science, contentDescription = null, tint = ext.warning, modifier = Modifier.size(18.dp))
            Text(
                text = "DEMO MODE ACTIVE — Showing clearly labeled sample catalog & analytics.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDisableDemo, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("Exit Demo", color = ext.warning, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    animationsEnabled: Boolean,
    formatter: (Int) -> String = { it.toString() },
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = if (animationsEnabled) tween(650, easing = FastOutSlowInEasing) else tween(0),
        label = "counter"
    )
    Text(
        text = formatter(if (animationsEnabled) animated else targetValue),
        style = style,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun ParticlesBackdrop(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val ext = LocalSawanColors.current
    val transition = rememberInfiniteTransition(label = "particles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val seeds = remember {
        List(18) { i ->
            val r = Random(i * 97 + 13)
            Triple(r.nextFloat(), r.nextFloat(), 2f + r.nextFloat() * 3.5f)
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        seeds.forEachIndexed { idx, (xNorm, yNorm, radius) ->
            val driftX = ((xNorm + phase * 0.15f * (if (idx % 2 == 0) 1 else -1)) % 1f + 1f) % 1f
            val driftY = ((yNorm + sin(phase * 6.28f + idx) * 0.04f) % 1f + 1f) % 1f
            val color = if (idx % 2 == 0) ext.gradientStart else ext.gradientEnd
            drawCircle(
                color = color.copy(alpha = 0.14f),
                radius = radius.dp.toPx(),
                center = Offset(driftX * size.width, driftY * size.height)
            )
        }
    }
}

@Composable
fun ConfettiCelebrationOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "fall"
    )
    val pieces = remember {
        List(36) { idx ->
            val r = Random(idx * 31 + 7)
            Triple(r.nextFloat(), r.nextFloat(), listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEC4899))[idx % 5])
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onDismiss() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            pieces.forEachIndexed { idx, (xN, yOffset, col) ->
                val y = ((yOffset + progress) % 1f) * size.height
                val x = xN * size.width + cos(progress * 6.28f + idx) * 18f
                drawCircle(color = col.copy(alpha = 0.85f), radius = 5.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}

@Composable
fun SawanBrandHeaderLogo(modifier: Modifier = Modifier) {
    val ext = LocalSawanColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_sawan_logo),
            contentDescription = "Sawan Music Distribution Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, ext.gradientStart.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
        )
        Column {
            Text(
                text = "SAWAN",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "MUSIC DISTRIBUTION",
                style = MaterialTheme.typography.labelSmall,
                color = ext.gradientStart
            )
        }
    }
}
