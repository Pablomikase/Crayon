---
description: "Develop a new feature using TDD. Creates branch from devel, writes tests first, then implements."
argument-hint: "short-description (e.g., 'mirror-mode' or 'eraser-tool')"
---

# TDD Feature Development Workflow

Feature: `$ARGUMENTS`

## Step 0: Understand Requirements

Before writing any code, ask the user:
1. What does the feature do? (user-facing behavior)
2. Which module(s) does it affect?
3. Any UI/UX requirements?

Wait for answers before proceeding.

## Step 1: Branch Setup

```bash
git checkout devel
git pull origin devel
git checkout -b feature/$ARGUMENTS
```

## Step 2: Analyze Impact

Read relevant module code to understand:
- Which files will be modified or created
- Existing interfaces and contracts
- Dependencies between affected modules
- Existing test patterns in the module

Load the relevant docs on demand:
- The specific module's README.md
- `docs/ARCHITECTURE.md` if layer decisions are needed
- `docs/TESTING.md` for test patterns

## Step 3: Write Tests FIRST (Red Phase)

Follow test ratio: **70% unit / 20% integration / 10% UI**

### Unit Tests (70%)
- Domain logic, ViewModels, repositories, use cases
- Use MockK for mocking, Turbine for Flow testing
- AAA pattern (Arrange, Act, Assert)
- Descriptive backtick test names: `` fun `when X happens, Y should occur`() ``
- One assertion per test
- Use `runTest` + `UnconfinedTestDispatcher` for coroutines

### Integration Tests (20%)
- Cross-component interactions
- Room queries with in-memory database
- Repository + data source combinations

### UI Tests (10%)
- Compose component tests for critical user interactions
- Use `createComposeRule()` and semantic matchers

**VERIFY**: Run `./gradlew test` — tests MUST FAIL (Red phase confirmed).

## Step 4: Implement Feature (Green Phase)

Write the minimum code to make all tests pass:
- Follow Clean Architecture layers (domain stays pure Kotlin)
- Use interfaces for repository contracts
- Add Firebase Analytics events for user-facing actions
- Follow existing code patterns in the module

**VERIFY**: Run `./gradlew test` — all tests MUST PASS (Green phase confirmed).

## Step 5: Refactor

Clean up the implementation:
- Remove duplication
- Improve naming
- Extract reusable components if justified

**VERIFY**: Run `./gradlew test` — tests still pass.

## Step 6: Code Quality

```bash
./gradlew spotlessApply
./gradlew detekt
./gradlew lint
```

Fix any issues found.

## Step 7: Commit and Push

Stage specific files (never `git add .`):
```bash
git add <specific files>
git commit -m "feat($MODULE): $DESCRIPTION"
git push -u origin feature/$ARGUMENTS
```

## Step 8: Summary

Report to the user:
- Files created/modified
- Test count breakdown (unit / integration / UI)
- Quality check results
- Next step: create PR to `devel` with `gh pr create`
