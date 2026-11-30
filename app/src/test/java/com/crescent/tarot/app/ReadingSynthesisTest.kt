package com.crescent.tarot.app

import com.crescent.tarot.app.data.DrawnCard
import com.crescent.tarot.app.data.ReadingSynthesis
import com.crescent.tarot.app.data.SpreadKind
import com.crescent.tarot.app.data.TarotDeckData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ReadingSynthesisTest {

    private fun drawn(id: String, reversed: Boolean = false): DrawnCard =
        DrawnCard(TarotDeckData.byId(id), reversed)

    @Test
    fun singleCardReadingMentionsCardAndQuestion() {
        val text = ReadingSynthesis.synthesize(
            SpreadKind.SINGLE,
            listOf(drawn("major-17")),
            "오늘은 어떤 하루일까요?"
        )
        assertTrue(text.contains("별"))
        assertTrue(text.contains("오늘의 카드"))
        assertTrue(text.contains("오늘은 어떤 하루일까요?"))
    }

    @Test
    fun threeCardReadingCoversEveryPosition() {
        val text = ReadingSynthesis.synthesize(
            SpreadKind.PAST_PRESENT_FUTURE,
            listOf(drawn("major-0"), drawn("wands-1"), drawn("cups-10", reversed = true)),
            ""
        )
        assertTrue(text.contains("과거"))
        assertTrue(text.contains("현재"))
        assertTrue(text.contains("미래"))
        assertTrue(text.contains("바보"))
        assertTrue(text.contains("역방향"))
    }

    @Test
    fun sharedKeywordIsSurfaced() {
        // 바보·완드의 에이스·컵의 에이스는 모두 '시작' 키워드를 가진다.
        val text = ReadingSynthesis.synthesize(
            SpreadKind.PAST_PRESENT_FUTURE,
            listOf(drawn("major-0"), drawn("wands-1"), drawn("cups-1")),
            null
        )
        assertTrue(text.contains("‘시작’"))
    }

    @Test
    fun synthesisIsDeterministic() {
        val cards = listOf(drawn("major-19"), drawn("swords-3"), drawn("pentacles-9"))
        val first = ReadingSynthesis.synthesize(SpreadKind.MIND_SITUATION_ADVICE, cards, "질문")
        val second = ReadingSynthesis.synthesize(SpreadKind.MIND_SITUATION_ADVICE, cards, "질문")
        assertEquals(first, second)
    }

    @Test
    fun wrongCardCountIsRejected() {
        try {
            ReadingSynthesis.synthesize(
                SpreadKind.PAST_PRESENT_FUTURE,
                listOf(drawn("major-0")),
                null
            )
            fail("Expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("3"))
        }
    }
}
