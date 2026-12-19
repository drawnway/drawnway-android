# Drawnway technical backlog

The work to do before Drawnway's own features: modernize the fork, fix the navigation path and
open the project to contributors. Built on 2026-12-19 from a read-only audit of OsmAnd
`41657b0a7c` and a triage of the open upstream issues.

**How to read it.** Every item has an ID, a priority, an effort, the evidence and a check that
says when it is done.

- **Priority:** P0 blocks other work, P1 is next, P2 is later.
- **Effort:** S is about a day, M a few days, L a week or more.
- **Evidence:** paths are relative to the repo root. File and line numbers refer to `41657b0a7c`,
  so they move as the code changes.

Pick an item, say so in an issue, and follow [CONTRIBUTING.md](CONTRIBUTING.md). `S` items are
good first contributions.

## Order of work

1. `NAV-00` baseline measurements, so every later fix has a number.
2. `NAV-01`, `NAV-02` and `UP-01`: the route-following bugs that break Drawnway's core promise.
3. `TC-01` to `TC-04`: toolchain to Gradle 9, AGP 9 and JDK 25, with pinned downloads.
4. `CI-01`: build and tests on every pull request, so the rest can be merged safely.
5. `HF-01` and `HF-02`: rename modules and packages to Drawnway (hard fork), once CI-01 can
   prove nothing broke.
6. Everything else by priority.

---

## A. Toolchain and Java 25 (`TC`)

Today: Gradle 8.11.1, AGP 8.10.1, Kotlin 2.1.20, compileSdk and targetSdk 36, minSdk 24, Java 17
source and target in every module. The debug build works with JDK 17.

**Java 25 on Android.** JDK 25 can run Gradle and compile the code. On the device, what matters
is what D8/R8 can desugar and what ART provides. JDK 25 *language* features compile down to
older bytecode only when AGP supports that level. JDK *library* APIs such as virtual threads,
`ScopedValue` and stream gatherers do **not** exist on Android. Plan the language level per
module:
- The app and anything dexed: highest level AGP supports.
- Pure JVM tools and tests: 25.

| ID | Pri | Effort | Item | Evidence | Done when |
|---|---|---|---|---|---|
| TC-01 | P0 | L | Upgrade Gradle 8.11.1 to 9.x so the daemon runs on JDK 25. Add `distributionSha256Sum` to the wrapper | `gradle/wrapper/gradle-wrapper.properties:3` | `./gradlew --version` runs on JDK 25 and the wrapper checksum is verified |
| TC-02 | P0 | M | Upgrade AGP 8.10.1 to 9.x. Remove the APIs AGP 9 drops: `applicationVariants` and `javaCompileProvider`, `kotlinOptions`, `lintOptions`, `android.enableJetifier`, and the `kotlin-android` plugin (AGP 9 has built-in Kotlin) | `build.gradle:14`, `OsmAnd/build.gradle:5,48,61,175,212,215`, `OsmAnd/build-common.gradle:19`, `gradle.properties:23` | `assembleAndroidFullLegacyArm64Debug` passes on AGP 9 with no deprecation warnings from our scripts |
| TC-03 | P0 | M | Upgrade Kotlin 2.1.20 and the Compose compiler plugin to the version AGP 9 and JDK 25 need | `build.gradle:15-17` | The build passes, Compose screens render |
| TC-04 | P0 | S | Pin the native core (`master-snapshot` today) to a fixed version, and add SHA-256 checks to every build-time download (core, world basemap, regions) | `OsmAnd/build.gradle:283-298`, `OsmAnd-java/build.gradle:45-49,132`, `OsmAnd/build-common.gradle:227-241` | Two clean builds download byte-identical files, and a tampered file fails the build |
| TC-05 | P1 | S | Gradle dependency verification (`gradle/verification-metadata.xml`) | No file today | The build fails on an unexpected artifact hash |
| TC-06 | P1 | S | Commit `org.gradle.jvmargs` instead of patching it in CI. Move the signing key path off `/var/lib/jenkins` into an environment variable | `gradle.properties:8-9`, `OsmAnd/build.gradle:35`, `.github/workflows/build-debug-apk.yml` | A fresh clone builds with no flags, and release signing reads from the env |
| TC-07 | P1 | S | Remove dead build code: the unused SQLDelight classpath, the unreferenced `OsmAnd-shared/jvm.build.gradle*`, the duplicate coroutines dependency, and the two kxml2 versions (2.3.0 vs 2.1.8) | `build.gradle:19`, `OsmAnd-shared/jvm.build.gradle.kts`, `OsmAnd-shared/build.gradle.kts:85-89`, `OsmAnd/build.gradle:264`, `OsmAnd-java/build.gradle:169` | The build passes, and `dependencies` shows a single kxml2 |
| TC-08 | P1 | M | Audit and upgrade the old risky dependencies: bouncycastle 1.56, commons-compress 1.17, commons-codec 1.11, rhino 1.7.9 (voice scripts), Picasso 2.8 | `OsmAnd/build-common.gradle:440,441,449,456,475` | No known CVE in the dependency report, and voice prompts still work |
| TC-09 | P2 | M | Raise the Java language level: the app to the highest level AGP 9 supports, Drawnway modules to the same, JVM-only tests to 25. Keep `OsmAnd-java` bytecode dexable | `OsmAnd/build.gradle:43-49`, `OsmAnd-java/build.gradle:10-11`, `OsmAnd-shared/build.gradle.kts:18,26,129` | The build and tests pass, and the APK runs on minSdk 24 |
| TC-10 | P2 | M | Turn on configuration cache, build cache and parallel builds. First remove the build logic that reads `gradle.startParameter.taskRequests` | `OsmAnd/build.gradle:169,222`, `OsmAnd/build-common.gradle:347`, `gradle.properties:28` | A second build reuses the configuration cache, and build time is recorded before and after |
| TC-11 | P2 | M | Move build scripts from Groovy to Kotlin DSL as they are touched, starting with Drawnway's own modules | All modules except `OsmAnd-shared` and `ui-test-app` | New modules use `.gradle.kts` |
| TC-12 | P2 | M | Move `OsmAnd-java` tests from JUnit 4.12 to JUnit 5 (vintage engine first) | `OsmAnd-java/build.gradle:155` | `:OsmAnd-java:test` runs on the JUnit Platform |
| TC-13 | P2 | S | Read the original project's build modernization work for ideas before TC-01: issue osmandapp/OsmAnd#25733, PRs #25708 and #25735 | GitHub | Useful changes ported into TC items |

## B. Code quality from the Java rules (`CQ`)

Counts are grep counts over `OsmAnd/src` and `OsmAnd-java`. Fix upstream code where Drawnway's
paths run through it first. Repo-wide cleanups are fine after `HF-02`, the package rename, so the
two don't conflict.

| ID | Pri | Effort | Item | Evidence | Done when |
|---|---|---|---|---|---|
| CQ-01 | P1 | M | Turn Android lint into a gate. Generate a baseline, then fail on new issues in Drawnway code | `OsmAnd/build-common.gradle:20` and `OsmAnd-api/build.gradle:17` (`abortOnError false`), no baseline | `lint` fails a PR that adds a new issue |
| CQ-02 | P1 | S | Formatter for Drawnway's own modules only: ktfmt or ktlint for Kotlin, spotless for Java | None today | `spotlessCheck` runs in CI on Drawnway modules |
| CQ-03 | P1 | L | Replace `AsyncTask` on the navigation, routing and GPX import paths with executors or coroutines | 210 files, example `OsmAnd/src/net/osmand/aidl/OsmandAidlApi.java:1356` | No `AsyncTask` on the paths listed in section C |
| CQ-04 | P1 | S | Replace `new Handler()` with no Looper | 19 places, example `OsmAnd/src/net/osmand/plus/OsmandApplication.java:281` | Zero matches |
| CQ-05 | P1 | S | Remove `System.gc()` calls | 5 places | Zero matches |
| CQ-06 | P1 | S | Fix the empty catch blocks | `OsmAnd/src/net/osmand/plus/plugins/aistracker/AisObjectMenuController.java:157,162` | Each catch logs or handles the error |
| CQ-07 | P2 | M | Narrow broad `catch (Exception)` and `catch (Throwable)` on Drawnway's paths, and keep the cause when wrapping | 503 matches | None left on the paths in section C |
| CQ-08 | P2 | M | Replace `printStackTrace` and `System.out` and `System.err` with `PlatformUtil.getLog` | 60 and 819 matches | None in the app module on Drawnway's paths |
| CQ-09 | P2 | S | Replace `LinkedList` with `ArrayList` or `ArrayDeque`. Use placeholders in log calls instead of concatenation | 109 and 288 matches | Done on touched files |
| CQ-10 | P2 | M | Bounded, named executors instead of `Executors.new*` and raw `new Thread`. Remove `Thread.sleep` polling | 23, 14 and 27 matches | Done on Drawnway's paths |
| CQ-11 | P2 | S | Kotlin `!!` on Drawnway's paths | 74 in `OsmAnd` | None in Drawnway modules |
| CQ-12 | P2 | M | Move to the Activity Result and permission APIs instead of `startActivityForResult` and `onRequestPermissionsResult` | 49 and 13 matches | Done for the screens Drawnway uses |
| CQ-13 | P2 | L | Split the god classes only where Drawnway changes them: `OsmandSettings` (3782 lines), `OsmandAidlApi` (3558), `QuickSearchDialogFragment` (3528) | `OsmAnd/src/net/osmand/plus/settings/backend/OsmandSettings.java` | New Drawnway settings live in Drawnway's own class |
| CQ-14 | P2 | S | Fix the stale Kotlin version in AGENTS.md (says 2.1.10, the build uses 2.1.20), or drop the file in HF-07 | `AGENTS.md:67` | Fixed or removed |

## C. Navigation path: correctness and performance (`NAV`, `PERF`)

This is the core of Drawnway. Every performance item starts from a measurement, not a guess.

| ID | Pri | Effort | Item | Evidence | Done when |
|---|---|---|---|---|---|
| NAV-00 | P0 | M | **Baseline.** Replay the five test routes on the emulator (700 to 800 points, about 15 km each). Record CPU, wakeups, frame time (Perfetto), allocations per GPS fix, and every off-route and recalculation event. Keep the script and results | None today | A repeatable script and a results table in `docs/` |
| NAV-01 | P0 | S | Wrong-direction recalculation still fires when `DISABLE_OFFROUTE_RECALC` is on. In GPX-follow mode, neither the off-route nor the wrong-direction path may recalculate | `OsmAnd/src/net/osmand/plus/routing/RoutingHelper.java:492` vs `:502`, `DISABLE_WRONG_DIRECTION_RECALC` default false at `OsmandSettings.java:1487` | A route replayed with GPS jitter at turns has zero recalculations |
| NAV-02 | P0 | M | The off-route threshold is 60 m plus 2 times the GPS accuracy, so it changes from fix to fix. In GPX-follow mode use a fixed deviation with hysteresis (separate enter and leave distances) | `RoutingHelper.java:55,56,775-795`, `RouteCalculationResult.java:137` | No off-route flapping on the five routes, and the threshold is a setting |
| NAV-03 | P1 | M | The forward lookahead scans 8 to 15 points, about 300 m with our point density, so it can snap to a parallel street ahead and skip a turn. Bound the window by distance along the route and require a margin over the current segment | `RoutingHelperUtils.java:186-200`, `RoutingHelper.java:708-745` | A unit test with a parallel street keeps the right segment |
| NAV-04 | P1 | L | Return to the line instead of rerouting: when off-route, guide to the nearest reachable point ahead on the drawn line | Upstream #17392, #14351 | The driver is led back to the line, not to the destination |
| PERF-01 | P1 | M | The whole routing pipeline runs on the main thread for each GPS fix: deviation check, direction scan, voice, track saving, listeners. Move the geometry to one background executor and post only the result | `OsmAnd/src/net/osmand/plus/OsmAndLocationProvider.java:213-226,554-559,653,760-787`, `GmsLocationServiceHelper.java:84` | Main-thread time per fix drops in the NAV-00 numbers |
| PERF-02 | P1 | S | Location requests run at 100 ms and high accuracy whenever the map is open, with an extra network listener. Use about 1 s during GPX follow and a slower rate when not navigating | `GmsLocationServiceHelper.java:51-55`, `AndroidApiLocationServiceHelper.java:61`, `MapActivity.java:810,1249` | Battery and wakeups drop in NAV-00, and prompt timing is unchanged |
| PERF-03 | P1 | S | Allocations per fix: a new `NextDirectionInfo` on every `updateStatus`, a copy of the directions list on every call, and cloned compass arrays | `VoiceRouter.java:423,464`, `RoutingHelper.java:923-925`, `OsmAndLocationProvider.java:414-427` | Allocation rate per fix drops in NAV-00 |
| PERF-04 | P2 | S | `List.contains` inside a loop when trimming the GPX tail. Use a set | `GPXRouteParams.java:306-313` | A unit test on an 800-point track |
| PERF-05 | P2 | S | The GPX is parsed and prepared synchronously when navigation starts. Do it in the background | `MapActions.java:89-121`, `GPXRouteParams.java:97-147,348-351` | No main-thread GPX work in a startup trace |
| PERF-06 | P2 | M | Profile cold start (`OsmandApplication`, `AppInitializer`) and the redraw rate of the legacy renderer during navigation | Not audited yet | Results recorded and follow-up items added here |
| PERF-07 | P2 | L | Battery and heat over long drives (upstream #9928, #20188). Compare against the NAV-00 baseline after PERF-01 and PERF-02 | Upstream issues | A one-hour replay with numbers |
| PERF-08 | P2 | L | Rendering and memory on modern devices: slow rendering on Pixel 8 (#19511), Scudo OOM crash (#20141) | Upstream issues | Reproduced or ruled out on the emulator |
| PERF-09 | P1 | S | GPS restarts when the screen rotates or day/night mode changes (#21772) | Upstream issue | Rotation during replay keeps the same location session |

## D. Upstream issues to fix here (`UP`)

All were open on 2026-12-19. Check each one again before starting: the upstream may have fixed it
since. Send generic fixes upstream too.

| ID | Pri | Effort | Upstream | Topic | Why it matters here |
|---|---|---|---|---|---|
| UP-01 | P0 | S | [#15013](https://github.com/osmandapp/OsmAnd/issues/15013), [#27061](https://github.com/osmandapp/OsmAnd/issues/27061) | Track that crosses itself or loops: recalculation near the end skips the rest | Cherry-pick open PR [#27266](https://github.com/osmandapp/OsmAnd/pull/27266) and test it on our routes |
| UP-02 | P1 | M | [#17498](https://github.com/osmandapp/OsmAnd/issues/17498), [#5508](https://github.com/osmandapp/OsmAnd/issues/5508), [#4928](https://github.com/osmandapp/OsmAnd/issues/4928) | Start point ignored, recalculation while driving | Navigation must start on the line |
| UP-03 | P1 | M | [#16322](https://github.com/osmandapp/OsmAnd/issues/16322), [#15195](https://github.com/osmandapp/OsmAnd/issues/15195), [#27561](https://github.com/osmandapp/OsmAnd/issues/27561), [#21245](https://github.com/osmandapp/OsmAnd/issues/21245) | Unneeded, wrong or confusing turn prompts | Prompts inferred from a dense drawn line are the main quality risk |
| UP-04 | P1 | M | [#26847](https://github.com/osmandapp/OsmAnd/issues/26847), [#27123](https://github.com/osmandapp/OsmAnd/issues/27123) | Voice goes silent, audio focus lost after Bluetooth changes | Silent guidance is a failure |
| UP-05 | P2 | M | [#16204](https://github.com/osmandapp/OsmAnd/issues/16204), [#17828](https://github.com/osmandapp/OsmAnd/issues/17828) | Voice too quiet over Bluetooth | Most car setups use Bluetooth |
| UP-06 | P1 | M | [#27551](https://github.com/osmandapp/OsmAnd/issues/27551) | Position jumps up to 130 m with fused location | Causes false off-route events |
| UP-07 | P1 | M | [#5879](https://github.com/osmandapp/OsmAnd/issues/5879), [#19728](https://github.com/osmandapp/OsmAnd/issues/19728) | Navigation in tunnels and after GPS loss | Common on urban routes |
| UP-08 | P1 | S | [#27527](https://github.com/osmandapp/OsmAnd/issues/27527) | Shared GPX cut at 32 KB | Small, clear bug: good first fix |
| UP-09 | P1 | M | [#18209](https://github.com/osmandapp/OsmAnd/issues/18209), [#22900](https://github.com/osmandapp/OsmAnd/issues/22900) | Importing and saving GPX routes | The import flow is Drawnway's entry point |
| UP-10 | P2 | L | [#21826](https://github.com/osmandapp/OsmAnd/issues/21826) | KML import with styles | My Maps exports KML |
| UP-11 | P2 | L | [#7045](https://github.com/osmandapp/OsmAnd/issues/7045) | Storage Access Framework for map storage | Scoped storage on recent Android |

Open upstream PRs to watch or cherry-pick:
- [#27615](https://github.com/osmandapp/OsmAnd/pull/27615) recalculation crash at the last
  point of a road.
- [#27555](https://github.com/osmandapp/OsmAnd/pull/27555) `GeneralRouter` thread safety.
- [#27634](https://github.com/osmandapp/OsmAnd/pull/27634) simpler join-segment check in
  recalculation.
- [#26937](https://github.com/osmandapp/OsmAnd/pull/26937) routing memory limit setting.

## E. CI and validators (`CI`)

| ID | Pri | Effort | Item | Done when |
|---|---|---|---|---|
| CI-01 | P0 | M | `build.yml` on every PR and on `main`: assemble `androidFullLegacyArm64Debug`, `:OsmAnd-java:test`, `:OsmAnd-shared:jvmTest`, lint. Use the Gradle cache and least-privilege token permissions. JDK 17 now, 25 after TC-01 | Required status check on `main` |
| CI-02 | P1 | S | Keep upstream's `gradle-wrapper-validation.yml` and `depsreview.yaml`. Disable or rewrite `build-debug-apk.yml`, which checks out six OsmAnd repos | Only Drawnway workflows run |
| CI-03 | P1 | S | PR hygiene workflow: signed commits, Conventional Commits title, required template sections | A PR missing any of these fails |
| CI-04 | P1 | S | Pin every Action by commit SHA. Run `zizmor` on workflow changes | `zizmor` passes |
| CI-05 | P2 | S | OpenSSF Scorecard workflow with a README badge | Score published |
| CI-06 | P2 | S | Apply to Greptile's open source program once the repo has 50 stars. Compare it with CodeRabbit for a month and keep one | Decision recorded here |
| CI-07 | P2 | M | Release pipeline: signed release APK, checksums and GitHub Releases. Then F-Droid | A tagged release with a signed APK |

## F. Community (`COM`)

| ID | Pri | Effort | Item | Done when |
|---|---|---|---|---|
| COM-01 | P1 | S | Labels: `good first issue`, `help wanted`, `upstream`, `performance`, `toolchain`, `route-following`, `triage` | Labels exist and the issue forms use them |
| COM-02 | P1 | S | Open GitHub issues for the `S` items in this file and mark them `good first issue` | At least five open |
| COM-03 | P2 | S | Enable Discussions with Q&A and Ideas categories | Linked from the issue chooser |
| COM-05 | P1 | S | README badges for CI build, CodeQL and OpenSSF Scorecard, added only once those workflows exist (CI-01, CI-05). Today's badges are static: license, platform, minSdk, status, PRs welcome | Each badge reflects a real, passing check |
| COM-04 | P2 | S | Contributor docs in `docs/`: architecture of the navigation path (from section C), and how to replay a route on the emulator | Linked from CONTRIBUTING |

## G. Branding (`BR`)

Rebrand what users see. Names in the code are renamed in section H.

| ID | Pri | Effort | Item | Evidence | Done when |
|---|---|---|---|---|---|
| BR-01 | P1 | M | Drawnway flavor with its own `applicationId`, app name and launcher icon | `OsmAnd/build.gradle:122-147` | Drawnway installs next to stock OsmAnd |
| BR-02 | P1 | S | Keep developer features without the `~` in the app name: `isDeveloperBuild` and `isDeveloperVersion` depend on it, and without them the free 7-map download limit returns | `OsmAnd/src/net/osmand/plus/Version.java:171-177` | Unlimited map downloads in the Drawnway flavor |
| BR-03 | P1 | M | Override every user-facing "OsmAnd" string and notification channel name in Drawnway's own resources, in English and pt-BR, without editing upstream's files | `OsmAnd/res/values*/strings.xml` | A check fails if the release APK shows "OsmAnd" outside credits |
| BR-04 | P1 | S | About screen with OsmAnd and OpenStreetMap credit and the license table from the README | README License section | Credits visible in the app |
| BR-06 | P1 | S | App launcher icon from `docs/assets/logo-mark.svg` (adaptive icon: foreground route and arrow, background gradient, monochrome layer) in Drawnway's own resources | `docs/assets/` | Icon shows on the launcher in light and dark themes |
| BR-09 | P1 | M | Brand guide in `docs/design/`: color tokens for light and dark with WCAG AA contrast, open-licensed typography, icon and splash rules. Every Drawnway screen uses these tokens | `docs/assets/` | `docs/design/BRAND.md` merged and referenced by the Compose theme |
| BR-10 | P1 | M | Splash screen with the Android 12+ SplashScreen API (AndroidX `core-splashscreen` for minSdk 24): animated route drawing into the arrow, under 1 s, light and dark backgrounds. Replaces the original's launch screen | Original launch theme in `OsmAnd/res` | Cold start shows the Drawnway splash on API 24 and 31+, with no original artwork |
| BR-11 | P1 | M | Drawnway About screen in Compose: logo, version, license table, OsmAnd and OpenStreetMap credits, links to the repo, security policy and contributing guide | BR-04, README License section | Reachable from settings, and every credit link opens |
| BR-12 | P2 | M | Replace the remaining original visuals users see first: app bar logo, the first-run and onboarding screens, empty states, and notification small icon | `grep -ri osmand` in launch and onboarding resources | First-run flow shows only Drawnway visuals |
| BR-07 | P2 | M | Fork the resources repository as `drawnway/drawnway-resources`, pinned to the audited commit, so the build no longer clones the upstream one | `../resources`, CONTRIBUTING setup | Fresh setup needs only Drawnway repos |
| BR-08 | P2 | S | Keep the upstream name only where the license or credit needs it: LICENSE, the README License and Credits sections, the About screen. Docs, issue forms and app text say Drawnway | `grep -ri osmand` over docs | The grep lists only those places |
| BR-05 | P2 | S | Before any store release, ask OsmAnd in writing about publishing a fork, because their UI/UX license needs written permission for store publishing | `LICENSE:39-43` | Written answer on file |

## H. Hard fork: Drawnway names in the code (`HF`)

Drawnway is a hard fork: it does not track the original project, and fixes from there are ported
one by one (section D). Every name becomes Drawnway. The original copyright notices and the
LICENSE file stay, as GPL-3.0 requires.

**Constraint.** The prebuilt native core (`legacy` jar and `.so` files) looks up Java classes by
their full name through JNI, for example `net/osmand/NativeLibrary` and
`net/osmand/plus/render/NativeOsmandLibrary`. Renaming those packages breaks the native calls at
runtime. So the package rename depends on building the native core from source with the new
names (`HF-03`).

| ID | Pri | Effort | Item | Evidence | Done when |
|---|---|---|---|---|---|
| HF-01 | P1 | M | Rename Gradle modules and folders: `OsmAnd` to `drawnway-app`, `OsmAnd-java` to `drawnway-core`, `OsmAnd-shared` to `drawnway-shared`, `OsmAnd-api` to `drawnway-api`, plugins to `drawnway-plugin-*`. Drop the modules Drawnway doesn't ship (`OsmAnd-telegram`, `ui-test-app`, test apps) | `settings.gradle`, every `build.gradle` | Build and tests pass with the new names, and `settings.gradle` has no old name |
| HF-02 | P1 | L | Rename packages `net.osmand.*` to `app.drawnway.*`, with an automated refactor in one PR and no other change. Keep the JNI-bound classes on their old names until HF-03 | 3482 Java and 1308 Kotlin files | Build, unit tests and the five route replays pass, and the old package only remains in the JNI-bound classes |
| HF-03 | P2 | L | Build the native core from source as `drawnway-core-native`, with JNI names updated and a pinned toolchain. Then finish the rename of the JNI-bound classes | `OsmAnd-java/src/main/java/net/osmand/NativeLibrary.java`, `OsmAnd/src/net/osmand/plus/render/NativeOsmandLibrary.java`, `NativeCrashHandler.java` | No `net.osmand` left in the code, and the map renders |
| HF-04 | P1 | S | Rename the AIDL and external API (`net.osmand.aidl`) or remove it. Drawnway doesn't need to stay compatible with apps built for the original | `OsmAnd-api/`, `OsmAnd/src/net/osmand/aidl/` | No exported service under the old name |
| HF-05 | P1 | M | Remove the original project's services: crash reports, analytics, purchases, cloud backup and their endpoints | `grep -r osmand.net` | No network call to the original project's servers except map downloads, until BR-07 |
| HF-06 | P2 | M | Replace the original's settings keys, file names and folder names on the device (`osmand` storage dir) with Drawnway names | `OsmandSettings`, storage paths | A fresh install creates only Drawnway-named files |
| HF-07 | P2 | S | Replace upstream's `AGENTS.md` and code guidelines with Drawnway's, once the rename is done | `AGENTS.md`, `OsmAnd/code-guidelines/` | Contributor docs say only Drawnway |

