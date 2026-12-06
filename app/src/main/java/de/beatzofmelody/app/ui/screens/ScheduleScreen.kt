package de.beatzofmelody.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.beatzofmelody.app.data.model.ScheduleDay
import de.beatzofmelody.app.data.model.ScheduleShow
import de.beatzofmelody.app.ui.components.GlassCard
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.viewmodel.ScheduleUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    bottomContentPadding: PaddingValues,
    onSelectDay: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    val selectedDay: ScheduleDay? = state.days.getOrNull(state.selectedDayIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "7-TAGE PROGRAMM",
                style = MaterialTheme.typography.labelMedium,
                color = BomColors.NeonCyan
            )
            Text(
                text = "Sendeplan",
                style = MaterialTheme.typography.headlineMedium,
                color = BomColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Horizontal Day Pills
        if (state.days.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(state.days) { index, day ->
                    val selected = index == state.selectedDayIndex
                    DaySelectorPill(
                        day = day,
                        selected = selected,
                        onClick = { onSelectDay(index) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        state.error?.let { err ->
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                FeedbackBanner(text = err, isError = true)
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (selectedDay == null && !state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.error ?: "Aktuell ist kein Sendeplan verfügbar. Ziehe nach unten zum Aktualisieren.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BomColors.TextSecondary
                    )
                }
            } else if (selectedDay != null) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = bottomContentPadding.calculateBottomPadding() + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (selectedDay.shows.isEmpty()) {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 24.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = BomColors.ElectricViolet,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Non-Stop Auto-DJ",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = BomColors.TextPrimary
                                    )
                                    Text(
                                        text = "Für ${selectedDay.weekday} (${selectedDay.dateLabel}) sind noch keine moderierten Live-Sendungen eingetragen. Unser Stream läuft 24/7 mit den besten Beats!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BomColors.TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(selectedDay.shows, key = { it.id }) { show ->
                            ScheduleShowCard(show = show, isToday = selectedDay.isToday)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DaySelectorPill(
    day: ScheduleDay,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) BomColors.PrimaryGradient
                else Brush.verticalGradient(
                    listOf(BomColors.SurfacePanelLight, BomColors.SurfacePanel)
                )
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else BomColors.Border,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (day.isToday) "HEUTE" else day.weekday.take(2).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else if (day.isToday) BomColors.LiveMint else BomColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = day.dateLabel,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) Color.White else BomColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ScheduleShowCard(
    show: ScheduleShow,
    isToday: Boolean
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        highlightBorder = isToday
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BomColors.DeepViolet.copy(alpha = 0.25f))
                        .border(
                            1.dp,
                            BomColors.ElectricViolet.copy(alpha = 0.4f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = BomColors.NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${show.startTime} – ${show.endTime} Uhr",
                        style = MaterialTheme.typography.labelLarge,
                        color = BomColors.TextPrimary
                    )
                }

                if (show.acceptMusicRequests) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BomColors.LiveMint.copy(alpha = 0.14f))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = BomColors.LiveMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Wünsche",
                            style = MaterialTheme.typography.labelSmall,
                            color = BomColors.LiveMint
                        )
                    }
                }
            }

            Text(
                text = show.title,
                style = MaterialTheme.typography.titleLarge,
                color = BomColors.TextPrimary
            )

            if (show.moderatorName.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = BomColors.ElectricViolet,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "mit ${show.moderatorName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BomColors.ElectricViolet
                    )
                }
            }

            if (show.description.isNotBlank()) {
                Text(
                    text = show.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BomColors.TextSecondary
                )
            }
        }
    }
}
