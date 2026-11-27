# Android FontMetrics

An Android app for exploring how a font's metrics differ from the bounds of the text it draws.

![App preview](/Xi2UG.png?raw=true)

## Try it

- Choose the system font, Noto Sans, Noto Serif, or Noto Sans Mono. The bundled fonts work offline.
- Tap either input to edit the sample text or font size (in raw pixels). The keyboard stays hidden at launch.
- Toggle a metric to show or hide its matching colored guide. Leading is shown as a value because it is spacing between lines, not a position on this single-line preview.

Try comparing `H` and `g` at the same size: font metrics such as ascent and descent may stay the same, while the bounds around the drawn text change. “Measured width” is the distance from the text origin to where the next character would start; “Text bounds” is the enclosing rectangle of the actual text.

## Build

Use JDK 21 and the Android SDK Platform 37.2:

```sh
./gradlew :app:assembleDebug :app:lintDebug :app:bundleRelease
```

## Credits

The app was originally created for these Stack Overflow discussions:
- [Meaning of top, ascent, baseline, descent, bottom and leading](https://stackoverflow.com/questions/27631736/meaning-of-top-ascent-baseline-descent-bottom-and-leading-in-androids-font)
- [Font metrics example](https://stackoverflow.com/a/42091739/)

Noto Sans, Noto Serif, and Noto Sans Mono come from the [Noto project](https://github.com/notofonts/noto-fonts/tree/ffebf8c1ee449e544955a7e813c54f9b73848eac/hinted/ttf) and are distributed under the [SIL Open Font License 1.1](shared-fonts/src/main/assets/licenses/noto-ofl.txt).

## Compose demo

Run the `composeApp` configuration in Android Studio, or use `./gradlew :composeApp:assembleDebug`. It installs separately from the original View app. The View version takes raw px; Compose takes sp and reports its measured results in px. The Compose demo requires Android 7.0 (API 24) or newer.

The Compose demo separates the text layout and line boxes from the baselines and visible glyph bounds. Change the font, font size, and line height, then toggle font padding and outer line-height trimming to see which measurements change. See [Compose paragraph styling](https://developer.android.com/develop/ui/compose/text/style-paragraph#adjust-line-height-and-padding).
