package de.beatzofmelody.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import de.beatzofmelody.app.ui.components.CosmicAuroraBackground
import de.beatzofmelody.app.ui.components.FloatingMiniPlayer
import de.beatzofmelody.app.ui.screens.ApplySheet
import de.beatzofmelody.app.ui.screens.ChatScreen
import de.beatzofmelody.app.ui.screens.MusicRequestSheet
import de.beatzofmelody.app.ui.screens.RadioScreen
import de.beatzofmelody.app.ui.screens.ScheduleScreen
import de.beatzofmelody.app.ui.screens.TeamScreen
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.update.AppUpdater
import de.beatzofmelody.app.update.UpdateDialog
import de.beatzofmelody.app.viewmodel.BomTab
import de.beatzofmelody.app.viewmodel.BomViewModel

@Composable
fun BomApp(
    viewModel: BomViewModel = viewModel()
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val radioFeed by viewModel.radioFeed.collectAsState()
    val chatState by viewModel.chatState.collectAsState()
    val scheduleState by viewModel.scheduleState.collectAsState()
    val teamState by viewModel.teamState.collectAsState()
    val musicRequestState by viewModel.musicRequestState.collectAsState()
    val applicationState by viewModel.applicationState.collectAsState()

    var showMusicRequestSheet by rememberSaveable { mutableStateOf(false) }
    var showApplySheet by rememberSaveable { mutableStateOf(false) }

    val showMiniPlayer = activeTab != BomTab.RADIO

    val miniTitle = when {
        radioFeed.currentSong.available && radioFeed.currentSong.title.isNotBlank() -> radioFeed.currentSong.title
        radioFeed.liveStatus.title.isNotBlank() -> radioFeed.liveStatus.title
        else -> "Beatz of Melody"
    }
    val miniArtist = when {
        radioFeed.currentSong.available && radioFeed.currentSong.artist.isNotBlank() -> radioFeed.currentSong.artist
        radioFeed.liveStatus.isLive && radioFeed.liveStatus.detail.isNotBlank() -> radioFeed.liveStatus.detail
        else -> "Live-Stream"
    }

    LaunchedEffect(Unit) {
        AppUpdater.checkForUpdates(silent = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        UpdateDialog()
        // Animated cosmic aurora background across the whole app
        CosmicAuroraBackground(isPlaying = playerState.isPlaying)

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    BomColors.Background.copy(alpha = 0.85f),
                                    BomColors.Background.copy(alpha = 0.98f)
                                )
                            )
                        )
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnimatedVisibility(
                            visible = showMiniPlayer,
                            enter = slideInVertically { it / 2 } + fadeIn(),
                            exit = slideOutVertically { it / 2 } + fadeOut()
                        ) {
                            FloatingMiniPlayer(
                                songTitle = miniTitle,
                                songArtist = miniArtist,
                                isPlaying = playerState.isPlaying,
                                isBuffering = playerState.isBuffering,
                                onTogglePlay = viewModel::togglePlayStop,
                                onOpenRadio = { viewModel.selectTab(BomTab.RADIO) }
                            )
                        }

                        FloatingBottomNavBar(
                            activeTab = activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }
        ) { innerPadding ->
            // Screen content is cleanly bounded between status bar and bottom dock — zero overlap!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = activeTab, label = "tabSwitch") { tab ->
                    when (tab) {
                        BomTab.RADIO -> RadioScreen(
                            playerState = playerState,
                            radioFeed = radioFeed,
                            bottomContentPadding = PaddingValues(bottom = 8.dp),
                            onTogglePlayStop = viewModel::togglePlayStop,
                            onVolumeChange = viewModel::setVolume,
                            onToggleMute = viewModel::toggleMute,
                            onRefresh = viewModel::refreshRadioNow,
                            onOpenMusicRequest = {
                                viewModel.prepareMusicRequestSheet()
                                showMusicRequestSheet = true
                            }
                        )

                        BomTab.CHAT -> ChatScreen(
                            state = chatState,
                            bottomContentPadding = innerPadding,
                            onRefresh = { viewModel.refreshChat(silent = false) },
                            onUpdateNickname = viewModel::updateChatNickname,
                            onSendMessage = viewModel::sendChatMessage,
                            onClearError = viewModel::clearChatError
                        )

                        BomTab.SCHEDULE -> ScheduleScreen(
                            state = scheduleState,
                            bottomContentPadding = PaddingValues(bottom = 8.dp),
                            onSelectDay = viewModel::selectScheduleDay,
                            onRefresh = viewModel::refreshSchedule
                        )

                        BomTab.TEAM -> TeamScreen(
                            state = teamState,
                            bottomContentPadding = PaddingValues(bottom = 8.dp),
                            onRefresh = viewModel::refreshTeam,
                            onOpenApply = {
                                viewModel.prepareApplicationSheet()
                                showApplySheet = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showMusicRequestSheet) {
        MusicRequestSheet(
            state = musicRequestState,
            defaultListenerName = chatState.nickname,
            onDismiss = { showMusicRequestSheet = false },
            onSubmit = viewModel::submitMusicRequest
        )
    }

    if (showApplySheet) {
        ApplySheet(
            state = applicationState,
            onDismiss = { showApplySheet = false },
            onSubmit = viewModel::submitApplication
        )
    }
}

private data class NavDestination(
    val tab: BomTab,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun FloatingBottomNavBar(
    activeTab: BomTab,
    onSelectTab: (BomTab) -> Unit
) {
    val destinations = listOf(
        NavDestination(BomTab.RADIO, "Radio", Icons.Rounded.Radio),
        NavDestination(BomTab.CHAT, "Chat", Icons.Rounded.Forum),
        NavDestination(BomTab.SCHEDULE, "Plan", Icons.Rounded.CalendarMonth),
        NavDestination(BomTab.TEAM, "Team", Icons.Rounded.Groups)
    )

    val outerShape = RoundedCornerShape(50)
    val itemShape = RoundedCornerShape(50)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = outerShape,
                ambientColor = Color.Black,
                spotColor = BomColors.DeepViolet.copy(alpha = 0.35f)
            )
            .clip(outerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BomColors.SurfacePanelLight.copy(alpha = 0.96f),
                        BomColors.SurfacePanel.copy(alpha = 0.99f)
                    )
                )
            )
            .border(1.dp, BomColors.GlassBorderGradient, outerShape)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        destinations.forEach { dest ->
            val selected = dest.tab == activeTab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(
                        if (selected) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    BomColors.DeepViolet.copy(alpha = 0.42f),
                                    BomColors.DeepViolet.copy(alpha = 0.24f)
                                )
                            )
                        } else {
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) BomColors.ElectricViolet.copy(alpha = 0.5f) else Color.Transparent,
                        shape = itemShape
                    )
                    .clickable { onSelectTab(dest.tab) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = dest.icon,
                    contentDescription = dest.label,
                    tint = if (selected) BomColors.NeonCyan else BomColors.TextMuted,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dest.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) BomColors.TextPrimary else BomColors.TextMuted
                )
            }
        }
    }
}
