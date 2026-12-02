package com.example.gash.domain.model


data class WeightSummary(
    val recordCount: Int,
    val latest: WeightRecord?,
    val first: WeightRecord?,
    val minKg: Double?,
    val maxKg: Double?,
    val totalChangeKg: Double?,
    val averageDailyGainKg: Double?
) {
    companion object {
        private const val DAY_MILLIS = 86_400_000.0

        fun from(records: List<WeightRecord>): WeightSummary {
            if (records.isEmpty()) return WeightSummary(0, null, null, null, null, null, null)
            val sorted = records.sortedWith(compareBy({ it.recordedAt }, { it.id }))
            val first = sorted.first()
            val latest = sorted.last()
            val change = if (sorted.size >= 2) latest.weightKg - first.weightKg else null
            val days = (latest.recordedAt - first.recordedAt) / DAY_MILLIS
            val adg = if (change != null && days >= 1.0) change / days else null
            return WeightSummary(
                recordCount = sorted.size,
                latest = latest,
                first = first,
                minKg = sorted.minOf { it.weightKg },
                maxKg = sorted.maxOf { it.weightKg },
                totalChangeKg = change,
                averageDailyGainKg = adg
            )
        }
    }
}

data class WeightEntry(
    val record: WeightRecord,
    val deltaKg: Double?
)

fun List<WeightRecord>.toWeightEntries(): List<WeightEntry> {
    val ascending = sortedWith(compareBy({ it.recordedAt }, { it.id }))
    return ascending.mapIndexed { index, record ->
        WeightEntry(record, if (index == 0) null else record.weightKg - ascending[index - 1].weightKg)
    }.asReversed()
}
