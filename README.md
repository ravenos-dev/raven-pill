# raven-pill

Part of [Raven OS](https://github.com/ravenos-dev). Optical padding for fully rounded pills in Jetpack Compose: buttons,
chips and text fields whose round ends no longer steal room from the text or push icons off-centre. Technique from
Ariakit's pill-button reel.

| | |
|---|---|
| **Language** | Kotlin, Jetpack Compose, Material 3 |
| **Module** | `pill` (coordinates `dev.ravenos.pill:pill`), minSdk 26 |
| **Status** | 0.1.0 |

## The rule

A pill of height `h` has a real corner radius `r = h / 2` (never a CSS-style `999`).

- **Text at an end** gets `padding + r * (1 - π/4)`. The curve cuts both corners of that end; each loses
  `r² - πr²/4`, and spreading the two over the end's height `2r` gives `r(1 - π/4)`. A 32 dp pill (r = 16) adds
  about 3.4 dp, or its 16 dp of padding reads as 12.
- **An icon at an end** sits concentric with the round end: `(h - iconSize) / 2` from the edge, the same as above and
  below it. That is usually less than the padding, so the icon is pulled into it (a negative inset).
- **Each part owns its edge room**, applied to the first and last child. Icon at the start, at the end, at both ends,
  or alone (then the pill is a plain circle with the icon centred) all come out right, and the insets stay right when
  the height or padding changes because they are derived.

`PillMath` holds the formulas (pure Kotlin, unit-tested); `PillDefaults` has the Dp forms.

## API

```kotlin
// Material 3 Button / OutlinedButton / TextButton with optical padding. Mark icons with pillIcon().
PillButton(onClick = review) {
    Icon(Icons.Filled.Check, null, Modifier.size(ButtonDefaults.IconSize).pillIcon())
    Text("Review")
}
PillTextButton(onClick = cancel) { Text("Cancel") }

// Material 3 AssistChip, fully rounded.
PillChip(onClick = {}, label = { Text("Tailnet") }, leadingIcon = { Icon(icon, null, Modifier.size(18.dp)) })

// Single-line Material 3 text field as a pill (BasicTextField + TextFieldDefaults.DecorationBox).
PillTextField(value, onValueChange, placeholder = { Text("Ask Raven") }, trailingIcon = { SendButton() })
// Password or error pills: visualTransformation and isError work as on Material's TextField. Set the size with
// `height`, not Modifier.height: the radius, optical padding and icon positions are computed from it.
PillTextField(pin, onPin, visualTransformation = PasswordVisualTransformation(), isError = wrong, height = 48.dp)

// The layout itself, for any pill-shaped container.
Surface(shape = CircleShape) {
    PillContent(height = 32.dp, padding = 16.dp) { Icon(..., Modifier.pillIcon()); Text("Label") }
}

// For an icon in a slot Material lays out itself: make it concentric with the round end.
Modifier.pillEdgeIcon(pillHeight = 56.dp, side = PillSide.End, hostInset = 0.dp)
```

The wrappers keep everything of Material's components (colours, states, elevation, ripple, 48 dp touch target) and
replace only the horizontal content padding. Buttons start from Material's own padding (`ButtonDefaults`: 24 dp,
12 dp for text buttons) and keep its 58 dp minimum width except when icon-only. Right-to-left layouts mirror the ends.
Motion is untouched: anything inside (a morphing send button, a spinner) animates as before.

## Use it from an app

Add the repository as a git submodule pinned to a tag or commit, then include it:

```sh
git submodule add https://github.com/ravenos-dev/raven-pill libs/raven-pill
git submodule update --init --recursive
```

```kotlin
// settings.gradle.kts (recommended): the root sets group dev.ravenos.pill on subprojects.
includeBuild("libs/raven-pill")
// app/build.gradle.kts
implementation("dev.ravenos.pill:pill")
```

Or include the module directory under your own plugins (`pill/build.gradle.kts` applies `com.android.library`,
`org.jetbrains.kotlin.android` and `org.jetbrains.kotlin.plugin.compose` without versions):

```kotlin
include(":pill")
project(":pill").projectDir = file("libs/raven-pill/pill")
```

With `includeBuild`, the app must use the same AGP (8.11.1) and Kotlin (2.2.0) as this build: AGP refuses two versions
of itself in one composite build.

## Build and test

```sh
./gradlew :pill:build                                 # library, unit tests, lint
./gradlew -p sample assembleDebug                     # sample via includeBuild("..")
./gradlew -p sample -Ppill.include=true assembleDebug # sample via include() of pill/
```

Tests: `PillMathTest` checks the formulas (radius * (1 - π/4), icon-only circle, start/end/both). `PillRenderTest`
renders the components under Robolectric (native graphics, xxhdpi) and measures them: icons concentric with the round
end (equal space above, below and at the edge) and text insets equal to the formula, for `PillContent`, the buttons,
the chip and the text field, also right-to-left, a zero-width child (an empty icon slot) changing nothing, and the
text field's password transformation. Both unit-test variants run them (`ui-test-manifest` is a `testImplementation`).

The sample app shows each case twice, plain padding against optical padding, with the round-end circles drawn as
guides, plus the Material components next to their wrappers.

CI is in `.github/ci.yml.pending` until the token has the `workflow` scope.

## Support

| | |
|---|---|
| minSdk | 26 (sample app: 29) |
| ABIs | none (pure Kotlin) |
| Toolchain | JDK 17+, Android SDK (compileSdk 36) |
| Maven artifact | none: consume as a git submodule (below) |
| Status | pre-1.0, API may change |

## Install (git submodule + includeBuild)

There is no Maven publishing. Pin the library as a submodule:

```bash
git submodule add https://github.com/ravenos-dev/raven-pill libs/raven-pill
git submodule update --init --recursive
```

```kotlin
// settings.gradle.kts
includeBuild("libs/raven-pill")

// module build.gradle.kts
dependencies { implementation("dev.ravenos.pill:pill") }
```

The app must use the same AGP and Kotlin versions as this build (Gradle refuses two AGP versions in one composite).
Alternatively `include()` the module directory under your own plugins; its build script applies plugins without versions.


## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md). Licensed under Apache-2.0; see [LICENSE](LICENSE) and [NOTICE](NOTICE).

## License

Apache-2.0
