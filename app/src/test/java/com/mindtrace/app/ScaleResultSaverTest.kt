package com.mindtrace.app

import com.mindtrace.app.data.ScaleAssessmentEntity
import com.mindtrace.app.ui.savedToScaleResult
import com.mindtrace.app.ui.scaleResultToSaved
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 量表结果页的草稿用自定义 Saver 保存，#4 那类「离开页面就丢状态」的问题依赖它正确往返。
 * 这里覆盖 Saver 用到的编码 / 解码逻辑。
 */
class ScaleResultSaverTest {

    private val sample = ScaleAssessmentEntity(
        id = 42L,
        type = "PHQ9",
        answers = "0,1,2,3,3,2,1,0,3",
        score = 15,
        severity = "moderate",
        createdAt = 1_700_000_000_000L
    )

    @Test
    fun saves_result_as_plain_values_and_restores_it() {
        val saved = scaleResultToSaved(sample)
        assertEquals(6, saved.size)
        assertEquals(sample, savedToScaleResult(saved))
    }

    @Test
    fun keeps_empty_state_empty() {
        val saved = scaleResultToSaved(null)
        assertTrue(saved.isEmpty())
        assertNull(savedToScaleResult(saved))
    }

    @Test
    fun ignores_values_that_were_not_written_by_the_saver() {
        assertNull(savedToScaleResult(emptyList()))
        assertNull(savedToScaleResult(listOf(1L, "PHQ9")))
    }
}
