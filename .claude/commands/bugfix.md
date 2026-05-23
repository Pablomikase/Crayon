---
description: "Fix a bug with regression tests. Investigates root cause, proposes fix, implements it, and prevents recurrence."
argument-hint: "issue-description (e.g., '42-canvas-crash' or 'save-blank-drawing')"
---

# Bug Fix Workflow

Bug reference: `$ARGUMENTS`

## Step 1: Branch Setup

```bash
git checkout devel
git pull origin devel
git checkout -b bugfix/$ARGUMENTS
```

## Step 2: Understand the Bug

Ask the user (if not already clear):
1. Steps to reproduce
2. Expected vs actual behavior
3. Which screen/feature is affected
4. Any crash logs or error messages

## Step 3: Investigate Root Cause

Read and trace the affected code path:
- From UI layer down to data layer
- Check related tests (if any exist)
- Search for similar patterns elsewhere that might have the same bug

**Present findings to the user:**
- Root cause explanation
- Proposed fix approach
- Risk assessment: could this fix break anything else?

**Wait for user approval before proceeding.**

## Step 4: Write Regression Test FIRST

Write a test that:
- Reproduces the exact bug scenario
- Currently FAILS (proving the bug exists)
- Will PASS after the fix is applied
- Prevents this specific bug from recurring

**VERIFY**: Run the test — it MUST FAIL (bug reproduced).

## Step 5: Implement the Fix

Apply the minimal change needed:
- Only modify what is necessary to fix the bug
- Do NOT refactor unrelated code in this branch
- Preserve existing behavior for non-affected paths

**VERIFY**: Run `./gradlew test` — ALL tests pass (old and new).

## Step 6: Code Quality

```bash
./gradlew spotlessApply
./gradlew detekt
```

## Step 7: Commit and Push

```bash
git add <specific files>
git commit -m "fix($MODULE): $DESCRIPTION"
git push -u origin bugfix/$ARGUMENTS
```

## Step 8: Summary

Report to the user:
- Root cause explanation
- What was changed and why
- Regression test(s) added
- Confirmation all existing tests still pass
- Next step: create PR to `devel` with `gh pr create`
