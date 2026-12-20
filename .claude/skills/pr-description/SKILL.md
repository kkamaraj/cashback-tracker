---
name: pr-description
description: Writes the title and Markdown description for a pull request in this repo (cashback-tracker). Use whenever the user asks to create, open, raise or draft a PR, asks for a PR title or description, or is about to run `gh pr create` or push a branch for review, even if they only say "make a PR for this". Produces a Summary, Test scenarios and a verification checklist (evidence, testing complete, title and description present).
---

# PR description for cashback-tracker

Every PR in this repo gets a title plus a Markdown description with three parts: a summary of the changes, test scenarios, and a checklist that shows a reviewer whether the PR carries the evidence it needs. Reviewers use the checklist to decide quickly whether a PR is ready, so it must reflect what is actually true, not what would be nice.

## Steps

1. **Read the change, not just the commit messages.** Find the base branch (`master` unless told otherwise) and run `git log master..HEAD --oneline` and `git diff master...HEAD --stat`, then read the diff for the files that matter. Describe what the code does now, and why, in terms a reviewer can verify.
2. **Work out what was really tested.** Look at the conversation and the repo for tests that were run. Run `testDebugUnitTest` yourself if it hasn't been run on this branch (see "Running tests" below), and report the real result. Never write that something passed, was tested on a device, or has a screenshot unless you saw it.
3. **Write the PR text** using the template below.
4. **Save and show it.** Write it to `pr-description.md` in the scratchpad directory (or print it if there is none) and show the full text to the user. Don't leave it only in a file.
5. **Open the PR only if asked.** If `gh` is installed and the user asked to open the PR, use `gh pr create --title "<title>" --body-file <file>`. If `gh` is missing (check with `command -v gh`), give the title and body for pasting into GitHub's web form and say so. Pushing a branch is outward-facing, so confirm with the user first unless they already told you to push.

## Template

Use this structure exactly, so PRs look the same and the checklist can be scanned:

```markdown
# <Title: imperative, under 72 characters, says what changes>

## Summary
<2-4 sentences: what changed and why. Then a short bullet list of the notable changes, grouped by area (UI, data, domain, build). Mention anything reviewers should look at closely, such as a schema change or a removed file.>

## Test scenarios
| # | Scenario | Steps | Expected result | Status |
|---|----------|-------|-----------------|--------|
| 1 | <what is being checked> | <short steps> | <what should happen> | Passed / Failed / Not run |

<Cover the happy path, edge cases (empty list, expired offer, no cards selected), and regressions in areas the diff touches. For purely internal changes, list the unit tests that cover them.>

## Checklist
- [ ] Title and description are included
- [ ] Screenshot or video evidence is attached (required for any UI change; write "N/A: no UI change" if none)
- [ ] Testing is complete (all scenarios above are Passed; unit tests green)
- [ ] <extra items only if relevant, e.g. "Catalog JSON validated by CatalogTest">

## Evidence
<Links or attached images/videos, or "None attached yet". Test output summary, e.g. "testDebugUnitTest: 9 tests, 0 failures".>
```

End the PR body with this line, on its own line after a blank line:

`🤖 Generated with [Claude Code](https://claude.com/claude-code)`

## Rules for the checklist

- Tick a box (`[x]`) only when you verified it. "Title and description are included" is ticked once the text exists. "Screenshot or video attached" is ticked only if a file or link really exists; otherwise leave it open and say in the Evidence section what is missing. "Testing is complete" is ticked only when every scenario row says Passed.
- A box left open is useful: it tells the author what to do before requesting review. Say plainly which items are open, in your reply to the user.
- If the change touches the UI (anything under `ui/` or `res/`), evidence is required. Suggest capturing it with `adb exec-out screencap -p > screenshot.png` or `adb shell screenrecord`, or from Android Studio's emulator toolbar. If no emulator or device is available, say so rather than skipping the item.

## Running tests

Gradle needs Java, which isn't on the default path here:

```
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew testDebugUnitTest assembleDebug
```

Unit tests live in `app/src/test`. Quote the actual counts from `app/build/test-results/testDebugUnitTest/*.xml` in the Evidence section.

## Style

- Plain, specific language. Say "Rank cards by the best active offer for the chosen category", not "Improve ranking".
- Don't pad. A small PR gets a short description; the sections stay but can be one line each.
- Describe the user-visible effect first, then the implementation.
