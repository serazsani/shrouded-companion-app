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
                id = "anim_thick_hide",
                name = "Thick Hide",
                description = "Grants +2 Physical Damage Reduction.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                damageReduction = DamageReduction(physical = 2)
            ),
            EncounterTrait(
                id = "anim_agile_strike",
                name = "Agile Strike",
                description = "Adds AGI/2 to unarmed attack damage instead of STR/2.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_tiny_body",
                name = "Reduced Body",
                description = "Halves Body attribute points and reduces maximum Strength to 0 (allowing STR = 0).",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_magical_beast",
                name = "Magical Beast",
                description = "Increases POW to 4 and allows selecting 1 non-spellcraft Magic skill.",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL)
            ),
            EncounterTrait(
                id = "anim_feral_vigor",
                name = "Feral Vigor",
                description = "Increases vitality and health (+5 HP).",
                cost = 1,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                hpBonus = 5
            ),
            EncounterTrait(
                id = "anim_apex_predator",
                name = "Apex Predator",
                description = "Grants superior physical prowess (+10 HP, +2 Physical DR).",
                cost = 2,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                hpBonus = 10,
                damageReduction = DamageReduction(physical = 2)
            ),
            EncounterTrait(
                id = "anim_elemental_insulation",
                name = "Elemental Hide",
                description = "Grants +2 Fire and +2 Ice Damage Reduction.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.ANIMAL),
                damageReduction = DamageReduction(fire = 2, ice = 2)
            )
        )

        val ALL_CONSTRUCT_TRAITS = listOf(
            EncounterTrait(
                id = "const_reinforced_chassis",
                name = "Reinforced Chassis",
                description = "Armor plating grants +3 Physical Damage Reduction.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT),
                damageReduction = DamageReduction(physical = 3)
            ),
            EncounterTrait(
                id = "const_elemental_insulation",
                name = "Elemental Insulation",
                description = "Grants +2 Fire and +2 Ice Damage Reduction.",
                cost = 1,
                allowMultiple = false,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT),
                damageReduction = DamageReduction(fire = 2, ice = 2)
            ),
            EncounterTrait(
                id = "const_overclocked_core",
                name = "Overclocked Core",
                description = "Heavy power core grants +10 HP.",
                cost = 2,
                allowMultiple = true,
                applicableBaselines = listOf(EncounterBaselineType.CONSTRUCT),
                hpBonus = 10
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
                        rawLevels = if (rawMap.isNotEmpty()) rawMap else CharacterAttributes.defaultRawLevels(),
                        currentValues = currentMap
                    )
                } else CharacterAttributes()

                val skillsObj = obj.optJSONObject("skills")
                val skills = if (skillsObj != null) {
                    val genXp = skillsObj.optInt("generalXp", 0)
                    val skillsMap = mutableMapOf<String, CharacterSkillState>()
                    val mapJson = skillsObj.optJSONObject("skillsMap")
                    if (mapJson != null) {
                        for (skillId in mapJson.keys()) {
                            val itemObj = mapJson.getJSONObject(skillId)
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

            val skillsMapJson = JSONObject().apply {
                for ((skillId, state) in enc.skills.skillsMap) {
                    val pArr = JSONArray()
                    for (pId in state.selectedPerkIds) {
                        pArr.put(pId)
                    }

                    val sObj = JSONObject().apply {
                        put("skillId", state.skillId)
                        put("isSelected", state.isSelected)
                        put("level", state.level)
                        put("xp", state.xp)
                        put("selectedPerkIds", pArr)
                        put("isPreludeSkill", state.isPreludeSkill)
                    }
                    put(skillId, sObj)
                }
            }
            val skillsObj = JSONObject().apply {
                put("generalXp", enc.skills.generalXp)
                put("skillsMap", skillsMapJson)
            }

            val obj = JSONObject().apply {
                put("id", enc.id)
                put("name", enc.name)
                put("baselineType", enc.baselineType.name)
                put("challengeRating", enc.challengeRating.name)
                put("selectedTraitIds", traitArr)
                put("attributes", attrObj)
                put("skills", skillsObj)
                put("assignedWeaponId", enc.assignedWeaponId ?: JSONObject.NULL)
                put("assignedSoftArmorId", enc.assignedSoftArmorId ?: JSONObject.NULL)
                put("assignedHardArmorId", enc.assignedHardArmorId ?: JSONObject.NULL)
                put("assignedRuneIds", runeArr)
                put("userComment", enc.userComment)
                put("createdAt", enc.createdAt)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_ENCOUNTERS, jsonArray.toString()).apply()
    }
}
