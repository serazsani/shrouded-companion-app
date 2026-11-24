package com.example.shroudedcompanion.data.model

data class TraitScaleDetail(
    val scale: HybridizationScale,
    val summary: String,
    val description: String
)

data class TraitInfo(
    val id: String,
    val name: String,
    val summary: String,
    val isMutableAfterCreation: Boolean,
    val scaleDetails: Map<HybridizationScale, TraitScaleDetail>
) {
    companion object {
        val ALL_TRAITS: List<TraitInfo> = listOf(
            TraitInfo(
                id = "muscle_composition",
                name = "Muscle composition",
                summary = "The muscles' density, flexibility, and weight.",
                isMutableAfterCreation = true,
                scaleDetails = mapOf(
                    HybridizationScale.PURE_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.PURE_HUMAN,
                        summary = "+2 AGI, -1 STR, -3 Base Weight",
                        description = "Fleshy muscles that are graceful but weak."
                    ),
                    HybridizationScale.MOSTLY_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_HUMAN,
                        summary = "+1 AGI, +1 VIT, -1 STR, -1 Base Weight",
                        description = "Trace metallic contents in fleshy muscles provide endurance while maintaining agility."
                    ),
                    HybridizationScale.PURE_GRAY to TraitScaleDetail(
                        scale = HybridizationScale.PURE_GRAY,
                        summary = "+1 VIT",
                        description = "Gray baseline musculature with no significant tradeoffs."
                    ),
                    HybridizationScale.MOSTLY_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_SHADE,
                        summary = "+1 STR, +1 VIT, -1 AGI, +1 Base Weight",
                        description = "Trace soft tissue in metallic muscles provide endurance while maintaining strength."
                    ),
                    HybridizationScale.PURE_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.PURE_SHADE,
                        summary = "+2 STR, -1 AGI, +3 Base Weight",
                        description = "Metallic muscles that are strong but inflexible."
                    )
                )
            ),
            TraitInfo(
                id = "skin_composition",
                name = "Skin composition",
                summary = "The skin's metallic contents determine physical and electrical resistances.",
                isMutableAfterCreation = true,
                scaleDetails = mapOf(
                    HybridizationScale.PURE_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.PURE_HUMAN,
                        summary = "0 DR; Electric damage causes only shock",
                        description = "Soft tissue with no metallic elements."
                    ),
                    HybridizationScale.MOSTLY_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_HUMAN,
                        summary = "1 Physical DR; 1 point of Electric damage is lethal, the rest is shock",
                        description = "Trace metallic elements toughen the skin but make it slightly more conductive."
                    ),
                    HybridizationScale.PURE_GRAY to TraitScaleDetail(
                        scale = HybridizationScale.PURE_GRAY,
                        summary = "2 physical DR; half of Electric damage is lethal, half is shock",
                        description = "Gray baseline offers damage resistance in exchange of increased conductivity."
                    ),
                    HybridizationScale.MOSTLY_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_SHADE,
                        summary = "2 physical DR; Bleed damage is halved; all Electric damage is lethal",
                        description = "Skin comprised of metal oxides resists physical damage and cuts, but is highly conductive."
                    ),
                    HybridizationScale.PURE_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.PURE_SHADE,
                        summary = "3 physical DR; Immunity to Bleed; every 5 points of Electric damage also deals 1 Internal damage",
                        description = "Thick steel-like skin covered in a layer of oxides with high physical resistance, but can conduct electricity deep into the body."
                    )
                )
            ),
            TraitInfo(
                id = "blood_type",
                name = "Blood Type",
                summary = "The body's internal temperature regulation.",
                isMutableAfterCreation = true,
                scaleDetails = mapOf(
                    HybridizationScale.PURE_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.PURE_HUMAN,
                        summary = "Chilled and Heated cannot be applied",
                        description = "Warm blood with great temperature control."
                    ),
                    HybridizationScale.MOSTLY_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_HUMAN,
                        summary = "Frozen applies Chilled, Burning applies Heated",
                        description = "Internal temperature is moderately stable."
                    ),
                    HybridizationScale.PURE_GRAY to TraitScaleDetail(
                        scale = HybridizationScale.PURE_GRAY,
                        summary = "±50 °C (±90F) temperature difference applies Chilled and Heated",
                        description = "Gray baseline suitable for most environments."
                    ),
                    HybridizationScale.MOSTLY_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_SHADE,
                        summary = "±30 °C (±50F) temperature difference applies Chilled and Heated",
                        description = "Internal temperature is minimally stable."
                    ),
                    HybridizationScale.PURE_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.PURE_SHADE,
                        summary = "±15 °C (±25F) temperature difference applies Chilled and Heated",
                        description = "Internal temperature is highly volatile."
                    )
                )
            ),
            TraitInfo(
                id = "sight",
                name = "Sight",
                summary = "The eye's adaptability to darkness and light.",
                isMutableAfterCreation = true,
                scaleDetails = mapOf(
                    HybridizationScale.PURE_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.PURE_HUMAN,
                        summary = "Blinded in total darkness, tolerates high light levels",
                        description = "Requires light sources in darkness, but can tolerate sunlight."
                    ),
                    HybridizationScale.MOSTLY_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_HUMAN,
                        summary = "Can see in complete darkness with disadvantage, but sunlight also disadvantages",
                        description = "Low-light vision that helps seeing in low light environments."
                    ),
                    HybridizationScale.PURE_GRAY to TraitScaleDetail(
                        scale = HybridizationScale.PURE_GRAY,
                        summary = "Can see in darkness and normal light without severe disadvantage",
                        description = "Gray baseline sight with high adaptability."
                    ),
                    HybridizationScale.MOSTLY_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_SHADE,
                        summary = "Can see even in magically deepened darkness with some disadvantage, but blinded by sunlight",
                        description = "Limited darkvision that allows seeing even in magical darkness but greatly reduced light tolerance."
                    ),
                    HybridizationScale.PURE_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.PURE_SHADE,
                        summary = "Can see normally in darkness, but vision is limited in well-lit environments",
                        description = "Excellent vision even in magical darkness, but requires protection from sunlight."
                    )
                )
            ),
            TraitInfo(
                id = "light_shadow_vulnerability",
                name = "Light and shadow vulnerability",
                summary = "The soul's integral sensitivity to Light and Shadow. Immutable after creation.",
                isMutableAfterCreation = false,
                scaleDetails = mapOf(
                    HybridizationScale.PURE_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.PURE_HUMAN,
                        summary = "Immunity to Light damage, double Shadow damage ",
                        description = "Perfect light tolerance, but high shadow sensitivity."
                    ),
                    HybridizationScale.MOSTLY_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_HUMAN,
                        summary = "Half Light damage is Shock, rest is ignored; normal Shadow damage",
                        description = "Piercing light stings but doesn't hurt, unlike shadow."
                    ),
                    HybridizationScale.PURE_GRAY to TraitScaleDetail(
                        scale = HybridizationScale.PURE_GRAY,
                        summary = "Light and Shadow damage are both all shock",
                        description = "Gray baseline means no lasting damage from either light or darkness."
                    ),
                    HybridizationScale.MOSTLY_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_SHADE,
                        summary = "Half Shadow damage is Shock, rest is ignored; normal Light damage",
                        description = "Shadow strikes sting but don't hurt, unlike light."
                    ),
                    HybridizationScale.PURE_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.PURE_SHADE,
                        summary = "Immunity to Shadow damage, double Light damage",
                        description = "Perfect shadow tolerance, but high light sensitivity."
                    )
                )
            ),
            TraitInfo(
                id = "light_shadow_magic",
                name = "Light/shadow magic",
                summary = "The soul's affinity for Light and Shadow Magic. Immutable after creation.",
                isMutableAfterCreation = false,
                scaleDetails = mapOf(
                    HybridizationScale.PURE_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.PURE_HUMAN,
                        summary = "Can learn both light and shadow at normal rates",
                        description = "Human-type souls have no special affinity for any magic skill."
                    ),
                    HybridizationScale.MOSTLY_HUMAN to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_HUMAN,
                        summary = "+0.2 Difficulty for Light; -0.2 Difficulty for Shadow",
                        description = "Minimal shade essence causes a slight shift towards shadow affinity."
                    ),
                    HybridizationScale.PURE_GRAY to TraitScaleDetail(
                        scale = HybridizationScale.PURE_GRAY,
                        summary = "+0.5 Difficulty for Light; -0.5 Difficulty for Shadow; may pick advanced Shadow with +1 Difficulty",
                        description = "Gray baseline souls have increased Shadow affinity and can learn special Shade techniques with some difficulty"
                    ),
                    HybridizationScale.MOSTLY_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.MOSTLY_SHADE,
                        summary = "+1 Difficulty for Light; -0.7 Difficulty for Shadow; may pick advanced Shadow with +0.7 Difficulty",
                        description = "Mostly gray souls pick up Shadow magic with much ease."
                    ),
                    HybridizationScale.PURE_SHADE to TraitScaleDetail(
                        scale = HybridizationScale.PURE_SHADE,
                        summary = "Unable to learn Light; -1 Difficulty for Shadow; may pick advanced Shadow with +0.5 Difficulty",
                        description = "Shadow magic comes as simple as walking."
                    )
                )
            )
        )

        fun getByName(name: String): TraitInfo? {
            return ALL_TRAITS.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
    }
}
