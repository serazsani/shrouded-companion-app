package com.janetseran.shroudedcompanion.data.model

data class NpcRatingConfig(
    val attributePoints: Int,
    val maxAttributeLevel: Int, // 13 for Weak-Elite, 16 for Champion
    val skillPoints: Int,
    val maxSkillLevel: Int,     // 5, 6, 7, 9, 10
    val perkPoints: Int
)

object NpcRules {

    fun getConfig(rating: ChallengeRating): NpcRatingConfig {
        return when (rating) {
            ChallengeRating.WEAK -> NpcRatingConfig(
                attributePoints = 30,
                maxAttributeLevel = 13,
                skillPoints = 30,
                maxSkillLevel = 5,
                perkPoints = 3
            )
            ChallengeRating.BASIC -> NpcRatingConfig(
                attributePoints = 35,
                maxAttributeLevel = 13,
                skillPoints = 40,
                maxSkillLevel = 6,
                perkPoints = 4
            )
            ChallengeRating.STANDARD -> NpcRatingConfig(
                attributePoints = 40,
                maxAttributeLevel = 13,
                skillPoints = 50,
                maxSkillLevel = 7,
                perkPoints = 6
            )
            ChallengeRating.ELITE -> NpcRatingConfig(
                attributePoints = 50,
                maxAttributeLevel = 13,
                skillPoints = 60,
                maxSkillLevel = 9,
                perkPoints = 8
            )
            ChallengeRating.CHAMPION -> NpcRatingConfig(
                attributePoints = 70,
                maxAttributeLevel = 16,
                skillPoints = 100,
                maxSkillLevel = 10,
                perkPoints = 10
            )
        }
    }
}
