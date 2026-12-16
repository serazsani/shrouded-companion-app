package com.janetseran.shroudedcompanion.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.ChallengeRating
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterSkillState
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.EncounterBaselineType
import com.janetseran.shroudedcompanion.data.model.EncounterProfile
import com.janetseran.shroudedcompanion.data.model.EncounterTrait
import com.janetseran.shroudedcompanion.data.static.EncounterTraitsData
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

        val ALL_ANIMAL_TRAITS: List<EncounterTrait> get() = EncounterTraitsData.ALL_ANIMAL_TRAITS
        val ALL_CONSTRUCT_TRAITS: List<EncounterTrait> get() = EncounterTraitsData.ALL_CONSTRUCT_TRAITS
        val ALL_ENCOUNTER_TRAITS: List<EncounterTrait> get() = EncounterTraitsData.ALL_ENCOUNTER_TRAITS

        fun getTraitsForBaseline(baselineType: EncounterBaselineType): List<EncounterTrait> =
            EncounterTraitsData.getTraitsForBaseline(baselineType)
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
