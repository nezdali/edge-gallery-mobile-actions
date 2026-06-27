# Contributing

This is a personal fork of [Google AI Edge Gallery](https://github.com/google-ai-edge/gallery)
maintained as a hobby project. PRs and issues are welcome — please keep the
following in mind.

## Scope

Changes are most likely to be merged if they:

- Improve or extend the `display-settings` skill (new intents, better
  prompts, broader OEM coverage for screen-timeout / font-size quirks).
- Add or refine optional **Shizuku**-backed silent paths for actions that
  Android otherwise forbids normal apps from performing.
- Fix bugs in any of the above.

Changes that overlap with upstream Gallery features (model picker, chat UI,
benchmark suite, etc.) should generally be sent to
[upstream](https://github.com/google-ai-edge/gallery/pulls) instead, so the
whole community benefits.

## Style

- Kotlin code: match the surrounding style. The project already uses
  2-space indentation, ktlint-friendly formatting, and Apache 2.0 license
  headers on every new file.
- Skill prompts (`SKILL.md`): keep them short. The whole file is sent to the
  model on every turn.
- Don't commit `local.properties`, `google-services.json`, signing keys, or
  any other secret.

## Build & verify

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path      = "$env:JAVA_HOME\bin;$env:Path"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

cd Android\src
.\gradlew.bat :app:installDebug
```

Test on a real device — emulators don't exercise the radio/permission paths.

## License

By contributing you agree that your contribution is licensed under the
Apache License, Version 2.0, the same license as the rest of the project.
