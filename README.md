# शिखर — Scholarship Exam Prep App

Class 4 & 5 scholarship practice app (Maharashtra State Board, MSCE Pune).
Bilingual Marathi + English. Works offline. Built with Kotlin + Jetpack Compose.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 36
- **Build:** Gradle 8.11.1, AGP 8.11.1
- **Data:** All 500 questions from 30 practice papers bundled in `assets/questions.json` (offline-first)
- **Storage:** SharedPreferences (progress, language, premium status)

## Project Structure

```
app/src/main/
  java/com/shikhar/scholarship/
    App.kt              — Application class, holds Store
    MainActivity.kt     — Root navigation (4 tabs: Home, Practice, Report, Me)
    data/
      Store.kt          — SharedPreferences + StateFlow (progress, language, premium)
      Question.kt       — Question + Paper data models
      Paper.kt
      Logic.kt          — Pure logic: percent, stars, weak topics, trend
      QuestionsRepository.kt — Loads questions.json from assets
      util/Json.kt      — Tiny JSON helper
    ui/
      Theme.kt          — Colors, typography, ShikharTheme (light/dark)
      Components.kt     — BigButton, OptionButton, SubjectChip, StatTile, etc.
      HomeScreen.kt     — 3 practice buttons: Sample Paper / Topicwise / Previous Year
      PracticeScreen.kt — One question at a time, instant feedback
      ReportScreen.kt   — Score, stars, clear answers, weak topics (every 3rd paper)
      MeScreen.kt       — Language, UPI payment, premium unlock, progress
  res/
    values/strings.xml  — English strings
    values-hi/strings.xml — Hindi strings
    values/themes.xml   — App theme
    drawable/ic_launcher.xml — Vector launcher icon
    mipmap-*/ic_launcher.xml
    font/plus_jakarta.ttf
  assets/
    questions.json      — 500 questions from 30 practice papers
```

## Screens

| Tab | Screen | What it does |
|-----|--------|--------------|
| Home | HomeScreen | 3 practice buttons, day indicator, progress stars |
| Practice | PracticeListScreen | All 30 papers with scores, tap to start |
| Practice | PracticeScreen | One question at a time, instant right/wrong + explanation |
| Report | ReportScreen | Score / total, stars, clear answers, weak topics (every 3rd paper) |
| Report | ReportHistoryScreen | Past results history |
| Me | MeScreen | Language (MR/EN), UPI payment setup, premium unlock, progress stats |

## Monetization (Freemium)

- **Free:** Paper 1 + topicwise practice, all features
- **Paid:** ₹499/year via UPI unlocks all 30 papers
- Set your UPI ID and WhatsApp number in MeScreen → "For Parents / Teachers"
- Payment is trust-based: user taps "Payment Done" and you verify receipt, then set premium

## How to Build

1. Install Android Studio (Ladybug | 2024.2.1 or newer)
2. Open `X:/trial/App/Scholarship` as a project
3. Sync Gradle (requires internet for first build)
4. Connect an Android device or start an emulator
5. Run → `app` module

Or from command line (requires Java 17 + Android SDK):
```bash
cd X:/trial/App/Scholarship
./gradlew assembleDebug
```

The APK will be at:
`app/build/outputs/apk/debug/app-debug.apk`

## Data Source

All questions are extracted from your website's practice papers:
`X:/trial/Website/scholarship/practice-papers/paper-01.md` … `paper-30.md`

Run `X:/trial/extract_papers.py` to regenerate `assets/questions.json` if you update the markdown papers.

## Competitor Positioning

- **ViJAYEE:** ₹999/year, free tier = 10 questions/day + ads
- **Your app:** ₹499/year, free tier = Paper 1 + all features, no ads on free tier
- **Advantage:** 30 fresh non-repeating papers, bilingual Marathi/English, simpler UI for kids, cheaper

## Next Steps for Publishing

1. Replace debug signing config with your Play Store release key in `app/build.gradle.kts`
2. Add AdMob (optional) — test IDs already referenced in Alarm app pattern
3. Add real UPI ID in MeScreen code or via Remote Config
4. Build release APK/AAB and upload to Google Play Console
5. Market via WhatsApp to Marathi-medium parents in Maharashtra
