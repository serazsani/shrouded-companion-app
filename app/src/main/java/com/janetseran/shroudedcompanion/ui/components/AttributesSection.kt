package com.janetseran.shroudedcompanion.ui.components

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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.janetseran.shroudedcompanion.data.model.AttributeCategory
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.HybridizationScale

@Composable
fun AttributePointPoolCard(
    totalSpent: Int,
    modifier: Modifier = Modifier,
    maxPoints: Int = CharacterAttributes.TOTAL_CREATION_POINTS,
    isImportMode: Boolean = false
) {
    val isOverBudget = !isImportMode && totalSpent > maxPoints
    val isUnspent = !isImportMode && totalSpent < maxPoints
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
                        text = if (isImportMode) "Attribute Point Pool (Import Mode)" else "Attribute Point Pool",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isExact50 || isImportMode) {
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
                        isImportMode -> "$totalSpent total attribute points spent"
                        isOverBudget -> "Over budget by ${totalSpent - maxPoints} pts!"
                        isUnspent -> "Unspent: ${maxPoints - totalSpent} pts remaining"
                        else -> "All 50 attribute points allocated!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (!isExact50 && !isImportMode) FontWeight.SemiBold else FontWeight.Normal,
                    color = when {
                        isImportMode -> Color(0xFF2E7D32)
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
                    text = if (isImportMode) "$totalSpent pts" else "$totalSpent / $maxPoints",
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
    pinnedPointHeader: (@Composable () -> Unit)? = null
) {
    val totalSpent = attributes.getTotalPointsSpent()
    var activeHelpTarget by remember { mutableStateOf<AttributeHelpTarget?>(null) }

    val isEditingBase = isCreationPhase || isEditingBasePostCreation

    Column(modifier = modifier.fillMaxWidth()) {
        // Pinned Point Counter Header / Banner
        if (pinnedPointHeader != null) {
            pinnedPointHeader()
        } else if (isEditingBase) {
            AttributePointPoolCard(totalSpent = totalSpent)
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
