package com.janetseran.shroudedcompanion

import com.janetseran.shroudedcompanion.data.repository.ArtCopyTier
import com.janetseran.shroudedcompanion.data.repository.DisguiseTier
import com.janetseran.shroudedcompanion.data.repository.ForgeryRepository
import com.janetseran.shroudedcompanion.data.repository.ForgeryType
import com.janetseran.shroudedcompanion.data.repository.OriginalArtQuality
import com.janetseran.shroudedcompanion.data.repository.SecurityItemTier
import org.junit.Assert.assertEquals
import org.junit.Test

class ForgeryStatsTest {

    @Test
    fun testDisguiseFormulas() {
        // False identity (3x total reveal DC cost multiplier)
        // Base Reveal DC = 5 + 3 = 8. Increment = 2. Total Reveal DC = 10.
        // DC = 5 + 2*2 = 9
        // CV = 25 + 5*2 = 35
        // Cost = 3 * 10 = 30
        val falseStats = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.DISGUISE,
            disguiseTier = DisguiseTier.FALSE_IDENTITY,
            baseRevealDc = 8,
            revealDcBonus = 2
        )
        assertEquals(9, falseStats.dc)
        assertEquals(35, falseStats.cv)
        assertEquals(30, falseStats.craftCost)
        assertEquals(10, falseStats.totalRevealDc)

        // Group identity (5x total reveal DC cost multiplier)
        // Base Reveal DC = 10, Bonus = 5. Total = 15.
        // DC = 10 + 3*5 = 25
        // CV = 100 + 10*5 = 150
        // Cost = 5 * 15 = 75
        val groupStats = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.DISGUISE,
            disguiseTier = DisguiseTier.GROUP_IDENTITY,
            baseRevealDc = 10,
            revealDcBonus = 5
        )
        assertEquals(25, groupStats.dc)
        assertEquals(150, groupStats.cv)
        assertEquals(75, groupStats.craftCost)
        assertEquals(15, groupStats.totalRevealDc)

        // Persona (10x total reveal DC cost multiplier)
        // Base Reveal DC = 12, Bonus = 10. Total = 22.
        // DC = 15 + 4*10 = 55
        // CV = 200 + 20*10 = 400
        // Cost = 10 * 22 = 220
        val personaStats = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.DISGUISE,
            disguiseTier = DisguiseTier.PERSONA,
            baseRevealDc = 12,
            revealDcBonus = 10
        )
        assertEquals(55, personaStats.dc)
        assertEquals(400, personaStats.cv)
        assertEquals(220, personaStats.craftCost)
        assertEquals(22, personaStats.totalRevealDc)
    }

    @Test
    fun testArtCopyFormulas() {
        // Style copy, Rough quality (0 bonus), original skill level = 6, reveal bonus = 2
        // DC = 5 + (6/2) + 0 + 2 = 10
        // Base CV = 25. Bonus CV = 25 * 0.10 * 2 = 5 -> CV = 30
        // Base Cost = 5. Bonus Cost = 5 * 0.10 * 2 = 1 -> Cost = 6
        val styleRough = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.ART_COPY,
            artCopyTier = ArtCopyTier.STYLE_COPY,
            originalArtQuality = OriginalArtQuality.ROUGH,
            originalArtSkillLevel = 6,
            baseRevealDc = 5,
            revealDcBonus = 2
        )
        assertEquals(10, styleRough.dc)
        assertEquals(30, styleRough.cv)
        assertEquals(6, styleRough.craftCost)

        // Piece copy, Masterpiece quality (15 bonus), original skill level = 8, reveal bonus = 4
        // DC = 10 + 8 + 15 + 4 = 37
        // Base CV = 1000. Bonus CV = 1000 * 0.10 * 4 = 400 -> CV = 1400
        // Base Cost = 200. Bonus Cost = 200 * 0.10 * 4 = 80 -> Cost = 280
        val pieceMasterpiece = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.ART_COPY,
            artCopyTier = ArtCopyTier.PIECE_COPY,
            originalArtQuality = OriginalArtQuality.MASTERPIECE,
            originalArtSkillLevel = 8,
            baseRevealDc = 5,
            revealDcBonus = 4
        )
        assertEquals(37, pieceMasterpiece.dc)
        assertEquals(1400, pieceMasterpiece.cv)
        assertEquals(280, pieceMasterpiece.craftCost)
    }

    @Test
    fun testSecurityItemFormulas() {
        // Minimal: DC 5, CV 25, Cost 10
        val minimal = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.SECURITY_ITEM,
            securityTier = SecurityItemTier.MINIMAL
        )
        assertEquals(5, minimal.dc)
        assertEquals(25, minimal.cv)
        assertEquals(10, minimal.craftCost)
        assertEquals(0, minimal.totalRevealDc)

        // Maximum: DC 25, CV 500, Cost 500
        val maximum = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.SECURITY_ITEM,
            securityTier = SecurityItemTier.MAXIMUM
        )
        assertEquals(25, maximum.dc)
        assertEquals(500, maximum.cv)
        assertEquals(500, maximum.craftCost)
    }

    @Test
    fun testFalsifiedDocumentFormulas() {
        // Base Reveal DC = 6, Bonus = 3 -> Total = 9
        // DC = 5 + 3*3 = 14
        // CV = 25 + 10*3 = 55
        // Cost = 10 + 5*3 = 25
        val doc = ForgeryRepository.calculateForgeryStats(
            type = ForgeryType.FALSIFIED_DOCUMENT,
            baseRevealDc = 6,
            revealDcBonus = 3
        )
        assertEquals(14, doc.dc)
        assertEquals(55, doc.cv)
        assertEquals(25, doc.craftCost)
        assertEquals(9, doc.totalRevealDc)
    }
}
