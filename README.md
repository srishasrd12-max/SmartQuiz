# SmartQuiz Android Studio Project

A Java, offline-first Android quiz app built for the SmartQuiz task assignment.

## Open
1. Extract this ZIP.
2. Open Android Studio > Open > select the `SmartQuiz` root folder (the one containing `settings.gradle`).
3. Allow Gradle Sync. Use JDK 17 if Android Studio asks.
4. Run on an emulator or Android phone.

## Implemented
- Name required before starting
- Subject and difficulty filters, including All Subjects / All Difficulties
- Local JSON question bank (200 questions, 6 subjects)
- Random 30-question session
- 30-second countdown per question, auto-advance on timeout
- Previous/Next, score summary and answer review
- SQLite question storage and score history
- JSON question import using Android document picker
- Dark mode toggle on home screen
- Quiz answer/index/time state saved on activity recreation

## JSON import format
Import a JSON array of objects. Each object must have `subject`, `difficulty`, `question`, `options` (exactly 3 strings), and `answer` (1-based option number 1-3). Example:
```json
[{"subject":"Science","difficulty":"Easy","question":"Which planet is known as the Red Planet?","options":["Mars","Venus","Earth"],"answer":1}]
```

## Note
This is a complete Android Studio project source bundle. Android Studio downloads the Android Gradle Plugin/Gradle distribution and Android SDK components during first sync; those are not bundled in the ZIP. Please run through the assignment checklist on your device before submission.
