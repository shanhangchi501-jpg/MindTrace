package com.mindtrace.app

import com.mindtrace.app.data.MedicationEntity
import com.mindtrace.app.data.coversDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 定时与按需用药都靠 [coversDate] 判断「这一天在不在用药期内」。
 * 之前按需用药完全没有判断结束日期，过期后仍留在首页和药物页里。
 */
class MedicationWindowTest {

    private fun med(start: String, end: String?) = MedicationEntity(
        name = "舍曲林",
        startDate = start,
        endDate = end,
        createdAt = 0
    )

    @Test
    fun without_end_date_covers_from_start_onwards() {
        val m = med("2026-01-10", null)
        assertFalse(m.coversDate("2026-01-09"))
        assertTrue(m.coversDate("2026-01-10"))
        assertTrue(m.coversDate("2026-06-01"))
    }

    @Test
    fun end_date_is_inclusive() {
        val m = med("2026-01-10", "2026-01-20")
        assertFalse(m.coversDate("2026-01-09"))
        assertTrue(m.coversDate("2026-01-10"))
        assertTrue(m.coversDate("2026-01-15"))
        assertTrue(m.coversDate("2026-01-20"))
        assertFalse(m.coversDate("2026-01-21"))
    }
}
