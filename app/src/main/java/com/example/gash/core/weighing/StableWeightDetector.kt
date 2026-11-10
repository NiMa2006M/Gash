package com.example.gash.core.weighing

class StableWeightDetector(
    private val windowSize: Int,
    private val toleranceKg: Float
) {
    private val window = ArrayDeque<Float>()

    init {
        require(windowSize >= 2) { "windowSize must be >= 2" }
    }

    val fillFraction: Float get() = window.size.toFloat() / windowSize

    fun reset() {
        window.clear()
    }

    fun add(weightKg: Float): Float? {
        window.addLast(weightKg)
        if (window.size > windowSize) window.removeFirst()
        if (window.size < windowSize) return null

        var min = Float.POSITIVE_INFINITY
        var max = Float.NEGATIVE_INFINITY
        var sum = 0f
        for (w in window) {
            if (w < min) min = w
            if (w > max) max = w
            sum += w
        }
        return if (max - min < toleranceKg) sum / windowSize else null
    }
}
