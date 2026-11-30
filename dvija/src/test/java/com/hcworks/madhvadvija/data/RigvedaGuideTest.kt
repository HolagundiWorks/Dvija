package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.GuideBlock
import com.hcworks.madhvadvija.domain.Paddhatis
import com.hcworks.madhvadvija.domain.RitualPeriod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The Rigveda (Ashvalayana) trikala guide asset, as built by docs/data/sandhya/build_guide.py. */
class RigvedaGuideTest {

    private val guide = SandhyaGuideReader.read(
        File("src/main/assets/sandhya/${Paddhatis.RIGVEDA_ASHVALAYANA}.json").readText(Charsets.UTF_8),
    )

    private val periods = listOf(RitualPeriod.PRATAH, RitualPeriod.MADHYAHNA, RitualPeriod.SAYAM)

    private fun texts(period: RitualPeriod): List<String> = guide.steps(period)!!.flatMap { step ->
        step.blocks.flatMap { block ->
            when (block) {
                is GuideBlock.Mantra -> block.lines
                is GuideBlock.Viniyoga -> block.lines
                is GuideBlock.Actions -> block.items.flatMap { listOf(it.mantra, it.action) }
                is GuideBlock.Procedure -> listOf(block.text)
                else -> emptyList()
            }
        }
    }

    @Test
    fun allThreeSandhyasAreInTheGuide() {
        assertTrue(Paddhatis.hasSandhyaGuide(Paddhatis.RIGVEDA_ASHVALAYANA))
        assertEquals(listOf(31, 21, 30), periods.map { guide.steps(it)!!.size })
        periods.forEach { period ->
            assertEquals((1..guide.steps(period)!!.size).toList(), guide.steps(period)!!.map { it.number })
        }
    }

    @Test
    fun repeatsPointAtEarlierStepsOfTheSameSandhya() {
        periods.forEach { period ->
            guide.steps(period)!!.forEach { step ->
                step.blocks.filterIsInstance<GuideBlock.Repeat>().forEach { repeat ->
                    assertTrue("$period step ${step.number} repeats ${repeat.step}", repeat.step < step.number)
                    assertNotNull(guide.step(period, repeat.step))
                }
            }
        }
    }

    @Test
    fun eachSandhyaHasItsOwnWords() {
        assertTrue(texts(RitualPeriod.PRATAH).any { "ಪ್ರಾತಃಸಂಧ್ಯೋಪಾಸ್ತಿಂ ಕರಿಷ್ಯೇ" in it })
        assertTrue(texts(RitualPeriod.MADHYAHNA).any { "ಮಾಧ್ಯಾಹ್ನಿಕಸಂಧ್ಯೋಪಾಸ್ತಿಂ ಕರಿಷ್ಯೇ" in it })
        assertTrue(texts(RitualPeriod.SAYAM).any { "ಸಾಯಂಸಂಧ್ಯೋಪಾಸ್ತಿಂ ಕರಿಷ್ಯೇ" in it })
        // Mantrachamana: suryashcha in the morning, apah punantu at midday, agnishcha in the evening.
        assertTrue(texts(RitualPeriod.PRATAH).any { it.startsWith("ಓಂ ಸೂರ್ಯಶ್ಚ ಮಾ") })
        assertTrue(texts(RitualPeriod.MADHYAHNA).any { it.startsWith("ಓಂ ಆಪಃ ಪುನಂತು") })
        assertTrue(texts(RitualPeriod.SAYAM).any { it.startsWith("ಅಗ್ನಿಶ್ಚ ಮಾ") })
        // Japa is held at the navel, the heart and the face.
        assertTrue(texts(RitualPeriod.PRATAH).any { "ಕರಂ ನಾಭಿಸಮ್ಮಿತಂ" in it })
        assertTrue(texts(RitualPeriod.MADHYAHNA).any { "ಕರಂ ಹೃದಯಸಮ್ಮಿತಂ" in it })
        assertTrue(texts(RitualPeriod.SAYAM).any { "ಕರಂ ಮುಖಸಮ್ಮಿತಂ" in it })
        // The fourth arghya names its own Sandhya.
        assertTrue(texts(RitualPeriod.MADHYAHNA).none { "ಪ್ರಾತಸ್ಸಂಧ್ಯಾಕಾಲಾತಿಕ್ರಮ" in it })
    }

    @Test
    fun theDirectionsStartEastInTheMorningAndWestInTheEvening() {
        fun firstDirection(period: RitualPeriod) = guide.steps(period)!!
            .first { it.titleKn == "ದಿಙ್ನಮಸ್ಕಾರಃ" }.blocks.filterIsInstance<GuideBlock.Actions>().single().items.first().mantra
        assertTrue(firstDirection(RitualPeriod.PRATAH).startsWith("ಪ್ರಾಚ್ಯೈ"))
        assertTrue(firstDirection(RitualPeriod.SAYAM).startsWith("ಪ್ರತೀಚ್ಯೈ"))
        assertTrue(guide.steps(RitualPeriod.MADHYAHNA)!!.none { it.titleKn == "ದಿಙ್ನಮಸ್ಕಾರಃ" })
    }

    @Test
    fun theTarpanaHasBothPakshas() {
        val tarpana = guide.steps(RitualPeriod.PRATAH)!!.first { it.titleKn == "ತರ್ಪಣಮ್" }
        val labels = tarpana.blocks.filterIsInstance<GuideBlock.Mantra>().map { it.label }
        assertEquals(listOf("ಶುಕ್ಲಪಕ್ಷೇ ತರ್ಪಣಮ್", "ಕೃಷ್ಣಪಕ್ಷೇ ತರ್ಪಣಮ್", "ನವಗ್ರಹತರ್ಪಣಮ್"), labels)
    }

    @Test
    fun noOcrLeftovers() {
        periods.flatMap(::texts).forEach { text ->
            listOf("ಯಷಿ", "ಖುಷಿ", "ಸಾಹಾ", " 1 ", "�").forEach { bad -> assertTrue("$bad in $text", bad !in text) }
        }
    }
}
