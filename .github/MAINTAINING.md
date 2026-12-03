# Validation, releases, and Kotlin compatibility

For maintainers. Consumer guarantees belong in the
[compatibility reference](https://BuildMosaic.org/reference/compatibility/).

## Pull request validation

The README's **Tests** badge reports the latest pull-request validation run,
not a separate test run of `main`. **Validate Pull Request** is the required check
and runs for every PR to a configured development target. Code, build, workflow,
compatibility, and unknown-file changes run the complete root and example checks,
including coverage, ABI, compiler, and Gradle integration tests.

Only changes confined to the root README/changelog, Markdown under `docs/`,
`website/`, `assets/`, and `.github/images/` skip the product/example Gradle checks.
The website's Analysis configuration reference is an exception: a product test
checks it against the rule registry, so edits run the full checks.
Whitespace, compatibility facts, and benchmark harness tests still run. Website
validation and deployment retain their own workflow. Superseded runs of the same
PR are cancelled; unrelated PRs do not cancel each other.

Gradle task caching is enabled, and the PR cache is refreshed between runs.
GitHub scopes those caches to the PR merge ref, so they cannot be restored
by `main`. The examples build enables its own task cache explicitly.
Compiler and rule-reference tests declare their external source/document inputs.
The Gradle plugin's live-repository publication/TestKit suite always runs; its
results are not reused from the task cache.

`main` requires an up-to-date passing **Validate Pull Request** check before merge.
The compatibility writer is the only bypass and changes registry/checkpoint data,
not product code. There is no second full test run after merge; the **Build** badge
reports main compilation. If protection or bypass scope changes to permit direct
code pushes, add independent main validation before allowing that workflow.

## Release Runtime or Analysis

1. Prepare the release commit on protected `main`, with a dated
   `CHANGELOG.md` entry and `docs/releases/TRAIN-VERSION.md`.
2. Create and push a signed annotated `runtime-VERSION` or `analysis-VERSION`
   tag. GitHub must verify its signature. Never move a release tag.
3. Dispatch **Release** from `main`:

   ```bash
   gh workflow run release.yml --ref main -f train=runtime -f version=VERSION
   gh workflow run release.yml --ref main -f train=analysis -f version=VERSION
   ```

Dispatch authorizes publication if verification passes. There is no second
reviewer approval. The workflow checks the signed tag and protected-main ancestry,
checks the product and examples, and runs exact compatibility combinations on up
to twelve workers. Each worker builds the selected train into a temporary local
Maven directory and runs a real Java 17 consumer. Publishing credentials are
available only to the publishing job. It rechecks the tag and immutable
coordinates, publishes the selected train, and creates the GitHub Release.
Only then does the protected App writer update compatibility on `main`; that
commit triggers the website. Prereleases do not add compatibility records.

The website reads the latest stable versions and release-note links from the
registry during its normal build. No documentation commit is needed for a version
bump. Review user-facing changes and intentional toolchain/example pins when
preparing a release. Website checks flag Kotlin installation examples outside
certified ranges; maintainers still own prose and pin changes. Check **Website**
after recording certification and retry a failed deployment there. Website
success is independent of publication and certification.

Optional range inputs are `minKotlin`, `maxKotlin`, `minRuntime`, and `maxRuntime`.
Kotlin minima inherit the previous release; the maximum defaults to the latest
stable Kotlin publication. Analysis Runtime minima inherit the previous Analysis
release and the maximum defaults to the latest Runtime. For the first Analysis,
minima come from the oldest Runtime and the latest Runtime's Kotlin minimum.
Explicit bounds are never narrowed to make verification pass. Checks use the
Runtime/Analysis Kotlin intersections. A Runtime release may extend existing
Analysis Runtime ranges; failed optional extensions retain their previous bounds.
An empty intersection does not extend a range.

## Daily Kotlin maintenance

**Kotlin compatibility maintenance** discovers stable Kotlin publications by
publication timestamp, including new patches on older minor families. Routine
checks retain the rolling 18-month window from each family's first stable release.
The workflow selects affected published releases and runs the same consumer
checks. A passing batch atomically updates ranges and `kotlin-checkpoint.txt`.
For a Kotlin version outside a published Analysis plugin's compiler ABI bounds,
maintenance tests current Analysis source with a local candidate instead of
asking the published plugin to load a compiler it explicitly rejects. The
probe can reveal compiler API changes, but it never certifies a published
version. Passing published combinations still update the table; certifying the
new compiler for Analysis requires its own release and compatibility checks.
A failed batch raises an issue and leaves both unchanged. Publications outside
the window are skipped, while their publication checkpoint is processed.
Releases and maintenance share the `mosaic-compatibility` Actions concurrency queue.

To retry an exact publication, including one outside routine support:

```bash
gh workflow run kotlin-compatibility.yml --ref main -f kotlin=KOTLIN_VERSION
```

A passing retry closes its compatibility issue once the latest published Analysis
can also load that compiler. Never advance the checkpoint by hand to skip a
failed publication.

## Local checks and recovery

With JDK 17 available, check published artifacts directly:

```bash
./compatibility/check.sh RUNTIME ANALYSIS_OR_DASH KOTLIN
```

For an unpublished candidate, use Gradle's
`publishAllPublicationsToInstallTestRepository` tasks with
`-Pmosaic.installTestRepository=/absolute/path/to/maven` and the selected train's
`-Pmosaic.runtime.version=VERSION` or `-Pmosaic.analysis.version=VERSION` override.
Set `MOSAIC_COMPAT_REPOSITORY` to that directory when running the checker.
`JAVA_HOME_17_X64` and `JAVA_HOME_21_X64` can identify explicit JDK installations.
Consumer workspaces and reports remain under `build/compatibility/`; failed matrix
jobs upload them. Compatibility issues link logs and exact reproduction commands.

Publication is non-atomic. On failure, inspect Maven Central, the Plugin Portal,
and GitHub before retrying. Never move the tag or republish existing coordinates.
Complete only the missing publication steps after establishing what succeeded.
If registry recording failed after publication, rerun the failed recording job
when its input snapshot is still current. If compatibility records changed,
rerun the affected checker combinations and submit a compatibility-only PR with
the verified bounds. Keep the checkpoint unchanged during release recovery.
Website failures can be retried through **Website**. Recovery is manual; a normal release rerun refuses
already published coordinates.

## Credentials

The existing `release` environment is restricted to branch `main` and contains
`MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_PRIVATE_KEY`,
`SIGNING_PASSWORD`, `GRADLE_PUBLISH_KEY`, and `GRADLE_PUBLISH_SECRET`.
The `compatibility-writer` environment is also restricted to branch `main` and
contains `KOTLIN_COMPATIBILITY_APP_PRIVATE_KEY`. Repository variable
`KOTLIN_COMPATIBILITY_APP_ID` identifies the App with Contents write permission
and the protected-main bypass. Its token is used only for the registry commit.

Rotate PEM keys with `gh secret set ... --env ENVIRONMENT < /path/to/app.pem`,
without printing credentials. Keep publication credentials out of matrix jobs.
