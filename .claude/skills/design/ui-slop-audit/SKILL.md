---
name: ui-slop-audit
description: Use when writing or reviewing new Jetpack Compose UI in Crayon —
  new screens, composables, carousels, or copy — to catch generic
  "AI-slop" patterns before they ship: hardcoded tokens, missing
  interaction states, copy-pasted layouts, off-brand copy. Say "audit this
  screen", "revisar este composable", "check for AI slop", or run it before
  finishing any PR that touches `feature/*/ui`. Complements /quality
  (which checks build correctness, not design intent).
---

# UI Slop Audit

Adapted from the anti-AI-slop principles in
[Nutlope/hallmark](https://github.com/Nutlope/hallmark) (a web design
skill) for Crayon's actual stack: Jetpack Compose + Material 3 Expressive,
audited against `docs/DESIGN_TOKENS.md`, `docs/BRANDING.md`, and
`docs/UI_DESIGN_SYSTEM.md`, which already are Crayon's source of truth.
This skill does not introduce new rules — it turns existing doc rules into
a checklist an LLM (or a human) can run against a diff before shipping.

**Why this exists**: the failure mode isn't bad taste, it's a model
defaulting to whatever's generic — an inline hex color instead of a
token, a bouncy animation on literally everything, a stock "¡Descubre
100+ plantillas!" string, two carousels that are visually identical. None
of these break the build. All of them are "AI slip" — small, hard-to-spot
drift away from a system that already has an answer.

## When to run this

- Before finishing a PR that adds/changes a Composable, screen, or string
  resource under `feature/*`.
- When asked to "audit", "review the design of", or "check for AI slop
  in" a screen or component.
- As a manual extra step after `/quality` — `/quality` verifies the code
  builds and lints; this verifies it looks and reads like Crayon.

## How to run it

1. Get the diff (or the target file if auditing existing code):
   `git diff devel...HEAD -- '**/*.kt' '**/strings.xml'` (or narrower).
2. Walk every gate below against that diff. Only flag things actually
   touched or introduced — this is not a full-repo lint pass.
3. Report as a table: `Gate | Status (PASS/FAIL/N-A) | Evidence
   (file:line)`.
4. For every FAIL, propose the concrete fix (which token to use, which
   doc section it violates) — don't just say "hardcoded color, fix it".
5. Only apply fixes automatically if asked to fix; otherwise report and
   let the user decide, same as `/quality`.

## Gates

### A. Token discipline (`DESIGN_TOKENS.md` §1)

| # | Gate |
|---|------|
| A1 | No `Color(0xFF...)` literal outside `Color.kt` / `CrayonColors`. Exception: `feature/paintingcanvas/colorPalete/ColorPalette.kt` — the child's drawing palette is content, not chrome (`BRANDING.md` §7.2). |
| A2 | No inline `fontFamily = FontFamily(...)` or raw `sp` size outside `Type.kt` — always `MaterialTheme.typography.*`. |
| A3 | No improvised `RoundedCornerShape(Xdp)` per-composable — use `MaterialTheme.shapes.*` or `CrayonShapes.*`. |
| A4 | No magic `dp` spacing that duplicates an existing token value — reuse it instead of restating the number. |

### B. State completeness

| # | Gate |
|---|------|
| B1 | Every tappable child-facing element (button, template card, thumbnail) renders default, pressed, and disabled states distinctly — not just "has an `onClick`". |
| B2 | Anything that triggers async work (save, download, sync) has a visible loading state — no dead taps while work happens silently. |
| B3 | A `Card`/`Surface` with `onClick` that can be disabled actually looks disabled (alpha/color change), not just non-functional. |

### C. Structural variety

| # | Gate |
|---|------|
| C1 | Consecutive sections on the same screen (e.g. Home's "new" and "suggestions" carousels) are visually distinguishable from each other — not the same `LazyRow` of the same card twice with a different title. |
| C2 | Layout survives a compact-width preview (`@Preview(widthDp = 360)`) without clipping or forced horizontal scroll. |
| C3 | CTA / button labels are one word, not a wrapped two-line phrase (`BRANDING.md` §4 — child copy is one giant word max). |

### D. Motion honesty

| # | Gate |
|---|------|
| D1 | Celebratory/overshoot spring motion is reserved for actual reward moments (ROADMAP principle "refuerzo positivo emergente") — not copy-pasted onto every state change, which flattens delight into noise. |
| D2 | Animations drive `offset`/`alpha`/`scale`/`graphicsLayer`, not properties that force a layout pass every frame. |
| D3 | Motion-heavy sequences (magnifier, Lottie) don't ignore system reduced-motion settings. |

### E. Content honesty (`BRANDING.md` §6, direct mapping — don't reinvent, just re-check)

| # | Gate |
|---|------|
| E1 | No fabricated counts/superlatives ("100+ plantillas", "la mejor app..."). |
| E2 | No streaks, rankings, or comparison copy. |
| E3 | No guilt-based or urgency notification copy ("te perdiste...", "última oportunidad"). |
| E4 | No emoji in parent-facing marketing copy; emoji lives in the child's UI, not the parent's (`BRANDING.md` §4). |

### F. Legibility for non-readers

| # | Gate |
|---|------|
| F1 | Child-facing surfaces lead with icon/emoji/animation; any unavoidable word is large, rounded, singular — not a sentence. |
| F2 | No mixed Spanish/English inside the same string resource or screen (`CLAUDE.md` pitfall #6) — this is the clearest "AI slip" tell: a model defaulting to English boilerplate inside otherwise-Spanish copy, or vice versa. |

### G. Touch & layout floor

| # | Gate |
|---|------|
| G1 | Touch targets are generously ≥48dp — kid audience, not the bare Material minimum. |
| G2 | No content requires horizontal scrolling to be read or tapped. |
| G3 | New full-bleed screens follow the project's `edge-to-edge` skill checklist (insets, IME, nav bar contrast). |

## What this skill does NOT do

- It doesn't replace `docs/DESIGN_TOKENS.md` / `docs/BRANDING.md` as the
  source of truth — if a gate and a doc ever disagree, the doc wins and
  this file gets updated.
- It doesn't invent new Material tokens or shapes — gate A failures are
  fixed by reusing what already exists in `Color.kt`/`Type.kt`/`Shape.kt`,
  or adding to them deliberately, never by improvising inline.
- It doesn't police visual taste (colors, whimsy) — Crayon's brand is
  intentionally warm and expressive; the gates only catch *drift from the
  system*, not stylistic choices already sanctioned by the docs.
