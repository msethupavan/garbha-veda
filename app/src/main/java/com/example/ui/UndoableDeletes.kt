package com.example.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Hides a deleted item at once, but deletes it for real only when the Undo message has gone.
 * If the app is killed in between, the item simply comes back.
 */
@Stable
class UndoableDeletes(
    private val scope: CoroutineScope,
    private val snackbars: SnackbarHostState
) {
    private val waiting = mutableStateMapOf<String, () -> Unit>()

    fun isHidden(key: String): Boolean = key in waiting

    /** [commit] runs while [key] is still hidden. */
    fun delete(key: String, message: String, undoLabel: String, commit: () -> Unit) {
        if (key in waiting) return
        waiting[key] = commit
        // Otherwise this Undo would only appear after the previous message has run its time
        snackbars.currentSnackbarData?.dismiss()
        scope.launch {
            val result = snackbars.showSnackbar(
                message = message,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) waiting.remove(key) else commit(key)
        }
    }

    /** Finishes every waiting delete, for when the Undo message can no longer be used. */
    fun commitAll() {
        if (waiting.isEmpty()) return
        waiting.keys.toList().forEach(::commit)
        snackbars.currentSnackbarData?.dismiss()
    }

    private fun commit(key: String) {
        val action = waiting[key] ?: return
        action()
        waiting.remove(key)
    }
}
