package com.example.gash.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeightSummaryTest {

    private val day = 86_400_000L
    private fun rec(id: Long, kg: Double, dayIndex: Long) = WeightRecord(id, 1L, kg, dayIndex * day)

    @Test
    fun emptyHistoryHasNoNumbers() {
        val s = WeightSummary.from(emptyList())
        assertEquals(0, s.recordCount)
        assertNull(s.latest)
        assertNull(s.totalChangeKg)
        assertNull(s.averageDailyGainKg)
    }

    @Test
    fun singleRecordHasNoChange() {
        val s = WeightSummary.from(listOf(rec(1, 40.0, 0)))
        assertEquals(40.0, s.latest!!.weightKg, 0.0)
        assertNull(s.totalChangeKg)
        assertNull(s.averageDailyGainKg)
    }

    @Test
    fun computesChangeAndDailyGainRegardlessOfInputOrder() {
        val s = WeightSummary.from(listOf(rec(2, 50.0, 10), rec(1, 40.0, 0), rec(3, 45.0, 5)))
        assertEquals(50.0, s.latest!!.weightKg, 0.0)
        assertEquals(40.0, s.first!!.weightKg, 0.0)
        assertEquals(10.0, s.totalChangeKg!!, 1e-9)
        assertEquals(1.0, s.averageDailyGainKg!!, 1e-9)
        assertEquals(40.0, s.minKg!!, 0.0)
        assertEquals(50.0, s.maxKg!!, 0.0)
    }

    @Test
    fun sameDayRecordsGiveNoDailyGain() {
        val s = WeightSummary.from(listOf(rec(1, 40.0, 0), rec(2, 41.0, 0)))
        assertEquals(1.0, s.totalChangeKg!!, 1e-9)
        assertNull(s.averageDailyGainKg)
    }

    @Test
    fun entriesAreNewestFirstWithDeltaToPreviousRecord() {
        val entries = listOf(rec(1, 40.0, 0), rec(2, 43.0, 3), rec(3, 42.0, 6)).toWeightEntries()
        assertEquals(listOf(3L, 2L, 1L), entries.map { it.record.id })
        assertEquals(-1.0, entries[0].deltaKg!!, 1e-9)
        assertEquals(3.0, entries[1].deltaKg!!, 1e-9)
        assertNull(entries[2].deltaKg)
    }
}
