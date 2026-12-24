# Contributing to Apex

Thank you for considering a contribution to Apex. Testing reports, bug fixes, documentation, and focused improvements are useful.

## Before opening an issue

1. Search existing open and closed issues for the same problem.
2. Confirm that the problem occurs on a recent Apex development build.
3. Include your device model, Android version, Apex version, and the steps needed to reproduce the issue.
4. Attach relevant logs or screenshots when useful. Remove cookies, access tokens, private URLs, and other personal information first.

Use the repository's issue tracker:
https://github.com/Kaizen6669/Apex-Downloader/issues

## Bug reports

A useful report should explain:
- What you expected to happen.
- What actually happened.
- Steps to reproduce the problem.
- Whether the problem affects every URL or only a particular website.
- Relevant download options, extractor settings, or custom command arguments.
- A sanitized crash log when the app crashes.

Do not publish authentication cookies, session headers, API keys, or private media links.

## Feature requests

Describe the problem you want to solve, rather than only proposing an implementation. Explain how the feature would fit Apex's download-manager workflow and whether it depends on yt-dlp or an external service.

Apex aims to provide a capable Android interface for supported media downloading and processing. Requests that depend on unsupported website behavior or capabilities unavailable in the underlying tools may not be feasible.

## Pull requests

1. Open or find an issue describing the change.
2. Comment that you intend to work on it to avoid duplicated effort.
3. Keep changes focused and explain the user-visible impact.
4. Build the affected variant and test the change on a device or emulator where practical.
5. Update documentation when behavior or setup changes.
6. Include a clear summary and testing notes in the pull request.

Development takes place on `apex-dev`. Do not push development work directly to `main`; that branch is reserved for stable, approved changes.

## Building locally

- Use Android Studio with a Java 17 JDK.
- Clone the repository and check out `apex-dev`.
- Let Gradle sync, then run:

```bash
./gradlew :app:assembleGithubDebug
```

Never commit keystores, signing passwords, API keys, cookies, or local secret configuration.

## AI-assisted contributions

AI tools may be used as part of development, but contributors remain responsible for the submitted work. Understand and review generated code, verify it with builds and tests, disclose substantial AI assistance in the pull request, and ensure that all contributed material can legally be distributed under the project's license.

## Licensing and attribution

Apex is a fork of YTDLnis and is distributed under the GNU GPL v3.0. Contributions must be compatible with that license and must not remove required copyright, license, or third-party notices.
