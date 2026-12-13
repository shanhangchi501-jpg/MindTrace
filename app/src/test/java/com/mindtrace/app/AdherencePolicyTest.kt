package com.mindtrace.app

import com.mindtrace.app.data.DateUtils
import com.mindtrace.app.data.DoseStatus
import com.mindtrace.app.data.MedicationEntity
import com.mindtrace.app.data.MedicationLogEntity
import com.mindtrace.app.data.adherenceBetween
import com.mindtrace.app.data.dosesOn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 用药统计现在是纯函数：界面把 Flow 观察到的药物与日志喂进来，
 * 所以这里锁住「过去没打卡算漏服、今天没打卡不算、跳过不计入」这些规则。
 */
class AdherencePolicyTest {

    private val today = DateUtils.todayIso()
    private val yesterday = DateUtils.iso(DateUtils.daysAgo(1))
    private val lastWeek = DateUtils.iso(DateUtils.daysAgo(7))

    private fun med(
        id: Long = 1L,
        times: String = "08:00,20:00",
        active: Boolean = true,
        start: String = lastWeek,
        end: String? = null
    ) = MedicationEntity(
        id = id,
        name = "舍曲林",
        times = times,
        startDate = start,
        endDate = end,
        active = active,
        createdAt = 0L
    )

    private fun log(date: String, time: String, status: String, id: Long = 1L) =
        MedicationLogEntity(
            id = id,
            medicationId = 1L,
            date = date,
            time = time,
            status = status
        )

    @Test
    fun past_days_count_taken_and_missed_doses() {
        val summary = adherenceBetween(
            yesterday, yesterday,
            listOf(med()),
            listOf(log(yesterday, "08:00", "taken"))
        )
        assertEquals(2, summary.total)
        assertEquals(1, summary.taken)
        assertEquals(1, summary.missed)
    }

    @Test
    fun skipped_records_stay_out_of_the_denominator() {
        val summary = adherenceBetween(
            yesterday, yesterday,
            listOf(med()),
            listOf(log(yesterday, "08:00", "skipped", id = 1), log(yesterday, "20:00", "taken", id = 2))
        )
        assertEquals(1, summary.total)
        assertEquals(1, summary.taken)
        assertEquals(0, summary.missed)
    }

    @Test
    fun today_only_counts_doses_that_were_already_logged() {
        val empty = adherenceBetween(today, today, listOf(med()), emptyList())
        assertEquals(0, empty.total)

        val oneTaken = adherenceBetween(today, today, listOf(med()), listOf(log(today, "08:00", "taken")))
        assertEquals(1, oneTaken.total)
        assertEquals(1, oneTaken.taken)
        assertEquals(0, oneTaken.missed)
    }

    @Test
    fun stopped_or_out_of_range_medications_are_ignored() {
        assertEquals(0, adherenceBetween(yesterday, yesterday, listOf(med(active = false)), emptyList()).total)
        assertEquals(0, adherenceBetween(yesterday, yesterday, listOf(med(start = today)), emptyList()).total)
        assertEquals(0, adherenceBetween(yesterday, yesterday, listOf(med(end = lastWeek)), emptyList()).total)
    }

    @Test
    fun doses_on_a_past_day_are_missed_until_logged() {
        val slots = dosesOn(yesterday, listOf(med()), emptyList())
        assertEquals(listOf("08:00", "20:00"), slots.map { it.time })
        assertTrue(slots.all { it.status == DoseStatus.MISSED })
    }

    @Test
    fun doses_today_are_pending_until_logged() {
        val pending = dosesOn(today, listOf(med()), emptyList())
        assertTrue(pending.all { it.status == DoseStatus.PENDING })

        val mixed = dosesOn(today, listOf(med()), listOf(log(today, "08:00", "taken")))
        assertEquals(DoseStatus.TAKEN, mixed.first { it.time == "08:00" }.status)
        assertEquals(DoseStatus.PENDING, mixed.first { it.time == "20:00" }.status)
    }
}
