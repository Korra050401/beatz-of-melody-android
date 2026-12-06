package de.beatzofmelody.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.beatzofmelody.app.R
import de.beatzofmelody.app.ui.theme.BomColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Beatz of Melody background artwork with a dark readable scrim and subtle animated aurora glow.
 */
@Composable
fun CosmicAuroraBackground(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraDrift"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraPulse"
    )

    val intensity = if (isPlaying) 0.72f else 0.42f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BomColors.Background)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bom_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )

        // Dark vertical gradient scrim matching the website for crisp text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BomColors.Background.copy(alpha = 0.64f),
                            BomColors.Background.copy(alpha = 0.74f),
                            BomColors.Background.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left deep violet orb
            val orb1Center = Offset(
                x = w * (0.18f + 0.08f * cos(drift)),
                y = h * (0.14f + 0.05f * sin(drift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BomColors.DeepViolet.copy(alpha = 0.28f * intensity),
                        BomColors.DeepViolet.copy(alpha = 0.06f * intensity),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = w * 0.72f * pulse
                ),
                radius = w * 0.72f * pulse,
                center = orb1Center
            )

            // Top-right neon cyan orb
            val orb2Center = Offset(
                x = w * (0.86f + 0.07f * sin(drift * 0.8f)),
                y = h * (0.24f + 0.06f * cos(drift * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BomColors.NeonCyan.copy(alpha = 0.18f * intensity),
                        BomColors.NeonCyan.copy(alpha = 0.04f * intensity),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = orb2Center
            )

            // Subtle starlight dots
            val stars = listOf(
                Offset(0.12f, 0.08f) to 1.6f,
                Offset(0.84f, 0.10f) to 1.9f,
                Offset(0.67f, 0.19f) to 1.3f,
                Offset(0.24f, 0.36f) to 1.5f,
                Offset(0.91f, 0.44f) to 1.4f,
                Offset(0.08f, 0.62f) to 1.8f,
                Offset(0.76f, 0.71f) to 1.4f,
                Offset(0.32f, 0.84f) to 1.6f
            )
            stars.forEachIndexed { idx, (pos, radiusDp) ->
                val twinkle = 0.20f + 0.30f * (0.5f + 0.5f * sin(drift * 2f + idx * 1.1f))
                drawCircle(
                    color = BomColors.TextPrimary.copy(alpha = twinkle),
                    radius = radiusDp.dp.toPx(),
                    center = Offset(w * pos.x, h * pos.y)
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    highlightBorder: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (highlightBorder) {
        BomColors.GlassBorderGradient
    } else {
        Brush.linearGradient(
            listOf(
                BomColors.Border.copy(alpha = 0.9f),
                BomColors.Border.copy(alpha = 0.35f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BomColors.SurfacePanelLight.copy(alpha = 0.84f),
                        BomColors.SurfacePanel.copy(alpha = 0.92f)
                    )
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun LiveStatusBadge(
    isLive: Boolean,
    label: String = if (isLive) "ON AIR" else "AUTO-DJ",
    modifier: Modifier = Modifier
) {
    val accent = if (isLive) BomColors.LiveMint else BomColors.ElectricViolet
    val transition = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isLive) dotAlpha else 0.85f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
    }
}

@Composable
fun AnimatedEqualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 5,
    barColor: Color = BomColors.NeonCyan,
    maxHeight: Dp = 22.dp
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val phases = List(barCount) { idx ->
        val animated by transition.animateFloat(
            initialValue = 0.22f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 420 + (idx * 130) % 340,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eqBar$idx"
        )
        if (isPlaying) animated else 0.26f + (idx % 2) * 0.12f
    }

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        phases.forEachIndexed { idx, fraction ->
            val color = when {
                idx % 3 == 0 -> barColor
                idx % 3 == 1 -> BomColors.ElectricViolet
                else -> BomColors.MagentaPink
            }
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(maxHeight * fraction)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}

/**
 * Centerpiece rotating cosmic sound orb & orbital rings for the Radio hero screen.
 */
@Composable
fun CosmicRadioOrb(
    isPlaying: Boolean,
    isBuffering: Boolean,
    isLiveShow: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "orb")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isPlaying) 14000 else 36000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbRotation"
    )
    val counterRotation by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isPlaying) 20000 else 48000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbCounterRotation"
    )
    val breath by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isPlaying) 1600 else 3200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbBreath"
    )

    Box(
        modifier = modifier.size(212.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.44f

            // Ambient glowing halo behind orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isLiveShow) BomColors.LiveMint else BomColors.ElectricViolet)
                            .copy(alpha = if (isPlaying) 0.34f else 0.16f),
                        BomColors.DeepViolet.copy(alpha = if (isPlaying) 0.14f else 0.05f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.5f * breath
                ),
                radius = size.minDimension * 0.5f * breath,
                center = center
            )

            // Outer rotating orbital arc
            rotate(degrees = rotation, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            BomColors.ElectricViolet.copy(alpha = 0.85f),
                            BomColors.NeonCyan,
                            Color.Transparent
                        ),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                    size = androidx.compose.ui.geometry.Size(baseRadius * 2, baseRadius * 2),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Inner counter-rotating orbital arc
            val innerRing = baseRadius * 0.84f
            rotate(degrees = counterRotation, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            BomColors.MagentaPink.copy(alpha = 0.85f),
                            BomColors.DeepViolet,
                            Color.Transparent
                        ),
                        center = center
                    ),
                    startAngle = 90f,
                    sweepAngle = 175f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerRing, center.y - innerRing),
                    size = androidx.compose.ui.geometry.Size(innerRing * 2, innerRing * 2),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Dark vinyl disc surface
            val discRadius = baseRadius * 0.72f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF231B45),
                        Color(0xFF131528),
                        Color(0xFF0A0B15)
                    ),
                    center = center,
                    radius = discRadius
                ),
                radius = discRadius,
                center = center
            )

            // Subtle vinyl grooves
            for (i in 1..3) {
                drawCircle(
                    color = BomColors.TextPrimary.copy(alpha = 0.06f),
                    radius = discRadius * (0.58f + i * 0.11f),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Disc neon rim
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        BomColors.ElectricViolet.copy(alpha = 0.7f),
                        BomColors.NeonCyan.copy(alpha = 0.6f),
                        BomColors.MagentaPink.copy(alpha = 0.7f)
                    )
                ),
                radius = discRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // Center badge inside vinyl disc
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    color = BomColors.NeonCyan,
                    strokeWidth = 3.dp
                )
            } else if (isPlaying) {
                AnimatedEqualizer(
                    isPlaying = true,
                    barCount = 5,
                    maxHeight = 32.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Radio,
                    contentDescription = "Radio",
                    tint = BomColors.ElectricViolet,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "BOM",
                style = MaterialTheme.typography.labelMedium,
                color = BomColors.TextPrimary.copy(alpha = 0.9f),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Floating glass mini-player bar shown when browsing Chat, Sendeplan, or Team.
 */
@Composable
fun FloatingMiniPlayer(
    songTitle: String,
    songArtist: String,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onTogglePlay: () -> Unit,
    onOpenRadio: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenRadio),
        cornerRadius = 20.dp,
        highlightBorder = isPlaying
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BomColors.PrimaryGradient),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaying) {
                    AnimatedEqualizer(
                        isPlaying = true,
                        barCount = 3,
                        barColor = Color.White,
                        maxHeight = 18.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = songTitle.ifBlank { "Beatz of Melody" },
                    style = MaterialTheme.typography.titleMedium,
                    color = BomColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = songArtist.ifBlank { "Live-Stream" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = BomColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isPlaying) BomColors.MagentaPink.copy(alpha = 0.22f)
                        else BomColors.ElectricViolet.copy(alpha = 0.22f)
                    )
                    .border(
                        1.dp,
                        if (isPlaying) BomColors.MagentaPink.copy(alpha = 0.6f)
                        else BomColors.ElectricViolet.copy(alpha = 0.6f),
                        CircleShape
                    )
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isBuffering -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = BomColors.NeonCyan,
                        strokeWidth = 2.dp
                    )
                    isPlaying -> Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "Stopp",
                        tint = BomColors.MagentaPink,
                        modifier = Modifier.size(22.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Abspielen",
                        tint = BomColors.ElectricViolet,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
