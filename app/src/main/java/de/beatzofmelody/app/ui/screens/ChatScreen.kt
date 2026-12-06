package de.beatzofmelody.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.beatzofmelody.app.data.model.ChatMessage
import de.beatzofmelody.app.ui.components.GlassCard
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.viewmodel.ChatUiState
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    state: ChatUiState,
    bottomContentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onUpdateNickname: (String) -> Unit,
    onSendMessage: (String, () -> Unit) -> Unit,
    onClearError: () -> Unit
) {
    var draft by rememberSaveable { mutableStateOf("") }
    var showNicknameDialog by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    if (showNicknameDialog) {
        NicknameDialog(
            initialNickname = state.nickname,
            onDismiss = { showNicknameDialog = false },
            onSave = {
                onUpdateNickname(it)
                onClearError()
                showNicknameDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(bottomContentPadding)
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "COMMUNITY LIVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = BomColors.NeonCyan
                )
                Text(
                    text = "Hörer-Chat",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BomColors.TextPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = BomColors.SurfacePanelLight.copy(alpha = 0.86f),
                border = BorderStroke(
                    1.dp,
                    if (state.nickname.isBlank()) BomColors.AmberWarn.copy(alpha = 0.6f) else BomColors.BorderGlow
                ),
                modifier = Modifier.clickable { showNicknameDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = if (state.nickname.isBlank()) BomColors.AmberWarn else BomColors.NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = state.nickname.ifBlank { "Name wählen" },
                        style = MaterialTheme.typography.labelLarge,
                        color = BomColors.TextPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Nickname ändern",
                        tint = BomColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        state.error?.let { err ->
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                FeedbackBanner(text = err, isError = true)
            }
        }

        // Messages List
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (state.messages.isEmpty() && !state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = BomColors.ElectricViolet,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Noch keine Nachrichten",
                            style = MaterialTheme.typography.titleLarge,
                            color = BomColors.TextPrimary
                        )
                        Text(
                            text = "Starte die Unterhaltung mit der Beatz of Melody Community!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BomColors.TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = state.messages,
                        key = { "${it.id}_${it.createdAt}" }
                    ) { msg ->
                        val isOwn = state.nickname.isNotBlank() &&
                            msg.nickname.equals(state.nickname, ignoreCase = true)
                        ChatMessageBubble(message = msg, isOwn = isOwn)
                    }
                }
            }
        }

        // Glass Composer Bar
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            cornerRadius = 22.dp,
            highlightBorder = draft.isNotBlank()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(300) },
                    placeholder = {
                        Text(
                            text = if (state.nickname.isBlank()) "Tippe erst deinen Namen oben ein…" else "Schreib eine Nachricht…",
                            color = BomColors.TextMuted
                        )
                    },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = BomColors.NeonCyan,
                        focusedTextColor = BomColors.TextPrimary,
                        unfocusedTextColor = BomColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (draft.isNotBlank() && !state.isSending) BomColors.PrimaryGradient
                            else Brush.linearGradient(listOf(BomColors.Border, BomColors.Border))
                        )
                        .clickable(enabled = draft.isNotBlank() && !state.isSending) {
                            if (state.nickname.isBlank()) {
                                showNicknameDialog = true
                            } else {
                                onSendMessage(draft) { draft = "" }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Senden",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isOwn: Boolean
) {
    val avatarColors = listOf(
        listOf(BomColors.DeepViolet, BomColors.NeonCyan),
        listOf(BomColors.MagentaPink, BomColors.DeepViolet),
        listOf(BomColors.LiveMint, BomColors.NeonCyan),
        listOf(BomColors.ElectricViolet, BomColors.MagentaPink)
    )
    val palette = avatarColors[abs(message.nickname.hashCode()) % avatarColors.size]
    val initial = message.nickname.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "G"
    val timeLabel = formatChatTime(message.createdAt)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isOwn) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(palette)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(
                    RoundedCornerShape(
                        topStart = if (isOwn) 20.dp else 6.dp,
                        topEnd = if (isOwn) 6.dp else 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .background(
                    if (isOwn) BomColors.DeepViolet.copy(alpha = 0.34f)
                    else BomColors.SurfacePanelLight.copy(alpha = 0.88f)
                )
                .border(
                    width = 1.dp,
                    color = if (isOwn) BomColors.ElectricViolet.copy(alpha = 0.5f) else BomColors.Border,
                    shape = RoundedCornerShape(
                        topStart = if (isOwn) 20.dp else 6.dp,
                        topEnd = if (isOwn) 6.dp else 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = message.nickname,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isOwn) BomColors.NeonCyan else BomColors.ElectricViolet
                )
                if (timeLabel.isNotBlank()) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = BomColors.TextMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message.message,
                style = MaterialTheme.typography.bodyLarge,
                color = BomColors.TextPrimary
            )
        }
    }
}

@Composable
private fun NicknameDialog(
    initialNickname: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by rememberSaveable { mutableStateOf(initialNickname) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BomColors.SurfacePanel,
        titleContentColor = BomColors.TextPrimary,
        textContentColor = BomColors.TextSecondary,
        title = { Text("Dein Chat-Nickname") },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it.take(24) },
                label = { Text("Nickname") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BomColors.NeonCyan,
                    unfocusedBorderColor = BomColors.Border,
                    focusedTextColor = BomColors.TextPrimary,
                    unfocusedTextColor = BomColors.TextPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (value.isNotBlank()) onSave(value) },
                enabled = value.isNotBlank()
            ) {
                Text("Speichern", color = BomColors.NeonCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen", color = BomColors.TextSecondary)
            }
        }
    )
}

private fun formatChatTime(raw: String): String {
    val clean = raw.trim()
    if (clean.length >= 16) {
        return clean.substring(11, 16)
    }
    return clean
}
