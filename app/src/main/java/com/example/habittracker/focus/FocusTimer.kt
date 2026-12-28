package com.example.habittracker.focus

/** Таймердің бір сәттегі күйі. totalSeconds = null болса, секундомер: уақыт алға жүреді. */
data class FocusState(
    val status: Status = Status.IDLE,
    val totalSeconds: Int? = 0,
    val elapsedSeconds: Int = 0
) {
    enum class Status { IDLE, RUNNING, PAUSED, FINISHED }

    val isActive: Boolean get() = status == Status.RUNNING || status == Status.PAUSED

    /** Экрандағы сан: кері санақта қалған уақыт, секундомерде өткен уақыт. */
    val shownSeconds: Int
        get() = totalSeconds?.let { (it - elapsedSeconds).coerceAtLeast(0) } ?: elapsedSeconds

    val progress: Float
        get() = totalSeconds?.takeIf { it > 0 }
            ?.let { (elapsedSeconds.toFloat() / it).coerceIn(0f, 1f) } ?: 0f
}

/**
 * Уақытты есептейтін таза логика. Секундтарды өзі санамайды, сағаттан оқиды:
 * телефон ұйықтап кетсе де, таймер қалыс қалмайды.
 */
class FocusTimer(private val clock: () -> Long) {

    private var totalSeconds: Int? = null
    private var startedAt = 0L
    private var elapsedBefore = 0L
    private var status = FocusState.Status.IDLE

    fun start(minutes: Int?) {
        totalSeconds = minutes?.times(60)
        elapsedBefore = 0
        startedAt = clock()
        status = FocusState.Status.RUNNING
    }

    fun pause() {
        if (status != FocusState.Status.RUNNING) return
        elapsedBefore = elapsedMillis()
        status = FocusState.Status.PAUSED
    }

    fun resume() {
        if (status != FocusState.Status.PAUSED) return
        startedAt = clock()
        status = FocusState.Status.RUNNING
    }

    /** Тоқтатып, өткен толық минуттарды қайтарады. */
    fun stop(): Int {
        val minutes = state().elapsedSeconds / 60
        status = FocusState.Status.IDLE
        elapsedBefore = 0
        return minutes
    }

    fun state(): FocusState {
        if (status == FocusState.Status.IDLE) return FocusState()
        val total = totalSeconds
        val elapsed = (elapsedMillis() / 1000).toInt()
        if (total != null && elapsed >= total) {
            elapsedBefore = total * 1000L
            status = FocusState.Status.FINISHED
        }
        return FocusState(status, total, if (total == null) elapsed else minOf(elapsed, total))
    }

    private fun elapsedMillis(): Long =
        if (status == FocusState.Status.RUNNING) elapsedBefore + clock() - startedAt else elapsedBefore
}
