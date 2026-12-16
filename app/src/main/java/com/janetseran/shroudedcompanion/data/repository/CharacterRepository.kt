package com.janetseran.shroudedcompanion.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.janetseran.shroudedcompanion.data.model.AppThemeMode
import com.janetseran.shroudedcompanion.data.model.ArmorType
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.BatterySize
import com.janetseran.shroudedcompanion.data.model.CharacterAttributes
import com.janetseran.shroudedcompanion.data.model.CharacterBackground
import com.janetseran.shroudedcompanion.data.model.CharacterMoney
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CharacterSkillState
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.CraftingProject
import com.janetseran.shroudedcompanion.data.model.CraftingProjectType
import com.janetseran.shroudedcompanion.data.model.DamageReduction
import com.janetseran.shroudedcompanion.data.model.HybridizationScale
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.ItemTier
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.MagicType
import com.janetseran.shroudedcompanion.data.model.RuneType
import com.janetseran.shroudedcompanion.data.model.ShieldSize
import com.janetseran.shroudedcompanion.data.model.SpellDuration
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.SpellShape
import com.janetseran.shroudedcompanion.data.model.SpellShapeType
import com.janetseran.shroudedcompanion.data.model.ToolSize
import com.janetseran.shroudedcompanion.data.repository.ArtCopyTier
import com.janetseran.shroudedcompanion.data.repository.DisguiseTier
import com.janetseran.shroudedcompanion.data.repository.ForgeryType
import com.janetseran.shroudedcompanion.data.repository.OriginalArtQuality
import com.janetseran.shroudedcompanion.data.repository.PoisonEffectType
import com.janetseran.shroudedcompanion.data.repository.PotionType
import com.janetseran.shroudedcompanion.data.repository.SecurityItemTier
import com.janetseran.shroudedcompanion.data.model.WeaponDamageType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponType
import org.json.JSONArray
import org.json.JSONObject
import androidx.core.content.edit

class CharacterRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "shrouded_companion_prefs"
        private const val KEY_CHARACTERS = "key_characters_list"
        private const val KEY_LAST_OPENED_ID = "key_last_opened_character_id"
        private const val KEY_THEME_MODE = "key_app_theme_mode"
        private const val KEY_GM_INVENTORY = "key_gm_inventory"
        private const val KEY_GM_MAGIC_OBJECTS = "key_gm_magic_objects"
        private const val KEY_GM_CRAFTING_PROJECTS = "key_gm_crafting_projects"
    }

    private fun parseInventoryItemFromJsonObject(iObj: JSONObject): InventoryItem {
        val traitArr = iObj.optJSONArray("selectedTraitIds")
        val traitList = mutableListOf<String>()
        if (traitArr != null) {
            for (tIdx in 0 until traitArr.length()) {
                traitList.add(traitArr.getString(tIdx))
            }
        }

        val installedBatArr = iObj.optJSONArray("installedBatteryIds")
        val installedBatList = mutableListOf<String>()
        if (installedBatArr != null) {
            for (bIdx in 0 until installedBatArr.length()) {
                installedBatList.add(installedBatArr.getString(bIdx))
            }
        }

        val installedRuneArr = iObj.optJSONArray("installedRuneIds")
        val installedRuneList = mutableListOf<String>()
        if (installedRuneArr != null) {
            for (rIdx in 0 until installedRuneArr.length()) {
                installedRuneList.add(installedRuneArr.getString(rIdx))
            }
        }

        val toolSkillArr = iObj.optJSONArray("toolSkillIds")
        val toolSkillList = mutableListOf<String>()
        if (toolSkillArr != null) {
            for (sIdx in 0 until toolSkillArr.length()) {
                toolSkillList.add(toolSkillArr.getString(sIdx))
            }
        }

        val drObj = iObj.optJSONObject("damageReduction")
        val dr = if (drObj != null) {
            DamageReduction(
                physical = drObj.optInt("physical", 0),
                fire = drObj.optInt("fire", 0),
                ice = drObj.optInt("ice", 0),
                electric = drObj.optInt("electric", 0),
                light = drObj.optInt("light", 0),
                shadow = drObj.optInt("shadow", 0),
                universal = drObj.optInt("universal", 0)
            )
        } else DamageReduction()

        return InventoryItem(
            id = iObj.getString("id"),
            name = iObj.getString("name"),
            category = ItemCategory.fromString(iObj.optString("category")),
            tier = ItemTier.fromString(iObj.optString("tier")),
            isEquipped = iObj.optBoolean("isEquipped", false),
            weight = iObj.optInt("weight", 0),
            value = iObj.optInt("value", 0),
            armorType = ArmorType.fromString(iObj.optString("armorType")),
            shieldSize = if (iObj.has("shieldSize") && !iObj.isNull("shieldSize")) ShieldSize.fromString(iObj.getString("shieldSize")) else null,
            weaponType = if (iObj.has("weaponType") && !iObj.isNull("weaponType")) WeaponType.entries.find { it.name == iObj.getString("weaponType") } else null,
            weaponSize = if (iObj.has("weaponSize") && !iObj.isNull("weaponSize")) WeaponSize.fromString(iObj.getString("weaponSize")) else null,
            weaponDamageType = if (iObj.has("weaponDamageType") && !iObj.isNull("weaponDamageType")) WeaponDamageType.fromString(iObj.getString("weaponDamageType")) else null,
            selectedTraitIds = traitList,
            associatedSkillId = if (iObj.has("associatedSkillId") && !iObj.isNull("associatedSkillId")) iObj.getString("associatedSkillId") else null,
            batterySize = if (iObj.has("batterySize") && !iObj.isNull("batterySize")) BatterySize.fromString(iObj.getString("batterySize")) else null,
            capacity = iObj.optInt("capacity", 0),
            binding = iObj.optString("binding", ""),
            bindingValue = iObj.optDouble("bindingValue", 0.0),
            mpCapacity = iObj.optInt("mpCapacity", 0),
            installedBatteryIds = installedBatList,
            installedRuneIds = installedRuneList,
            attachedItemId = if (iObj.has("attachedItemId") && !iObj.isNull("attachedItemId")) iObj.getString("attachedItemId") else null,
            toolProperties = iObj.optString("toolProperties", ""),
            toolSize = if (iObj.has("toolSize") && !iObj.isNull("toolSize")) ToolSize.fromString(iObj.getString("toolSize")) else null,
            toolSkillIds = toolSkillList,
            skillBonus = iObj.optInt("skillBonus", 0),
            spellId = if (iObj.has("spellId") && !iObj.isNull("spellId")) iObj.getString("spellId") else null,
            isCraftingProject = iObj.optBoolean("isCraftingProject", false),
            cv = iObj.optInt("cv", 0),
            dc = iObj.optInt("dc", 0),
            craftCost = iObj.optInt("craftCost", 0),
            damageReduction = dr,
            shieldValue = iObj.optInt("shieldValue", 0),
            forgeryType = if (iObj.has("forgeryType") && !iObj.isNull("forgeryType")) ForgeryType.fromString(iObj.getString("forgeryType")) else null,
            disguiseTier = if (iObj.has("disguiseTier") && !iObj.isNull("disguiseTier")) DisguiseTier.fromString(iObj.getString("disguiseTier")) else null,
            artCopyTier = if (iObj.has("artCopyTier") && !iObj.isNull("artCopyTier")) ArtCopyTier.fromString(iObj.getString("artCopyTier")) else null,
            securityItemTier = if (iObj.has("securityItemTier") && !iObj.isNull("securityItemTier")) SecurityItemTier.fromString(iObj.getString("securityItemTier")) else null,
            originalArtQuality = if (iObj.has("originalArtQuality") && !iObj.isNull("originalArtQuality")) OriginalArtQuality.fromString(iObj.getString("originalArtQuality")) else null,
            originalArtSkillLevel = iObj.optInt("originalArtSkillLevel", 1),
            revealDc = iObj.optInt("revealDc", 0),
            revealDcBonus = iObj.optInt("revealDcBonus", 0),
            portionCount = iObj.optInt("portionCount", 1),
            volumePerPortionOz = iObj.optDouble("volumePerPortionOz", 0.0),
            prepDc = iObj.optInt("prepDc", 0),
            prepCv = iObj.optInt("prepCv", 0),
            prepCraftCost = iObj.optInt("prepCraftCost", 0),
            distillDc = iObj.optInt("distillDc", 0),
            distillCv = iObj.optInt("distillCv", 0),
            potionType = if (iObj.has("potionType") && !iObj.isNull("potionType")) PotionType.fromString(iObj.getString("potionType")) else null,
            resistanceDcBonus = iObj.optInt("resistanceDcBonus", 1),
            resistanceDcDisplay = iObj.optString("resistanceDcDisplay", ""),
            potionPotency = iObj.optInt("potionPotency", 1),
            potionSvLimit = iObj.optInt("potionSvLimit", 25),
            poisonEffect = if (iObj.has("poisonEffect") && !iObj.isNull("poisonEffect")) PoisonEffectType.fromString(iObj.getString("poisonEffect")) else null,
            poisonValue = iObj.optInt("poisonValue", 2),
            poisonTargetName = iObj.optString("poisonTargetName", ""),
            alcoholTaste = iObj.optInt("alcoholTaste", 1),
            alcoholPerOz = iObj.optDouble("alcoholPerOz", 0.1),
            potionEffectDescription = iObj.optString("potionEffectDescription", ""),
            perkLastingEffects = iObj.optBoolean("perkLastingEffects", false),
            perkMedicant = iObj.optBoolean("perkMedicant", false),
            perkPotent = iObj.optBoolean("perkPotent", false),
            perkHarmacist = iObj.optBoolean("perkHarmacist", false)
        )
    }

    private fun serializeInventoryItemToJsonObject(item: InventoryItem): JSONObject {
        val traitArr = JSONArray()
        for (tId in item.selectedTraitIds) {
            traitArr.put(tId)
        }

        val installedBatArr = JSONArray()
        for (bId in item.installedBatteryIds) {
            installedBatArr.put(bId)
        }

        val installedRuneArr = JSONArray()
        for (rId in item.installedRuneIds) {
            installedRuneArr.put(rId)
        }

        val toolSkillArr = JSONArray()
        for (sId in item.toolSkillIds) {
            toolSkillArr.put(sId)
        }

        val drObj = JSONObject().apply {
            put("physical", item.damageReduction.physical)
            put("fire", item.damageReduction.fire)
            put("ice", item.damageReduction.ice)
            put("electric", item.damageReduction.electric)
            put("light", item.damageReduction.light)
            put("shadow", item.damageReduction.shadow)
            put("universal", item.damageReduction.universal)
        }

        return JSONObject().apply {
            put("id", item.id)
            put("name", item.name)
            put("category", item.category.name)
            put("tier", item.tier.name)
            put("isEquipped", item.isEquipped)
            put("weight", item.weight)
            put("value", item.value)
            put("armorType", item.armorType?.name ?: JSONObject.NULL)
            put("shieldSize", item.shieldSize?.name ?: JSONObject.NULL)
            put("weaponType", item.weaponType?.name ?: JSONObject.NULL)
            put("weaponSize", item.weaponSize?.name ?: JSONObject.NULL)
            put("weaponDamageType", item.weaponDamageType?.name ?: JSONObject.NULL)
            put("selectedTraitIds", traitArr)
            put("associatedSkillId", item.associatedSkillId ?: JSONObject.NULL)
            put("batterySize", item.batterySize?.name ?: JSONObject.NULL)
            put("capacity", item.capacity)
            put("binding", item.binding)
            put("bindingValue", item.bindingValue)
            put("mpCapacity", item.mpCapacity)
            put("installedBatteryIds", installedBatArr)
            put("installedRuneIds", installedRuneArr)
            put("attachedItemId", item.attachedItemId ?: JSONObject.NULL)
            put("toolProperties", item.toolProperties)
            put("toolSize", item.toolSize?.name ?: JSONObject.NULL)
            put("toolSkillIds", toolSkillArr)
            put("skillBonus", item.skillBonus)
            put("spellId", item.spellId ?: JSONObject.NULL)
            put("isCraftingProject", item.isCraftingProject)
            put("cv", item.cv)
            put("dc", item.dc)
            put("craftCost", item.craftCost)
            put("damageReduction", drObj)
            put("shieldValue", item.shieldValue)
            put("forgeryType", item.forgeryType?.name ?: JSONObject.NULL)
            put("disguiseTier", item.disguiseTier?.name ?: JSONObject.NULL)
            put("artCopyTier", item.artCopyTier?.name ?: JSONObject.NULL)
            put("securityItemTier", item.securityItemTier?.name ?: JSONObject.NULL)
            put("originalArtQuality", item.originalArtQuality?.name ?: JSONObject.NULL)
            put("originalArtSkillLevel", item.originalArtSkillLevel)
            put("revealDc", item.revealDc)
            put("revealDcBonus", item.revealDcBonus)
            put("portionCount", item.portionCount)
            put("volumePerPortionOz", item.volumePerPortionOz)
            put("prepDc", item.prepDc)
            put("prepCv", item.prepCv)
            put("prepCraftCost", item.prepCraftCost)
            put("distillDc", item.distillDc)
            put("distillCv", item.distillCv)
            put("potionType", item.potionType?.name ?: JSONObject.NULL)
            put("resistanceDcBonus", item.resistanceDcBonus)
            put("resistanceDcDisplay", item.resistanceDcDisplay)
            put("potionPotency", item.potionPotency)
            put("potionSvLimit", item.potionSvLimit)
            put("poisonEffect", item.poisonEffect?.name ?: JSONObject.NULL)
            put("poisonValue", item.poisonValue)
            put("poisonTargetName", item.poisonTargetName)
            put("alcoholTaste", item.alcoholTaste)
            put("alcoholPerOz", item.alcoholPerOz)
            put("potionEffectDescription", item.potionEffectDescription)
            put("perkLastingEffects", item.perkLastingEffects)
            put("perkMedicant", item.perkMedicant)
            put("perkPotent", item.perkPotent)
            put("perkHarmacist", item.perkHarmacist)
        }
    }

    fun getAllCharacters(): List<CharacterProfile> {
        val jsonString = prefs.getString(KEY_CHARACTERS, null) ?: return emptyList()
        val list = mutableListOf<CharacterProfile>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val bgObj = obj.optJSONObject("background")
                val background = if (bgObj != null) {
                    CharacterBackground(
                        muscleComposition = HybridizationScale.fromString(bgObj.optString("muscleComposition")),
                        skinComposition = HybridizationScale.fromString(bgObj.optString("skinComposition")),
                        bloodType = HybridizationScale.fromString(bgObj.optString("blood_type")),
                        sight = HybridizationScale.fromString(bgObj.optString("sight")),
                        lightShadowVulnerability = HybridizationScale.fromString(bgObj.optString("lightShadowVulnerability")),
                        lightShadowMagic = HybridizationScale.fromString(bgObj.optString("lightShadowMagic")),
                        birthplace = bgObj.optString("birthplace", ""),
                        occupation = bgObj.optString("occupation", ""),
                        physicalAge = if (bgObj.has("physicalAge") && !bgObj.isNull("physicalAge")) bgObj.getInt("physicalAge") else null,
                        realAge = if (bgObj.has("realAge") && !bgObj.isNull("realAge")) bgObj.getInt("realAge") else null,
                        appearance = bgObj.optString("appearance", ""),
                        isCreationFinalized = bgObj.optBoolean("isCreationFinalized", false)
                    )
                } else {
                    CharacterBackground()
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
                } else {
                    CharacterAttributes()
                }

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
                                isPreludeSkill = itemObj.optBoolean("isPreludeSkill", false),
                                preludePerkId = if (itemObj.has("preludePerkId") && !itemObj.isNull("preludePerkId")) itemObj.getString("preludePerkId") else null,
                                science5bTargetSkillId = if (itemObj.has("science5bTargetSkillId") && !itemObj.isNull("science5bTargetSkillId")) itemObj.getString("science5bTargetSkillId") else null
                            )
                            skillsMap[skillId] = state
                        }
                    }
                    CharacterSkills(skillsMap = skillsMap, generalXp = genXp)
                } else {
                    CharacterSkills()
                }

                val invArr = obj.optJSONArray("inventory")
                val inventoryList = mutableListOf<InventoryItem>()
                if (invArr != null) {
                    for (j in 0 until invArr.length()) {
                        val iObj = invArr.getJSONObject(j)
                        val item = parseInventoryItemFromJsonObject(iObj)
                        inventoryList.add(item)
                    }
                }

                val projArr = obj.optJSONArray("craftingProjects")
                val projectList = mutableListOf<CraftingProject>()
                if (projArr != null) {
                    for (pIdx in 0 until projArr.length()) {
                        val pObj = projArr.getJSONObject(pIdx)
                        val assocItemObj = pObj.optJSONObject("associatedItem")
                        val assocItem = if (assocItemObj != null) {
                            parseInventoryItemFromJsonObject(assocItemObj)
                        } else null

                        val assocMagicObj = pObj.optJSONObject("associatedMagicObject")
                        val assocMagic = if (assocMagicObj != null) {
                            parseMagicObjectFromJsonObject(assocMagicObj)
                        } else null

                        val proj = CraftingProject(
                            id = pObj.getString("id"),
                            name = pObj.getString("name"),
                            itemName = pObj.optString("itemName", pObj.getString("name")),
                            projectType = CraftingProjectType.fromString(pObj.optString("projectType")),
                            skillId = pObj.optString("skillId", "craft"),
                            dc = pObj.optInt("dc", 10),
                            cv = pObj.optInt("cv", 50),
                            craftCost = pObj.optInt("craftCost", 10),
                            description = pObj.optString("description", ""),
                            progress = pObj.optInt("progress", 0),
                            associatedItem = assocItem,
                            associatedMagicObject = assocMagic,
                            createdAt = pObj.optLong("createdAt", System.currentTimeMillis())
                        )
                        projectList.add(proj)
                    }
                }

                val magicArr = obj.optJSONArray("magicObjects")
                val magicList = mutableListOf<MagicObject>()
                if (magicArr != null) {
                    for (mIdx in 0 until magicArr.length()) {
                        val mObj = magicArr.getJSONObject(mIdx)
                        val shapeType = SpellShapeType.fromString(mObj.optString("shapeType"))
                        val shapeMeters = mObj.optInt("shapeMeters", 0)

                        val mObjItem = MagicObject(
                            id = mObj.getString("id"),
                            name = mObj.getString("name"),
                            type = MagicType.fromString(mObj.optString("type")),
                            runeType = if (mObj.has("runeType") && !mObj.isNull("runeType")) RuneType.fromString(mObj.getString("runeType")) else null,
                            isEquipped = mObj.optBoolean("isEquipped", false),
                            attachedItemId = if (mObj.has("attachedItemId") && !mObj.isNull("attachedItemId")) mObj.getString("attachedItemId") else null,
                            associatedSkillId = mObj.getString("associatedSkillId"),
                            frameId = mObj.getString("frameId"),
                            glyphId = mObj.getString("glyphId"),
                            potency = mObj.optInt("potency", 1),
                            wrap = mObj.optInt("wrap", 0),
                            crafterInt = mObj.optInt("crafterInt", 5),
                            crafterRunesSkill = mObj.optInt("crafterRunesSkill", 5),
                            coherence = mObj.optInt("coherence", 0),
                            useGestures = mObj.optBoolean("useGestures", false),
                            useVoice = mObj.optBoolean("useVoice", false),
                            range = SpellRange.fromString(mObj.optString("range")),
                            duration = SpellDuration.fromString(mObj.optString("duration")),
                            shape = SpellShape(shapeType, shapeMeters),
                            sv = mObj.optInt("sv", 0),
                            dc = mObj.optInt("dc", 0),
                            cv = mObj.optInt("cv", 0),
                            craftCost = mObj.optInt("craftCost", 0),
                            shortDescription = mObj.optString("shortDescription", ""),
                            longDescription = mObj.optString("longDescription", ""),
                            userComment = mObj.optString("userComment", ""),
                            createdAt = mObj.optLong("createdAt", System.currentTimeMillis())
                        )
                        magicList.add(mObjItem)
                    }
                }

                val moneyObj = obj.optJSONObject("money")
                val money = if (moneyObj != null) {
                    CharacterMoney(
                        cash = moneyObj.optInt("cash", 0),
                        banked = moneyObj.optInt("banked", 0),
                        valuables = moneyObj.optInt("valuables", 0)
                    )
                } else {
                    CharacterMoney()
                }

                val character = CharacterProfile(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    background = background,
                    attributes = attributes,
                    skills = skills,
                    inventory = inventoryList,
                    craftingProjects = projectList,
                    magicObjects = magicList,
                    money = money,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    lastOpenedAt = obj.optLong("lastOpenedAt", System.currentTimeMillis())
                )
                list.add(character)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list.sortedByDescending { it.lastOpenedAt }
    }

    fun getCharacterById(id: String): CharacterProfile? {
        return getAllCharacters().find { it.id == id }
    }

    fun saveCharacter(character: CharacterProfile) {
        val characters = getAllCharacters().toMutableList()
        val index = characters.indexOfFirst { it.id == character.id }
        if (index >= 0) {
            characters[index] = character
        } else {
            characters.add(character)
        }
        saveCharactersList(characters)
    }

    fun deleteCharacter(id: String) {
        val characters = getAllCharacters().filter { it.id != id }
        saveCharactersList(characters)
        if (getLastOpenedCharacterId() == id) {
            setLastOpenedCharacterId(characters.firstOrNull()?.id)
        }
    }

    private fun saveCharactersList(list: List<CharacterProfile>) {
        val jsonArray = JSONArray()
        for (char in list) {
            val bg = char.background
            val bgObj = JSONObject().apply {
                put("muscleComposition", bg.muscleComposition.name)
                put("skinComposition", bg.skinComposition.name)
                put("blood_type", bg.bloodType.name)
                put("sight", bg.sight.name)
                put("lightShadowVulnerability", bg.lightShadowVulnerability.name)
                put("lightShadowMagic", bg.lightShadowMagic.name)
                put("birthplace", bg.birthplace)
                put("occupation", bg.occupation)
                put("physicalAge", bg.physicalAge ?: JSONObject.NULL)
                put("realAge", bg.realAge ?: JSONObject.NULL)
                put("appearance", bg.appearance)
                put("isCreationFinalized", bg.isCreationFinalized)
            }

            val attr = char.attributes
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
                for ((skillId, state) in char.skills.skillsMap) {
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
                        put("preludePerkId", state.preludePerkId ?: JSONObject.NULL)
                        put("science5bTargetSkillId", state.science5bTargetSkillId ?: JSONObject.NULL)
                    }
                    put(skillId, sObj)
                }
            }
            val skillsObj = JSONObject().apply {
                put("generalXp", char.skills.generalXp)
                put("skillsMap", skillsMapJson)
            }

            val invJsonArray = JSONArray()
            for (item in char.inventory) {
                invJsonArray.put(serializeInventoryItemToJsonObject(item))
            }

            val projJsonArray = JSONArray()
            for (proj in char.craftingProjects) {
                val pObj = JSONObject().apply {
                    put("id", proj.id)
                    put("name", proj.name)
                    put("itemName", proj.itemName)
                    put("projectType", proj.projectType.name)
                    put("skillId", proj.skillId)
                    put("dc", proj.dc)
                    put("cv", proj.cv)
                    put("craftCost", proj.craftCost)
                    put("description", proj.description)
                    put("progress", proj.progress)
                    put("createdAt", proj.createdAt)
                    if (proj.associatedItem != null) {
                        put("associatedItem", serializeInventoryItemToJsonObject(proj.associatedItem))
                    }
                    if (proj.associatedMagicObject != null) {
                        put("associatedMagicObject", serializeMagicObjectToJsonObject(proj.associatedMagicObject))
                    }
                }
                projJsonArray.put(pObj)
            }

            val magicJsonArray = JSONArray()
            for (mObj in char.magicObjects) {
                val mObjJson = JSONObject().apply {
                    put("id", mObj.id)
                    put("name", mObj.name)
                    put("type", mObj.type.name)
                    put("runeType", mObj.runeType?.name ?: JSONObject.NULL)
                    put("isEquipped", mObj.isEquipped)
                    put("attachedItemId", mObj.attachedItemId ?: JSONObject.NULL)
                    put("associatedSkillId", mObj.associatedSkillId)
                    put("frameId", mObj.frameId)
                    put("glyphId", mObj.glyphId)
                    put("potency", mObj.potency)
                    put("wrap", mObj.wrap)
                    put("crafterInt", mObj.crafterInt)
                    put("crafterRunesSkill", mObj.crafterRunesSkill)
                    put("coherence", mObj.coherence)
                    put("useGestures", mObj.useGestures)
                    put("useVoice", mObj.useVoice)
                    put("range", mObj.range.name)
                    put("duration", mObj.duration.name)
                    put("shapeType", mObj.shape.type.name)
                    put("shapeMeters", mObj.shape.meters)
                    put("sv", mObj.sv)
                    put("dc", mObj.dc)
                    put("cv", mObj.cv)
                    put("craftCost", mObj.craftCost)
                    put("shortDescription", mObj.shortDescription)
                    put("longDescription", mObj.longDescription)
                    put("userComment", mObj.userComment)
                    put("createdAt", mObj.createdAt)
                }
                magicJsonArray.put(mObjJson)
            }

            val moneyObj = JSONObject().apply {
                put("cash", char.money.cash)
                put("banked", char.money.banked)
                put("valuables", char.money.valuables)
            }

            val obj = JSONObject().apply {
                put("id", char.id)
                put("name", char.name)
                put("background", bgObj)
                put("attributes", attrObj)
                put("skills", skillsObj)
                put("inventory", invJsonArray)
                put("craftingProjects", projJsonArray)
                put("magicObjects", magicJsonArray)
                put("money", moneyObj)
                put("createdAt", char.createdAt)
                put("lastOpenedAt", char.lastOpenedAt)
            }
            jsonArray.put(obj)
        }
        prefs.edit { putString(KEY_CHARACTERS, jsonArray.toString()) }
    }

    fun getLastOpenedCharacterId(): String? {
        return prefs.getString(KEY_LAST_OPENED_ID, null)
    }

    fun setLastOpenedCharacterId(id: String?) {
        prefs.edit { putString(KEY_LAST_OPENED_ID, id) }
    }

    fun getThemeMode(): AppThemeMode {
        val saved = prefs.getString(KEY_THEME_MODE, null)
        return AppThemeMode.fromString(saved)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit { putString(KEY_THEME_MODE, mode.name) }
    }

    // --- GM Persistence Methods ---

    fun parseMagicObjectFromJsonObject(mObj: JSONObject): MagicObject {
        val shapeType = SpellShapeType.fromString(mObj.optString("shapeType"))
        val shapeMeters = mObj.optInt("shapeMeters", 0)

        return MagicObject(
            id = mObj.getString("id"),
            name = mObj.getString("name"),
            type = MagicType.fromString(mObj.optString("type")),
            runeType = if (mObj.has("runeType") && !mObj.isNull("runeType")) RuneType.fromString(mObj.getString("runeType")) else null,
            isEquipped = mObj.optBoolean("isEquipped", false),
            attachedItemId = if (mObj.has("attachedItemId") && !mObj.isNull("attachedItemId")) mObj.getString("attachedItemId") else null,
            associatedSkillId = mObj.getString("associatedSkillId"),
            frameId = mObj.getString("frameId"),
            glyphId = mObj.getString("glyphId"),
            potency = mObj.optInt("potency", 1),
            wrap = mObj.optInt("wrap", 0),
            crafterInt = mObj.optInt("crafterInt", 5),
            crafterRunesSkill = mObj.optInt("crafterRunesSkill", 5),
            coherence = mObj.optInt("coherence", 0),
            useGestures = mObj.optBoolean("useGestures", false),
            useVoice = mObj.optBoolean("useVoice", false),
            range = SpellRange.fromString(mObj.optString("range")),
            duration = SpellDuration.fromString(mObj.optString("duration")),
            shape = SpellShape(shapeType, shapeMeters),
            sv = mObj.optInt("sv", 0),
            dc = mObj.optInt("dc", 0),
            cv = mObj.optInt("cv", 0),
            craftCost = mObj.optInt("craftCost", 0),
            shortDescription = mObj.optString("shortDescription", ""),
            longDescription = mObj.optString("longDescription", ""),
            userComment = mObj.optString("userComment", ""),
            createdAt = mObj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    fun serializeMagicObjectToJsonObject(mObj: MagicObject): JSONObject {
        return JSONObject().apply {
            put("id", mObj.id)
            put("name", mObj.name)
            put("type", mObj.type.name)
            put("runeType", mObj.runeType?.name ?: JSONObject.NULL)
            put("isEquipped", mObj.isEquipped)
            put("attachedItemId", mObj.attachedItemId ?: JSONObject.NULL)
            put("associatedSkillId", mObj.associatedSkillId)
            put("frameId", mObj.frameId)
            put("glyphId", mObj.glyphId)
            put("potency", mObj.potency)
            put("wrap", mObj.wrap)
            put("crafterInt", mObj.crafterInt)
            put("crafterRunesSkill", mObj.crafterRunesSkill)
            put("coherence", mObj.coherence)
            put("useGestures", mObj.useGestures)
            put("useVoice", mObj.useVoice)
            put("range", mObj.range.name)
            put("duration", mObj.duration.name)
            put("shapeType", mObj.shape.type.name)
            put("shapeMeters", mObj.shape.meters)
            put("sv", mObj.sv)
            put("dc", mObj.dc)
            put("cv", mObj.cv)
            put("craftCost", mObj.craftCost)
            put("shortDescription", mObj.shortDescription)
            put("longDescription", mObj.longDescription)
            put("userComment", mObj.userComment)
            put("createdAt", mObj.createdAt)
        }
    }

    fun parseCraftingProjectFromJsonObject(pObj: JSONObject): CraftingProject {
        val assocItemObj = pObj.optJSONObject("associatedItem")
        val assocItem = if (assocItemObj != null) {
            parseInventoryItemFromJsonObject(assocItemObj)
        } else null

        val assocMagicObj = pObj.optJSONObject("associatedMagicObject")
        val assocMagic = if (assocMagicObj != null) {
            parseMagicObjectFromJsonObject(assocMagicObj)
        } else null

        return CraftingProject(
            id = pObj.getString("id"),
            name = pObj.getString("name"),
            itemName = pObj.optString("itemName", pObj.getString("name")),
            projectType = CraftingProjectType.fromString(pObj.optString("projectType")),
            skillId = pObj.optString("skillId", "craft"),
            dc = pObj.optInt("dc", 10),
            cv = pObj.optInt("cv", 50),
            craftCost = pObj.optInt("craftCost", 10),
            description = pObj.optString("description", ""),
            progress = pObj.optInt("progress", 0),
            associatedItem = assocItem,
            associatedMagicObject = assocMagic,
            createdAt = pObj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    fun serializeCraftingProjectToJsonObject(proj: CraftingProject): JSONObject {
        return JSONObject().apply {
            put("id", proj.id)
            put("name", proj.name)
            put("itemName", proj.itemName)
            put("projectType", proj.projectType.name)
            put("skillId", proj.skillId)
            put("dc", proj.dc)
            put("cv", proj.cv)
            put("craftCost", proj.craftCost)
            put("description", proj.description)
            put("progress", proj.progress)
            put("createdAt", proj.createdAt)
            if (proj.associatedItem != null) {
                put("associatedItem", serializeInventoryItemToJsonObject(proj.associatedItem))
            }
            if (proj.associatedMagicObject != null) {
                put("associatedMagicObject", serializeMagicObjectToJsonObject(proj.associatedMagicObject))
            }
        }
    }

    fun getGMInventory(): List<InventoryItem> {
        val jsonString = prefs.getString(KEY_GM_INVENTORY, null) ?: return emptyList()
        val list = mutableListOf<InventoryItem>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                list.add(parseInventoryItemFromJsonObject(jsonArray.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveGMInventory(list: List<InventoryItem>) {
        val jsonArray = JSONArray()
        for (item in list) {
            jsonArray.put(serializeInventoryItemToJsonObject(item))
        }
        prefs.edit { putString(KEY_GM_INVENTORY, jsonArray.toString()) }
    }

    fun getGMMagicObjects(): List<MagicObject> {
        val jsonString = prefs.getString(KEY_GM_MAGIC_OBJECTS, null) ?: return emptyList()
        val list = mutableListOf<MagicObject>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                list.add(parseMagicObjectFromJsonObject(jsonArray.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveGMMagicObjects(list: List<MagicObject>) {
        val jsonArray = JSONArray()
        for (mObj in list) {
            jsonArray.put(serializeMagicObjectToJsonObject(mObj))
        }
        prefs.edit { putString(KEY_GM_MAGIC_OBJECTS, jsonArray.toString()) }
    }

    fun getGMCraftingProjects(): List<CraftingProject> {
        val jsonString = prefs.getString(KEY_GM_CRAFTING_PROJECTS, null) ?: return emptyList()
        val list = mutableListOf<CraftingProject>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                list.add(parseCraftingProjectFromJsonObject(jsonArray.getJSONObject(i)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveGMCraftingProjects(list: List<CraftingProject>) {
        val jsonArray = JSONArray()
        for (proj in list) {
            jsonArray.put(serializeCraftingProjectToJsonObject(proj))
        }
        prefs.edit { putString(KEY_GM_CRAFTING_PROJECTS, jsonArray.toString()) }
    }

    fun exportAllDataAsJson(): String {
        val root = JSONObject().apply {
            put("version", 1)
            put("timestamp", System.currentTimeMillis())
            put("characters", JSONArray(prefs.getString(KEY_CHARACTERS, "[]")))
            put("gmInventory", JSONArray(prefs.getString(KEY_GM_INVENTORY, "[]")))
            put("gmMagicObjects", JSONArray(prefs.getString(KEY_GM_MAGIC_OBJECTS, "[]")))
            put("gmCraftingProjects", JSONArray(prefs.getString(KEY_GM_CRAFTING_PROJECTS, "[]")))
            if (prefs.contains(KEY_LAST_OPENED_ID)) {
                put("lastOpenedCharacterId", prefs.getString(KEY_LAST_OPENED_ID, null))
            }
            if (prefs.contains(KEY_THEME_MODE)) {
                put("themeMode", prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM_DEFAULT.name))
            }
        }
        return root.toString(2)
    }

    fun importAllDataFromJson(jsonData: String): Boolean {
        return try {
            val root = JSONObject(jsonData)
            prefs.edit {
                if (root.has("characters")) {
                    putString(KEY_CHARACTERS, root.getJSONArray("characters").toString())
                }
                if (root.has("gmInventory")) {
                    putString(KEY_GM_INVENTORY, root.getJSONArray("gmInventory").toString())
                }
                if (root.has("gmMagicObjects")) {
                    putString(KEY_GM_MAGIC_OBJECTS, root.getJSONArray("gmMagicObjects").toString())
                }
                if (root.has("gmCraftingProjects")) {
                    putString(KEY_GM_CRAFTING_PROJECTS, root.getJSONArray("gmCraftingProjects").toString())
                }
                if (root.has("lastOpenedCharacterId") && !root.isNull("lastOpenedCharacterId")) {
                    putString(KEY_LAST_OPENED_ID, root.getString("lastOpenedCharacterId"))
                } else {
                    remove(KEY_LAST_OPENED_ID)
                }
                if (root.has("themeMode")) {
                    putString(KEY_THEME_MODE, root.getString("themeMode"))
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
