package com.crescent.tarot.app.data

/** 규칙 기반 리딩 합성. LLM·서버를 쓰지 않는다.
 *
 *  합성은 오직 세 가지 재료로 만든다. 카드마다 적힌 정·역방향 한 줄,
 *  자리(과거·현재·미래 등)의 뜻, 그리고 뽑힌 카드들의 개수 규칙
 *  (메이저 수·역방향 수·많이 나온 수트·겹치는 키워드)이다.
 *  같은 카드 조합이면 언제 읽어도 같은 글이 나온다. */
object ReadingSynthesis {

    private val majorGuidance = mapOf(
        false to "이 카드는 하루의 흐름보다 조금 더 큰 이야기를 품고 있어요. 오늘의 작은 선택이 어디로 이어지는지, 멀리서 바라보는 마음으로 읽어보세요.",
        true to "이 카드를 뒤집어 읽으면, 큰 이야기가 지금은 조용히 뒤로 물러나 있어요. 크게 움직이기보다, 마음속에서 무엇이 준비되고 있는지 살펴보는 밤이에요."
    )

    private val suitGuidance = mapOf(
        TarotSuit.WANDS to mapOf(
            false to "완드는 불의 기운이에요. 하고 싶은 마음이 어디를 향하는지, 그 열기를 따라가 보세요.",
            true to "완드가 뒤집혔어요. 열정이 식은 게 아니라 방향을 찾는 중일 수 있어요. 억지로 불을 지피기보다, 무엇에 마음이 끌리는지 가만히 들어보세요."
        ),
        TarotSuit.CUPS to mapOf(
            false to "컵은 물의 기운이에요. 마음이 통하는 사람, 마음을 적시는 일에 귀를 기울여 보세요.",
            true to "컵이 뒤집혔어요. 감정이 메말랐다면, 남을 돌보기 전에 자기 마음을 먼저 적셔주는 게 먼저예요."
        ),
        TarotSuit.SWORDS to mapOf(
            false to "소드는 바람의 기운이에요. 머릿속이 맑아지는 말이 어디에 있는지, 생각을 정리하는 밤으로 삼아보세요.",
            true to "소드가 뒤집혔어요. 생각이 꼬였다면 말과 판단을 잠시 내려놓아도 돼요. 조용한 밤이 생각을 풀어줄 거예요."
        ),
        TarotSuit.PENTACLES to mapOf(
            false to "펜타클은 땅의 기운이에요. 손에 잡히는 일, 몸과 생활의 리듬에서 답을 찾아보세요.",
            true to "펜타클이 뒤집혔어요. 현실의 속도가 마음과 안 맞을 때예요. 큰 그림보다 오늘 할 수 있는 한 가지를 골라보세요."
        )
    )

    fun guidanceFor(card: TarotCard, reversed: Boolean): String {
        val suit = card.suit
        return if (suit == null) {
            majorGuidance.getValue(reversed)
        } else {
            suitGuidance.getValue(suit).getValue(reversed)
        }
    }

    fun synthesize(
        spread: SpreadKind,
        cards: List<DrawnCard>,
        question: String?
    ): String {
        require(cards.size == spread.slotCount) {
            "Spread ${spread.title} needs ${spread.slotCount} cards, got ${cards.size}"
        }
        val trimmedQuestion = question?.trim().orEmpty()
        val paragraphs = mutableListOf<String>()

        paragraphs += if (trimmedQuestion.isEmpty()) {
            "오늘 밤, 달빛 아래에서 뽑은 ${cards.size}장의 카드예요. " +
                "질문 없이 뽑은 카드는 오늘의 마음을 비추는 거울처럼 읽어보세요."
        } else {
            "“$trimmedQuestion”라는 질문을 마음에 품고 뽑은 ${cards.size}장의 카드예요."
        }

        cards.forEachIndexed { index, drawn ->
            val label = spread.labels[index]
            val direction = if (drawn.reversed) "역방향" else "정방향"
            paragraphs += "$label 자리에는 ${drawn.card.name}(${drawn.card.englishName})이 " +
                "${direction}으로 놓였어요. ${spread.positionMeaning(index)}이에요. " +
                "${drawn.card.meaning(drawn.reversed)} " +
                guidanceFor(drawn.card, drawn.reversed)
        }

        paragraphs += synthesisParagraph(cards)

        paragraphs += "이 카드들이 가리키는 방향으로, 이번 주에 해볼 작은 한 가지는 " +
            "무엇일까요? 답은 카드가 아니라, 카드를 읽은 당신의 마음속에 있어요."
        return paragraphs.joinToString("\n\n")
    }

    private fun synthesisParagraph(cards: List<DrawnCard>): String {
        val parts = mutableListOf<String>()
        val majorCount = cards.count { it.card.isMajor }
        parts += when (majorCount) {
            0 -> "메이저 아르카나는 한 장도 없어요. 큰 사건보다 일상의 작은 움직임이 모여 방향을 만드는 시기예요."
            1 -> "메이저 아르카나가 한 장 있어요. 그 카드가 이번 리딩의 중심축이에요. 다른 두 장은 그 축을 어떻게 살아낼지를 말해줘요."
            else -> "메이저 아르카나가 ${majorCount}장이나 있어요. 지금은 일상의 결정을 넘어, 삶의 큰 흐름이 움직이는 시기예요."
        }

        val reversedCount = cards.count { it.reversed }
        parts += when (reversedCount) {
            0 -> "세 장 모두 정방향이에요. 흐름이 막힘없이 이어져 보여요."
            1 -> "한 장이 역방향이에요. 그 한 장이 속도를 늦추고 돌아보게 하는 자리예요."
            else -> "역방향이 ${reversedCount}장이에요. 서두르기보다 멈춰서 돌아보는 밤이 어울려요. 역방향은 나쁜 카드가 아니라, 아직 익지 않은 마음의 신호예요."
        }

        val suitCounts = cards.mapNotNull { it.card.suit }.groupingBy { it }.eachCount()
        val dominant = suitCounts.maxByOrNull { it.value }
        if (dominant != null && dominant.value >= 2) {
            val suit = dominant.key
            parts += "${suit.koreanName}(${suit.element}의 기운)이 ${dominant.value}장이나 나왔어요. " +
                "이번 리딩은 ${suit.element}의 이야기가 중심이에요."
        } else if (suitCounts.size >= 3) {
            parts += "나온 카드들의 수트가 모두 달라요. 마음·생각·현실이 각자 다른 말을 하고 있어요. " +
                "어느 하나만 듣기보다, 세 목소리를 한자리에 놓고 들어보세요."
        }

        val keywordCounts = cards.flatMap { it.card.keywords }.groupingBy { it }.eachCount()
        val shared = keywordCounts.filter { it.value >= 2 }.keys.sorted()
        if (shared.isNotEmpty()) {
            parts += "‘${shared.joinToString("’, ‘")}’이라는 말이 여러 장에서 겹쳐요. " +
                "겹치는 말일수록, 지금 당신에게 꼭 필요한 메시지일 수 있어요."
        }
        return parts.joinToString(" ")
    }
}
