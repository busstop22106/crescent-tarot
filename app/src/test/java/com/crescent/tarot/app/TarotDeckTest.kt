package com.crescent.tarot.app

import com.crescent.tarot.app.data.SeededRandom
import com.crescent.tarot.app.data.SpreadKind
import com.crescent.tarot.app.data.TarotDeck
import com.crescent.tarot.app.data.TarotDeckData
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TarotDeckTest {

    @Test
    fun deckHas78UniqueCards() {
        assertEquals(78, TarotDeckData.allCards.size)
        assertEquals(78, TarotDeckData.allCards.map { it.id }.toSet().size)
        assertEquals(22, TarotDeckData.allCards.count { it.isMajor })
        assertEquals(56, TarotDeckData.allCards.count { !it.isMajor })
    }

    @Test
    fun cardSymbolsArePresent() {
        assertEquals("XVII", TarotDeckData.byId("major-17").symbol)
        assertEquals("✦", TarotDeckData.byId("wands-1").symbol)
        assertEquals("◍", TarotDeckData.byId("cups-1").symbol)
        assertEquals("†", TarotDeckData.byId("swords-1").symbol)
        assertEquals("●", TarotDeckData.byId("pentacles-1").symbol)
    }

    @Test
    fun seededRandomStaysInRangeAndRepeats() {
        val first = SeededRandom(1234L)
        val second = SeededRandom(1234L)
        repeat(200) {
            val a = first.nextDouble()
            val b = second.nextDouble()
            assertTrue(a >= 0.0 && a < 1.0)
            assertEquals(a, b, 0.0)
        }
        // nextInt 검사는 별도 인스턴스로: 위 반복 안에서 한쪽만
        // nextInt를 부르면 두 수열의 발걸음이 어긋나 비교가 깨진다.
        val ints = SeededRandom(1234L)
        repeat(200) {
            assertTrue(ints.nextInt(78) in 0 until 78)
        }
    }

    @Test
    fun shuffleKeepsAllCardsAndDrawRemovesWithoutDuplicates() {
        val deck = TarotDeck(99L)
        deck.shuffle()
        assertEquals(78, deck.remaining)
        assertEquals(78, deck.order.toSet().size)
        val drawnIds = mutableSetOf<String>()
        repeat(78) {
            val drawn = deck.drawAt(0)
            assertTrue(drawnIds.add(drawn.card.id))
        }
        assertEquals(0, deck.remaining)
        assertEquals(78, drawnIds.size)
    }

    @Test
    fun sameSeedProducesSameDrawSequence() {
        fun sequence(): List<String> {
            val deck = TarotDeck(20261130L)
            deck.shuffle()
            return List(3) { deck.drawAt(0) }
                .map { "${it.card.id}:${it.reversed}" }
        }
        assertEquals(sequence(), sequence())
    }

    @Test
    fun dailyCardIsStableWithinADay() {
        val date = LocalDate.of(2026, 11, 30)
        val first = TarotDeck.dailyCard(date)
        val second = TarotDeck.dailyCard(date)
        assertEquals(first.card.id, second.card.id)
        assertEquals(first.reversed, second.reversed)
    }

    @Test
    fun spreadSlotCountsMatchLabels() {
        for (spread in SpreadKind.entries) {
            assertEquals(spread.labels.size, spread.slotCount)
        }
        assertEquals(1, SpreadKind.SINGLE.slotCount)
        assertEquals(3, SpreadKind.PAST_PRESENT_FUTURE.slotCount)
        assertEquals(3, SpreadKind.MIND_SITUATION_ADVICE.slotCount)
        assertNotEquals(SpreadKind.SINGLE, SpreadKind.PAST_PRESENT_FUTURE)
    }
}
