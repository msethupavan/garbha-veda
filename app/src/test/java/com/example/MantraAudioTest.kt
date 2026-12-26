package com.example

import com.example.data.model.GarbhaContentCatalog
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MantraAudioTest {
    // Tests may run from the project folder or from the app module
    private val assets = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.isDirectory }

    @Test
    fun everyMantraHasSomethingToPlay() {
        GarbhaContentCatalog.mantras.forEach { mantra ->
            val bundled = mantra.bundledAudio
            assertTrue(mantra.id, if (bundled != null) File(assets, bundled).isFile else mantra.audioUrls.isNotEmpty())
        }
    }

    @Test
    fun aiVoicesSaySoInTheirCredit() {
        GarbhaContentCatalog.mantras.filter { it.isAiVoice }.forEach {
            assertTrue(it.id, it.reciterAttribution.startsWith("AI-generated voice"))
        }
    }
}
