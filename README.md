# Scale Helper

[![Build](https://github.com/swollen-jid/scale-helper/actions/workflows/build.yml/badge.svg)](https://github.com/swollen-jid/scale-helper/actions/workflows/build.yml)

An Android app for learning modal scales on the guitar fretboard. Pick a key and a scale, and the
neck shows you every place it lives, with the root, third, fifth and seventh in their own colours
so the chord tones stay visible inside the shape.

## What it does

- **Fretboard visualisation.** The whole neck, scrollable, with inlay markers where a real guitar
  has them. Each note is a coloured dot labelled with either its note name or its scale degree.
- **Colour by function.** Root is red, third orange, fifth blue, seventh violet, everything else
  grey. The colouring follows the *generic* degree, so a ♭3 is still coloured as a third and a ♭5
  is still coloured as a fifth — which is the point, since that is how you hear them.
- **Key picker.** All twelve pitch classes, with both spellings for the black keys so you can work
  in F♯ or G♭ as the music demands.
- **37 scales** across six categories: all seven modes of the major scale, the seven modes of the
  melodic minor, the seven modes of the harmonic minor, pentatonics and blues, symmetric scales,
  and a handful of others (harmonic major, Hungarian minor, double harmonic, bebop).
- **14 tunings**: standard, drop D, DADGAD, open G/D/E, half and whole step down, 7- and 8-string,
  4- and 5-string bass, ukulele, mandolin.
- **Correct spelling.** Notes are spelled by letter, not by pitch class, so F♯ lydian prints
  `F♯ G♯ A♯ B♯ C♯ D♯ E♯` and the altered scale prints a ♭4 rather than a major third. The board and
  the scale summary always agree.
- Left-handed mode, 12/15/17/22/24 fret range, and your choices persist between launches.

## Adding a scale

Scales are data, not code. One line in `ScaleLibrary` in
[`ScaleType.kt`](app/src/main/java/com/jrozmus/scalehelper/music/ScaleType.kt):

```kotlin
ScaleType.of("lydian-dominant", "Lydian dominant", ScaleCategory.MELODIC_MINOR_MODES, "1 2 3 #4 5 6 b7")
```

The formula drives everything downstream: semitones, note spelling, degree labels and colours.
Tunings work the same way in [`Tuning.kt`](app/src/main/java/com/jrozmus/scalehelper/music/Tuning.kt):

```kotlin
Tuning.of("open-c", "Open C", "C G C G C E")
```

## Building

Requires JDK 17+ and an Android SDK with API 37 and build-tools 37. Point Gradle at your SDK either
with `ANDROID_HOME` or a `local.properties` file in the project root (not committed):

```properties
sdk.dir=/path/to/your/android/sdk
```

```bash
./gradlew :app:testDebugUnitTest     # 32 unit tests over the theory engine
./gradlew :app:assembleDebug         # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease       # unsigned, R8-shrunk, ~1 MB
./gradlew :app:installDebug          # to a connected device or running emulator
```

The release APK is unsigned. To put it on a phone, either install the debug APK directly
(`adb install -r app/build/outputs/apk/debug/app-debug.apk`) or set up a signing config in
Android Studio under *Build → Generate Signed App Bundle / APK*.

## Layout

```
music/      No Android dependencies, fully unit-tested.
  Note.kt        NoteName: letter + accidental, and letter-correct spelling of a degree.
  Degree.kt      Degree: generic number + alteration; its semitone and its colour role.
  ScaleType.kt   Scale formulas and the library of them.
  Tuning.kt      Tunings as lists of open-string notes.
  Fretboard.kt   Maps a scale onto a tuning to produce the positions to draw.
ui/
  FretboardView.kt     Canvas rendering of the neck.
  ScaleHelperScreen.kt Pickers, legend, scale summary, options.
  ScaleSettings.kt     Compose state mirrored into SharedPreferences.
  theme/Theme.kt       Material theme plus the fixed degree palette.
```

The `music` package is pure Kotlin and carries the tests, including a check that every scale on
every selectable root spells one letter per generic degree and lands on the right pitch, and that
the modal families really are rotations of one another.

## License

[MIT](LICENSE)
