package com.example.habittracker.focus

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** CUSTOM = пайдаланушы телефонынан таңдаған файл, қалғандарын қолданба өзі жасайды. */
enum class FocusSound { SILENT, RAIN, OCEAN, WIND, FOREST, FIRE, STORM, NIGHT, TICK, CUSTOM }

/**
 * Табиғат дыбыстарын кодпен жасайды: аудиофайл да, авторлық құқық мәселесі де жоқ.
 * Негізі кездейсоқ шу. Сүзгіден өткен шу жаңбырға, баяу күшейіп-басылса толқынға ұқсайды.
 */
object SoundSynth {

    const val SAMPLE_RATE = 32_000
    private const val LOOP_SECONDS = 16
    private const val FADE_SECONDS = 1
    private const val PEAK = 0.7f

    /** Соңы басына білінбей жалғасатын 16 секундтық үзінді. */
    fun loop(sound: FocusSound, seed: Int = 7): ShortArray {
        val size = LOOP_SECONDS * SAMPLE_RATE
        val fade = FADE_SECONDS * SAMPLE_RATE
        val raw = FloatArray(size + fade)
        Generator(raw, Random(seed), LOOP_SECONDS.toDouble()).fill(sound)

        // Артық секундты басымен араластырамыз, сонда қайталанғанда «сырт» етпейді.
        for (i in 0 until fade) {
            val t = i / fade.toFloat()
            raw[i] = raw[i] * t.pow(0.5f) + raw[size + i] * (1 - t).pow(0.5f)
        }
        var peak = 0f
        for (i in 0 until size) peak = maxOf(peak, abs(raw[i]))
        val gain = if (peak == 0f) 0f else PEAK / peak * Short.MAX_VALUE
        return ShortArray(size) { (raw[it] * gain).toInt().toShort() }
    }

    private class Generator(
        private val out: FloatArray,
        private val random: Random,
        private val period: Double
    ) {
        fun fill(sound: FocusSound) = when (sound) {
            FocusSound.SILENT, FocusSound.CUSTOM -> Unit
            FocusSound.RAIN -> rain(1f)
            FocusSound.OCEAN -> {
                noise(cutoff = 0.06f, level = 1f) { 0.12 + 0.88 * wave(2, power = 2.0) }
                noise(cutoff = 0.35f, level = 0.35f) { wave(2, power = 5.0) }
            }
            FocusSound.WIND -> noise(cutoff = 0.07f, level = 1f) {
                0.35 + 0.4 * wave(3, power = 1.5) + 0.25 * wave(5, power = 1.0)
            }
            FocusSound.FOREST -> {
                noise(cutoff = 0.05f, level = 0.5f) { 0.5 + 0.5 * wave(2, power = 1.0) }
                repeat(14) { bird(randomStart()) }
            }
            FocusSound.FIRE -> {
                noise(cutoff = 0.06f, level = 0.6f) { 0.7 + 0.3 * wave(6, power = 1.0) }
                repeat(150) { burst(randomStart(), 0.004 + random.nextDouble() * 0.01, 0.5f, 0.6f) }
            }
            FocusSound.STORM -> {
                rain(0.55f)
                repeat(2) { burst(randomStart(), decay = 1.3, level = 5f, cutoff = 0.02f) }
            }
            FocusSound.NIGHT -> {
                noise(cutoff = 0.03f, level = 0.12f) { 1.0 }
                crickets()
            }
            FocusSound.TICK -> for (second in 0 until out.size / SAMPLE_RATE) {
                tick(second * SAMPLE_RATE, if (second % 2 == 0) 2100.0 else 1700.0)
            }
        }

        private fun rain(level: Float) {
            noise(cutoff = 0.45f, level = 0.5f * level) { 0.85 + 0.15 * wave(3, power = 1.0) }
            repeat(500) { burst(randomStart(), 0.003, 0.25f * level, cutoff = 0.7f) }
        }

        private var time = 0.0

        /** 0..1 аралығындағы баяу толқын. Үзіндіге бүтін рет сыяды, сондықтан тігісі білінбейді. */
        private fun wave(count: Int, power: Double): Double =
            (0.5 - 0.5 * sin(2 * PI * count * time / period + count)).pow(power)

        /** Бір полюсті төменгі жиілік сүзгісінен өткен ақ шу. */
        private fun noise(cutoff: Float, level: Float, envelope: () -> Double) {
            var low = 0f
            // Сүзгі тар болған сайын дыбыс әлсірейді, соны теңестіреміз.
            val gain = level / cutoff.pow(0.5f)
            var loudness = 0f
            for (i in out.indices) {
                if (i % 64 == 0) {
                    time = i.toDouble() / SAMPLE_RATE
                    loudness = envelope().toFloat() * gain
                }
                low += cutoff * (random.nextFloat() * 2 - 1 - low)
                out[i] += low * loudness
            }
        }

        private fun randomStart(): Int = random.nextInt(out.size)

        /** Қысқа шарт еткен шу: жаңбыр тамшысы, от шытыры немесе күн күркіреуі. */
        private fun burst(start: Int, decay: Double, level: Float, cutoff: Float) {
            val length = minOf((decay * 5 * SAMPLE_RATE).toInt(), out.size - start)
            var low = 0f
            for (i in 0 until length) {
                val t = i.toDouble() / SAMPLE_RATE
                val attack = minOf(1.0, t / (decay * 0.1))
                low += cutoff * (random.nextFloat() * 2 - 1 - low)
                out[start + i] += low * level * (attack * exp(-t / decay)).toFloat() * 2
            }
        }

        /** Жиілігі тез өзгеретін екі-төрт қысқа ысқырық. */
        private fun bird(start: Int) {
            val base = 2400 + random.nextDouble() * 1800
            val level = 0.08f + random.nextFloat() * 0.18f
            repeat(random.nextInt(2, 5)) { note ->
                tone(start + (note * 0.16 * SAMPLE_RATE).toInt(), 0.11, level) { t ->
                    base + 900 * sin(PI * t / 0.11)
                }
            }
        }

        private fun crickets() {
            var start = 0
            while (start < out.size) {
                repeat(4) { pulse ->
                    tone(start + (pulse * 0.045 * SAMPLE_RATE).toInt(), 0.03, 0.3f) { 4300.0 }
                }
                start += (SAMPLE_RATE * (0.45 + random.nextDouble() * 0.35)).toInt()
            }
        }

        private fun tick(start: Int, frequency: Double) {
            tone(start, 0.025, 0.6f) { frequency }
        }

        /** Басы мен соңы жұмсақ синусоида. */
        private fun tone(start: Int, seconds: Double, level: Float, frequency: (Double) -> Double) {
            val length = (seconds * SAMPLE_RATE).toInt()
            var phase = 0.0
            for (i in 0 until minOf(length, out.size - start)) {
                val t = i.toDouble() / SAMPLE_RATE
                phase += 2 * PI * frequency(t) / SAMPLE_RATE
                out[start + i] += (sin(phase) * sin(PI * i / length)).toFloat() * level
            }
        }
    }
}
