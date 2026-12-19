> [!IMPORTANT]
> **This repository is archived.** It holds the first Drawnway app, a hard fork of OsmAnd, and is
> kept read-only for reference. Drawnway is being rebuilt as a new app with its own Rust
> navigation core in [drawnway/drawnway](https://github.com/drawnway/drawnway). No fixes or
> releases will be made here.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/logo-dark.svg">
    <img src="docs/assets/logo.svg" alt="Drawnway" width="420">
  </picture>
</p>

<p align="center">
  <strong>Turn-by-turn navigation that follows the exact route you drew.</strong>
</p>

<p align="center">
  <a href="https://github.com/drawnway/drawnway-android/actions/workflows/build.yml"><img alt="Build" src="https://github.com/drawnway/drawnway-android/actions/workflows/build.yml/badge.svg?branch=main"></a>
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue"></a>
  <img alt="Platform: Android" src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white">
  <img alt="Min SDK 24" src="https://img.shields.io/badge/minSdk-24-3DDC84">
  <img alt="Kotlin and Java" src="https://img.shields.io/badge/Kotlin%20%7C%20Java-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Built with JDK 25" src="https://img.shields.io/badge/JDK-25-E76F00?logo=openjdk&logoColor=white">
  <img alt="Status: early development" src="https://img.shields.io/badge/status-early%20development-orange">
  <a href="CONTRIBUTING.md"><img alt="PRs welcome" src="https://img.shields.io/badge/PRs-welcome-brightgreen"></a>
  <a href="CONTRIBUTING.md#ai-assisted-contributions-are-welcome"><img alt="AI-assisted contributions welcome" src="https://img.shields.io/badge/AI--assisted%20PRs-welcome-8A2BE2"></a>
</p>

No rerouting through side streets the app thinks are faster: the line you drew is the route.

## Status

Early work, no public release yet. Done so far:

- When you follow a GPX track, the app no longer reroutes you onto other streets. Off route
  means more than 50 m from the line, and back on route means within 30 m.
- Thread-safety fixes in voice prompts, waypoint updates and route calculation.
- Toolchain: Gradle 9, AGP 9, JDK 25 for the build, current libraries with known vulnerabilities
  removed or upgraded.
- CI builds and tests every pull request; release notes are generated from merged pull requests
  ([releases](https://github.com/drawnway/drawnway-android/releases)).

Open work is tracked in [issues](https://github.com/drawnway/drawnway-android/issues).

What Drawnway will do:

- Import a route drawn in Google My Maps (KML) or any GPX track.
- Navigate it with voice, following the drawn line exactly.
- Guide you back to the line when you leave it, instead of computing a new route.
- Keep a short library of saved routes you can start in one tap.

Free and open source. No ads, no tracking, no paid tier.

## Build

Requirements: JDK 25, Android SDK with platform 36, and
[OsmAnd-resources](https://github.com/osmandapp/OsmAnd-resources) cloned next to this repo:

```
workspace/
├── android/     # this repo
└── resources/   # OsmAnd-resources
```

From `android/`, with `local.properties` pointing at your SDK (`sdk.dir=...`) and `ANDROID_NDK`
unset:

```
./gradlew assembleAndroidFullLegacyArm64Debug
```

The Gradle wrapper (9.9.4, checksum pinned) downloads Gradle itself, and `gradle.properties` sets
the JVM options. The `legacy` core is a prebuilt jar, so no C++ toolchain is needed. See
[CONTRIBUTING.md](CONTRIBUTING.md) for tests and the emulator setup.

## Contributing

Contributions are welcome, including AI-assisted ones. Start with
[CONTRIBUTING.md](CONTRIBUTING.md). Report security issues privately, as described in
[SECURITY.md](SECURITY.md).

## License

Drawnway inherits OsmAnd's licensing. The full terms are in [LICENSE](LICENSE).

| What | License |
|---|---|
| Source code (this repo and Drawnway's own modules) | [GPL-3.0](https://www.gnu.org/licenses/gpl-3.0.html) |
| OsmAnd UI/UX work in `OsmAnd/res` (layouts, icons) | [CC-BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/), with store publishing only by written permission from OsmAnd |
| OsmAnd's generated voice files | Proprietary, not used: Drawnway speaks through the system text-to-speech |
| Fonts from OsmAnd-resources | Apache-2.0 (Google Fonts) |
| Map data | © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), ODbL |

Drawnway's own screens use their own resources, not copies or edits of OsmAnd's layouts and
icons. "OsmAnd" and its logo are trademarks of their owners and are used here only to credit the
upstream project.

## Credits

Drawnway is a fork of [OsmAnd](https://github.com/osmandapp/OsmAnd) and is built on the work of
its team and contributors, and on map data from [OpenStreetMap](https://www.openstreetmap.org).
