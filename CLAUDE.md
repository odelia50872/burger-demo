# CLAUDE.md

This repository is driven by a team of Claude Code agents (`.claude/agents/`) using Spec-Driven Development.
The main session runs as the `ceo` agent (set by `"agent": "ceo"` in `.claude/settings.json`, or `claude --agent ceo`).
If the session is not running as `ceo`, read `.claude/agents/ceo.md` and act by it.

Agent files are generic. Everything project-specific lives in **Project Config** below. Agents must read it before acting.

---

## Project Config

### Identity
- Project name: Burger Demo, a small burger ordering app
- Card ID prefix: `BRG` (cards are named `BRG-NNN <title>`, e.g. `BRG-001 Menu endpoint`)

### Stack
- Backend: Node.js + TypeScript + Fastify + MongoDB (Mongoose). Tests: Vitest.
- Web: React + TypeScript (Vite).
- Android: Kotlin + Jetpack Compose, Gradle build in `android/` (Gradle 9.9.3, AGP 9.5.3, JDK 25; models and API interface generated from `contracts/openapi.yaml`), application id `com.burgerdemo.app`. Tests on the JVM: JUnit + MockWebServer + Robolectric. See ADRs 0001 (`docs/decisions/0001-android-stack-and-build.md`) and 0002 (`docs/decisions/0002-android-test-strategy.md`).

### Repository Layout (npm workspaces)
| Path | Purpose | Owner agent |
|------|---------|-------------|
| `backend/` | API server | backend-dev |
| `web/` | Web client | web-dev |
| `android/` | Android client (Gradle project, not an npm workspace) | android-dev |
| `contracts/openapi.yaml` | API contract (REST, base path `/api/v1`) | cto |
| `docs/specs/` | Feature specs (`NNNN-title.md`) | pm |
| `docs/decisions/` | ADRs (`NNNN-title.md`) | cto |
| `docs/reports/` | Reports (adoption, audits) | pm, cto |

### Platforms
| Platform | Directory | Agent | Active |
|----------|-----------|-------|--------|
| backend | `backend/` | backend-dev | yes |
| web | `web/` | web-dev | yes |
| android | `android/` | android-dev | yes |

### Commands
| Purpose | Command |
|---------|---------|
| Install | `npm install` |
| Start MongoDB | `docker compose up -d` |
| Build all | `npm run build` |
| Test all | `npm test` |
| Test backend | `npm test -w backend` |
| Run backend (dev) | `npm run dev -w backend` |
| Run web (dev) | `npm run dev -w web` |
| Lint contract | `npx @redocly/cli lint contracts/openapi.yaml` |
| Test hooks | `node --test .claude/hooks/report-guard.test.mjs` |
| Android: generate models and API interface | `android/gradlew -p android :app:openApiGenerate` |
| Android: build (debug APK) | `android/gradlew -p android :app:assembleDebug` |
| Android: unit and Compose tests (JVM) | `android/gradlew -p android :app:testDebugUnitTest` |
| Android: start emulator (manual) | `"$ANDROID_HOME/emulator/emulator" -avd Medium_Phone_API_37.0` |
| Android: install on running emulator | `android/gradlew -p android :app:installDebug` |
| Android: grant local network permission (after each install, ADR 0003) | `"$ANDROID_HOME/platform-tools/adb" shell pm grant com.burgerdemo.app android.permission.ACCESS_LOCAL_NETWORK` |
| Android: launch app | `"$ANDROID_HOME/platform-tools/adb" shell am start -n com.burgerdemo.app/.MainActivity` |

Android commands run from the repository root in Git Bash and require `JAVA_HOME` (the JDK from ADR 0001) and `ANDROID_HOME` (the Android SDK).
The owner sets both in `.claude/settings.local.json` (`env`, git-ignored) so that the agent shell sees them; no machine-specific path belongs in any tracked file.
If either is unset in the agent shell, stop and report `BLOCKED`; never guess a path.
Root `npm test` and `npm run build` do not include Android; run the Android commands separately.

Environment variables: see `.env.example`. Never commit `.env`.

### Trello
- Board: "Burger Demo" — https://trello.com/b/XnAiLX1r/burger-demo
- Lists (fixed, never create others): `Backlog`, `Spec & Design`, `Ready`, `In Progress`, `Code Review & Test`, `Done`, `Blocked`
- Labels (created manually by the owner): `pm`, `cto`, `backend`, `web`, `android`, `qa`, `decision`

### Team and GitHub
- One owner: `odelia50872` on GitHub, with her own Claude Code session and Trello login.
- Faigy Rosenfeld is a project member and reviewer. She may appear as a Trello member on any card; that is expected.
  Trello membership does not decide ownership, only the `**Owner:**` line does (see Card ownership).
- Currently only `odelianakache` runs a network (this agent team).
- Remote: `origin` = https://github.com/odelia50872/burger-demo. The GitHub CLI `gh` must be installed and logged in.
- `main` is protected on GitHub: no direct pushes, no force-pushes; changes reach `main` only through a pull request.
  Card PRs are opened by the ceo after the owner's approval; the owner reviews and merges them on GitHub.
  Agents never merge into `main`.

### Card ownership
- Cards are claimed when they start, not assigned at creation. Ownership is the `**Owner:**` line in the card
  description; Trello card members are no longer required and are not used for ownership. Never add or remove card members.
- Before starting a card (`/run-card` step 0), get the logged-in Trello user (`trelloReadMember` `get_me`) and read
  the card's `**Owner:**` line:
  - Owner empty (`—`, blank, or no Owner line at all, as on cards created before this rule): the ceo writes
    `**Owner:** <get_me username>` into the card description (`trelloWriteCard` `update`, changing nothing else),
    posts the comment `CLAIMED by <username>`, then continues.
  - Owner is the current user: continue.
  - Owner is someone else: never take the card; report it and stop.

### Git
- Main branch: `main`. No direct work on `main`, no push to `main`, no merge into `main`.
- Branch per card: `card/<CARD-ID>-<short-slug>` (e.g. `card/BRG-001-menu-endpoint`), written in the card.
- Commit message: `<CARD-ID>: <imperative summary>`.
- Local history: agents may rewrite their own local, unpushed commits on their card branch (e.g. `git reset --soft`,
  `git commit --amend`). Never rewrite anything already pushed; the only exception is the ceo's
  `git push --force-with-lease` after a rebase in the push flow below.
- Before starting any card: `git switch main` and `git pull --ff-only origin main` with a clean working tree. If the pull
  is not a fast-forward, stop and ask the owner.
- Card branch base: the updated `main`. If a dependency card is `Done` but its PR is not merged yet, branch from that
  dependency branch's last commit; the ceo names the base commit in the dev brief and on the card, and the PR
  description says which PR must be merged first.
- Parallel devs: the first dev works in the repo root; each additional parallel dev works in a worktree the ceo creates:
  `git worktree add .claude/worktrees/<CARD-ID> -b <branch> <base>` (`.claude/worktrees/` is git-ignored).
- Push and PR (only after the card is `Done` and the owner approves in chat):
  1. `git fetch origin`. If `origin/main` is not an ancestor of the branch (`git merge-base --is-ancestor origin/main <branch>`),
     rebase: `git rebase origin/main`. On a conflict other than `package-lock.json`, run `git rebase --abort` and stop
     for the owner. After a rebase, re-run Test all and Build all (plus the Android commands for an Android card)
     and keep the real output.
  2. Push the card branch only: `git push -u origin <branch>`; after a rebase `git push --force-with-lease origin <branch>`.
     Never push or force-push to `main`.
  3. `gh pr create --base main --head <branch> --title "<CARD-ID> <card title>" --body-file <file>` with the PR
     description below. Write the PR URL in the card's `**PR:**` field and comment it on the card.
- PR description:
  ```
  Trello card: <card URL>
  Spec/ADRs: <paths from the card>
  Depends on: <PR URLs that must be merged first | none>
  Summary: <what the card delivers, 1-3 lines>
  ## Test and build output (<commit SHA>)
  <real output of Test all, Build all, and the Android commands for an Android card: at least the last 15 lines of each, with exit status>
  ```
- After the PR is merged by a human (confirm with `gh pr view <branch> --json state`, state `MERGED`):
  `git switch main`, `git pull --ff-only origin main`, remove the card's worktree if one exists
  (`git worktree remove .claude/worktrees/<CARD-ID>` from the repo root, never from a shell inside it), then
  `git branch -d <branch>`. If Git refuses because the PR was squash- or rebase-merged, ask the owner before `git branch -D`.
- `package-lock.json`: only a card that adds or removes a dependency changes it. On a rebase conflict in it:
  `git checkout --ours package-lock.json` (during a rebase this is `origin/main`'s version), `npm install`,
  `git add package-lock.json`, `git rebase --continue`, then Test all and Build all.
- Process changes (agent files, CLAUDE.md, settings): branch `process-<slug>`, commit prefix `PROCESS:`. They follow
  the same push and PR flow; the PR contains the output of Test all, Build all and Test hooks.
- Design changes (a spec, its ADRs and the contract produced by `/idea`): branch `<spec-id>-<slug>-design`
  (e.g. `0001-burger-ordering-mvp-design`), commit prefix `<spec-id>:` (e.g. `0001: Propose ADRs 0003-0008 ...`).
  They follow the same push and PR flow (push and PR only after the owner approves in chat; the owner merges); the PR
  contains the output of Test all, Build all and Lint contract.

---

## Ground Rules (all agents)
1. Specs and ADRs are the source of truth. No implementation without an **Approved** spec and an API contract.
2. Every spec starts with `Status: Draft` or `Status: Approved`; ADRs start with `Status: Proposed | Accepted | Superseded`.
   Only the owner approves. The status line is changed by the owner, or by the pm (spec) / cto (ADR) when the ceo's
   brief quotes the owner's explicit instruction verbatim. The agent then adds, directly under the status line:
   `Approved-by: owner, <YYYY-MM-DD>, relayed by ceo: "<verbatim quote>"` (spec) or `Accepted-by: ...` (ADR).
3. Every material decision (product, architecture, ADR change) stops the flow and goes to the owner.
4. All agent files, specs, ADRs and reports are written in English.
5. **Only the `ceo` moves cards between lists.** Every other agent communicates through card comments (REPORT format); the ceo moves the card according to the comment.
6. Nobody archives or deletes cards without the owner's approval (enforced by `.claude/hooks/trello-guard.mjs`).
7. Order: Approved spec → Accepted ADRs → contract → cards. No contract change and no cards while any ADR the spec relies on is `Proposed`.
8. REPORT comments are checked before posting by `.claude/hooks/report-guard.mjs`: dev `DONE`, qa `PASS` and cto `APPROVED` are rejected without the required output blocks and `Dev REPORT check` line.
9. Only cards owned by or claimed for the current Trello user are run, and nothing reaches `main` except through a pull request merged by a human (Project Config > Card ownership, Git).
10. Only `/run-card` step 0, run by the ceo, writes a card's `**Owner:**` line. No agent changes it afterwards unless the owner says so.
11. No agent writes that the owner approved, accepted or decided anything unless the ceo relayed the owner's exact words; then the agent quotes them verbatim with the date.

## Card Template
Every card description follows this template:

```
**Spec/ADR links:** docs/specs/NNNN-x.md, docs/decisions/NNNN-y.md
**Scope:** what this card delivers
**Acceptance Criteria:** see checklist "Acceptance Criteria" (filled by pm from the spec)
**Out of Scope:** what this card does not do
**Depends on:** <CARD-ID>, ... | none
**Agent:** backend-dev | web-dev | android-dev
**Owner:** — (written only by the ceo when the card is claimed in /run-card step 0)
**Branch:** card/<CARD-ID>-<slug>
**PR:** — (filled when a PR exists)
**Reviewer:** cto
```

## Flows (skills in `.claude/skills/`)
| Command | What happens | Stops for owner |
|---------|--------------|-----------------|
| `/idea <description>` | pm writes Draft spec → ceo shows open questions → (approval) → cto proposes ADRs → (approval) → cto writes contract and Backlog cards → ceo shows board | after Draft, after ADRs, at the end |
| `/adopt` | pm + cto read existing specs, ADRs, board → `docs/reports/adoption-report.md`. No existing document is changed | at the end |
| `/run-card <ID>` | check or claim Owner + pull main → pm (criteria) → dev → qa → cto review → pm (spec check) → Done → (approval) push + PR | at any decision, at the end |
| `/standup` | ceo reports Done / In Progress / Blocked / awaiting owner decision | at the end |

## Card Lifecycle
`Backlog` → (pm fills AC checklist, comments `READY`) → `Ready` → (ceo dispatches dev) → `In Progress` → (dev REPORT `DONE`) → `Code Review & Test` → (qa `PASS` + cto `APPROVED` + pm `SPEC OK`) → `Done`.
Any `BLOCKED` comment → ceo moves the card to `Blocked` and asks the owner. qa `FAIL` or cto `CHANGES REQUESTED` → back to `In Progress`.
`Done` → (owner approves) → ceo pushes the branch and opens a PR → the owner reviews and merges on GitHub → ceo pulls `main` and deletes the local branch.
