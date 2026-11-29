package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.GuideBlock
import com.hcworks.madhvadvija.domain.Paddhatis
import com.hcworks.madhvadvija.domain.RitualPeriod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The bundled guide asset, as built by docs/data/sandhya/build_guide.py. */
class SandhyaGuideReaderTest {

    private val guide = SandhyaGuideReader.read(
        File("src/main/assets/sandhya/${Paddhatis.YAJURVEDA_APASTAMBA}.json").readText(Charsets.UTF_8),
    )

    @Test
    fun theMorningHasThirtyFourStepsInOrder() {
        val steps = requireNotNull(guide.steps(RitualPeriod.PRATAH))
        assertEquals((1..34).toList(), steps.map { it.number })
        assertEquals("poorvangam", steps[9].section)
        assertEquals("uttarangam", steps[10].section)
        assertEquals(Paddhatis.YAJURVEDA_APASTAMBA, guide.paddhatiId)
        assertEquals("not_reviewed", guide.reviewStatus)
    }

    @Test
    fun middayAndEveningWaitForASource() {
        assertNull(guide.steps(RitualPeriod.MADHYAHNA))
        assertNull(guide.steps(RitualPeriod.SAYAM))
    }

    @Test
    fun repeatsPointAtEarlierSteps() {
        val steps = requireNotNull(guide.steps(RitualPeriod.PRATAH))
        steps.forEach { step ->
            step.blocks.filterIsInstance<GuideBlock.Repeat>().forEach { repeat ->
                assertTrue("step ${step.number} repeats ${repeat.step}", repeat.step < step.number)
                assertNotNull(guide.step(RitualPeriod.PRATAH, repeat.step))
            }
        }
        val tenPranayamas = steps.first { it.number == 19 }.blocks.single() as GuideBlock.Repeat
        assertEquals(3, tenPranayamas.step)
        assertEquals(10, tenPranayamas.times)
    }

    @Test
    fun mantrasAreInKannadaScript() {
        val lines = requireNotNull(guide.steps(RitualPeriod.PRATAH)).flatMap { step ->
            step.blocks.flatMap { block ->
                when (block) {
                    is GuideBlock.Mantra -> block.lines
                    is GuideBlock.Nyasa -> block.lines
                    else -> emptyList()
                }
            } + step.titleKn
        }
        assertTrue(lines.isNotEmpty())
        // No Devanagari letters or signs remain; the dandas (U+0964, U+0965) are shared by both scripts.
        val devanagari = lines.flatMap { line -> line.filter { it in 'ऀ'..'ॿ' && it != '।' && it != '॥' }.toList() }
        assertEquals(emptyList<Char>(), devanagari)
        val gayatri = guide.step(RitualPeriod.PRATAH, 23)!!.blocks.filterIsInstance<GuideBlock.Mantra>().single()
        assertTrue(gayatri.lines.first().startsWith("ಓಂ ಭೂರ್ಭುವಸ್ಸುವಃ"))
    }

    @Test
    fun theGotraTableAndSourceAreIncluded() {
        assertEquals(20, guide.gotras.size)
        assertEquals("Bhaaradvaaja", guide.gotras.first().gotraEn)
        assertEquals(listOf("Aapasthamba", "Baudhaayana"), guide.sutras.map { it.en })
        assertTrue(guide.source.title.startsWith("Yajurveda Kaalai Sandhyaavandanam"))
    }

    @Test
    fun onlyTheApastambaPaddhatiHasTheGuide() {
        assertTrue(Paddhatis.hasSandhyaGuide(Paddhatis.YAJURVEDA_APASTAMBA))
        assertFalse(Paddhatis.hasSandhyaGuide(Paddhatis.GURU_FAMILY))
        assertFalse(Paddhatis.hasSandhyaGuide(null))
    }
}
