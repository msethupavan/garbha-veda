package com.example.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.ParentRole
import com.example.data.model.PregnancyJourney

const val MAX_PARENT_NAME = 20

/** Saved in place of a real name when none was typed, so these are never shown as one. */
private val PLACEHOLDER_NAMES = setOf("maa", "paa", "pita", "maa (guest)")

/** What this family calls the two parents. */
data class ParentNames(
    val mother: String,
    val father: String,
    /** For the stories, tips and quizzes, which are written only in English. */
    val motherInEnglish: String,
    val fatherInEnglish: String
) {
    fun called(role: ParentRole): String = if (role == ParentRole.MOTHER) mother else father

    /** The parent's own name with what the family calls them, such as "Arjun (Appa)". */
    fun identity(role: ParentRole, ownName: String): String {
        val called = called(role)
        val own = ownName.trim()
        return if (own.isEmpty() || own.lowercase() in PLACEHOLDER_NAMES || own.equals(called, ignoreCase = true)) {
            called
        } else {
            "$own ($called)"
        }
    }

    fun identity(savedRole: String, ownName: String): String =
        if (savedRole.isBlank()) ownName else identity(ParentRole.fromRaw(savedRole), ownName)

    /** For records that saved only the parent's own name. Any other sender keeps the name as it is. */
    fun identityByName(name: String, journey: PregnancyJourney): String = when (name.trim()) {
        "" -> ""
        journey.motherName.trim() -> identity(ParentRole.MOTHER, name)
        journey.fatherName.trim() -> identity(ParentRole.FATHER, name)
        else -> name
    }

    companion object {
        fun of(journey: PregnancyJourney, ext: ExtendedStrings): ParentNames {
            val mother = journey.motherCalled.trim()
            val father = journey.fatherCalled.trim()
            return ParentNames(
                mother = mother.ifEmpty { ext.roleMaa },
                father = father.ifEmpty { ext.rolePita },
                motherInEnglish = mother.ifEmpty { ParentRole.MOTHER.sanskritTitle },
                fatherInEnglish = father.ifEmpty { ParentRole.FATHER.sanskritTitle }
            )
        }
    }
}

val LocalParentNames = compositionLocalOf { ParentNames("Maa", "Paa", "Maa", "Paa") }

private val DEFAULT_NAMES = Regex("\\b(Maa|Paa)\\b")

/** Puts the family's names into the app's own English text. Not for anything the parents wrote. */
fun String.withParentNames(names: ParentNames): String = replace(DEFAULT_NAMES) { match ->
    if (match.value == "Maa") names.motherInEnglish else names.fatherInEnglish
}

/** Suggestions in Settings. The first of each is the usual name in that language. */
fun AppLanguage.namesForMother(): List<String> = when (this) {
    AppLanguage.EN -> listOf("Maa", "Amma", "Mom", "Mummy", "Aai")
    AppLanguage.HI -> listOf("माँ", "मम्मी", "अम्मा", "आई")
    AppLanguage.TE -> listOf("అమ్మ", "మమ్మీ")
    AppLanguage.TA -> listOf("அம்மா", "மம்மி")
    AppLanguage.KN -> listOf("ಅಮ್ಮ", "ಮಮ್ಮಿ")
    AppLanguage.ML -> listOf("അമ്മ", "മമ്മി")
}

fun AppLanguage.namesForFather(): List<String> = when (this) {
    AppLanguage.EN -> listOf("Paa", "Appa", "Nanna", "Acha", "Daddy", "Pappa")
    AppLanguage.HI -> listOf("पापा", "पिताजी", "बाबा", "डैडी")
    AppLanguage.TE -> listOf("నాన్న", "డాడీ")
    AppLanguage.TA -> listOf("அப்பா", "டாடி")
    AppLanguage.KN -> listOf("ಅಪ್ಪ", "ಡ್ಯಾಡಿ")
    AppLanguage.ML -> listOf("അച്ഛൻ", "അപ്പ", "ഡാഡി")
}

private fun PregnancyJourney.usesOwnNames() = motherCalled.isNotBlank() || fatherCalled.isNotBlank()

/**
 * The translations have the usual names written into them. When a family uses its own, these
 * sentences replace them, worded so that any name fits without changing its ending.
 */
fun AppStrings.withParentNames(language: AppLanguage, journey: PregnancyJourney, names: ParentNames): AppStrings {
    if (!journey.usesOwnNames()) return this
    val m = names.mother
    val f = names.father
    val list = when (language) {
        AppLanguage.EN -> "$f's List"
        AppLanguage.HI -> "$f की सूची"
        AppLanguage.TE -> "$f జాబితా"
        AppLanguage.TA -> "$f பட்டியல்"
        AppLanguage.KN -> "$f ಪಟ್ಟಿ"
        AppLanguage.ML -> "$f: പട്ടിക"
    }
    return copy(
        pitasChecklist = if (language == AppLanguage.EN) "$f's Checklist" else list,
        carePitasList = list,
        howIsMaaFeeling = when (language) {
            AppLanguage.EN -> "How is $m feeling today?"
            AppLanguage.HI -> "आज $m कैसा महसूस कर रही हैं?"
            AppLanguage.TE -> "$m ఈరోజు ఎలా ఉన్నారు?"
            AppLanguage.TA -> "$m இன்று எப்படி உணர்கிறார்?"
            AppLanguage.KN -> "$m ಇಂದು ಹೇಗೆ ಭಾವಿಸುತ್ತಿದ್ದಾರೆ?"
            AppLanguage.ML -> "$m: ഇന്ന് എങ്ങനെയുണ്ട്?"
        },
        togetherSyncSubtitle = when (language) {
            AppLanguage.EN -> "$m & $f view and check off responsibilities live"
            AppLanguage.HI -> "$m और $f साथ मिलकर जिम्मेदारियाँ लाइव पूर्ण करें"
            AppLanguage.TE -> "$m మరియు $f కలిసి బాధ్యతలను లైవ్‌లో పూర్తి చేయండి"
            AppLanguage.TA -> "$m, $f இருவரும் பொறுப்புகளை நேரலையில் பகிர்ந்து முடிக்கலாம்"
            AppLanguage.KN -> "$m ಮತ್ತು $f ಜಂಟಿ ಜವಾಬ್ದಾರಿಗಳನ್ನು ಲೈವ್‌ನಲ್ಲಿ ಪೂರ್ಣಗೊಳಿಸಿ"
            AppLanguage.ML -> "$m, $f: ഉത്തരവാദിത്തങ്ങൾ തത്സമയം ഒന്നിച്ച് പൂർത്തിയാക്കാം"
        }
    )
}

fun ExtendedStrings.withParentNames(
    language: AppLanguage,
    journey: PregnancyJourney,
    names: ParentNames
): ExtendedStrings {
    if (!journey.usesOwnNames()) return this
    val m = names.mother
    val f = names.father
    return copy(
        roleMaa = m,
        rolePita = f,
        ownerMother = m,
        ownerFather = f,
        kickSessionsSynced = when (language) {
            AppLanguage.EN -> "Synced live between $m & $f"
            AppLanguage.HI -> "$m और $f के बीच लाइव सिंक"
            AppLanguage.TE -> "$m మరియు $f మధ్య లైవ్ సింక్"
            AppLanguage.TA -> "$m, $f: நேரலையில் ஒத்திசைக்கப்பட்டது"
            AppLanguage.KN -> "$m ಮತ್ತು $f ನಡುವೆ ಲೈವ್ ಸಿಂಕ್"
            AppLanguage.ML -> "$m, $f: ലൈവ് സിങ്ക്"
        },
        liveSyncActiveNote = when (language) {
            AppLanguage.EN -> "Live sync active for $m & $f"
            AppLanguage.HI -> "$m और $f के लिए लाइव सिंक सक्रिय"
            AppLanguage.TE -> "$m & $f: లైవ్ సింక్ యాక్టివ్‌గా ఉంది"
            AppLanguage.TA -> "$m & $f: நேரலை ஒத்திசைவு செயல்பாட்டில்"
            AppLanguage.KN -> "$m & $f: ಲೈವ್ ಸಿಂಕ್ ಸಕ್ರಿಯ"
            AppLanguage.ML -> "$m & $f: ലൈവ് സിങ്ക് സജീവം"
        },
        emptyCategorySubtitle = when (language) {
            AppLanguage.EN -> "Tap 'Add Task' to add groceries, hospital bag items, scan files, or a thoughtful surprise for $m."
            AppLanguage.HI -> "राशन, हॉस्पिटल बैग, रिपोर्ट फ़ाइल या $m के लिए प्यार भरा सरप्राइज़ जोड़ने के लिए 'कार्य जोड़ें' दबाएँ।"
            AppLanguage.TE -> "ఆసుపత్రి బ్యాగ్, స్కాన్ ఫైల్ లేదా $m కోసం ఏదైనా ప్రత్యేక పనిని జోడించడానికి 'పని జోడించండి' నొక్కండి."
            AppLanguage.TA -> "மருத்துவமனை பை, ஸ்கேன் கோப்பு அல்லது அன்பான பரிசைச் சேர்க்க 'பணி சேர்' தட்டவும்."
            AppLanguage.KN -> "ಆಸ್ಪತ್ರೆ ಬ್ಯಾಗ್, ಸ್ಕ್ಯಾನ್ ಫೈಲ್ ಅಥವಾ ವಿಶೇಷ ಉಡುಗೊರೆ ಸೇರಿಸಲು 'ಕಾರ್ಯ ಸೇರಿಸಿ' ಒತ್ತಿ."
            AppLanguage.ML -> "ഹോസ്പിറ്റൽ ബാഗ്, സ്കാൻ ഫയൽ അല്ലെങ്കിൽ സമ്മാനം ചേർക്കാൻ 'ജോലി ചേർക്കുക' അമർത്തുക."
        },
        // Only the English and Hindi versions of these two mention the parents
        visitsEmptySubtitle = when (language) {
            AppLanguage.EN -> "Tap + to add your next OB checkup or ultrasound scan so both $m and $f stay prepared."
            AppLanguage.HI -> "अगली जाँच या स्कैन जोड़ने के लिए + दबाएँ ताकि $m और $f दोनों तैयार रहें।"
            else -> visitsEmptySubtitle
        },
        milestonesSubtitle = when (language) {
            AppLanguage.EN -> "Every flutter, ultrasound glow, and heartfelt letter from $m & $f is treasured together here."
            AppLanguage.HI -> "शिशु की हर पहली हलचल, अल्ट्रासाउंड की खुशी और $m व $f के प्रेमपूर्ण पत्र यहाँ संजोकर रखें।"
            else -> milestonesSubtitle
        }
    )
}
