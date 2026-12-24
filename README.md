<div align="center">

<img src="logo.jpg" alt="Anisu logo" width="120" height="120" />

# Anisu

**An Android anime client built around AniList: browse, track, stream and download, with sources you choose.**

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![Version](https://img.shields.io/badge/version-1.2.4-blue)

<br>

[![Get it on Orion Store](https://raw.githubusercontent.com/RookieEnough/Orion-Store/refs/heads/main/assets/orion-badge.png)](https://rookieenough.github.io/Orion-Data/app/?id=anisu)

</div>

---

## 🎌 What is Anisu?

**Anisu** is a native Android app that puts your AniList account, the airing schedule, news and playback in one place. It ships with **no video sources of its own**: you add extension repositories, and Anisu finds each episode in every source you have enabled, so you can play whichever stream works best for you.

- **Package ID:** `com.ansu.anime`
- **Minimum Android:** 8.0 (API 26), target API 35
- **Source code:** <https://github.com/Ansu216/Anisu>

---

## ✨ Features

<table align="center" width="100%">
<tr valign="top">
<td width="50%">

### 🧭 Discover and track
- **Home:** Looping hero banner, Continue Watching, trending and seasonal shelves, "Your Next Watch" recommendations based on what you watch, and banners for newly released titles.
- **Search:** Filters, grid or list view (your choice is remembered), romaji-name matching, and an optional per-source search.
- **Schedule and News:** Airing calendar and an Anime News Network feed.
- **My Space:** Sign in with AniList and view Favourites, Watching, Planning and Dropped lists with progress bars, plus Sync.
- **Details page:** Episodes, trailers (sub, dub and others), characters, comments and discussions, English titles and clear-logo artwork. Unreleased titles show a "Notify me" button instead of playable episodes, and movies show their duration with a "Play movie" button.
- **Notifications:** Inbox at the top of Home for new episodes of titles you are watching and newly released titles.

</td>
<td width="50%">

### 🎬 Watch & Downloads
- **Pluggable sources:** Loads Aniyomi-compatible extension APKs (extension library versions 12 to 17) from the repositories you add, matching the same episode across every enabled source.
- **Source picker:** Tap an episode to choose from every stream found, grouped by extension. Tap to play, hold to download.
- **Smart stream choice:** Set a preferred quality (Any, 1080p, 720p, 480p, 360p) and language (Sub or Dub); Anisu starts from those, remembers the source that worked for each show, keeps a manually picked stream for the next episodes, and uses a drag-to-order **streaming priority** list to break ties.
- **Player (Media3 / ExoPlayer):** Side panels for Sources, Audio, Subtitles and Episodes (landscape and portrait), subtitle offset, size, position and rounded-bar background, double-tap and swipe gestures, brightness and volume gestures, AniSkip intro/outro buttons, a Nuvio-style pause overlay and picture-in-picture.
- **Downloads:** Save episodes offline along with every subtitle the source offers (including embedded stream subtitles, with dubs borrowing sub stream subtitles when none are listed). Live progress in **Your downloads** and notifications.

</td>
</tr>
<tr valign="top">
<td colspan="2">

### 🎨 Make it yours
- **Appearance:** Nav-bar frosted blur and roundness, custom fonts (including a separate subtitle font).
- **Content filter:** Built-in adult-content filter that keeps 18+ sources and titles out of search and blocks them from streaming.
- **Maintenance & diagnostics:** Manual and automatic backup/restore, self-updater (stable releases and nightly builds), and an in-app diagnostics log.

> **Note:** Extension support is currently the Aniyomi format only. Other formats (for example Cloudstream plugins) are planned, not built.

</td>
</tr>
</table>

---

## 📲 Install

Download the newest APK from the project's **Releases** page, or a nightly build from the `apk-nightly` branch, and install it on your phone. Android may ask you to allow installing from your browser or file manager the first time. After that, Anisu can update itself from **Settings > About / Updates**.

### 🧩 Add sources

Anisu does not include, host, provide or recommend any streaming sources or repositories. Extensions are made by independent third parties, and you decide what to add. To use them:

1. Open **Extensions**.
2. Add an extension repository: paste the address of its `index.min.json` file from a source you trust and are allowed to use.
3. Install the extensions you want from **Available**, and use **Test** on an installed one to check that it can find episodes and streams.

> You are responsible for the repositories and extensions you add and for making sure your use of them is lawful where you live. Please do not ask for, post or share links to specific repositories or sources in this project's issues, discussions or community chats.

---

## 🛠️ Build from source

You need **JDK 21**, the Android SDK (`platforms;android-35`, `build-tools;35.0.0`) and a network connection on the first run.

```bash
git clone [https://github.com/Ansu216/Anisu.git](https://github.com/Ansu216/Anisu.git)
cd Anisu
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

./gradlew assembleDebug                               # debug APK
./gradlew assembleDebug assembleRelease --console=plain # the full check, both variants
```
---
## 🙏 Data sources and credits

Anisu is built on the work of others. The in-app **License and attribution** screen lists them all; the main ones are:

| Source / Project | Role & Attribution |
|---|---|
| **[Anime4K](https://github.com/bloc97/Anime4K)** by bloc97 | AI upscaling shaders in the player, used under the MIT License. |
| **[AniList](https://anilist.co)** | Accounts, lists, titles, schedules, comments and discussions via its public GraphQL API. Metadata and images belong to AniList and their owners; used free of ads/paid features under AniList's [terms of use](https://docs.anilist.co/guide/terms-of-use). |
| **[MyAnimeList](https://myanimelist.net)** / **[Jikan](https://jikan.moe)** | English titles, trailers and IDs. |
| **[TMDB](https://www.themoviedb.org)** | Posters and artwork (uses the TMDB API, not endorsed or certified by TMDB). |
| **[ani.zip](https://ani.zip)** & **[Kitsu](https://kitsu.app)** | Episode titles, thumbnails, logos (`ani.zip`) and ID mappings (`Kitsu`). |
| **[AniSkip](https://api.aniskip.com)** | Intro and outro timestamps. |
| **[Anime News Network](https://www.animenewsnetwork.com)** | News headlines. |
| **[Aniyomi](https://github.com/aniyomiorg/aniyomi)** & **[Tachiyomi](https://github.com/tachiyomiorg/tachiyomi)** | Open-source work (Apache License 2.0) defining the extension format. `eu/kanade/tachiyomi/` re-implements the extension API; credit to their authors, contributors, and extension developers. |
| **Open-source libraries** | Jetpack Compose, Media3 / ExoPlayer, OkHttp, Coil, Room, Jsoup and others, each under its own licence. |
| **[Nuvio](https://share.google/q1lx2TTjlIleRqFr1)** | Inspiration behind the animations and the navigation bar. |
| **[CornCastle](https://github.com/mjlanddev/CornCastle-Anime-APP)** | Inspiration behind the details page and the schedule screen. |

_Contributors are listed in the app (**Settings > Contributors**) and read from [`contributorsansu.json`](contributorsansu.json); open a pull request to add yourself._

---
## ⚠️ Disclaimer

Anisu is an independent, free and non-commercial client application. It does not host, store, upload or distribute any video content, and it ships with no sources, repositories or links to any. It is **not affiliated with, funded, authorized, endorsed by, or in any way associated with** AniList, MyAnimeList, TMDB, Kitsu, Aniyomi, Tachiyomi or any extension, repository or content provider.

Anime information and artwork come from the services credited above and belong to them and their respective owners. All trademarks, service marks and names belong to their respective owners and are used only to give credit. Any video content is provided by third-party extensions that you choose to install yourself; the developers of Anisu have no control over it and do not endorse it. You are solely responsible for what you add and for following the copyright laws of your country.

If you are a rights holder and believe something in this repository infringes your rights, please open an issue or contact the maintainer and it will be looked at promptly.

---

## 📄 License

See the [LICENSE](LICENSE) file in this repository for details.

---

<div align="center">

### Community & support

Report bugs, propose features or contribute code on GitHub.

<a href="https://github.com/Ansu216/Anisu/issues/new/choose">
  <img src="https://img.shields.io/badge/Report%20a%20bug-EF4444?style=for-the-badge&logo=github&logoColor=white" alt="Report a bug">
</a>
<a href="https://github.com/Ansu216/Anisu/pulls">
  <img src="https://img.shields.io/badge/Pull%20requests-38BDF8?style=for-the-badge&logo=github&logoColor=white" alt="Pull requests">
</a>
<a href="https://github.com/Ansu216/Anisu/releases">
  <img src="https://img.shields.io/badge/Releases-4CAF50?style=for-the-badge&logo=github&logoColor=white" alt="Releases">
</a>

<br><br>

<sub>Made with ❤️ by <a href="https://github.com/Ansu216">Ansu216</a></sub><br>
<sub>⭐ Star this repo if you find it useful!</sub>

</div>