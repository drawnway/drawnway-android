# Contributing to Drawnway

Thanks for helping. Drawnway is a small project, so a short issue before a large change saves
everyone time. Small fixes can go straight to a pull request.

## Where to start

- Issues labeled `good first issue` or `help wanted`.
- For anything beyond a small fix, open an issue first and agree on the approach.

Bugs that also happen in stock OsmAnd and have nothing to do with Drawnway's changes belong
upstream at [osmandapp/OsmAnd](https://github.com/osmandapp/OsmAnd/issues). If you fix one here,
consider sending the fix upstream too.

## Set up

1. Install JDK 25 and the Android SDK (platform 36, build-tools 36). The Gradle wrapper fetches
   Gradle 9.9.4; you do not need a local Gradle.
2. Clone this repo as `android/` and [OsmAnd-resources](https://github.com/osmandapp/OsmAnd-resources)
   as `resources/` in the same parent folder. The build reads `../../resources` relative to
   `android/OsmAnd`.
3. Create `android/local.properties` with `sdk.dir=<path to your SDK>`.
4. Keep `ANDROID_NDK` unset. If it is set, the build tries to compile the native core from other
   repos.
5. Build: `./gradlew assembleAndroidFullLegacyArm64Debug`

## Test

- Pure Java tests: `./gradlew :OsmAnd-java:test`. CI also sets `OSMAND_SEARCH_COMPAT=1` to run
  the search compatibility tests against real maps.
- One test class: `./gradlew :OsmAnd-java:test --tests 'net.osmand.router.ApproximationTest'`
- Shared Kotlin tests: `./gradlew :OsmAnd-shared:jvmTest`
- Instrumented tests (device or emulator running): `./gradlew :OsmAnd:connectedDebugAndroidTest`

Route behavior is tested on the Android emulator: load a GPX in Extended controls, Location,
Routes, and play it back while the app follows the track. For a route-following change, say in
the pull request which route you replayed and what you saw. Do not share routes that show your
home or other private places; trim them or use a public route.

## Rules for changes

- **Drawnway is its own project.** It started from OsmAnd's code and does not track it. Fixes
  from the original project are ported one by one when they help Drawnway. New code goes in
  `app.drawnway.*`.
- **Do not copy or edit OsmAnd's layouts and icons** (`OsmAnd/res`). They are CC-BY-NC-ND.
  Drawnway screens use their own resources.
- **Strings.** Every user-facing string goes in Android string resources, with English
  (`values/`) and Brazilian Portuguese (`values-pt-rBR/`) at least.
- **Code style.** Follow the style of the file you are in. Upstream conventions are in
  [AGENTS.md](AGENTS.md) and `OsmAnd/code-guidelines/README.md`. New Drawnway code is Kotlin.
- **Tests.** A bug fix comes with a test that fails before the fix, when the code can be tested
  without a device.

## Commits and pull requests

- Commits must be signed (SSH or GPG) and written in English.
- Pull request titles follow [Conventional Commits](https://www.conventionalcommits.org):
  `fix(navigation): keep the route index on a parallel street`. Pull requests are squash-merged,
  so the title is the commit on `main` and the line in the changelog. Use `feat`, `fix`, `perf`,
  `refactor`, `docs`, `test`, `build`, `ci`, `chore` or `revert`; a check enforces it.
- `CHANGELOG.md` and the release notes are generated from those titles by release-please. Don't
  edit the changelog by hand.
- A `perf:` pull request shows its numbers: before and after, measured the same way (for
  navigation, `tools/route-replay` on the same route and seed).
- One topic per pull request. Fill in the template, including how you verified the change.
- Keep your branch up to date by merging `main`. Do not force push a branch under review.

## AI-assisted contributions are welcome

Use whatever tools help you: Claude, Copilot, Codex, Cursor or anything else. You don't need to
disclose it. The same bar applies to every contribution:

- You understand every line you submit and can explain why it is correct.
- You built it and tested it yourself, on the emulator or a device when the change needs one.
- You read and edited the pull request description before posting it. It describes what you did,
  not what a tool guessed.
- Answers to review comments come from you. "The AI wrote it" is not an answer to "why is this
  right?".
- No co-author trailers for tools in commits.

Pull requests that clearly were not built or read by their author are closed without review.

## License

By contributing, you agree that your contribution is licensed under GPL-3.0, the license of this
project. See the License section of the [README](README.md).
