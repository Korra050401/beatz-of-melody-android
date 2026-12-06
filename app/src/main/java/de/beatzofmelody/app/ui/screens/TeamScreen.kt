package de.beatzofmelody.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import de.beatzofmelody.app.BuildConfig
import de.beatzofmelody.app.data.model.TeamMember
import de.beatzofmelody.app.ui.components.GlassCard
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.viewmodel.TeamUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamScreen(
    state: TeamUiState,
    bottomContentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onOpenApply: () -> Unit
) {
    val context = LocalContext.current
    var selectedMember by remember { mutableStateOf<TeamMember?>(null) }

    selectedMember?.let { member ->
        TeamMemberBioSheet(
            member = member,
            onDismiss = { selectedMember = null }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .padding(top = 12.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "DIE STIMMEN HINTER DEM STREAM",
                    style = MaterialTheme.typography.labelMedium,
                    color = BomColors.NeonCyan
                )
                Text(
                    text = "Unser Team",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BomColors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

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
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = bottomContentPadding.calculateBottomPadding() + 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Cosmic Apply CTA Banner
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ApplyCtaCard(onClick = onOpenApply)
                    }

                    if (state.members.isEmpty() && !state.isLoading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 22.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = BomColors.ElectricViolet,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = if (state.error != null) "Team aktuell nicht abrufbar" else "Noch keine Team-Profile sichtbar",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BomColors.TextPrimary
                                    )
                                    Text(
                                        text = state.error ?: "Ziehe nach unten zum Aktualisieren.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BomColors.TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(state.members, key = { it.id }) { member ->
                            TeamMemberCard(
                                member = member,
                                onClick = { selectedMember = member }
                            )
                        }
                    }

                    // Legal Links Footer
                    item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegalLinkChip(
                            label = "Impressum",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("${BuildConfig.API_BASE_URL}/impressum")
                                )
                                context.startActivity(intent)
                            }
                        )
                        LegalLinkChip(
                            label = "Datenschutz",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("${BuildConfig.API_BASE_URL}/datenschutz")
                                )
                                context.startActivity(intent)
                            }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplyCtaCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        BomColors.DeepViolet.copy(alpha = 0.52f),
                        BomColors.SurfacePanelLight.copy(alpha = 0.95f),
                        BomColors.MagentaPink.copy(alpha = 0.25f)
                    )
                )
            )
            .border(1.dp, BomColors.GlassBorderGradient, shape)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BomColors.PrimaryGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = BomColors.NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "WERDE TEIL DER CREW",
                        style = MaterialTheme.typography.labelSmall,
                        color = BomColors.NeonCyan
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Als Moderator bewerben",
                    style = MaterialTheme.typography.titleLarge,
                    color = BomColors.TextPrimary
                )
                Text(
                    text = "Eigene Sendung moderieren? Bewirb dich direkt hier in der App.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BomColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun TeamMemberCard(
    member: TeamMember,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 156.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BomColors.BackgroundDeep)
                    .border(1.dp, BomColors.Border, RoundedCornerShape(16.dp))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (member.imageUrl.isNotBlank()) {
                    SubcomposeAsyncImage(
                        model = member.imageUrl,
                        contentDescription = member.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        error = { MemberMonogram(member.displayName) },
                        loading = { MemberMonogram(member.displayName) }
                    )
                } else {
                    MemberMonogram(member.displayName)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = member.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = BomColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(BomColors.ElectricViolet.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = member.role.ifBlank { "Team" },
                    style = MaterialTheme.typography.labelSmall,
                    color = BomColors.ElectricViolet,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MemberMonogram(name: String) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "BM" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        BomColors.DeepViolet.copy(alpha = 0.55f),
                        BomColors.SurfacePanelLight
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.headlineMedium,
            color = BomColors.NeonCyan,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamMemberBioSheet(
    member: TeamMember,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BomColors.SurfacePanel,
        contentColor = BomColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(BomColors.BackgroundDeep)
                    .border(2.dp, BomColors.PrimaryGradient, RoundedCornerShape(20.dp))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (member.imageUrl.isNotBlank()) {
                    SubcomposeAsyncImage(
                        model = member.imageUrl,
                        contentDescription = member.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp)),
                        error = { MemberMonogram(member.displayName) }
                    )
                } else {
                    MemberMonogram(member.displayName)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = member.displayName,
                style = MaterialTheme.typography.headlineSmall,
                color = BomColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(BomColors.ElectricViolet.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = member.role.ifBlank { "Team" },
                    style = MaterialTheme.typography.labelLarge,
                    color = BomColors.ElectricViolet
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = member.bio.ifBlank { "Mitglied der Beatz of Melody Crew." },
                style = MaterialTheme.typography.bodyLarge,
                color = BomColors.TextSecondary
            )
        }
    }
}

@Composable
private fun LegalLinkChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = BomColors.TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = BomColors.TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
