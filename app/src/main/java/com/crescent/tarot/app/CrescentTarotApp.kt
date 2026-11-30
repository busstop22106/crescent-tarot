package com.crescent.tarot.app

import android.app.Application
import com.crescent.tarot.app.data.JournalStore

class CrescentTarotApp : Application() {
    val journalStore: JournalStore by lazy { JournalStore(this) }
}
