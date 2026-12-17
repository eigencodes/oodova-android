# Oodova - offline prototype (Android)

Oodova is a playful app for learning to code, in your own language.
This is the first prototype: Android only, fully offline, visual-first. No login, no server, no internet needed.

## Download and build in CodeAssist

1. On this page press **Code** (green button) then **Download ZIP**. The file is saved on your phone.
2. Unzip it on your phone. You get a folder named `oodova-android-main`.
3. Open CodeAssist and import that folder. It has `settings.gradle.kts`.
4. Let CodeAssist read the project and download the libraries. The first time needs internet.
5. Press **Run** then **Build debug APK** then **Install**.
6. If CodeAssist shows a compile error, send the message back and I will fix it.

The file `oodova-android.zip` in this repo is the same project in one zip.

## What is in it

- Onboarding (4 steps): welcome, pick your language (all 23: English + 22 scheduled Indian languages), pick a course, set a daily goal.
- Home: streak, points, daily goal bar, continue card, course cards.
- Unit map: unit headers and lesson list (done, unlocked, locked).
- Lesson player: 5 hearts, progress bar, 3 task types (fill the blank, pick the output, put lines in order).
- Feedback: green and red bars with the right answer and a short explanation.
- Result: confetti, bouncing mascot, points, accuracy, out-of-hearts retry.
- Settings: switch language, reset progress, about.
- Python course: 2 units, 5 lessons, 24 tasks. JavaScript, HTML + CSS, SQL show "Coming soon".

Translations need a native-speaker review before release.
The app has not been compiled in the authoring environment. CodeAssist will compile it.

## Build details

Kotlin 2.0.21, Jetpack Compose 1.7.5, Material 3 1.3.1, kotlinx.serialization 1.7.3, minSdk 26, targetSdk 35.
No Hilt, no Room, no Firebase.
