package com.example.gash.core.weighing


class WeighingEngine(settings: Settings) {

    data class Settings(
        val minWeightKg: Float,
        val toleranceKg: Float,
        val windowSize: Int
    )

    enum class Stage { IDLE, WAITING_ID, COLLECTING, DONE }

    sealed interface Event {
        data object Arrived : Event

        data object Left : Event

        data class Stable(val weightKg: Float) : Event
    }

    private var settings = settings
    private var detector = newDetector(settings)

    private var autoCollect = false

    var stage: Stage = Stage.IDLE
        private set

    val progress: Float get() = if (stage == Stage.COLLECTING) detector.fillFraction else 0f

    fun updateSettings(newSettings: Settings) {
        settings = newSettings
        detector = newDetector(newSettings)
        if (stage == Stage.COLLECTING) detector.reset()
    }

    fun onWeight(weightKg: Float): Event? {
        if (weightKg < settings.minWeightKg) {
            val wasActive = stage != Stage.IDLE
            resetCycle()
            return if (wasActive) Event.Left else null
        }

        return when (stage) {
            Stage.IDLE -> {
                detector.reset()
                if (autoCollect) {
                    autoCollect = false
                    stage = Stage.COLLECTING
                    detector.add(weightKg)
                } else {
                    stage = Stage.WAITING_ID
                }
                Event.Arrived
            }

            Stage.WAITING_ID, Stage.DONE -> null

            Stage.COLLECTING -> detector.add(weightKg)?.let {
                stage = Stage.DONE
                Event.Stable(it)
            }
        }
    }

    fun identify(): Boolean {
        if (stage != Stage.WAITING_ID) return false
        detector.reset()
        stage = Stage.COLLECTING
        return true
    }


    fun armRemeasure() {
        if (stage == Stage.IDLE) {
            autoCollect = true
        } else {
            detector.reset()
            stage = Stage.COLLECTING
        }
    }

    fun reset() {
        autoCollect = false
        resetCycle()
    }

    private fun resetCycle() {
        stage = Stage.IDLE
        detector.reset()
    }

    private fun newDetector(s: Settings) = StableWeightDetector(s.windowSize, s.toleranceKg)
}
