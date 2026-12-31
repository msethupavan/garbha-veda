package com.example

import com.example.data.model.ParentRole
import com.example.data.model.PregnancyJourney
import com.example.i18n.AppLanguage
import com.example.i18n.AppStringsCatalog
import com.example.i18n.ExtendedStringsCatalog
import com.example.i18n.ParentNames
import com.example.i18n.namesForFather
import com.example.i18n.namesForMother
import com.example.i18n.withParentNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentNamesTest {
    private val usual = PregnancyJourney(motherName = "Priya", fatherName = "Arjun")
    private val chosen = usual.copy(motherCalled = "Amma", fatherCalled = "Daddy")

    private fun names(journey: PregnancyJourney, language: AppLanguage = AppLanguage.EN) =
        ParentNames.of(journey, ExtendedStringsCatalog.forLanguage(language))

    @Test
    fun parentsAreShownByNameAndRole() {
        assertEquals("Priya (Maa)", names(usual).identity(ParentRole.MOTHER, "Priya"))
        assertEquals("Arjun (Daddy)", names(chosen).identity(ParentRole.FATHER, " Arjun "))
    }

    @Test
    fun aMissingNameShowsOnlyTheRole() {
        listOf("", "Maa", "Maa (Guest)", "Amma").forEach {
            assertEquals("Amma", names(chosen).identity(ParentRole.MOTHER, it))
        }
        assertEquals("Daddy", names(chosen).identity(ParentRole.FATHER, "Pita"))
    }

    @Test
    fun savedRecordsFindTheRightParent() {
        assertEquals("Arjun (Daddy)", names(chosen).identityByName("Arjun", chosen))
        assertEquals("Garbha Veda", names(chosen).identityByName("Garbha Veda", chosen))
        assertEquals("", names(chosen).identityByName("", usual.copy(motherName = "")))
        assertEquals("Arjun", names(chosen).identity("", "Arjun"))
    }

    @Test
    fun englishTextUsesTheChosenNames() {
        assertEquals("Amma and Daddy's list", "Maa and Paa's list".withParentNames(names(chosen)))
        assertEquals("Maa and Paa", "Maa and Paa".withParentNames(names(usual, AppLanguage.TE)))
        // A name is put in as it was typed, whatever characters it has
        val odd = usual.copy(fatherCalled = "\$1\\")
        assertEquals("\$1\\", "Paa".withParentNames(names(odd)))
    }

    @Test
    fun everyLanguageShowsTheChosenNames() {
        val journey = usual.copy(motherCalled = "MMM", fatherCalled = "FFF")
        AppLanguage.entries.forEach { language ->
            val names = names(journey, language)
            val app = AppStringsCatalog.forLanguage(language)
            val named = app.withParentNames(language, journey, names)
            val ext = ExtendedStringsCatalog.forLanguage(language).withParentNames(language, journey, names)
            assertTrue("FFF" in named.pitasChecklist && "FFF" in named.carePitasList)
            assertTrue("MMM" in named.howIsMaaFeeling)
            listOf(named.togetherSyncSubtitle, ext.kickSessionsSynced, ext.liveSyncActiveNote).forEach {
                assertTrue("MMM" in it && "FFF" in it)
            }
            val usualNames = listOf(language.namesForMother().first(), language.namesForFather().first())
            listOf(ext.emptyCategorySubtitle, ext.visitsEmptySubtitle, ext.milestonesSubtitle).forEach { text ->
                usualNames.forEach { assertFalse("$language still says $it: $text", it in text) }
            }
            assertSame(app, app.withParentNames(language, usual, names(usual, language)))
        }
    }

    @Test
    fun theFirstSuggestionIsTheUsualName() {
        AppLanguage.entries.forEach { language ->
            val ext = ExtendedStringsCatalog.forLanguage(language)
            assertEquals(ext.roleMaa, language.namesForMother().first())
            assertEquals(ext.rolePita, language.namesForFather().first())
        }
    }
}
