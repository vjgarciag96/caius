# Caius

A personal Android browser built on the system WebView, in Kotlin and Jetpack Compose.

## Commands

- Gate: `./gradlew build`. It assembles debug and release and runs unit tests, Android Lint and detekt (with Compose rules and ktlint_official formatting).
- Format: `./gradlew detekt --auto-correct`. Run it again until it stops changing files; it can take two or three passes.

## Rules

- Warnings are errors: compiler, Lint and detekt alike.
- No baselines, no `@Suppress`, no `@SuppressLint`. Fix the code instead. The one exception is the existing `@SuppressLint("SetJavaScriptEnabled")`.
- Delete dead code. detekt cannot see unused public code, so remove it by hand.
- Change a rule only in `config/detekt/detekt.yml` or the `lint {}` block in `app/build.gradle.kts`, with a one-line reason next to it.
- `config/detekt/detekt.yml` is the source of truth for style. `.editorconfig` only mirrors it for IDEs; keep the two in step.

## CI

`.github/workflows/ci.yml` runs exactly the gate, `./gradlew build`, on every push and pull request.

## Architecture

## Modules

## Testing
