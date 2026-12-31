# Garbha Veda

![Garbha Veda: Sacred Pregnancy Journey Together](play_store_assets/garbha_veda_feature_graphic_1024x500.png)

**A calm pregnancy companion for expecting parents in India.** Garbha Veda brings week-by-week guidance, daily care and the tradition of *Garbha Sanskar* (bonding with the baby in the womb) into one Android app that mother and father can share.

`Android 7.0+` · `Kotlin` · `Jetpack Compose` · `Firebase` · `Version 7.0` · `6 languages`

> [!IMPORTANT]
> Garbha Veda is a wellness companion, not a medical device. It does not give medical diagnosis, clinical advice or emergency care. Always follow your doctor's advice, and call them straight away if something worries you.

## Contents

- [What it does](#what-it-does)
- [Languages](#languages)
- [Privacy](#privacy)
- [How it is built](#how-it-is-built)
- [Run it yourself](#run-it-yourself)
- [Tests](#tests)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [Audio credits](#audio-credits)
- [Licence](#licence)

## What it does

The app has five tabs: Journey, Rest, Wisdom, Care and Notes.

### 🏠 Journey: today at a glance

- A daily message from baby for the mother, with one small activity, until about two weeks after the due date
- Baby asks the father to read a few lines aloud each day, and reacts when he is done. The mother can read too, and each parent can see that the other has read
- Today's tablets, water, sleep, mood and kicks in one card
- How baby is growing each week, with a picture beside something of about the same size
- The next doctor visit

### 🪷 Rest: relax and bond

- Three gentle bonding games: Lotus Breath, Vedic Mandala Raga and Twilight Diya Pond
- Five breathing practices, including Anulom Vilom without holding the breath, and Bhramari
- Rain, river, breeze and temple chime sounds, made on the phone so they work offline
- An eyes-rest mode for time away from the screen

### 📖 Wisdom: listen and learn

- Eight mantras and shlokas with the verse, its transliteration and its meaning
- Seven stories, such as Prahlada and Abhimanyu
- 36 pregnancy quiz questions

### 💊 Care: stay on track

- Tablets grouped by meal, with one reminder for each time of day and a note about each common tablet
- A warning when iron, calcium or thyroid tablets are set too close together
- Doctor visits, a kick counter, daily history, daily routines and trimester-wise Indian meals
- "When to call the doctor": warning signs, with your doctor's number or 112 ready to dial
- A shared list and tasks for both parents

### 📝 Notes: keep the memories

- Milestones and letters to baby

## Languages

English, हिन्दी, తెలుగు, தமிழ், ಕನ್ನಡ and മലയാളം.

Some text is still only in English, including baby's messages and the lines to read. Finishing the translation is on the [roadmap](#roadmap), and help is welcome.

## Privacy

- **Guest mode** keeps your pregnancy records on your phone, without an account. If Android backup is on, your phone may include them in its own backup.
- **Signing in with Google** stores your records in Cloud Firestore, so both parents can see them. The second parent joins with a six-character invite code.
- [Security rules](firestore.rules) deny access by default and limit each pregnancy's records to its own members.
- Your doctor's phone number is not shared through Firestore. The app opens the dialler; you make the call.
- The app asks for internet, vibration, notification and restart permissions. It does not ask for your location, contacts, camera or microphone.

Read the full [privacy policy](https://sites.google.com/view/garbha-veda-privacy).

## How it is built

| Part | Technology |
| --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3 |
| State | ViewModels with Kotlin coroutines and flows |
| Sign-in | Firebase Authentication with Google, through Credential Manager |
| Shared data | Cloud Firestore |
| Guest data | On-device storage |
| Reminders | Android `AlarmManager`, set again after a restart |
| Android versions | Minimum API 24 (Android 7.0), target API 36 |

```text
app/src/main/java/com/example/
├── auth/        Sign-in and first-time setup
├── data/        Models, content, guest storage and Firestore access
├── i18n/        Text in all six languages
├── ui/          Screens, theme and view models
└── wellness/    Reminders, sounds, mantra player and haptics
app/src/test/    Unit tests
firestore.rules  Database security rules
tools/           Script for preparing chant audio
```

## Run it yourself

You need Android Studio with Android SDK 36, JDK 17 or newer, and a free [Firebase](https://console.firebase.google.com/) project.

1. **Clone the repository.**

   ```bash
   git clone https://github.com/msethupavan/garbha-veda.git
   cd garbha-veda
   ```

2. **Create a debug signing key** in the project's root folder. The build expects this file, and Git ignores it.

   ```bash
   keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
   ```

3. **Connect your Firebase project.**
   - Add an Android app with the package name `com.aistudio.garbhaveda.krmvpx`, and add the SHA-1 fingerprint of your debug key.
   - Turn on Google sign-in under Authentication, and create a Cloud Firestore database.
   - Download `google-services.json` into the `app/` folder. Do not commit it: Git does not ignore this file yet.
   - In `app/src/main/res/values/firebase_applet_config.xml`, replace `firestore_database_id` with your own database ID. For the default database, that is `(default)`.

4. **Publish the security rules** in `firestore.rules` to your database. You can paste them into the Rules tab of the Firebase console.

5. **Open the folder in Android Studio** and run the `app` configuration on a phone or emulator.

The app does not need a Gemini API key.

## Tests

Run the unit tests from macOS, Linux or Git Bash on Windows:

```bash
./gradlew testDebugUnitTest
```

The security rules have their own tests, which use Node.js, Java and the Firestore emulator:

```bash
npm install --no-save firebase @firebase/rules-unit-testing
npx firebase-tools emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
```

## Roadmap

- [ ] Finish the translation in all six languages
- [ ] A PDF summary to share at doctor visits
- [ ] Mark tablets as taken from the reminder itself
- [ ] A contraction timer for the third trimester
- [ ] A home screen widget
- [ ] Mantras with the screen off, and a sleep timer

See [TODO.md](TODO.md) for details.

## Contributing

Bug reports, translation fixes and ideas are welcome. Please [open an issue](https://github.com/msethupavan/garbha-veda/issues) before starting a large change.

- Give a reliable source for any health information, such as ICMR, FOGSI or the NHS. It should be reviewed by a doctor before release.
- Use only audio and images that you have permission to share, and credit them.
- Never include real health records, keys or passwords in an issue or a commit.

## Audio credits

| Audio | Credit |
| --- | --- |
| Gayatri Mantra | "Gayatri Mantra Chanting Raga 1", Gayatri Pariwar Musical Team, [All World Gayatri Pariwar](https://www.awgp.org/), Shantikunj, Haridwar |
| Mahamrityunjaya Mantra | AI-generated voice by kalsstockmedia on Pixabay, under the [Pixabay Content License](https://pixabay.com/service/license-summary/) |
| The other six chants | Sung by Meena Murari Tapaswi, from her [Devi](https://archive.org/details/ShlokAndBhaktigeetDevi), [Ganesh](https://archive.org/details/ShlokaAndBhaktigeetGanesh-MeenaTapaswi) and [Vishnu, Ram and Krishna](https://archive.org/details/ShlokaAndBhaktigeetVishnuRamAndKrishna) albums, under [CC BY-NC 2.5 India](https://creativecommons.org/licenses/by-nc/2.5/in/) |

The app plays these recordings slightly slower and softer. Meena Tapaswi's recordings may be used only for non-commercial purposes.

## Licence

This repository does not have an open-source licence yet, so the code is shared for reading and learning. Please ask before reusing it. The audio belongs to its creators, under the terms above.
