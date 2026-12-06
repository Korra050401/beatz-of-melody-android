package de.beatzofmelody.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.beatzofmelody.app.ui.theme.BomColors
import de.beatzofmelody.app.viewmodel.ApplicationUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ApplySheet(
    state: ApplicationUiState,
    onDismiss: () -> Unit,
    onSubmit: (
        fullName: String,
        email: String,
        age: String,
        desiredRole: String,
        experience: String,
        showIdea: String,
        musicGenres: String,
        availability: String,
        technicalSetup: String,
        guardianName: String,
        guardianEmail: String,
        guardianConsent: Boolean,
        message: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var desiredRole by rememberSaveable { mutableStateOf(state.roles.firstOrNull() ?: "Moderator") }
    var experience by rememberSaveable { mutableStateOf("") }
    var showIdea by rememberSaveable { mutableStateOf("") }
    var musicGenres by rememberSaveable { mutableStateOf("") }
    var availability by rememberSaveable { mutableStateOf("") }
    var technicalSetup by rememberSaveable { mutableStateOf("") }
    var guardianName by rememberSaveable { mutableStateOf("") }
    var guardianEmail by rememberSaveable { mutableStateOf("") }
    var guardianConsent by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }

    val ageInt = age.toIntOrNull()
    val isMinor = (ageInt != null && ageInt < 18) || desiredRole == "Kinder-Moderator"

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BomColors.NeonCyan,
        unfocusedBorderColor = BomColors.Border,
        focusedLabelColor = BomColors.NeonCyan,
        unfocusedLabelColor = BomColors.TextSecondary,
        cursorColor = BomColors.NeonCyan,
        focusedTextColor = BomColors.TextPrimary,
        unfocusedTextColor = BomColors.TextPrimary
    )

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
                .padding(bottom = 28.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Column {
                    Text(
                        text = "Moderator-Bewerbung",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BomColors.TextPrimary
                    )
                    Text(
                        text = "Werde Teil von Beatz of Melody",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BomColors.TextSecondary
                    )
                }
            }

            state.feedbackSuccess?.let {
                FeedbackBanner(text = it, isError = false)
            }
            state.feedbackError?.let {
                FeedbackBanner(text = it, isError = true)
            }

            // Role Selector Chips
            Text(
                text = "Gewünschte Rolle *",
                style = MaterialTheme.typography.labelLarge,
                color = BomColors.TextSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.roles.forEach { role ->
                    val selected = desiredRole == role
                    FilterChip(
                        selected = selected,
                        onClick = { desiredRole = role },
                        label = { Text(role) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BomColors.DeepViolet,
                            selectedLabelColor = Color.White,
                            containerColor = BomColors.SurfacePanelLight,
                            labelColor = BomColors.TextSecondary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it.take(120) },
                label = { Text("Vor- und Nachname *") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(160) },
                label = { Text("E-Mail-Adresse *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter(Char::isDigit).take(3) },
                label = { Text("Alter *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Guardian Section for minors (< 18 or Kinder-Moderator)
            AnimatedVisibility(visible = isMinor) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(BomColors.SurfacePanelLight)
                        .border(1.dp, BomColors.ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Erziehungsberechtigte (unter 18 Jahre)",
                        style = MaterialTheme.typography.titleMedium,
                        color = BomColors.NeonCyan
                    )
                    OutlinedTextField(
                        value = guardianName,
                        onValueChange = { guardianName = it.take(120) },
                        label = { Text("Name Erziehungsberechtigte/r *") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = guardianEmail,
                        onValueChange = { guardianEmail = it.take(160) },
                        label = { Text("E-Mail Erziehungsberechtigte/r *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = guardianConsent,
                            onCheckedChange = { guardianConsent = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = BomColors.NeonCyan,
                                uncheckedColor = BomColors.TextSecondary,
                                checkmarkColor = BomColors.BackgroundDeep
                            )
                        )
                        Text(
                            text = "Einverständnis der Erziehungsberechtigten liegt vor *",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BomColors.TextPrimary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = musicGenres,
                onValueChange = { musicGenres = it.take(160) },
                label = { Text("Lieblings-Musikrichtungen (optional)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = showIdea,
                onValueChange = { showIdea = it.take(240) },
                label = { Text("Idee für deine Sendung (optional)") },
                maxLines = 2,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = experience,
                onValueChange = { experience = it.take(240) },
                label = { Text("Radio- oder Moderationserfahrung (optional)") },
                maxLines = 2,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = availability,
                onValueChange = { availability = it.take(160) },
                label = { Text("Wann hast du Zeit? (optional)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = technicalSetup,
                onValueChange = { technicalSetup = it.take(180) },
                label = { Text("Mikrofon / Technik-Setup (optional)") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it.take(1500) },
                label = { Text("Deine Nachricht / Vorstellung *") },
                minLines = 3,
                maxLines = 6,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            val canSubmit = !state.isSubmitting &&
                fullName.isNotBlank() &&
                email.isNotBlank() &&
                age.isNotBlank() &&
                message.isNotBlank() &&
                (!isMinor || (guardianName.isNotBlank() && guardianEmail.isNotBlank() && guardianConsent))

            Button(
                onClick = {
                    onSubmit(
                        fullName,
                        email,
                        age,
                        desiredRole,
                        experience,
                        showIdea,
                        musicGenres,
                        availability,
                        technicalSetup,
                        guardianName,
                        guardianEmail,
                        guardianConsent,
                        message
                    ) {
                        fullName = ""
                        email = ""
                        age = ""
                        experience = ""
                        showIdea = ""
                        musicGenres = ""
                        availability = ""
                        technicalSetup = ""
                        guardianName = ""
                        guardianEmail = ""
                        guardianConsent = false
                        message = ""
                    }
                },
                enabled = canSubmit,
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
                        text = "Bewerbung absenden",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
