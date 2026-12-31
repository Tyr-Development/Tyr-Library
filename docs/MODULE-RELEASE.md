# Module release operations

[Agent release console](https://github.com/Tyr-Development/Tyr-Library/issues/10) (local issue 10, native issue ID 6732426093). This is the one canonical local operating procedure. Shared contract: [module dispatch](https://github.com/Tyr-Development/Tyr-Development-Standards/blob/main/docs/module-dispatch.md) and [module releases](https://github.com/Tyr-Development/Tyr-Development-Standards/blob/main/docs/module-releases.md).

When the owner asks to prepare/stage a release, the responsible agent performs the engineering mechanics: resolve current main and the actual committed literal `version` in `build.gradle` (Library does not currently declare `mod_version` in `gradle.properties`), the newest exact-main push or trusted workflow-dispatch run (require success; never fall back from a newer failure) of `module-ci.yml`, standing distribution clearance and actual rights delta, release enablement, main-only `tyr-release`, immutable releases and unused version. Existing approved distribution scope carries forward; unresolved new rights require owner decision. Do not ask the owner to relay CI or click Actions when the console is available.

Post one authenticated owner-context comment to this console:

```text
/tyr stage <40-hex-main-SHA> <version> <main-CI-run-ID>
```

The documented bridge verifies the actual issue/owner/comment, exact source and CI, unique request receipt and downstream run; the ordinary stage command can build a draft only, never publish. An explicit owner stage request is required; installing this infrastructure is not an unsolicited release request. `/tyr check <SHA> <version> <run-ID>` supplies read-only diagnosis when useful. Do not replay uncertain writes or rerun a stage job: reconcile the actual matching run, version and receipt first. Direct owner UI/gh dispatch is fallback, not the normal agent route.

Follow the exact downstream `Tyr release stage <SHA> <comment-ID>` run through completion. Independently verify the draft/tag/source/tree, JAR, `release-manifest.json`, `SHA256SUMS` and actual asset digests; give the owner the draft URL and single Publish action. Ordinary stage publication remains manual. Verify the published immutable versioned artifact before any consumer dependency handoff. No automatic version bump or gameplay/pack build.

## One authorization for a Library development prerelease

The reviewed #63 paired callers explicitly opt into `library-plain-prerelease`, exact `Tyr-Development/Tyr-Library` repository ID 1479768009 and [reviewed v0.4.0 baseline](https://github.com/Tyr-Development/Tyr-Library/issues/53#issuecomment-8232439909) `52fdc3bce9d9203885d772cfc6ed9c967291cfec` under standing [rights clearance #11](https://github.com/Tyr-Development/Tyr-Library/issues/11). Actual version remains the committed plain SemVer in `build.gradle`, not a `-dev` suffix. After explicit owner approval of an exact development release, rights-delta review and successful exact latest main CI, use the same one-use 30-minute grant as #63:

```text
/tyr publish-dev <40-hex-main-SHA> <X.Y.Z> <main-CI-run-ID> <attempt> rights-unchanged
```

This never accepts a stable publication: the draft and immutable public release are verified GitHub prereleases and latest promotion is disabled. Grants are exact, live and revocable; no publication from ordinary stage, direct dispatch, push or recurring task. Observe same-run public-download verification and reconcile uncertain writes read-only, never replay. A prospective unused plain version read-only check after protected adoption verifies the typed lane and transport, not the actual compiled version or grant. No settings, rights, version or publication change follows from adoption.

Module CI source/evidence pin `d2c0c3bf339dc53b7a30ef6e0a99a45ca74f795c`; shared release and bridge wrapper pin `bb84fb9c266adcbcf806027a52391615fd329341` (trusted inner verifier `43eb8719a7a3addacd8dbbed0631bed6c04f83da`). The full-lane verifier requires every full CI step to succeed, permits only the intentional Markdown-only receipt step to be skipped, and rejects lightweight evidence. Module CI remains at its existing reviewed pin. Preserve native mod ID, Gradle version, exact product dependency locks and required contexts. The caller grants only job-local bridge actions/contents write and issues read; default token remains read-only. No PAT or cross-repository secret. Settings readbacks belong in [repository settings](repository-settings.md). Release source changes do not authorize runtime acceptance or destructive ref cleanup.

Current Library `0.4.0` is already published. A new owner release request delegates preparation of the next approved version/changelog through a reviewed PR and fresh exact-main CI before the console command. Do not stage a different version against unchanged source or reuse the published tag. Use complete explicit console fields; the optional blank UI selector expects literal Gradle properties and is not the Library route. Central [current release operations](https://github.com/Tyr-Development/Tyr-Development-Standards/blob/main/docs/module-releases.md) govern version preparation and public verification. No release is requested by this documentation update.
