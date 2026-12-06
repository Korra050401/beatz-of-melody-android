package de.beatzofmelody.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.beatzofmelody.app.ui.components.LiveStatusBadge
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.viewmodel.MusicRequestUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicRequestSheet(
    state: MusicRequestUiState,
    defaultListenerName: String,
    onDismiss: () -> Unit,
    onSubmit: (artist: String, songTitle: String, listenerName: String, message: String, onSuccess: () -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var artist by rememberSaveable { mutableStateOf("") }
    var songTitle by rememberSaveable { mutableStateOf("") }
    var listenerName by rememberSaveable { mutableStateOf(defaultListenerName) }
    var message by rememberSaveable { mutableStateOf("") }

    val status = state.status
    val canRequest = status != null && status.isLive && status.acceptMusicRequests

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BomColors.SurfacePanel,
        contentColor = BomColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BomColors.PrimaryGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Musikwunsch senden",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BomColors.TextPrimary
                    )
                    Text(
                        text = "Direkt ins Sendestudio von Beatz of Melody",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BomColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = BomColors.NeonCyan,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Studio-Status wird geprüft…", color = BomColors.TextSecondary)
                }
            } else {
                // Studio Status Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(BomColors.SurfacePanelLight)
                        .border(1.dp, BomColors.Border, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LiveStatusBadge(
                            isLive = canRequest,
                            label = if (canRequest) "WÜNSCHE GEÖFFNET" else "DERZEIT GESCHLOSSEN"
                        )
                        if (status != null && status.isLive) {
                            Text(
                                text = buildString {
                                    append(status.showTitle.ifBlank { "Live-Sendung" })
                                    if (status.moderator.isNotBlank()) append(" • mit ${status.moderator}")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = BomColors.TextPrimary
                            )
                            if (!status.acceptMusicRequests) {
                                Text(
                                    text = "Der Moderator hat Musikwünsche für diese Sendung deaktiviert.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BomColors.TextSecondary
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = BomColors.ElectricViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Aktuell läuft der Auto-DJ. Sobald ein Moderator live ist, kannst du hier Songs wünschen.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BomColors.TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                state.feedbackSuccess?.let { success ->
                    FeedbackBanner(text = success, isError = false)
                    Spacer(modifier = Modifier.height(14.dp))
                }
                state.feedbackError?.let { error ->
                    FeedbackBanner(text = error, isError = true)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BomColors.NeonCyan,
                    unfocusedBorderColor = BomColors.Border,
                    focusedLabelColor = BomColors.NeonCyan,
                    unfocusedLabelColor = BomColors.TextSecondary,
                    cursorColor = BomColors.NeonCyan,
                    focusedTextColor = BomColors.TextPrimary,
                    unfocusedTextColor = BomColors.TextPrimary
                )

                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it.take(120) },
                    label = { Text("Interpret / Künstler *") },
                    singleLine = true,
                    enabled = canRequest && !state.isSubmitting,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = songTitle,
                    onValueChange = { songTitle = it.take(120) },
                    label = { Text("Songtitel *") },
                    singleLine = true,
                    enabled = canRequest && !state.isSubmitting,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = listenerName,
                    onValueChange = { listenerName = it.take(80) },
                    label = { Text("Dein Name (optional)") },
                    singleLine = true,
                    enabled = canRequest && !state.isSubmitting,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(350) },
                    label = { Text("Gruß oder Nachricht ans Studio (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    enabled = canRequest && !state.isSubmitting,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        onSubmit(artist, songTitle, listenerName, message) {
                            artist = ""
                            songTitle = ""
                            message = ""
                        }
                    },
                    enabled = canRequest && !state.isSubmitting && artist.isNotBlank() && songTitle.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BomColors.DeepViolet,
                        contentColor = Color.White,
                        disabledContainerColor = BomColors.Border,
                        disabledContentColor = BomColors.TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Musikwunsch absenden",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FeedbackBanner(
    text: String,
    isError: Boolean
) {
    val accent = if (isError) BomColors.CoralError else BomColors.LiveMint
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = BomColors.TextPrimary
        )
    }
}
