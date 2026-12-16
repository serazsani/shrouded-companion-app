package com.janetseran.shroudedcompanion.data.calculator

import com.janetseran.shroudedcompanion.data.model.AnimalRatingConfig
import com.janetseran.shroudedcompanion.data.model.AnimalRules
import com.janetseran.shroudedcompanion.data.model.AttributeKey
import com.janetseran.shroudedcompanion.data.model.CalculatedShieldStats
import com.janetseran.shroudedcompanion.data.model.CalculatedWeaponStats
import com.janetseran.shroudedcompanion.data.model.CharacterProfile
import com.janetseran.shroudedcompanion.data.model.CharacterSkills
import com.janetseran.shroudedcompanion.data.model.DamageReduction
import com.janetseran.shroudedcompanion.data.model.EncounterBaselineType
import com.janetseran.shroudedcompanion.data.model.EncounterProfile
import com.janetseran.shroudedcompanion.data.model.EncounterTrait
import com.janetseran.shroudedcompanion.data.model.HybridizationScale
import com.janetseran.shroudedcompanion.data.model.InventoryItem
import com.janetseran.shroudedcompanion.data.model.ItemCategory
import com.janetseran.shroudedcompanion.data.model.MagicObject
import com.janetseran.shroudedcompanion.data.model.SpellRange
import com.janetseran.shroudedcompanion.data.model.WeaponDamageType
import com.janetseran.shroudedcompanion.data.model.WeaponSize
import com.janetseran.shroudedcompanion.data.model.WeaponType
import com.janetseran.shroudedcompanion.data.repository.ArmorRepository
import com.janetseran.shroudedcompanion.data.repository.EncounterRepository
import com.janetseran.shroudedcompanion.data.repository.MagicRepository
import com.janetseran.shroudedcompanion.data.repository.WeaponsRepository

data class WeaponDmgResult(
    val totalDmg: Int,
    val bonusDmgStr: String? = null
)

data class SpellDmgResult(
    val value: Int,
    val label: String
)

data class CalculatedCharacterStats(
    val muscleScale: HybridizationScale,
    val trainedPerkIds: Set<String>,
    // Attributes
    val str: Int,
    val vit: Int,
    val wil: Int,
    val res: Int,
    val agi: Int,
    val intVal: Int,
    val cha: Int,
    val pow: Int,
    val igr: Int,
    // Skill Levels
    val endSkillLevel: Int,
    val tacticsSkillLevel: Int,
    val concSkillLevel: Int,
    val stabSkillLevel: Int,
    val scresistSkillLevel: Int,
    val scTransferSkillLevel: Int,
    // Core Derived Stats
    val maxHp: Int,
    val initiative: Int,
    val br: Int,
    val mr: Int,
    val sr: Int,
    val er: Int,
    val armorCarryBonus: Int,
    val carryCapacity: Int,
    val totalEquippedWeight: Int,
    val encumbranceLevel: String,
    val agiReduction: Int,
    val effectiveAgi: Int,
    val combatActions: Int,
    val magicActions: Int,
    val muscleModifier: Int,
    val calculatedBodyWeight: Int,
    val regen: Int,
    val regenWithTransfer: Int,
    val totalDr: DamageReduction
)

data class CalculatedEncounterStats(
    val isAnimal: Boolean,
    val isConstruct: Boolean,
    val isNpc: Boolean,
    val animalConfig: AnimalRatingConfig,
    // Attributes
    val str: Int,
    val agi: Int,
    val vit: Int,
    val intVal: Int,
    val wil: Int,
    val cha: Int,
    val res: Int,
    val pow: Int,
    val igr: Int,
    // Trait details
    val traitCounts: Map<String, Int>,
    val selectedTraitsList: List<EncounterTrait>,
    val resolvedTraits: List<String>,
    val traitsSummary: String,
    val traitHpBonus: Int,
    // Skills & Perks
    val enduranceLvl: Int,
    val concLvl: Int,
    val stabLvl: Int,
    val resistLvl: Int,
    val tacticsLvl: Int,
    val unarmedSkillLevel: Int,
    val hasEmpathy5b: Boolean,
    val hasEnd5b: Boolean,
    val hasEnd10b: Boolean,
    // Core Derived Stats
    val maxHp: Int,
    val initiative: Int,
    val br: Int,
    val mr: Int,
    val sr: Int,
    val er: Int,
    val traitCaBonus: Int,
    val cas: Int,
    val mas: Int,
    // Damage Reduction Breakdown
    val armorDr: DamageReduction,
    val traitDr: DamageReduction,
    val totalDr: DamageReduction,
    // Default Unarmed Attack & Damage
    val unarmedAtk: Int,
    val unarmedDmg: Int
)

object StatCalculator {

    fun calculateCharacterStats(character: CharacterProfile): CalculatedCharacterStats {
        val muscleScale = character.background.muscleComposition
        val trainedPerkIds = character.skills.skillsMap.values.flatMap { it.selectedPerkIds }.toSet()

        val str = character.attributes.getCurrentValue(AttributeKey.STR, muscleScale)
        val vit = character.attributes.getCurrentValue(AttributeKey.VIT, muscleScale)
        val wil = character.attributes.getCurrentValue(AttributeKey.WIL, muscleScale)
        val res = character.attributes.getCurrentValue(AttributeKey.RES, muscleScale)
        val agi = character.attributes.getCurrentValue(AttributeKey.AGI, muscleScale)
        val intVal = character.attributes.getCurrentValue(AttributeKey.INT, muscleScale)
        val cha = character.attributes.getCurrentValue(AttributeKey.CHA, muscleScale)
        val pow = character.attributes.getCurrentValue(AttributeKey.POW, muscleScale)
        val igr = character.attributes.getCurrentValue(AttributeKey.IGR, muscleScale).let { if (it > 0) it else 0 }

        val endSkillLevel = character.skills.getSkillState("end").level
        val tacticsSkillLevel = character.skills.getSkillState("tactics").level
        val concSkillLevel = character.skills.getSkillState("conc").level
        val stabSkillLevel = character.skills.getSkillState("stab").level
        val scresistSkillLevel = character.skills.getSkillState("scresist").level
        val scTransferSkillLevel = character.skills.getSkillState("sctransfer").level

        val hasEnd5a = trainedPerkIds.contains("end5a")
        val hasEnd10a = trainedPerkIds.contains("end10a")
        val hasEnd5b = trainedPerkIds.contains("end5b")
        val hasEnd10b = trainedPerkIds.contains("end10b")
        val hasEmpathy5b = trainedPerkIds.contains("empathy5b")

        val maxHp = vit + wil + res + (if (hasEnd5b) endSkillLevel else 0) + (if (hasEnd10b) vit else 0)
        val initiative = agi + intVal + tacticsSkillLevel + (if (hasEmpathy5b) cha else 0)

        val br = vit + endSkillLevel
        val mr = wil + concSkillLevel
        val sr = res + stabSkillLevel
        val er = pow + scresistSkillLevel

        val armorCarryBonus = character.inventory
            .filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS && it.armorType != null }
            .sumOf { item ->
                val traits = item.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
                traits.sumOf { it.carryModifier }
            }

        val carryCapacity = str + (if (hasEnd5a) endSkillLevel / 2 else 0) + (if (hasEnd10a) str else 0) + armorCarryBonus

        val totalEquippedWeight = character.inventory
            .filter { it.isEquipped && it.attachedItemId == null }
            .sumOf { item ->
                val baseW = when (item.category) {
                    ItemCategory.WEAPONS -> if (item.weaponType != null && item.weaponSize != null) {
                        val traits = item.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
                        WeaponsRepository.calculateWeaponStats(item.weaponType, item.weaponSize, item.weaponDamageType, item.tier, traits).weight
                    } else item.weight
                    ItemCategory.ARMOR_SHIELDS -> when {
                        item.armorType != null -> {
                            val traits = item.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_ARMOR_TRAITS.find { it.id == tId } }
                            ArmorRepository.calculateArmorStats(item.armorType, item.tier, traits).weight
                        }
                        item.shieldSize != null -> {
                            val traits = item.selectedTraitIds.mapNotNull { tId -> ArmorRepository.ALL_SHIELD_TRAITS.find { it.id == tId } }
                            ArmorRepository.calculateShieldStats(item.shieldSize, item.tier, traits).weight
                        }
                        else -> item.weight
                    }
                    else -> item.weight
                }
                val installedBatteriesW = character.inventory
                    .filter { it.category == ItemCategory.BATTERIES && (it.attachedItemId == item.id || item.installedBatteryIds.contains(it.id)) }
                    .sumOf { it.weight }
                baseW + installedBatteriesW
            }

        val encumbranceLevel = when {
            totalEquippedWeight <= carryCapacity -> "None"
            totalEquippedWeight <= carryCapacity + 2 -> "Light"
            totalEquippedWeight <= carryCapacity * 2 -> "Heavy"
            else -> "Over"
        }

        val agiReduction = when (encumbranceLevel) {
            "None" -> 0
            "Light" -> 1
            "Heavy" -> 4
            else -> 0
        }

        val effectiveAgi = (agi - agiReduction).coerceAtLeast(0)

        val combatActions = if (encumbranceLevel == "Over") {
            0
        } else {
            (effectiveAgi / 4) + 1
        }

        val magicActions = pow / 4

        val muscleModifier = when (muscleScale) {
            HybridizationScale.PURE_HUMAN -> -3
            HybridizationScale.MOSTLY_HUMAN -> -1
            HybridizationScale.PURE_GRAY -> 0
            HybridizationScale.MOSTLY_SHADE -> 1
            HybridizationScale.PURE_SHADE -> 3
        }
        val calculatedBodyWeight = 10 + str + vit + muscleModifier

        val regen = pow / 2
        val regenWithTransfer = regen + scTransferSkillLevel / 2

        val equippedArmorsAndShields = character.inventory.filter { it.isEquipped && it.category == ItemCategory.ARMOR_SHIELDS }
        var phys = 0
        var fire = 0
        var ice = 0
        var elec = 0
        var light = 0
        var shadow = 0
        var univ = 0

        phys += when (character.background.skinComposition) {
            HybridizationScale.PURE_HUMAN -> 0
            HybridizationScale.MOSTLY_HUMAN -> 1
            HybridizationScale.PURE_GRAY -> 2
            HybridizationScale.MOSTLY_SHADE -> 2
            HybridizationScale.PURE_SHADE -> 3
        }

        for (item in equippedArmorsAndShields) {
            val dr = item.damageReduction
            phys += dr.physical
            fire += dr.fire
            ice += dr.ice
            elec += dr.electric
            light += dr.light
            shadow += dr.shadow
            univ += dr.universal
        }

        if (hasEnd5b) univ += 1
        if (hasEnd10b) univ += 1

        val totalDr = DamageReduction(
            physical = phys,
            fire = fire,
            ice = ice,
            electric = elec,
            light = light,
            shadow = shadow,
            universal = univ
        )

        return CalculatedCharacterStats(
            muscleScale = muscleScale,
            trainedPerkIds = trainedPerkIds,
            str = str,
            vit = vit,
            wil = wil,
            res = res,
            agi = agi,
            intVal = intVal,
            cha = cha,
            pow = pow,
            igr = igr,
            endSkillLevel = endSkillLevel,
            tacticsSkillLevel = tacticsSkillLevel,
            concSkillLevel = concSkillLevel,
            stabSkillLevel = stabSkillLevel,
            scresistSkillLevel = scresistSkillLevel,
            scTransferSkillLevel = scTransferSkillLevel,
            maxHp = maxHp,
            initiative = initiative,
            br = br,
            mr = mr,
            sr = sr,
            er = er,
            armorCarryBonus = armorCarryBonus,
            carryCapacity = carryCapacity,
            totalEquippedWeight = totalEquippedWeight,
            encumbranceLevel = encumbranceLevel,
            agiReduction = agiReduction,
            effectiveAgi = effectiveAgi,
            combatActions = combatActions,
            magicActions = magicActions,
            muscleModifier = muscleModifier,
            calculatedBodyWeight = calculatedBodyWeight,
            regen = regen,
            regenWithTransfer = regenWithTransfer,
            totalDr = totalDr
        )
    }

    fun calculateEncounterStats(
        encounter: EncounterProfile,
        gmInventory: List<InventoryItem> = emptyList(),
        gmMagicObjects: List<MagicObject> = emptyList()
    ): CalculatedEncounterStats {
        val isAnimal = encounter.baselineType == EncounterBaselineType.ANIMAL
        val isConstruct = encounter.baselineType == EncounterBaselineType.CONSTRUCT
        val isNpc = encounter.baselineType == EncounterBaselineType.PERSON
        val animalConfig = AnimalRules.getConfig(encounter.challengeRating)

        val str = encounter.attributes.currentValues[AttributeKey.STR] ?: encounter.attributes.rawLevels[AttributeKey.STR] ?: (if (isConstruct) 0 else 1)
        val agi = encounter.attributes.currentValues[AttributeKey.AGI] ?: encounter.attributes.rawLevels[AttributeKey.AGI] ?: (if (isConstruct) 0 else 1)
        val vit = encounter.attributes.currentValues[AttributeKey.VIT] ?: encounter.attributes.rawLevels[AttributeKey.VIT] ?: (if (isConstruct) 0 else 1)
        val intVal = encounter.attributes.currentValues[AttributeKey.INT] ?: encounter.attributes.rawLevels[AttributeKey.INT] ?: (if (isConstruct) 0 else 1)
        val wil = encounter.attributes.currentValues[AttributeKey.WIL] ?: encounter.attributes.rawLevels[AttributeKey.WIL] ?: (if (isConstruct) 0 else 1)
        val cha = encounter.attributes.currentValues[AttributeKey.CHA] ?: encounter.attributes.rawLevels[AttributeKey.CHA] ?: (if (isConstruct) 0 else 1)
        val res = encounter.attributes.currentValues[AttributeKey.RES] ?: encounter.attributes.rawLevels[AttributeKey.RES] ?: (if (isConstruct) 0 else 1)
        val pow = encounter.attributes.currentValues[AttributeKey.POW] ?: encounter.attributes.rawLevels[AttributeKey.POW] ?: (if (isConstruct) 0 else 1)
        val igr = encounter.attributes.currentValues[AttributeKey.IGR] ?: encounter.attributes.rawLevels[AttributeKey.IGR] ?: (if (isConstruct) 0 else 1)

        val traitCounts = encounter.selectedTraitIds.groupingBy { it }.eachCount()
        val selectedTraitsList = encounter.selectedTraitIds.mapNotNull { tId ->
            EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
        }
        val resolvedTraits = traitCounts.mapNotNull { (tId, count) ->
            val trait = EncounterRepository.ALL_ENCOUNTER_TRAITS.find { it.id == tId }
            if (trait != null) {
                if (count > 1) "${trait.name} × $count" else trait.name
            } else null
        }
        val traitsSummary = if (resolvedTraits.isNotEmpty()) resolvedTraits.joinToString(", ") else "None"

        val ratingIndex = encounter.challengeRating.ordinal
        val traitHpBonus = selectedTraitsList.sumOf { it.hpBonus + it.hpBonusPerRating * (ratingIndex + 1) }

        val enduranceLvl = encounter.skills.getSkillState("end").level
        val concLvl = encounter.skills.getSkillState("conc").level
        val stabLvl = encounter.skills.getSkillState("stab").level
        val resistLvl = encounter.skills.getSkillState("scresist").level
        val tacticsLvl = encounter.skills.getSkillState("tactics").level
        val unarmedSkillLevel = encounter.skills.getSkillState("unarmed").level

        val hasEmpathy5b = encounter.skills.getSkillState("empathy").selectedPerkIds.contains("empathy5b")
        val hasEnd5b = encounter.skills.getSkillState("end").selectedPerkIds.contains("end5b")
        val hasEnd10b = encounter.skills.getSkillState("end").selectedPerkIds.contains("end10b")

        val maxHp = when {
            isConstruct -> vit * 3 + traitHpBonus
            isAnimal -> vit + wil + res + animalConfig.baseHp + traitHpBonus + (if (selectedTraitsList.any { it.isDoubleVit }) vit else 0)
            else -> vit + wil + res + (if (hasEnd5b) enduranceLvl else 0) + (if (hasEnd10b) vit else 0) + traitHpBonus
        }

        val initiative = agi + intVal + tacticsLvl + (if (hasEmpathy5b) cha else 0)

        val br = if (isConstruct) vit else vit + enduranceLvl
        val mr = if (isConstruct) concLvl * 2 else wil + concLvl
        val sr = if (isConstruct) stabLvl else res + stabLvl
        val er = if (isConstruct) resistLvl * 2 else pow + resistLvl

        val traitCaBonus = selectedTraitsList.sumOf { it.caBonus }

        val cas = (agi / 4) + 1 + traitCaBonus
        val mas = pow / 4

        val assignedSoft = encounter.assignedSoftArmorId?.let { id -> gmInventory.find { it.id == id } }
        val assignedHard = encounter.assignedHardArmorId?.let { id -> gmInventory.find { it.id == id } }

        val armorDr = DamageReduction(
            physical = (assignedSoft?.damageReduction?.physical ?: 0) + (assignedHard?.damageReduction?.physical ?: 0),
            fire = (assignedSoft?.damageReduction?.fire ?: 0) + (assignedHard?.damageReduction?.fire ?: 0),
            ice = (assignedSoft?.damageReduction?.ice ?: 0) + (assignedHard?.damageReduction?.ice ?: 0),
            electric = (assignedSoft?.damageReduction?.electric ?: 0) + (assignedHard?.damageReduction?.electric ?: 0),
            light = (assignedSoft?.damageReduction?.light ?: 0) + (assignedHard?.damageReduction?.light ?: 0),
            shadow = (assignedSoft?.damageReduction?.shadow ?: 0) + (assignedHard?.damageReduction?.shadow ?: 0),
            universal = (assignedSoft?.damageReduction?.universal ?: 0) + (assignedHard?.damageReduction?.universal ?: 0)
        )

        val traitDr = DamageReduction(
            physical = selectedTraitsList.sumOf { it.damageReduction.physical + it.physDrPerRating * (ratingIndex + 1) },
            fire = selectedTraitsList.sumOf { it.damageReduction.fire },
            ice = selectedTraitsList.sumOf { it.damageReduction.ice },
            electric = selectedTraitsList.sumOf { it.damageReduction.electric },
            light = selectedTraitsList.sumOf { it.damageReduction.light },
            shadow = selectedTraitsList.sumOf { it.damageReduction.shadow },
            universal = selectedTraitsList.sumOf { it.damageReduction.universal }
        )

        val totalDr = DamageReduction(
            physical = armorDr.physical + traitDr.physical,
            fire = armorDr.fire + (encounter.allocatedElementalDr["fire"] ?: 0) + traitDr.fire,
            ice = armorDr.ice + (encounter.allocatedElementalDr["ice"] ?: 0) + traitDr.ice,
            electric = armorDr.electric + (encounter.allocatedElementalDr["electric"] ?: 0) + traitDr.electric,
            light = armorDr.light + (encounter.allocatedElementalDr["light"] ?: 0) + traitDr.light,
            shadow = armorDr.shadow + (encounter.allocatedElementalDr["shadow"] ?: 0) + traitDr.shadow,
            universal = armorDr.universal + traitDr.universal + (if (hasEnd5b) 1 else 0) + (if (hasEnd10b) 1 else 0)
        )

        val isAgileStrike = selectedTraitsList.any { it.isAgileStrike }
        val naturalDmgBonus = selectedTraitsList.sumOf { it.naturalDmgBonus }
        val ratingBaseDmg = if (isAnimal) animalConfig.baseUnarmedDmg else 0
        val unarmedAtk = unarmedSkillLevel + maxOf(str, agi)
        val unarmedDmg = (if (isAgileStrike) agi / 2 else str / 2) + ratingBaseDmg + naturalDmgBonus

        return CalculatedEncounterStats(
            isAnimal = isAnimal,
            isConstruct = isConstruct,
            isNpc = isNpc,
            animalConfig = animalConfig,
            str = str,
            agi = agi,
            vit = vit,
            intVal = intVal,
            wil = wil,
            cha = cha,
            res = res,
            pow = pow,
            igr = igr,
            traitCounts = traitCounts,
            selectedTraitsList = selectedTraitsList,
            resolvedTraits = resolvedTraits,
            traitsSummary = traitsSummary,
            traitHpBonus = traitHpBonus,
            enduranceLvl = enduranceLvl,
            concLvl = concLvl,
            stabLvl = stabLvl,
            resistLvl = resistLvl,
            tacticsLvl = tacticsLvl,
            unarmedSkillLevel = unarmedSkillLevel,
            hasEmpathy5b = hasEmpathy5b,
            hasEnd5b = hasEnd5b,
            hasEnd10b = hasEnd10b,
            maxHp = maxHp,
            initiative = initiative,
            br = br,
            mr = mr,
            sr = sr,
            er = er,
            traitCaBonus = traitCaBonus,
            cas = cas,
            mas = mas,
            armorDr = armorDr,
            traitDr = traitDr,
            totalDr = totalDr,
            unarmedAtk = unarmedAtk,
            unarmedDmg = unarmedDmg
        )
    }

    fun calculateWeaponAtk(
        item: InventoryItem,
        weaponStats: CalculatedWeaponStats?,
        characterSkills: CharacterSkills,
        str: Int,
        agi: Int,
        pow: Int,
        trainedPerks: Set<String>
    ): Int {
        val isMagicWeapon = item.weaponType == WeaponType.MAGIC
        return if (isMagicWeapon) {
            val associatedSkillId = item.associatedSkillId ?: weaponStats?.associatedSkillId ?: "sctarget"
            val skillLvl = characterSkills.getSkillState(associatedSkillId).level
            skillLvl + pow
        } else {
            val associatedSkillId = item.associatedSkillId ?: weaponStats?.associatedSkillId ?: ""
            val skillLvl = characterSkills.getSkillState(associatedSkillId).level
            val attrBonus = if (trainedPerks.contains("unarmed5b") && str > agi) str else agi
            skillLvl + attrBonus
        }
    }

    fun calculateWeaponDmg(
        item: InventoryItem,
        weaponStats: CalculatedWeaponStats?,
        installedRunes: List<MagicObject>,
        str: Int,
        agi: Int,
        trainedPerks: Set<String>
    ): WeaponDmgResult {
        val baseDmg = weaponStats?.damage ?: 0

        val runeDmg = installedRunes.sumOf { rune ->
            val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId && g.damageType != null }
            if (gDef != null) rune.potency else 0
        }

        var bonusDmg = 0
        var attrName = "STR"

        val weaponType = item.weaponType
        val size = item.weaponSize ?: WeaponSize.ONE_HANDED

        if (weaponType == WeaponType.MELEE || weaponType == WeaponType.UNARMED) {
            val useAgi = when {
                size == WeaponSize.ONE_HANDED && trainedPerks.contains("mw1h5b") && agi > str -> true
                trainedPerks.contains("mw1h10b") && agi > str -> true
                else -> false
            }
            val attrValue = if (useAgi) agi else str
            attrName = if (useAgi) "AGI" else "STR"

            bonusDmg = when (size) {
                WeaponSize.ONE_HANDED -> attrValue / 2
                WeaponSize.TWO_HANDED -> attrValue
                WeaponSize.HEAVY -> (attrValue * 1.5).toInt()
            }
        } else if (weaponType == WeaponType.BOW) {
            val hasHeavyDraw = item.selectedTraitIds.contains("trait_heavy_draw")
            if (hasHeavyDraw) {
                attrName = "STR"
                bonusDmg = when (size) {
                    WeaponSize.TWO_HANDED -> str / 2
                    WeaponSize.HEAVY -> str
                    else -> 0
                }
            }
        }

        val totalDmg = baseDmg + runeDmg + bonusDmg
        val bonusDmgStr = if (bonusDmg > 0) "+ $bonusDmg ($attrName)" else null

        return WeaponDmgResult(totalDmg, bonusDmgStr)
    }

    fun calculateShieldAtk(
        item: InventoryItem,
        characterSkills: CharacterSkills,
        str: Int,
        agi: Int,
        trainedPerks: Set<String>
    ): Int {
        val associatedSkillId = item.associatedSkillId ?: "shields"
        val skillLvl = characterSkills.getSkillState(associatedSkillId).level
        val attrBonus = if (trainedPerks.contains("unarmed5b") && str > agi) str else agi
        return skillLvl + attrBonus
    }

    fun calculateShieldSv(
        item: InventoryItem,
        shieldStats: CalculatedShieldStats?,
        characterSkills: CharacterSkills,
        agi: Int
    ): Int {
        val shieldsSkillLvl = characterSkills.getSkillState("shields").level
        val baseItemSv = shieldStats?.shieldValue ?: item.shieldValue

        val hasAgile = item.selectedTraitIds.contains("shield_agile")
        val agileBonus = if (hasAgile) {
            val maxAllowedBonus = (10 - baseItemSv).coerceAtLeast(0)
            minOf(agi / 2, maxAllowedBonus)
        } else {
            0
        }

        val effectiveItemSv = baseItemSv + agileBonus
        return minOf(shieldsSkillLvl, effectiveItemSv)
    }

    fun calculateSpellAtk(
        magicObject: MagicObject,
        characterSkills: CharacterSkills,
        pow: Int,
        trainedPerks: Set<String>
    ): Int {
        val sctargetLvl = characterSkills.getSkillState("sctarget").level
        val spellSkillLvl = characterSkills.getSkillState(magicObject.associatedSkillId).level

        val attackSkill = if (magicObject.range == SpellRange.MELEE && spellSkillLvl > sctargetLvl) {
            spellSkillLvl
        } else {
            sctargetLvl
        }

        var baseAtk = attackSkill + pow

        if (magicObject.useGestures && trainedPerks.contains("scgesture5b") && magicObject.range != SpellRange.MELEE) {
            val gestureLvl = characterSkills.getSkillState("scgesture").level
            baseAtk += (gestureLvl / 2)
        }

        return baseAtk
    }

    fun calculateSpellDmgOrHeal(
        magicObject: MagicObject,
        pow: Int,
        trainedPerks: Set<String>
    ): SpellDmgResult {
        if (magicObject.glyphId == "glyph_medical_provide_cure") {
            val baseHeal = magicObject.potency
            val medicalBonus = if (trainedPerks.contains("medical5a")) pow / 2 else 0
            return SpellDmgResult(baseHeal + medicalBonus, "HEAL")
        }

        val frameDef = MagicRepository.ALL_MAGIC_FRAMES.find { it.id == magicObject.frameId }
        val glyphDef = frameDef?.glyphs?.find { it.id == magicObject.glyphId }

        if (glyphDef?.damageType != null) {
            val baseDmg = magicObject.potency
            val powBonus = pow / 2
            val heatBonus = if (trainedPerks.contains("heat5b") && glyphDef.damageType == WeaponDamageType.FIRE) pow / 2 else 0
            return SpellDmgResult(baseDmg + powBonus + heatBonus, "DMG")
        }

        return SpellDmgResult(0, "DMG")
    }

    fun calculateEncounterWeaponAtkAndDmg(
        encounter: EncounterProfile,
        weapon: InventoryItem,
        gmMagicObjects: List<MagicObject> = emptyList(),
        str: Int,
        agi: Int,
        pow: Int
    ): Pair<Int, Int> {
        val wSelectedTraits = weapon.selectedTraitIds.mapNotNull { tId -> WeaponsRepository.ALL_WEAPON_TRAITS.find { it.id == tId } }
        val wStats = if (weapon.weaponType != null && weapon.weaponSize != null) {
            WeaponsRepository.calculateWeaponStats(
                type = weapon.weaponType,
                size = weapon.weaponSize,
                damageType = weapon.weaponDamageType,
                tier = weapon.tier,
                selectedTraits = wSelectedTraits
            )
        } else null

        val weaponRunes = WeaponsRepository.getInstalledRunes(weapon, gmMagicObjects)
        val weaponRuneDmg = weaponRunes.sumOf { rune ->
            val gDef = MagicRepository.ALL_MAGIC_FRAMES.flatMap { f -> f.glyphs }.find { g -> g.id == rune.glyphId && g.damageType != null }
            if (gDef != null) rune.potency else 0
        }

        val wSkillId = weapon.associatedSkillId ?: wStats?.associatedSkillId ?: ""
        val wSkillLvl = encounter.skills.getSkillState(wSkillId).level
        val isMagicWeapon = weapon.weaponType == WeaponType.MAGIC
        val wAtk = if (isMagicWeapon) wSkillLvl + pow else wSkillLvl + maxOf(str, agi)

        val meleeBonus = if (weapon.weaponType == WeaponType.MELEE || weapon.weaponType == WeaponType.UNARMED) str / 2 else 0
        val baseDmg = (wStats?.damage ?: 0) + meleeBonus
        val totalWDmg = baseDmg + weaponRuneDmg

        return Pair(wAtk, totalWDmg)
    }
}
