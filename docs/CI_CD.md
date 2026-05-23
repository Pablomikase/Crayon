# CI/CD Pipeline

Crayon uses GitHub Actions for continuous integration. All workflows are
free-tier compatible.

## PR Checks Workflow

**File**: `.github/workflows/pr-checks.yml`
**Triggers**: Pull requests targeting `devel` or `main`

### Jobs

Three parallel jobs run on every PR:

| Job | What it does | Gradle command |
|-----|-------------|----------------|
| **Code Quality** | Formatting (Spotless) + static analysis (Detekt) + Android Lint | `spotlessCheck`, `detekt`, `lint` |
| **Unit Tests** | All unit tests across modules | `test` |
| **Build** | Debug APK assembly (runs after quality + tests pass) | `assembleDebug` |

### Reading CI Results

- Check the **Checks** tab on any PR to see job status
- **Artifacts** are uploaded on failure: Detekt reports and test results
- Download artifacts from the Actions tab for detailed HTML reports

### Fixing Failures

| Failure | Fix |
|---------|-----|
| Spotless formatting | Run `./gradlew spotlessApply` locally, commit the changes |
| Detekt violation | Read the error message, fix the code smell. If it's a false positive, suppress with `@Suppress("RuleName")` |
| Lint error | Check the HTML report at `build/reports/lint-results-debug.html` |
| Test failure | Run the failing test locally to reproduce and debug |

## Branch Protection (Manual Setup)

Configure in GitHub repo **Settings > Branches > Branch protection rules**:

### `devel` branch
- Require pull request reviews before merging
- Require status checks to pass: `Code Quality`, `Unit Tests`, `Build`
- Require branches to be up to date before merging

### `main` branch
- Same as `devel`
- Restrict who can push directly (releases only)

## Performance Notes

- **Concurrency**: Outdated runs are cancelled automatically when new
  commits are pushed to the same PR
- **Gradle caching**: `gradle/actions/setup-gradle@v4` caches dependencies
  across runs, significantly reducing build times after the first run
- **No instrumented tests in CI**: Emulators are expensive on free tier.
  Run `./gradlew connectedAndroidTest` locally before merging UI changes
