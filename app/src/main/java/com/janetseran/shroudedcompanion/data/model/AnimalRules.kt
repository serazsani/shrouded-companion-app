package com.janetseran.shroudedcompanion.data.model

data class AnimalRatingConfig(
    val baseHp: Int,
    val baseUnarmedDmg: Int,
    val bodyAttrPoints: Int,
    val mindAttrPoints: Int,
    val spiritAttrPoints: Int,
    val skillCount: Int,
    val fixedSkillLevel: Int, // 0 for Champion where split levels 10/8 are used
    val traitPoints: Int
)

object AnimalRules {

    fun getConfig(rating: ChallengeRating): AnimalRatingConfig {
        return when (rating) {
            ChallengeRating.WEAK -> AnimalRatingConfig(
                baseHp = 3,
                baseUnarmedDmg = 2,
                bodyAttrPoints = 8,
                mindAttrPoints = 3,
                spiritAttrPoints = 4,
                skillCount = 2,
                fixedSkillLevel = 3,
                traitPoints = 3
            )
            ChallengeRating.BASIC -> AnimalRatingConfig(
                baseHp = 6,
                baseUnarmedDmg = 4,
                bodyAttrPoints = 12,
                mindAttrPoints = 4,
                spiritAttrPoints = 5,
                skillCount = 3,
                fixedSkillLevel = 4,
                traitPoints = 4
            )
            ChallengeRating.STANDARD -> AnimalRatingConfig(
                baseHp = 10,
                baseUnarmedDmg = 6,
                bodyAttrPoints = 16,
                mindAttrPoints = 5,
                spiritAttrPoints = 6,
                skillCount = 4,
                fixedSkillLevel = 5,
                traitPoints = 5
            )
            ChallengeRating.ELITE -> AnimalRatingConfig(
                baseHp = 15,
                baseUnarmedDmg = 8,
                bodyAttrPoints = 20,
                mindAttrPoints = 8,
                spiritAttrPoints = 7,
                skillCount = 5,
                fixedSkillLevel = 6,
                traitPoints = 6
            )
            ChallengeRating.CHAMPION -> AnimalRatingConfig(
                baseHp = 25,
                baseUnarmedDmg = 12,
                bodyAttrPoints = 33,
                mindAttrPoints = 10,
                spiritAttrPoints = 10,
                skillCount = 5,
                fixedSkillLevel = 0, // 2x level 10, 3x level 8
                traitPoints = 7
            )
        }
    }

    val ALLOWED_ANIMAL_SKILL_IDS = listOf(
        "conc",     // Concentration
        "end",      // Endurance
        "intim",    // Intimidation
        "perc",     // Perception
        "stab",     // Stability
        "stealth",  // Stealth
        "tactics",  // Tactics
        "scresist"  // Spellcraft: Resist
    )
}
