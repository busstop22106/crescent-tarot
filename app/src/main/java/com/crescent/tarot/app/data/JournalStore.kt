package com.crescent.tarot.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** 저장된 리딩 한 건. 카드 자체가 아니라 카드 id와 방향만 저장한다.
 *  카드 뜻이 나중에 다듬어져도, 기록은 저장 당시의 합성 글을 그대로 둔다. */
@Serializable
data class ReadingRecord(
    val id: String,
    val createdAtEpochMs: Long,
    val question: String,
    val spreadId: String,
    val cardIds: List<String>,
    val reversed: List<Boolean>,
    val synthesis: String,
    val note: String = "",
    val favorite: Boolean = false
) {
    val spread: SpreadKind get() = SpreadKind.byId(spreadId)

    fun drawnCards(): List<DrawnCard> =
        cardIds.zip(reversed) { id, rev -> DrawnCard(TarotDeckData.byId(id), rev) }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "crescent_tarot")

/** 로컬 기록 저장소. 파일은 폰 안에만 있고, 어디로도 보내지 않는다.
 *  DataStore 한 키에 JSON 목록을 통째로 저장한다. 기록은 수백 건을
 *  넘지 않는 개인 일기라 이 방식이 가장 단순하고 안전하다. */
class JournalStore(context: Context) {
    private val dataStore = context.applicationContext.dataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }

    private val _readings = MutableStateFlow<List<ReadingRecord>>(emptyList())
    val readings: StateFlow<List<ReadingRecord>> = _readings.asStateFlow()

    init {
        scope.launch {
            dataStore.data.map { prefs ->
                val raw = prefs[KEY_READINGS].orEmpty()
                if (raw.isBlank()) {
                    emptyList()
                } else {
                    runCatching { json.decodeFromString<List<ReadingRecord>>(raw) }
                        .getOrDefault(emptyList())
                }
            }.collect { loaded ->
                _readings.value = loaded.sortedByDescending { it.createdAtEpochMs }
            }
        }
    }

    fun save(record: ReadingRecord) {
        scope.launch {
            val current = readAll()
            persist(listOf(record) + current.filter { it.id != record.id })
        }
    }

    fun updateNote(id: String, note: String) {
        scope.launch {
            persist(readAll().map { if (it.id == id) it.copy(note = note) else it })
        }
    }

    fun toggleFavorite(id: String) {
        scope.launch {
            persist(readAll().map { if (it.id == id) it.copy(favorite = !it.favorite) else it })
        }
    }

    fun delete(id: String) {
        scope.launch {
            persist(readAll().filter { it.id != id })
        }
    }

    private suspend fun readAll(): List<ReadingRecord> {
        val raw = dataStore.data.first()[KEY_READINGS].orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<ReadingRecord>>(raw) }
            .getOrDefault(emptyList())
    }

    private suspend fun persist(records: List<ReadingRecord>) {
        val sorted = records.sortedByDescending { it.createdAtEpochMs }
        dataStore.edit { prefs ->
            prefs[KEY_READINGS] = json.encodeToString(sorted)
        }
        _readings.value = sorted
    }

    companion object {
        private val KEY_READINGS = stringPreferencesKey("readings_json")

        fun newRecord(
            question: String,
            spread: SpreadKind,
            cards: List<DrawnCard>,
            synthesis: String
        ): ReadingRecord = ReadingRecord(
            id = UUID.randomUUID().toString(),
            createdAtEpochMs = System.currentTimeMillis(),
            question = question,
            spreadId = spread.id,
            cardIds = cards.map { it.card.id },
            reversed = cards.map { it.reversed },
            synthesis = synthesis
        )
    }
}
