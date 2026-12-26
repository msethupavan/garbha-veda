package com.example.data.local

import android.content.Context
import com.example.data.model.KickDraft

/** Keeps each person's unsaved kick count on this phone until they save it or start again. */
class KickDraftStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(userId: String): KickDraft = KickDraft.decode(prefs.getString(userId, null))

    fun save(userId: String, draft: KickDraft) {
        prefs.edit().putString(userId, draft.encode()).apply()
    }

    fun clear(userId: String) {
        prefs.edit().remove(userId).apply()
    }

    private companion object {
        const val PREFS_NAME = "garbha_veda_kick_draft"
    }
}
