package com.shikhar.scholarship.data

import org.junit.Test
import org.junit.Assert.*

/** Unit tests for pure logic — no Android dependencies. */
class LogicTest {

    @Test
    fun percent_calculates_correctly() {
        val result = PaperResult(1, 1, score = 15, total = 20, completedAt = 0, answers = emptyMap())
        assertEquals(75, Logic.percent(result))
    }

    @Test
    fun percent_handles_zero_total() {
        val result = PaperResult(1, 1, score = 0, total = 0, completedAt = 0, answers = emptyMap())
        assertEquals(0, Logic.percent(result))
    }

    @Test
    fun percent_perfect_score() {
        val result = PaperResult(1, 1, score = 20, total = 20, completedAt = 0, answers = emptyMap())
        assertEquals(100, Logic.percent(result))
    }

    @Test
    fun stars_returns_3_for_80_plus() {
        assertEquals(3, Logic.stars(80))
        assertEquals(3, Logic.stars(100))
        assertEquals(3, Logic.stars(95))
    }

    @Test
    fun stars_returns_2_for_60_to_79() {
        assertEquals(2, Logic.stars(60))
        assertEquals(2, Logic.stars(79))
    }

    @Test
    fun stars_returns_1_for_40_to_59() {
        assertEquals(1, Logic.stars(40))
        assertEquals(1, Logic.stars(59))
    }

    @Test
    fun stars_returns_0_for_below_40() {
        assertEquals(0, Logic.stars(0))
        assertEquals(0, Logic.stars(39))
    }

    @Test
    fun weakTopics_returns_empty_for_no_results() {
        val papers = mapOf("1" to Paper(1, 1, emptyList()))
        assertTrue(Logic.weakTopics(emptyList(), papers).isEmpty())
    }

    @Test
    fun weakTopics_returns_lowest_scoring_subjects() {
        val q1 = Question(
            key = "q1", topic = "t1", subject = "mat",
            questionMr = "q", questionEn = "q",
            options = listOf("a", "b", "c", "d"),
            answer = 0,
            explanationMr = "e", explanationEn = "e",
        )
        val q2 = Question(
            key = "q2", topic = "t2", subject = "iq",
            questionMr = "q", questionEn = "q",
            options = listOf("a", "b", "c", "d"),
            answer = 0,
            explanationMr = "e", explanationEn = "e",
        )
        val paper = Paper(1, 1, listOf(q1, q2))

        // User got mat correct (1/1 = 100%), iq wrong (0/1 = 0%)
        val result = PaperResult(
            1, 1, score = 1, total = 2, completedAt = 0,
            answers = mapOf(0 to 0, 1 to 1), // q1 correct, q2 wrong
        )

        val weak = Logic.weakTopics(listOf(result), mapOf("1" to paper))
        assertEquals(2, weak.size)
        assertEquals("iq", weak[0]) // weakest first
    }

    @Test
    fun trend_returns_better_when_improving() {
        val r1 = PaperResult(1, 1, score = 10, total = 20, completedAt = 1000, answers = emptyMap()) // 50%
        val r2 = PaperResult(2, 2, score = 15, total = 20, completedAt = 2000, answers = emptyMap()) // 75%
        // results sorted newest first: r2 is first (better), r1 is second
        assertEquals("better", Logic.trend(listOf(r2, r1)))
    }

    @Test
    fun trend_returns_worse_when_declining() {
        val r1 = PaperResult(1, 1, score = 15, total = 20, completedAt = 1000, answers = emptyMap()) // 75%
        val r2 = PaperResult(2, 2, score = 10, total = 20, completedAt = 2000, answers = emptyMap()) // 50%
        assertEquals("worse", Logic.trend(listOf(r2, r1)))
    }

    @Test
    fun trend_returns_same_when_equal() {
        val r1 = PaperResult(1, 1, score = 10, total = 20, completedAt = 1000, answers = emptyMap()) // 50%
        val r2 = PaperResult(2, 2, score = 10, total = 20, completedAt = 2000, answers = emptyMap()) // 50%
        assertEquals("same", Logic.trend(listOf(r2, r1)))
    }

    @Test
    fun trend_returns_same_for_single_result() {
        val r1 = PaperResult(1, 1, score = 10, total = 20, completedAt = 1000, answers = emptyMap())
        assertEquals("same", Logic.trend(listOf(r1)))
    }
}