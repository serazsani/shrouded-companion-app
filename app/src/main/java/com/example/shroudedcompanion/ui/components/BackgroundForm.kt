package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.shroudedcompanion.data.model.CharacterBackground
import com.example.shroudedcompanion.data.model.HybridizationScale
import com.example.shroudedcompanion.data.model.TraitInfo

@Composable
fun BackgroundForm(
    background: CharacterBackground,
    isCreationPhase: Boolean,
    onBackgroundChange: (CharacterBackground) -> Unit,
    modifier: Modifier = Modifier,
    isEditingPostCreation: Boolean = false,
    onEditingPostCreationToggle: (() -> Unit)? = null,
    onValidateMuscleScale: ((HybridizationScale) -> Boolean)? = null
) {
    var activeTraitForSheet by remember { mutableStateOf<Pair<TraitInfo, HybridizationScale>?>(null) }
    var muscleBlockedMessage by remember { mutableStateOf<String?>(null) }

    // Editable logic for traits
    val canEditMutableTraits = isCreationPhase || isEditingPostCreation
    val canEditImmutableTraits = isCreationPhase && !background.isCreationFinalized

    Column(modifier = modifier.fillMaxWidth()) {
        if (muscleBlockedMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = muscleBlockedMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Species Hybridization Traits",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (!isCreationPhase && !isEditingPostCreation) "Traits locked. Tap Edit to adjust."
                        else "Configure traits on the Human-Shade scale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!isCreationPhase && onEditingPostCreationToggle != null) {
                    OutlinedButton(
                        onClick = onEditingPostCreationToggle,
                        colors = if (isEditingPostCreation) {
                            ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        } else {
                            ButtonDefaults.outlinedButtonColors()
                        }
                    ) {
                        Icon(
                            imageVector = if (isEditingPostCreation) Icons.Default.Lock else Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(if (isEditingPostCreation) "Done" else "Edit")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Muscle composition
        HybridTraitSelector(
            traitName = "Muscle composition",
            value = background.muscleComposition,
            isEditable = canEditMutableTraits,
            traitId = "muscle_composition",
            isImmutableTrait = false,
            isEditingMode = isEditingPostCreation,
            onValueChange = { candidateScale ->
                if (canEditMutableTraits || onValidateMuscleScale == null || onValidateMuscleScale(candidateScale)) {
                    muscleBlockedMessage = null
                    onBackgroundChange(background.copy(muscleComposition = candidateScale))
                } else {
                    muscleBlockedMessage = "Cannot select ${candidateScale.label}: would push Strength or Agility outside 1–13 range!"
                }
            },
            onInfoClick = {
                TraitInfo.ALL_TRAITS.find { it.id == "muscle_composition" }?.let { info ->
                    activeTraitForSheet = Pair(info, background.muscleComposition)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Skin composition
        HybridTraitSelector(
            traitName = "Skin composition",
            value = background.skinComposition,
            isEditable = canEditMutableTraits,
            traitId = "skin_composition",
            isImmutableTrait = false,
            isEditingMode = isEditingPostCreation,
            onValueChange = {
                onBackgroundChange(background.copy(skinComposition = it))
            },
            onInfoClick = {
                TraitInfo.ALL_TRAITS.find { it.id == "skin_composition" }?.let { info ->
                    activeTraitForSheet = Pair(info, background.skinComposition)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Blood Type
        HybridTraitSelector(
            traitName = "Blood Type",
            value = background.blood_type,
            isEditable = canEditMutableTraits,
            traitId = "blood_type",
            isImmutableTrait = false,
            isEditingMode = isEditingPostCreation,
            onValueChange = {
                onBackgroundChange(background.copy(blood_type = it))
            },
            onInfoClick = {
                TraitInfo.ALL_TRAITS.find { it.id == "blood_type" }?.let { info ->
                    activeTraitForSheet = Pair(info, background.blood_type)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Sight
        HybridTraitSelector(
            traitName = "Sight",
            value = background.sight,
            isEditable = canEditMutableTraits,
            traitId = "sight",
            isImmutableTrait = false,
            isEditingMode = isEditingPostCreation,
            onValueChange = {
                onBackgroundChange(background.copy(sight = it))
            },
            onInfoClick = {
                TraitInfo.ALL_TRAITS.find { it.id == "sight" }?.let { info ->
                    activeTraitForSheet = Pair(info, background.sight)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Immutable traits after creation
        HybridTraitSelector(
            traitName = "Light and shadow vulnerability",
            value = background.lightShadowVulnerability,
            isEditable = canEditImmutableTraits,
            traitId = "light_shadow_vulnerability",
            isImmutableTrait = true,
            isEditingMode = isEditingPostCreation,
            onValueChange = {
                onBackgroundChange(background.copy(lightShadowVulnerability = it))
            },
            onInfoClick = {
                TraitInfo.ALL_TRAITS.find { it.id == "light_shadow_vulnerability" }?.let { info ->
                    activeTraitForSheet = Pair(info, background.lightShadowVulnerability)
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        HybridTraitSelector(
            traitName = "Light/shadow magic",
            value = background.lightShadowMagic,
            isEditable = canEditImmutableTraits,
            traitId = "light_shadow_magic",
            isImmutableTrait = true,
            isEditingMode = isEditingPostCreation,
            onValueChange = {
                onBackgroundChange(background.copy(lightShadowMagic = it))
            },
            onInfoClick = {
                TraitInfo.ALL_TRAITS.find { it.id == "light_shadow_magic" }?.let { info ->
                    activeTraitForSheet = Pair(info, background.lightShadowMagic)
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Personal Details & Story",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = background.birthplace,
                    onValueChange = { onBackgroundChange(background.copy(birthplace = it)) },
                    label = { Text("Birthplace") },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = background.occupation,
                    onValueChange = { onBackgroundChange(background.copy(occupation = it)) },
                    label = { Text("Occupation") },
                    leadingIcon = { Icon(Icons.Default.Work, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Grouped Age Fields
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = background.physicalAge?.toString() ?: "",
                        onValueChange = { input ->
                            val parsed = input.filter { it.isDigit() }.toIntOrNull()
                            onBackgroundChange(background.copy(physicalAge = parsed))
                        },
                        label = { Text("Physical Age") },
                        leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedTextField(
                        value = background.realAge?.toString() ?: "",
                        onValueChange = { input ->
                            val parsed = input.filter { it.isDigit() }.toIntOrNull()
                            onBackgroundChange(background.copy(realAge = parsed))
                        },
                        label = { Text("Real Age") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = background.appearance,
                    onValueChange = { onBackgroundChange(background.copy(appearance = it)) },
                    label = { Text("Appearance") },
                    leadingIcon = { Icon(Icons.Default.Face, contentDescription = null) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    activeTraitForSheet?.let { (info, currentScale) ->
        TraitInfoBottomSheet(
            traitInfo = info,
            currentScale = currentScale,
            onDismissRequest = { activeTraitForSheet = null }
        )
    }
}
