package com.example.shroudedcompanion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shroudedcompanion.data.model.AttributeCategory
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.CharacterAttributes
import com.example.shroudedcompanion.data.model.HybridizationScale

@Composable
fun AttributePointPoolCard(
    totalSpent: Int,
    modifier: Modifier = Modifier,
    maxPoints: Int = CharacterAttributes.TOTAL_CREATION_POINTS
) {
    val isOverBudget = totalSpent > maxPoints
    val isUnspent = totalSpent < maxPoints
    val isExact50 = totalSpent == maxPoints

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Attribute Point Pool",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isExact50) {
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Complete",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = when {
                        isOverBudget -> "Over budget by ${totalSpent - maxPoints} pts!"
                        isUnspent -> "Unspent: ${maxPoints - totalSpent} pts remaining (All 50 required)"
                        else -> "All 50 attribute points allocated!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (!isExact50) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        isOverBudget -> MaterialTheme.colorScheme.error
                        isUnspent -> MaterialTheme.colorScheme.tertiary
                        else -> Color(0xFF2E7D32)
                    }
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$totalSpent / $maxPoints",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
fun AttributesSection(
    attributes: CharacterAttributes,
    muscleScale: HybridizationScale,
    isCreationPhase: Boolean,
    onRawLevelChange: (AttributeKey, Int) -> Unit,
    onCurrentValueChange: (AttributeKey, Int) -> Unit,
    modifier: Modifier = Modifier,
    isEditingBasePostCreation: Boolean = false,
    onEditingBasePostCreationToggle: (() -> Unit)? = null,
    pinnedPointHeader: (@Composable () -> Unit)? = null
) {
    val totalSpent = attributes.getTotalPointsSpent()
    var postCreationEditWarning by remember { mutableStateOf<String?>(null) }
    var activeHelpTarget by remember { mutableStateOf<AttributeHelpTarget?>(null) }

    val isEditingBase = isCreationPhase || isEditingBasePostCreation

    Column(modifier = modifier.fillMaxWidth()) {
        // Pinned Point Counter Header / Banner
        if (pinnedPointHeader != null) {
            pinnedPointHeader()
        } else if (isEditingBase) {
            AttributePointPoolCard(totalSpent = totalSpent)
        }

        if (postCreationEditWarning != null && isEditingBasePostCreation) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = postCreationEditWarning!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (!isCreationPhase && onEditingBasePostCreationToggle != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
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
                            text = "Base Attributes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEditingBasePostCreation) "Editing raw base attributes (Must equal 50 points)."
                            else "Base values are locked. Tap Edit Base to adjust.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (isEditingBasePostCreation) {
                                // Validate exactly 50 points allocated when finishing edit mode
                                if (totalSpent != 50) {
                                    postCreationEditWarning = "Must allocate exactly 50 base attribute points to finish editing! (Currently: $totalSpent/50)"
                                } else {
                                    postCreationEditWarning = null
                                    onEditingBasePostCreationToggle()
                                }
                            } else {
                                postCreationEditWarning = null
                                onEditingBasePostCreationToggle()
                            }
                        },
                        colors = if (isEditingBasePostCreation) {
                            ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        } else {
                            ButtonDefaults.outlinedButtonColors()
                        }
                    ) {
                        Icon(
                            imageVector = if (isEditingBasePostCreation) Icons.Default.Lock else Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(if (isEditingBasePostCreation) "Done" else "Edit Base")
                    }
                }
            }
        }

        AttributeCategory.entries.forEach { category ->
            val keysInCategory = AttributeKey.entries.filter { it.category == category }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${category.displayName} Attributes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { activeHelpTarget = AttributeHelpTarget.CategoryTarget(category) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "${category.displayName} Info",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    keysInCategory.forEach { key ->
                        val rawLevel = attributes.getRawLevel(key)
                        val modifierVal = attributes.getModifier(key, muscleScale)
                        val currentValue = attributes.getCurrentValue(key, muscleScale)

                        AttributeStepper(
                            attributeKey = key,
                            rawLevel = rawLevel,
                            modifierValue = modifierVal,
                            isCreationPhase = isEditingBase,
                            currentValue = currentValue,
                            onRawLevelChange = { newRaw -> onRawLevelChange(key, newRaw) },
                            onCurrentValueChange = { newCur -> onCurrentValueChange(key, newCur) },
                            onInfoClick = { activeHelpTarget = AttributeHelpTarget.KeyTarget(key) }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    activeHelpTarget?.let { target ->
        AttributeHelpBottomSheet(
            target = target,
            onDismissRequest = { activeHelpTarget = null }
        )
    }
}
