package com.example.shroudedcompanion.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.shroudedcompanion.data.model.AttributeKey
import com.example.shroudedcompanion.data.model.ChallengeRating
import com.example.shroudedcompanion.data.model.CharacterAttributes
import com.example.shroudedcompanion.data.model.CharacterSkillState
import com.example.shroudedcompanion.data.model.CharacterSkills
import com.example.shroudedcompanion.data.model.DamageReduction
import com.example.shroudedcompanion.data.model.EncounterBaselineType
import com.example.shroudedcompanion.data.model.EncounterProfile
import com.example.shroudedcompanion.data.model.EncounterTrait
import org.json.JSONArray
import org.json.JSONObject
import kotlin.Int
import androidx.core.content.edit

class EncounterRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "shrouded_companion_prefs"
        private const val KEY_ENCOUNTERS = "key_encounters_list"

        // =========================================================================
        // ENCOUNTER TRAITS REPOSITORY (Space for manual trait additions & edits)
        // =========================================================================
        val ALL_ANIMAL_TRAITS = listOf(
            EncounterTrait(
                id = "anim_small",
                name = "Small",
                description = "Max Strength is 5. The animal gains 1 Advantage on attack and defense rolls. The animal can only move 3 meters per Move action.",
                maxStrength = 5,
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                isSize = true
            ),
            EncounterTrait(
                id = "anim_tiny",
                name = "Tiny",
                description = "Max Strength is 2. The animal gains 2 Advantages on all rolls using Agility, and 1 additional CA. The animal can only move 1 meter per Move action.",
                maxStrength = 2,
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                isSize = true
            ),
            EncounterTrait(
                id = "anim_large",
                name = "Large",
                description = "The animal gains 1 Universal DR, 3 natural weapon damage, and its Vitality is doubled when calculating HP, but it has 1 Disadvantage on Defense rolls, and 1 more Disadvantage against ranged attacks. Its max strength increases to 16 and it can move 6 meters per Move action. The animal is large enough to ride on.",
                maxStrength = 16,
                isDoubleVit = true,
                damageReduction = DamageReduction(universal = 1),
                naturalDmgBonus = 3,
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                isSize = true
            ),
            EncounterTrait(
                id = "armored",
                name = "Armored",
                description = "The animal gains Physical DR equal to its Threat level per application of this trait.",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL, EncounterBaselineType.CONSTRUCT),
                physDrPerRating = 1
            ),
            EncounterTrait(
                id = "anim_resistant",
                name = "Resistant",
                description = "The animal gains DR equal to 2× its Threat level against electric, fire, ice, light or shadow damage per application of this trait. This number can be split among the different damage types.",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                elementalDrPoolPerRating = 2
            ),
            EncounterTrait(
                id = "anim_tough",
                name = "Tough",
                description = "The animal gains additional HP equal to 2× its Threat level.",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                hpBonusPerRating = 2
            ),
            EncounterTrait(
                id = "anim_pack",
                name = "Pack",
                description = "The animal lives in a group. When multiple animals of the same species (regardless of their gameplay-relevant Threat level) with this trait are fighting together, they all gain +1 CA.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_swarm",
                name = "Swarm",
                description = "The “animal” is a small swarm of insects, snakes, rats, bats, or other tiny animals. Reduce total Body attributes by half the base amount; its Strength must be 0. It is immune to physical damage and all conditions, but takes 1.5x damage from any attack with an area. It can enter spaces that are already occupied, and deal its unmodified natural weapon damage to anything it shares a space with. Its damage bypasses non-magical DR except Universal.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                maxStrength = 0,
                isSize = true
            ),
            EncounterTrait(
                id = "anim_large_swarm",
                name = "Large Swarm",
                description = "The “animal” is a large swarm of insects, snakes, rats, bats, or other tiny animals that occupies a 2×2 m area and can attack multiple targets at once. Reduce total Body attributes by half the base amount; its Strength must be 0. It is immune to physical damage and all conditions, but takes 2x damage from any attack with an area. It can enter spaces that are already occupied, and deal its unmodified natural weapon damage to anything it shares a space with. Its damage bypasses non-magical DR except Universal.",
                cost = 3,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                maxStrength = 0,
                isSize = true
            ),
            EncounterTrait(
                id = "anim_flying",
                name = "Flying",
                description = "The animal can use its Move action to move in the air. When doing so, it can move 8 meters per Move action.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_aquatic",
                name = "Aquatic",
                description = "The animal lives in water. It can move freely in water, but suffocates on land.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_amphibious",
                name = "Amphibious",
                description = "The animal can move and breathe both underwater and on land.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_burrow",
                name = "Burrowing",
                description = "The animal can move through soft ground at half speed.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_agile",
                name = "Agile",
                description = "Adds AGI/2 to unarmed attack damage instead of STR/2.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                isAgileStrike = true
            ),
            EncounterTrait(
                id = "anim_mimic",
                name = "Mimicry",
                description = "The animal can mimic speech or other sounds. It gains 1 Advantage to all Charisma-based skill checks. Animals with this trait and an INT of at least 2 are able to speak with a limited vocabulary.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_magical",
                name = "Magical",
                description = "The animal’s POW becomes 4, and one of its skills can be a Scientific Magic skill. They are able to use one Glyph from that skill, with no Spellcraft modifiers.",
                cost = 3,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                isMagicalBeast = true
            ),
            EncounterTrait(
                id = "anim_trained",
                name = "Trained",
                description = "One skill increases by 2, up to a maximum of 10.",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_nw",
                name = "Natural Weapons",
                description = "The animal has natural weapons such as claws, fangs, spikes, tusks, or similar. Once per turn when they Attack, they can add their full STR to the damage of this weapon. If taken multiple times, they can use this feature more times per turn.",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_char",
                name = "Charging",
                description = "The animal can use a Charge attack once per round, similar to the Destroyer Stance special maneuver. When they use this action, they can attack after finishing a Move action.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_venom",
                name = "Venomous",
                description = "Attacks cause one type of level 1 Poisoned status with a potency of 3. If taken multiple times, severity or potency increases.",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            )
        )

        val ALL_CONSTRUCT_TRAITS = listOf(
            EncounterTrait(
                id = "const_heavy",
                name = "Heavy",
                description = "The construct’s weight increases by 20.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_light",
                name = "Light",
                description = "The construct’s weight decreases by 20.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_mini",
                name = "Miniature",
                description = "The construct is very small: it’s weight decreases by 35, it gains 1 Advantage on all of its Defense rolls, but it can’t have a Strength rune and it can only house a Large battery.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_resistant",
                name = "Resistant",
                description = "The construct gains 1 non-magical DR against electric, fire, ice, light AND shadow damage per application of this trait.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT),
                damageReduction = DamageReduction(fire = 1, ice = 1, electric = 1, light = 1, shadow = 1)
            ),
            EncounterTrait(
                id = "const_hollow",
                name = "Hollow casing",
                description = "The construct can have one additional battery per application of this trait.",
                cost = 2,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_grounded",
                name = "Grounded",
                description = "The construct’s runes gain +5 coherence.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_weapon",
                name = "Integrated weapon",
                description = "The construct has one weapon per application of this trait that is part of its frame. This weapon gains 1 Advantage on Attack and Defense rolls, and +2 weapon damage if applicable. Runes inscribed on this weapon count towards its own runes and do not cost additional energy to use. An integrated weapon can’t be Disarmed.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_grid",
                name = "Grid powered",
                description = "The construct can replenish its runes from the Power Grid as long as a physical connection is maintained.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_grid_wl",
                name = "Grid powered (wireless)",
                description = "The construct can replenish its runes from the Power Grid if a Transfer rune with a high enough (equal to or higher than its MP cost / round) potency is within 5/10/15/20/30 meters (based on Threat level).",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_fast",
                name = "Fast",
                description = "The construct can move 6 meters per Move Action.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_station",
                name = "Stationary",
                description = "The construct cannot move, but gains +2 to its maximum number of runes.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT),
                extraRuneSlots = 2
            ),
            EncounterTrait(
                id = "const_orders",
                name = "Takes Orders",
                description = "The construct can understand verbal commands that match the inputs for its programming.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            ),
            EncounterTrait(
                id = "const_orders_res",
                name = "Takes Orders (restricted)",
                description = "The construct can understand verbal commands that match the inputs for its programming, limited to the voices of a selection of individuals.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT)
            )

        )

        val ALL_ENCOUNTER_TRAITS: List<EncounterTrait> = ALL_ANIMAL_TRAITS + ALL_CONSTRUCT_TRAITS

        fun getTraitsForBaseline(baselineType: EncounterBaselineType): List<EncounterTrait> {
            return ALL_ENCOUNTER_TRAITS.filter { it.applicableBaselines.contains(baselineType) }
        }
    }

    fun getAllEncounters(): List<EncounterProfile> {
        val jsonString = prefs.getString(KEY_ENCOUNTERS, null) ?: return emptyList()
        val list = mutableListOf<EncounterProfile>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                val traitArr = obj.optJSONArray("selectedTraitIds")
                val traitList = mutableListOf<String>()
                if (traitArr != null) {
                    for (tIdx in 0 until traitArr.length()) {
                        traitList.add(traitArr.getString(tIdx))
                    }
                }

                val runeArr = obj.optJSONArray("assignedRuneIds")
                val runeList = mutableListOf<String>()
                if (runeArr != null) {
                    for (rIdx in 0 until runeArr.length()) {
                        runeList.add(runeArr.getString(rIdx))
                    }
                }

                val elemDrObj = obj.optJSONObject("allocatedElementalDr")
                val elemDrMap = mutableMapOf<String, Int>()
                if (elemDrObj != null) {
                    for (k in elemDrObj.keys()) {
                        elemDrMap[k] = elemDrObj.getInt(k)
                    }
                }

                val attrObj = obj.optJSONObject("attributes")
                val attributes = if (attrObj != null) {
                    val rawMap = mutableMapOf<AttributeKey, Int>()
                    val rawJson = attrObj.optJSONObject("rawLevels")
                    if (rawJson != null) {
                        for (keyStr in rawJson.keys()) {
                            val key = AttributeKey.fromString(keyStr)
                            if (key != null) {
                                rawMap[key] = rawJson.getInt(keyStr)
                            }
                        }
                    }

                    val currentMap = mutableMapOf<AttributeKey, Int>()
                    val currentJson = attrObj.optJSONObject("currentValues")
                    if (currentJson != null) {
                        for (keyStr in currentJson.keys()) {
                            val key = AttributeKey.fromString(keyStr)
                            if (key != null) {
                                currentMap[key] = currentJson.getInt(keyStr)
                            }
                        }
                    }

                    CharacterAttributes(
                        rawLevels = rawMap.ifEmpty { CharacterAttributes.defaultRawLevels() },
                        currentValues = currentMap
                    )
                } else CharacterAttributes()

                val skillsObj = obj.optJSONObject("skills")
                val skills = if (skillsObj != null) {
                    val genXp = skillsObj.optInt("generalXp", 0)
                    val skillsMap = mutableMapOf<String, CharacterSkillState>()
                    val mapObj = skillsObj.optJSONObject("skillsMap")
                    if (mapObj != null) {
                        for (skillId in mapObj.keys()) {
                            val itemObj = mapObj.getJSONObject(skillId)
                            val perkArr = itemObj.optJSONArray("selectedPerkIds")
                            val perkSet = mutableSetOf<String>()
                            if (perkArr != null) {
                                for (pIdx in 0 until perkArr.length()) {
                                    perkSet.add(perkArr.getString(pIdx))
                                }
                            }

                            val state = CharacterSkillState(
                                skillId = itemObj.getString("skillId"),
                                isSelected = itemObj.optBoolean("isSelected", false),
                                level = itemObj.optInt("level", 0),
                                xp = itemObj.optInt("xp", 0),
                                selectedPerkIds = perkSet,
                                isPreludeSkill = itemObj.optBoolean("isPreludeSkill", false)
                            )
                            skillsMap[skillId] = state
                        }
                    }
                    CharacterSkills(skillsMap = skillsMap, generalXp = genXp)
                } else CharacterSkills()

                val encounter = EncounterProfile(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    baselineType = EncounterBaselineType.fromString(obj.optString("baselineType")),
                    challengeRating = ChallengeRating.fromString(obj.optString("challengeRating")),
                    selectedTraitIds = traitList,
                    attributes = attributes,
                    skills = skills,
                    assignedWeaponId = if (obj.has("assignedWeaponId") && !obj.isNull("assignedWeaponId")) obj.getString("assignedWeaponId") else null,
                    assignedSoftArmorId = if (obj.has("assignedSoftArmorId") && !obj.isNull("assignedSoftArmorId")) obj.getString("assignedSoftArmorId") else null,
                    assignedHardArmorId = if (obj.has("assignedHardArmorId") && !obj.isNull("assignedHardArmorId")) obj.getString("assignedHardArmorId") else null,
                    assignedRuneIds = runeList,
                    allocatedElementalDr = elemDrMap,
                    userComment = obj.optString("userComment", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
                list.add(encounter)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list.sortedByDescending { it.createdAt }
    }

    fun saveEncounter(encounter: EncounterProfile) {
        val encounters = getAllEncounters().toMutableList()
        val index = encounters.indexOfFirst { it.id == encounter.id }
        if (index >= 0) {
            encounters[index] = encounter
        } else {
            encounters.add(encounter)
        }
        saveEncountersList(encounters)
    }

    fun deleteEncounter(id: String) {
        val encounters = getAllEncounters().filter { it.id != id }
        saveEncountersList(encounters)
    }

    private fun saveEncountersList(list: List<EncounterProfile>) {
        val jsonArray = JSONArray()
        for (enc in list) {
            val traitArr = JSONArray()
            for (tId in enc.selectedTraitIds) {
                traitArr.put(tId)
            }

            val runeArr = JSONArray()
            for (rId in enc.assignedRuneIds) {
                runeArr.put(rId)
            }

            val elemDrJson = JSONObject().apply {
                for ((elem, valDr) in enc.allocatedElementalDr) {
                    put(elem, valDr)
                }
            }

            val attr = enc.attributes
            val rawJson = JSONObject().apply {
                for ((key, valLevel) in attr.rawLevels) {
                    put(key.name, valLevel)
                }
            }
            val currentJson = JSONObject().apply {
                for ((key, valCur) in attr.currentValues) {
                    put(key.name, valCur)
                }
            }
            val attrObj = JSONObject().apply {
                put("rawLevels", rawJson)
                put("currentValues", currentJson)
            }

            val skills = enc.skills
            val mapJson = JSONObject()
            for ((sId, state) in skills.skillsMap) {
                val perkArr = JSONArray()
                for (pId in state.selectedPerkIds) {
                    perkArr.put(pId)
                }
                val stateObj = JSONObject().apply {
                    put("skillId", state.skillId)
                    put("isSelected", state.isSelected)
                    put("level", state.level)
                    put("xp", state.xp)
                    put("selectedPerkIds", perkArr)
                    put("isPreludeSkill", state.isPreludeSkill)
                }
                mapJson.put(sId, stateObj)
            }
            val skillsObj = JSONObject().apply {
                put("generalXp", skills.generalXp)
                put("skillsMap", mapJson)
            }

            val obj = JSONObject().apply {
                put("id", enc.id)
                put("name", enc.name)
                put("baselineType", enc.baselineType.name)
                put("challengeRating", enc.challengeRating.name)
                put("selectedTraitIds", traitArr)
                put("assignedRuneIds", runeArr)
                put("allocatedElementalDr", elemDrJson)
                put("attributes", attrObj)
                put("skills", skillsObj)
                put("assignedWeaponId", enc.assignedWeaponId)
                put("assignedSoftArmorId", enc.assignedSoftArmorId)
                put("assignedHardArmorId", enc.assignedHardArmorId)
                put("userComment", enc.userComment)
                put("createdAt", enc.createdAt)
            }
            jsonArray.put(obj)
        }
        prefs.edit { putString(KEY_ENCOUNTERS, jsonArray.toString()) }
    }
}
