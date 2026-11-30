package com.crescent.tarot.app.data

import java.time.LocalDate

/** 주입 가능한 시드 난수. 같은 시드는 항상 같은 수열을 만든다.
 *  타로별의 mulberry32를 그대로 옮겼다. 테스트 결정성과
 *  '오늘의 카드' 재현에 쓴다. */
class SeededRandom(seed: Long) {
    private var state: Long = seed and MASK

    fun nextDouble(): Double {
        state = (state + 0x6D2B79F5L) and MASK
        var t = state
        t = imul(t xor (t ushr 15), t or 1L)
        t = t xor (t + imul(t xor (t ushr 7), t or 61L))
        return ((t xor (t ushr 14)) and MASK).toDouble() / 4294967296.0
    }

    fun nextInt(max: Int): Int {
        require(max > 0)
        return (nextDouble() * max).toInt()
    }

    private fun imul(a: Long, b: Long): Long = (a * b) and MASK

    private companion object {
        const val MASK = 0xFFFFFFFFL
    }
}

/** 뽑은 카드 한 장. */
data class DrawnCard(val card: TarotCard, val reversed: Boolean)

/** 스프레드 종류. */
enum class SpreadKind(val id: String, val title: String, val labels: List<String>) {
    SINGLE("single", "오늘의 카드", listOf("오늘의 카드")),
    PAST_PRESENT_FUTURE("past-present-future", "과거 · 현재 · 미래", listOf("과거", "현재", "미래")),
    MIND_SITUATION_ADVICE("mind-situation-advice", "마음 · 상황 · 조언", listOf("마음", "상황", "조언")),
    LOVE_RELATIONSHIP("love-relationship", "애정 · 관계", listOf("나의 마음", "상대의 마음", "관계의 흐름")),
    MONEY_ACHIEVEMENT("money-achievement", "금전 · 성취", listOf("현재", "기회", "주의할 점"));

    val slotCount: Int get() = labels.size

    /** 자리별 뜻. 리딩 합성에서 쓴다. */
    fun positionMeaning(index: Int): String = when (this) {
        SINGLE -> "오늘 하루를 비추는 빛"
        PAST_PRESENT_FUTURE -> when (index) {
            0 -> "지나온 길에서 지금으로 이어진 것"
            1 -> "지금 마음이 서 있는 자리"
            else -> "이 흐름이 향할 수 있는 방향"
        }
        MIND_SITUATION_ADVICE -> when (index) {
            0 -> "마음속에 품고 있는 것"
            1 -> "지금 마주한 상황"
            else -> "카드가 건네는 한 가지 조언"
        }
        LOVE_RELATIONSHIP -> when (index) {
            0 -> "지금 내 마음이 향하는 곳"
            1 -> "상대의 마음이 머무는 자리"
            else -> "두 사람의 관계가 향할 수 있는 방향"
        }
        MONEY_ACHIEVEMENT -> when (index) {
            0 -> "지금 일과 금전이 서 있는 자리"
            1 -> "다가오고 있는 기회"
            else -> "지나치기 쉬운 주의할 점"
        }
    }

    companion object {
        fun byId(id: String): SpreadKind =
            entries.firstOrNull { it.id == id } ?: PAST_PRESENT_FUTURE
    }
}

/** 78장 덱과 뽑기 상태. 순수 코틀린. 화면 코드는 이 클래스를 통해서만
 *  덱을 만진다.
 *  - [order]는 아직 덱에 남은 카드 인덱스 순서다.
 *  - 뽑은 카드는 [order]에서 제거되고 셔플에서 제외된다.
 *  - 역방향은 시드 난수로 28% 확률로 정해진다 (타로별과 동일). */
class TarotDeck(seed: Long) {
    private val rng = SeededRandom(seed)

    var order: MutableList<Int> = (0 until DECK_SIZE).toMutableList()
        private set

    val drawn = mutableListOf<DrawnCard>()
    val remaining: Int get() = order.size

    fun shuffle() {
        for (i in order.size - 1 downTo 1) {
            val j = rng.nextInt(i + 1)
            val temp = order[i]
            order[i] = order[j]
            order[j] = temp
        }
    }

    fun drawAt(position: Int): DrawnCard {
        val faceIndex = order.removeAt(position)
        val reversed = rng.nextDouble() < REVERSED_PROBABILITY
        val card = DrawnCard(TarotDeckData.allCards[faceIndex], reversed)
        drawn.add(card)
        return card
    }

    fun reset() {
        order = (0 until DECK_SIZE).toMutableList()
        drawn.clear()
        shuffle()
    }

    companion object {
        const val DECK_SIZE = 78
        const val REVERSED_PROBABILITY = 0.28

        /** 그날의 카드. 같은 날짜에는 같은 카드가 나온다. 서버 없이
         *  날짜만으로 정해지므로, 하루 종일 같은 카드를 볼 수 있다. */
        fun dailyCard(date: LocalDate): DrawnCard {
            val deck = TarotDeck(date.toEpochDay())
            deck.shuffle()
            return deck.drawAt(0)
        }

        fun dailySeed(date: LocalDate): Long = date.toEpochDay()
    }
}
