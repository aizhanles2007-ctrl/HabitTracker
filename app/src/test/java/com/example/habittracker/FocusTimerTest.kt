package com.example.habittracker

import com.example.habittracker.focus.FocusSound
import com.example.habittracker.focus.FocusState.Status
import com.example.habittracker.focus.FocusTimer
import com.example.habittracker.focus.SoundSynth
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusTimerTest {

    private var now = 1_000L
    private val timer = FocusTimer { now }

    private fun pass(seconds: Int) {
        now += seconds * 1000L
    }

    @Test
    fun `countdown shows the remaining time and finishes`() {
        timer.start(minutes = 1)
        pass(15)
        assertEquals(45, timer.state().shownSeconds)
        assertEquals(0.25f, timer.state().progress)
        // Телефон ұйықтап кетіп, белгіленген уақыттан асып кетті.
        pass(300)
        assertEquals(Status.FINISHED, timer.state().status)
        assertEquals(0, timer.state().shownSeconds)
    }

    @Test
    fun `pause does not spend time`() {
        timer.start(minutes = 5)
        pass(60)
        timer.pause()
        pass(1000)
        assertEquals(60, timer.state().elapsedSeconds)
        timer.resume()
        pass(60)
        assertEquals(Status.RUNNING to 120, timer.state().status to timer.state().elapsedSeconds)
    }

    @Test
    fun `stop returns only full minutes`() {
        timer.start(minutes = null)
        pass(179)
        assertEquals(179, timer.state().shownSeconds)
        assertEquals(2, timer.stop())
        assertEquals(Status.IDLE, timer.state().status)
        assertEquals(0, timer.stop())
    }

    @Test
    fun `every generated sound is audible, not clipped and has a smooth seam`() {
        val generated = FocusSound.entries - FocusSound.SILENT - FocusSound.CUSTOM
        for (sound in generated) {
            val samples = SoundSynth.loop(sound)
            val peak = samples.maxOf { abs(it.toInt()) }
            assertTrue("$sound peak $peak", peak in 20_000..24_000)
            // Соңғы нүкте мен бірінші нүктенің айырмасы үзінді ішіндегі ең үлкен секірістен аспайды.
            val biggestStep = samples.asList().zipWithNext { a, b -> abs(a - b) }.max()
            assertTrue("$sound seam", abs(samples.last() - samples.first()) <= biggestStep)
        }
    }
}
