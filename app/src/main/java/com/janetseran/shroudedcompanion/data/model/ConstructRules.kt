package com.janetseran.shroudedcompanion.data.model

data class ConstructRatingConfig(
    val igrLevel: Int,
    val fixedAttributeSkillLevel: Int, // Fixed value for non-zero attributes and trained skills
    val totalRuneSlots: Int,
    val traitPoints: Int
)

object ConstructRules {

    fun getConfig(rating: ChallengeRating): ConstructRatingConfig {
        return when (rating) {
            ChallengeRating.WEAK -> ConstructRatingConfig(
                igrLevel = 6,
                fixedAttributeSkillLevel = 6,
                totalRuneSlots = 6,
                traitPoints = 2
            )
            ChallengeRating.BASIC -> ConstructRatingConfig(
                igrLevel = 8,
                fixedAttributeSkillLevel = 10,
                totalRuneSlots = 8,
                traitPoints = 3
            )
            ChallengeRating.STANDARD -> ConstructRatingConfig(
                igrLevel = 10,
                fixedAttributeSkillLevel = 12,
                totalRuneSlots = 10,
                traitPoints = 4
            )
            ChallengeRating.ELITE -> ConstructRatingConfig(
                igrLevel = 12,
                fixedAttributeSkillLevel = 15,
                totalRuneSlots = 12,
                traitPoints = 5
            )
            ChallengeRating.CHAMPION -> ConstructRatingConfig(
                igrLevel = 15,
                fixedAttributeSkillLevel = 20,
                totalRuneSlots = 15,
                traitPoints = 6
            )
        }
    }
}
