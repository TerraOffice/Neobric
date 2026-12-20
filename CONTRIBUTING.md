# Contributing to Neobric

Neobric is a research project at version 0.3.18. Contributions of every kind are welcome — bug
reports, compatibility findings, documentation fixes, and code. This document says how to report a
problem, how to send a change, and what is not accepted here.

English | [简体中文](CONTRIBUTING.zh-CN.md)

## Before you open an issue

1. **Check the release you are running.** Neobric ships a separate release per Minecraft version
   (`[26.2]` and `[26.3]`). A problem that only happens on one of them should say which.
2. **Search the open and closed issues** for the same mod, the same crash, or the same message.
   A closed issue with a fix is often the fastest answer.
3. **Read the "If something goes wrong" table in the [README](README.md).** It covers the most common
   problems — a missing prerequisite, a mod that loaded but did nothing, the known Sodium crash.

## Reporting a bug

Use the [bug report form](https://github.com/SYSTEM-WIN-ZDY/Neobric/issues/new?template=bug_report.yml).
It asks for three things, and all three matter:

- **What happened and what you expected.** One or two sentences is enough.
- **How to make it happen again.** The mods involved, and what you did before the problem appeared.
- **Logs.** The `.neobric-kernel/load-report.txt` and `.neobric-kernel/compatibility-report.json` next
  to your `mods` folder, plus `crash-reports/` if the game crashed. Without these the problem is
  usually not reproducible.

If a single mod is the one that fails, say which build of it you are using (Fabric or NeoForge) and
which Minecraft version it was built for. A mod built for a different Minecraft version is the most
common cause of a mod that does not load.

## Reporting a compatibility finding

If a mod works on its own loader but not on Neobric, that is exactly the kind of report this project
needs. Include:

- the mod's name, its version, and the file name of the jar;
- its own loader's result (does it work there?);
- what Neobric's log says about it.

Please do not test one mod by changing several others at the same time: a failure caused by one mod
is much harder to find when five things changed at once.

## Sending a change

- Open a pull request against the branch that matches the Minecraft version you are changing:
  `main` for 26.3, `release-26.2` for 26.2.
- Keep a change to one subject. A fix and a refactor in one pull request is two pull requests.
- Run the kernel's tests before opening the pull request. A green build on a fresh clone does not
  prove the game can launch, so say in the description which of the following you ran:
  - `./gradlew build` in `neobric-kernel/` — compiles and runs the boot-side tests;
  - `python3 tools/dev.py client` or `server` — launches a real game with the change.

  If you did not run a game, say so. A unit test passing is not a claim of game-level compatibility.
- Describe what you changed and why. If you fixed a mod-specific problem, name the mod and say what
  its code expected; a fix that recognises a mod's name is usually the wrong fix, and the pull
  request will ask for a structural one instead.

## What is not accepted here

This repository is for building the loader. It is not a place for arguing about it.

The following are **closed without discussion**:

- **Personal attacks, insults, or harassment** — towards the maintainers, towards other users, or
  towards the authors of other loaders and mods. Criticism of the project is welcome; attacks on
  people are not, and the difference is easy to see.
- **Campaigns against this project or against another one.** Posts whose purpose is to discourage
  people from using Neobric, or to pressure its maintainers through volume, are not reports.
- **Advertising or soliciting donations** in an issue or pull request.
- **Duplicate reports** of a problem that already has an open issue. Add your information to the
  existing one instead.

An issue that opens with an insult, or that is clearly written to provoke a reaction rather than to
report something, will be closed. If you have a real problem, state it plainly and it will be
treated as a real problem — the tone of the report decides how it is received, not the conclusion
you draw about the project.

Disagreement is fine. "This does not work, here is the log" and "I do not think this approach can
work, here is why" are both welcome. "You are wasting everyone's time" is not a report.

## Licence

By contributing, you agree that your contribution is licensed under Apache-2.0, the same as the
project. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
