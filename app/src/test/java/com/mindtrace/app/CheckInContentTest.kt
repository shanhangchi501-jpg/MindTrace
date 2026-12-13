package com.mindtrace.app

import com.mindtrace.app.data.AdherenceSummary
import com.mindtrace.app.data.CheckInEntity
import com.mindtrace.app.data.hasAnyContent
import com.mindtrace.app.report.ReportData
import com.mindtrace.app.report.ReportOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 只填了「精力」「诱因」「自伤念头」这类字段的打卡，过去会被当成没记录：
 * 首页显示「今天还没有留下记录」，复诊报告显示「记录 0 天」。这里锁住这个行为。
 */
class CheckInContentTest {

    private fun checkIn(date: String, block: CheckInEntity.() -> CheckInEntity): CheckInEntity =
        CheckInEntity(date = date, createdAt = 0, updatedAt = 0).block()

    @Test
    fun empty_check_in_has_no_content() {
        assertFalse(checkIn("2026-01-01") { this }.hasAnyContent())
    }

    @Test
    fun every_single_field_counts_as_content() {
        assertTrue(checkIn("2026-01-01") { copy(mood = 3) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(anxiety = 4) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(irritability = 4) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(energy = 2) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(sleepHours = 6.5f) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(sleepQuality = 3) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(appetite = 5) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(concentration = 2) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(symptoms = "insomnia") }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(symptomSeverity = "insomnia:6") }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(triggers = "工作") }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(suicidalIdeation = 1) }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(medicationNote = "漏服一次") }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(sideEffects = "口干") }.hasAnyContent())
        assertTrue(checkIn("2026-01-01") { copy(notes = "还好") }.hasAnyContent())
    }

    @Test
    fun report_recorded_days_counts_any_content() {
        val report = ReportData(
            startDate = "2026-01-01",
            endDate = "2026-01-03",
            generatedAt = 0,
            profile = null,
            checkIns = listOf(
                checkIn("2026-01-01") { copy(mood = 3) },
                checkIn("2026-01-02") { copy(energy = 2) },
                checkIn("2026-01-03") { copy(triggers = "家庭") }
            ),
            medications = emptyList(),
            medicationLogs = emptyList(),
            scales = emptyList(),
            journals = emptyList(),
            symptomNames = emptyMap(),
            adherence = AdherenceSummary(),
            options = ReportOptions()
        )
        assertEquals(3, report.recordedDays)
    }

    @Test
    fun report_keeps_the_concentration_symptom() {
        val report = ReportData(
            startDate = "2026-01-01",
            endDate = "2026-01-01",
            generatedAt = 0,
            profile = null,
            checkIns = listOf(checkIn("2026-01-01") { copy(symptoms = "concentration,insomnia") }),
            medications = emptyList(),
            medicationLogs = emptyList(),
            scales = emptyList(),
            journals = emptyList(),
            symptomNames = mapOf("concentration" to "注意力不集中", "insomnia" to "失眠"),
            adherence = AdherenceSummary(),
            options = ReportOptions()
        )
        assertEquals(
            setOf("注意力不集中", "失眠"),
            report.symptomStats.map { it.name }.toSet()
        )
    }
}
