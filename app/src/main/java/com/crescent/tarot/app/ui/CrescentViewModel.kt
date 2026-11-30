package com.crescent.tarot.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import com.crescent.tarot.app.data.DrawnCard
import com.crescent.tarot.app.data.JournalStore
import com.crescent.tarot.app.data.ReadingRecord
import com.crescent.tarot.app.data.ReadingSynthesis
import com.crescent.tarot.app.data.SpreadKind
import com.crescent.tarot.app.data.TarotDeck
import kotlinx.coroutines.flow.StateFlow

/** 화면들이 함께 쓰는 한 번의 리딩 상태. 덱·뽑은 카드·합성 글은
 *  모두 여기에만 있다. 저장은 [JournalStore]가 맡는다. */
class CrescentViewModel(private val journalStore: JournalStore) : ViewModel() {

    var question by mutableStateOf("")
        private set

    var spread by mutableStateOf(SpreadKind.PAST_PRESENT_FUTURE)
        private set

    /** 고요한 모드: 별똥별·별가루·반짝임을 줄인다. 이번 실행 동안만 유지한다. */
    var calmMode by mutableStateOf(false)
        private set

    val readings: StateFlow<List<ReadingRecord>> = journalStore.readings

    private var deck: TarotDeck? = null

    private val _picked = mutableStateListOf<DrawnCard>()
    val picked: SnapshotStateList<DrawnCard> = _picked

    var synthesis by mutableStateOf<String?>(null)
        private set

    var savedRecordId by mutableStateOf<String?>(null)
        private set

    /** 아직 뽑지 않은 덱의 카드 인덱스 순서. 부채꼴 화면이 그린다. */
    val remainingOrder: List<Int> get() = deck?.order.orEmpty()

    fun setQuestion(value: String) {
        question = value
    }

    fun setSpread(value: SpreadKind) {
        spread = value
    }

    fun setCalmMode(value: Boolean) {
        calmMode = value
    }

    /** 새 리딩을 시작한다. 덱을 섞고 뽑은 카드를 비운다. */
    fun startDraw(newSpread: SpreadKind, newQuestion: String) {
        spread = newSpread
        question = newQuestion
        val fresh = TarotDeck(System.currentTimeMillis())
        fresh.shuffle()
        deck = fresh
        _picked.clear()
        synthesis = null
        savedRecordId = null
    }

    /** 덱을 다시 섞는다. 이미 뽑은 카드는 섞지 않는다. */
    fun reshuffle() {
        deck?.shuffle()
    }

    /** [position]에 있는 카드를 뽑는다. 뽑은 카드는 덱에서 빠진다. */
    fun pickAt(position: Int): DrawnCard {
        val drawn = requireNotNull(deck).drawAt(position)
        _picked.add(drawn)
        return drawn
    }

    fun isComplete(): Boolean = _picked.size >= spread.slotCount

    /** 규칙 기반 합성 글을 만든다. LLM을 쓰지 않는다. */
    fun completeReading() {
        synthesis = ReadingSynthesis.synthesize(spread, _picked.toList(), question)
    }

    /** 지금 리딩을 기록에 남긴다. 두 번 눌러도 한 건만 남는다. */
    fun saveReading() {
        val text = synthesis ?: return
        if (savedRecordId != null) return
        val record = JournalStore.newRecord(question, spread, _picked.toList(), text)
        journalStore.save(record)
        savedRecordId = record.id
    }

    fun toggleFavorite(id: String) = journalStore.toggleFavorite(id)

    fun updateNote(id: String, note: String) = journalStore.updateNote(id, note)

    fun deleteReading(id: String) = journalStore.delete(id)

    fun resetDraft() {
        question = ""
        _picked.clear()
        synthesis = null
        savedRecordId = null
    }
}
