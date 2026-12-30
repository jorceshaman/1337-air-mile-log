# AGENTS.md

## Localization Rules (59-Language Pre-APK Pipeline)

- Keep all user-facing Android string resources in base `app/src/main/res/values/strings*.xml` (`strings.xml` and any split `strings_*.xml`) using numbered positional format specifiers (`%1$s`, `%2$d`, etc.) and `<plurals>` for count-dependent text.
- Mark non-translatable brand, statutory/system, and format constants with `translatable="false"` in base `app/src/main/res/values/strings*.xml`.
- Never hand-edit or read generated `app/src/main/res/values-*/` folders (also excluded in `.aiexclude`).
- During intermediate code/test passes (`.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest`), edit only base `app/src/main/res/values/strings*.xml` and run:
  ```powershell
  python tools/i18n/stage_string_changes.py
  ```
  to queue added, modified, and deleted keys in `tools/i18n/pending_translations.json`.
- Scope all `rg -n --` / `git grep -n --` string searches to `app/src/main/res/values/` rather than `app/src/main/res/`.
- Let `:app:translatePendingStrings` drain all 59 ML Kit locales (60 `values-*` folders including `values-iw`, `values-in`, `values-nb`, `values-tl` + `values-b+fil`, `values-zh-rCN` + `values-zh-rTW`) via `GEMINI_API_KEY` (`gemini-3.1-flash-lite`) ahead of `:app:lintDebug`, `:app:assembleDebug`, and `:app:assembleRelease`.
  - Release and Lint task graphs run with `--mode strict`.
  - Debug-only builds run with `--mode debug` (passing `--offline` only when Gradle is invoked with `--offline`).
  - `:app:compileDebugKotlin` and `:app:testDebugUnitTest` intentionally skip `:app:translatePendingStrings` so development/test loops stay English-only and fast.
- Do not commit `tools/i18n/.translation_cache.sqlite*` (ignored in `.gitignore` and excluded in `.aiexclude`).
- Note on legacy UI strings: existing Kotlin UI screens also read from `AppLocalization.kt` and `app/src/main/assets/languages/*.json` while strings are migrated into `app/src/main/res/values/strings*.xml`.

## Shell & Build Notes

- On Windows, use Windows PowerShell 5.1 syntax (`;` with `$LASTEXITCODE` checks, never `&&` or `||`).
- Always pass explicit file/directory paths to `rg -n --` / `git grep -n --` so `stdin` cannot hang.
- Android 13+ per-app language preferences are declared in `app/src/main/res/xml/locales_config.xml` and referenced via `android:localeConfig="@xml/locales_config"` on `<application>` in `app/src/main/AndroidManifest.xml` (`android:supportsRtl="true"`).
- `:app:checkHardcodedStrings` (hooked into `:app:check`) scans `MainActivity.kt`, `ui/`, and `util/` for hardcoded user-facing literals.
