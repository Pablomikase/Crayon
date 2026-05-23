---
description: "Run all code quality checks locally and report results. Pass 'fix' to auto-fix formatting."
argument-hint: "[fix]"
---

# Code Quality Check

## Step 1: Formatting

If `$ARGUMENTS` contains "fix":
```bash
./gradlew spotlessApply
```
Otherwise:
```bash
./gradlew spotlessCheck
```

## Step 2: Static Analysis

```bash
./gradlew detekt
```

If issues are found, list them grouped by severity and rule.

## Step 3: Android Lint

```bash
./gradlew lint
```

## Step 4: Unit Tests

```bash
./gradlew test
```

## Step 5: Report

Present a summary table:

| Check | Status | Issues |
|-------|--------|--------|
| Formatting (Spotless) | PASS/FAIL | count |
| Static Analysis (Detekt) | PASS/FAIL | count |
| Android Lint | PASS/FAIL | count |
| Unit Tests | PASS/FAIL | failures |

If any check failed, provide actionable guidance on how to fix each issue.
