<div align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="128" alt="Apex app icon" />
  <h1>Apex</h1>
  <p><strong>Your downloads. Your control.</strong></p>
  <p>An open-source Android video and audio downloader powered by yt-dlp.</p>
  <p>
    <a href="https://github.com/Kaizen6669/Apex-Downloader/actions/workflows/apex-android-ci.yml"><img src="https://github.com/Kaizen6669/Apex-Downloader/actions/workflows/apex-android-ci.yml/badge.svg?branch=apex-dev" alt="Android CI" /></a>
    <a href="https://github.com/Kaizen6669/Apex-Downloader/releases"><img src="https://img.shields.io/github/v/release/Kaizen6669/Apex-Downloader?label=release" alt="Latest release" /></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue.svg" alt="GPL-3.0 license" /></a>
  </p>
  <p>
    <a href="https://github.com/Kaizen6669/Apex-Downloader/actions">Builds</a> ·
    <a href="https://github.com/Kaizen6669/Apex-Downloader/issues">Issues</a> ·
    <a href="https://github.com/Kaizen6669/Apex-Downloader/discussions">Discussions</a>
  </p>
</div>

---

## About Apex

Apex is an Android download manager for saving online video and audio through yt-dlp. It combines a straightforward download interface with queue management, media processing tools, and advanced controls for users who want them.

Apex is currently in active development. Builds published by the CI workflow are development builds and may contain bugs. A successful build does not mean that every feature has been tested on every device.

## Download

**Development builds:** open [Apex Actions](https://github.com/Kaizen6669/Apex-Downloader/actions/workflows/apex-android-ci.yml), select the latest successful run on the `apex-dev` branch, and download the APK artifact for your device.

Choose the APK that matches your device:

| APK | Intended devices |
| --- | --- |
| `arm64-v8a` | Most modern 64-bit Android phones |
| `armeabi-v7a` | Older 32-bit ARM devices |
| `x86_64` | 64-bit x86 devices and some emulators |
| `x86` | 32-bit x86 devices and some emulators |
| `universal` | Combined compatibility build; larger download |

For most modern Android phones, choose **arm64-v8a**. Install APKs only from this repository's Actions or Releases pages. Android may display a sideloading warning because development builds are not distributed through Google Play.

There is no stable public release yet. Release downloads will be published on the [Apex Releases page](https://github.com/Kaizen6669/Apex-Downloader/releases) when they are ready.

## Features

### Download management
- Download audio, video, playlists, and supported media from websites handled by yt-dlp.
- Paste or share a URL into Apex to start a download.
- Use quick download, bulk download, and text-file URL input.
- Queue multiple jobs, schedule downloads, and control concurrent downloads.
- Pause, resume, retry, search, and review download history.
- Monitor selected channels and playlists for new content with source observation.

### Media tools
- Trim videos using timestamps or chapters.
- Crop videos and split media by chapters.
- Embed subtitles, metadata, chapters, and thumbnails.
- Burn subtitles into video files.
- Edit audio and video metadata.
- Use filename templates and organize output into folders.

### Advanced controls
- Run custom yt-dlp commands using saved command templates.
- Use the built-in terminal and bundled command-line tools.
- Import browser cookies for sites where you are authorized to access the content.
- Configure extractor options, YouTube PO-token providers, and yt-dlp update channels.
- Use Python, FFmpeg, and supported JavaScript runtimes for extraction and processing tasks.
- Integrate with Android intents and automation apps.

### App experience
- Material You interface with theme and navigation customization.
- Incognito mode and download logs.
- Backup and restore app data.
- Manage temporary files and downloaded content.

Feature availability can vary by build flavor, bundled packages, Android version, and the target website.

## Screenshots

<div align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" width="30%" alt="Apex screenshot 1" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" width="30%" alt="Apex screenshot 2" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03.png" width="30%" alt="Apex screenshot 3" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04.png" width="30%" alt="Apex screenshot 4" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05.png" width="30%" alt="Apex screenshot 5" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/06.png" width="30%" alt="Apex screenshot 6" />
</div>

## Requirements

- Android 7.0 (API 24) or newer.
- Internet access for supported online services.
- Additional storage space for downloaded media and optional processing packages.

## Build from source

Apex is an Android Studio/Gradle project.

1. Install Android Studio and a Java 17 JDK.
2. Clone this repository:
   ```bash
   git clone https://github.com/Kaizen6669/Apex-Downloader.git
   cd Apex-Downloader
   ```
3. Check out the development branch:
   ```bash
   git checkout apex-dev
   ```
4. Open the project in Android Studio and allow Gradle to sync.
5. Build the GitHub debug APK:
   ```bash
   ./gradlew :app:assembleGithubDebug
   ```

The generated APKs are written under `app/build/outputs/apk/`. ABI-specific APKs are generated by the configured Gradle splits.

Do not commit signing keys, passwords, API tokens, or local configuration files. Release signing must use a private Apex signing key supplied through secure build configuration.

## Project identity

| Property | Value |
| --- | --- |
| App name | Apex |
| Android application ID | `com.apex.downloader` |
| Minimum Android version | Android 7.0 (API 24) |
| License | GNU GPL v3.0 |

## Privacy and security

Apex does not include usage analytics, advertising trackers, or user profiling. App data such as history, logs, settings, and backups is stored locally for the relevant features. Network requests are made to media websites and services required by enabled features.

Read the [Apex Security and Privacy Policy](SECURITY.md). Report security issues through the [Apex issue tracker](https://github.com/Kaizen6669/Apex-Downloader/issues).

## Contributing

Bug reports, testing feedback, documentation improvements, and code contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.MD) before opening an issue or pull request.

Please include your device model, Android version, Apex version, relevant logs, and clear reproduction steps when reporting a problem. Remove private URLs, cookies, tokens, and personal data from logs before sharing them.

## Credits and upstream notices

Apex is an independent fork based on [YTDLnis](https://github.com/deniscerri/ytdlnis), created by Denis Çerri. The project builds on that work and on yt-dlp, Android libraries, and other open-source components.

Apex is not the official YTDLnis project and is not affiliated with its original maintainers. Existing copyright notices and license obligations are retained. See [LICENSE](LICENSE) and the notices included with the source and third-party components.

## License

Apex is distributed under the [GNU General Public License v3.0](LICENSE). If you distribute modified versions, comply with the license terms, including providing the corresponding source code and preserving required notices.
