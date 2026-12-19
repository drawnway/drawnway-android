## What and why

<!-- What does this change do, and why is it needed? -->

Closes #

## How it was verified

<!-- Show evidence, not just "tested". Pick what applies. -->

- Build: `./gradlew assembleAndroidFullLegacyArm64Debug`
- Tests run:
- UI change: screenshots or a short recording, light and dark
- Route behavior: which route was replayed on the emulator or driven, and what happened
- Performance (`perf:`): before and after numbers, same route, seed and device

## Checklist

- [ ] Title follows Conventional Commits, for example `fix(navigation): ...`
- [ ] Commits are signed
- [ ] No OsmAnd layouts or icons copied or edited (`OsmAnd/res` is CC-BY-NC-ND)
- [ ] New user-facing strings are in `values/` and `values-pt-rBR/`
- [ ] No personal data: home or private locations, real route files, keys
- [ ] I built and tested this myself and can explain every line
