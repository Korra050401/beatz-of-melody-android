package de.beatzofmelody.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.beatzofmelody.app.player.PlayerUiState
import de.beatzofmelody.app.ui.components.AnimatedEqualizer
import de.beatzofmelody.app.ui.components.CosmicRadioOrb
import de.beatzofmelody.app.ui.components.GlassCard
import de.beatzofmelody.app.ui.components.LiveStatusBadge
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.viewmodel.RadioFeedState
import kotlin.math.roundToInt

@Composable
fun RadioScreen(
    playerState: PlayerUiState,
    radioFeed: RadioFeedState,
    bottomContentPadding: PaddingValues,
    onTogglePlayStop: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onRefresh: () -> Unit,
    onOpenMusicRequest: () -> Unit
) {
    val live = radioFeed.liveStatus
    val song = radioFeed.currentSong
    val displayTitle = when {
        song.available && song.title.isNotBlank() -> song.title
        live.title.isNotBlank() -> live.title
        else -> "Beatz of Melody"
    }
    val displayArtist = when {
        song.available && song.artist.isNotBlank() -> song.artist
        live.isLive && live.detail.isNotBlank() -> live.detail
        else -> "24/7 Webradio Live-Stream"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = bottomContentPadding.calculateBottomPadding() + 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        // Top Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "BEATZ OF MELODY",
                    style = MaterialTheme.typography.labelMedium,
                    color = BomColors.NeonCyan
                )
                Text(
                    text = "Live Radio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BomColors.TextPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiveStatusBadge(
                    isLive = live.isLive,
                    label = if (live.isLive) "ON AIR" else "AUTO-DJ"
                )
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BomColors.SurfacePanelLight.copy(alpha = 0.8f))
                        .border(1.dp, BomColors.Border, CircleShape)
                ) {
                    if (radioFeed.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = BomColors.NeonCyan,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Aktualisieren",
                            tint = BomColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Hero Cosmic Sound Orb
        CosmicRadioOrb(
            isPlaying = playerState.isPlaying,
            isBuffering = playerState.isBuffering,
            isLiveShow = live.isLive
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Stream Status Pill
        Surface(
            shape = RoundedCornerShape(50),
            color = BomColors.SurfacePanelLight.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, BomColors.Border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (playerState.isPlaying) BomColors.NeonCyan else BomColors.ElectricViolet,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = playerState.statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (playerState.isPlaying) BomColors.NeonCyan else BomColors.TextSecondary
                )
            }
        }

        if (playerState.errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = playerState.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = BomColors.CoralError
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Now Playing Glass Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            highlightBorder = playerState.isPlaying || live.isLive
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = BomColors.ElectricViolet,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "AKTUELLER TRACK",
                            style = MaterialTheme.typography.labelMedium,
                            color = BomColors.ElectricViolet
                        )
                    }
                    AnimatedEqualizer(
                        isPlaying = playerState.isPlaying,
                        barCount = 4,
                        maxHeight = 16.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = BomColors.TextPrimary,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayArtist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BomColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (live.isLive && live.title.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(BomColors.LiveMint.copy(alpha = 0.1f))
                            .border(
                                1.dp,
                                BomColors.LiveMint.copy(alpha = 0.28f),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column {
                            Text(
                                text = "LIVE-SENDUNG: ${live.title}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BomColors.LiveMint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (live.detail.isNotBlank()) {
                                Text(
                                    text = live.detail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BomColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main Player Control Deck
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Gradient Play/Stop Button
                val buttonBrush = if (playerState.isPlaying) {
                    Brush.linearGradient(listOf(BomColors.MagentaPink, BomColors.DeepViolet))
                } else {
                    BomColors.PrimaryGradient
                }

                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .shadow(
                            elevation = 20.dp,
                            shape = CircleShape,
                            ambientColor = BomColors.DeepViolet,
                            spotColor = if (playerState.isPlaying) BomColors.MagentaPink else BomColors.NeonCyan
                        )
                        .clip(CircleShape)
                        .background(buttonBrush)
                        .clickable(onClick = onTogglePlayStop),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        playerState.isBuffering -> CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                        playerState.isPlaying -> Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Stream stoppen",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Stream starten",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Volume Control Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            imageVector = if (playerState.isMuted || playerState.volume <= 0.01f) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = "Stummschalten",
                            tint = if (playerState.isMuted) BomColors.CoralError else BomColors.NeonCyan
                        )
                    }

                    Slider(
                        value = if (playerState.isMuted) 0f else playerState.volume,
                        onValueChange = onVolumeChange,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = BomColors.NeonCyan,
                            activeTrackColor = BomColors.ElectricViolet,
                            inactiveTrackColor = BomColors.Border
                        )
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "${((if (playerState.isMuted) 0f else playerState.volume) * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = BomColors.TextSecondary,
                        modifier = Modifier.width(38.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Musikwunsch Action Banner
        val requestsOpen = live.isLive && live.acceptMusicRequests
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenMusicRequest),
            cornerRadius = 22.dp,
            highlightBorder = requestsOpen
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (requestsOpen) BomColors.PrimaryGradient
                            else Brush.linearGradient(
                                listOf(BomColors.SurfacePanelLight, BomColors.Border)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = if (requestsOpen) Color.White else BomColors.TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Musikwunsch senden",
                        style = MaterialTheme.typography.titleMedium,
                        color = BomColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (requestsOpen) {
                            "Wünsche dir jetzt deinen Lieblingssong ins Studio"
                        } else {
                            "Aktiv bei moderierten Live-Sendungen"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (requestsOpen) BomColors.NeonCyan else BomColors.TextSecondary
                    )
                }
            }
        }
        }
    }
}
