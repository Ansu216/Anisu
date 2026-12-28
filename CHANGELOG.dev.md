# Changelog (developer)

All technical changes to this project, written for whoever works on the code next.
`CHANGELOG.md` says what changed for the person installing the APK; this file says how it
was done. The method is the one `PiBOH/vivi-music-de` uses: **this file is the source** and
`CHANGELOG.md` is generated from it by `scripts/split_changelog.py`, never edited by hand.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

**How this file is used**

- Write the entry here once: a tagged, bold one-line head and the whole account indented
  under it. Then run `python scripts/split_changelog.py`; the short file keeps the head.
- Every bullet is tagged with the surface it changes: `- [APK] …`. Anisu has one surface,
  so every entry starts with `[APK]`.
- Categories are the Keep a Changelog ones, in order: `### Added`, `### Changed`,
  `### Deprecated`, `### Removed`, `### Fixed`, `### Security`. Omit the empty ones.
- `

## [Unreleased]

### Changed

- [APK] Version is now 1.4.1.

### Changed

- [APK] **Livelier anime picker.** Curved wheel with a sliding highlight and ticks, a spinning poster arc, a flip reveal and turning step transitions. Not build-tested.

### Fixed

- [APK] **Build failure.** Corrected the `AppContainer` import in `TvMotion` and the focus ring call in `TvSupport`. Made the artwork retry helper visible to `TvMotion` and opted in to the recomposer API.

### Added

- [APK] **Quick settings.** Incognito mode and a switch to turn off animations, at the top of Settings. Not build-tested.

### Changed

- [APK] **Search typing animation** matches the reference video. The anime picker is now behind a Developer options switch, and the Christmas controls are gone from that screen. Not build-tested.

### Added

- [APK] **Anime picker.** Choose a genre and year on a curved wheel and get a random show. On phones it opens from a circle that appears beside the bottom bar on Search. Not build-tested.

### Fixed

- [APK] **Welcome card on Android TV.** The remote now stays on the card instead of scrolling the screen behind it. Not build-tested.
- [APK] **Player panels on Android TV.** Closing a panel returns the remote to the button that opened it. Not build-tested.
- [APK] **4K upscaling on Android TV.** The video layer is now requested at 4K on 4K screens, so the upscaled frame is no longer shrunk to 1080p. Not build-tested.
- [APK] **Saved picture effects apply when the player opens.** They are now set before the first prepare. Not build-tested.

### Changed

- [APK] **Smoother TV animations.**
  Cached TV detection, shine gradient, shapes and ripple strokes; fewer recompositions in the backdrop and pause screen. Not build-tested.
- [APK] **Lighter phone animations.** Shimmer, spinner, header lights, refresh flake, frost and poster entrance redo less work per frame. Not build-tested.
- [APK] **Less work during playback and at launch.** The player no longer recomposes as a whole on each position tick; rarely used services in `AppContainer` are created on first use. Not build-tested.

### Added

- [APK] **AI upscaling (Anime4K) in the player.**
  `Anime4kUpscaler.kt` runs the mpv CNN x2 shaders from `assets/shaders/`. The chips appear only when the files are present. Not build-tested.

- [APK] **All Christmas extras are on for everyone from 25 December to 6 January, including the tablet navigation rail.**
  Developer options no longer hold them back in that window. `TabletNavRail` uses `ChristmasNavIcon` and icicles. Version code 2026122502. Not build-tested.

- [APK] **Titles with no picture show a coloured card with "No image found".**
  `NoImageBanner` draws a flat colour (picked by title) and a soft circle instead of the gradient; `AnimeCard` uses it when there is no poster. Not build-tested.

- [APK] **News articles open in an in-app reader.**
  A news card now opens `NewsReader.kt` (a full-screen WebView dialog) instead of the browser, restyled as a reader view (hero image, title, reading time, article only) with a reading progress line and a floating pill for close, text size, original page, share and Open in browser. The pill closes into a small progress circle while reading on, opens again on scroll up, squishes on press and gains Back to top. Not build-tested.

- [APK] **Filter extensions by language on the Extensions screen.**
  A chip row under the header in `ExtensionsScreen.kt` picks one or more languages for both tabs; `All` clears it. Saved in the `extension_filters` preferences. Picks absent from a tab are ignored there, and broken packages stay visible. Not build-tested.

- [APK] **Tablet mode has its own layouts and turns on by itself on large screens.** New poster sizes (six across, four upright), an upright hero banner and 16:9 art in landscape, two-column Schedule and News, a three-column My Space list, Settings as list and detail, the phone layout in narrow split-screen windows, keyboard play and skip in the player, and a fix for hero titles overlapping on two lines.

- [APK] **The last Christmas animations, five more switches in Developer options.** (9) `player`: `LogoSnow` falls faintly over the paused picture and the Skip intro/outro chip gets a `GiftGlyph` whose lid hops. (10) `gift`: `GiftProgress` replaces the episode download button's ring (red rises in the box with the download, the lid pops open when it is saved). (11) `sleigh`: three quick taps on the logo in About fire `ChristmasEvents.sleigh` and `SleighOverlay` (shown over the whole app by `ChristmasAnsuTheme`) flies Santa across the screen; `crack`: a long press on an ice-framed poster cracks the ice (watched in `iceFrame`, never consumed). (12) `countdown`: `ChristmasCountdownChip` on Home counts the days to 25 December (1 to 25 December only) and throws confetti on the day.

- [APK] **Four more Christmas animations, each with its own switch in Developer options.** (5) `headerlights`: `Modifier.fairyLights()` on `ShelfHeader` draws a sagging string of twinkling bulbs above each shelf title. (6) `seestar`: `SeeAllStar` replaces the shelf arrow with a pulsing gold starburst; a press (watched without being consumed, so the click still opens the page) sends a ring of sparkles out of it. (7) `frost`: `FrostEdges(active)` grows frost from the four corners while Home or Search is loading and melts it afterwards. (8) `hero`: both details pages get `LogoSnow` over the banner and `Modifier.icicles()` hanging under the title. The ids are listed in `ChristmasFx.all`.

- [APK] **Four Christmas animations, each with its own switch in Developer options (Christmas animations).** `AppearancePrefs.christmasFx` (a set of ids, key `christmas_fx`, cleared when Developer options are locked) feeds `LocalChristmasFx`, provided by `ChristmasAnsuTheme` in `MainActivity`; `ChristmasFx.all` lists the switches. (1) `startup`: the Santa hat wobbles as it lands and `LogoSnow` falls over the logo. (2) `refresh`: `SnowflakeRefreshIndicator` replaces the pull-to-refresh indicator on Extensions, turning with the pull and spinning while it loads. (3) `spinner`: `ChristmasProgress` replaces the indeterminate `CircularProgressIndicator` calls (31 call sites) with a ring of chasing fairy lights; calls with a `progress` stay as they were. (4) `tabbar`: `Modifier.snowCap` on the selected tab icon and `Modifier.snowDust` along the bar's top edge.

- [APK] **Developer options can dress list-view cards for Christmas.** `Modifier.christmasCard(corner)` (new `ChristmasCard.kt`) draws, on top of a list card, a string of twinkling fairy lights along the top edge and a snow drift rising toward the right-hand corner with a small tree standing on it. One looping clock is read only while drawing, so lists never recompose for it. `AppearancePrefs.christmasListCards` (key `christmas_list_cards`, default off, cleared when Developer options are locked) is the `Christmas list cards` switch in `DeveloperOptionsScreen`; `AnsuNavGraph` provides `LocalChristmasCards` (`christmasListCards && developerUnlocked`). Applied to the Search list row and the My Space list row.

- [APK] **Developer options can dress vertical posters in an ice frame.** `Modifier.iceFrame(corner)` (new `IceFrame.kt`) draws, on top of the poster, a thin uneven ice border, a thicker crystal patch with a snowflake on the top-left corner and a small gift on the bottom-left corner, all scaled from a 200 x 300 design so it fits any poster size. `AppearancePrefs.iceFrame` (key `ice_poster_frame`, default off, cleared when Developer options are locked) is shown as an `Ice poster frame` switch in `DeveloperOptionsScreen`, and `AnsuNavGraph` provides `LocalIceFrame` (`iceFrame && developerUnlocked`). Applied to `AnimeCard`, the feed page, search grid, person page and both related-poster rows. The frame is static on purpose, so long poster lists stay cheap.

- [APK] **CloudStream plugins that use the GM Player extractor or the Cloudflare interceptor now load.**
  SoraStream — and every plugin built on its `SoraExtractor` — referred to two classes CloudStream keeps in its *app* module, not in the library Anisu vendors: `com.lagradost.cloudstream3.extractors.GMPlayer` and `com.lagradost.cloudstream3.network.CloudflareKiller`. The plugin class then failed verification, `CloudStreamExtensionLoader` reported `Missing class …`, and the whole plugin was dropped. Measured on the 1.3.1 release APK with `SoraStream.cs3` (v228): of the 459 `com.lagradost`/`com.hexated` descriptors that dex references, exactly those two were neither defined in the APK nor by the plugin itself (`dexdump -f` class descriptors diffed with the APK's, then with the plugin's own). Both are now vendored under the same package names — `cloudstream/src/main/kotlin/com/lagradost/cloudstream3/extractors/GMPlayer.kt` (upstream v4.6.0 `GMPlayer.kt`, parsing through this library's `parsedSafe`) and `.../network/CloudflareKiller.kt` (interceptor that replays the `cf_clearance` cookie the WebView jar already holds; the WebView challenge solve is deliberately not ported, since `intercept()` may not run a second client call) — and `GMPlayer()` joined the `extractorApis` list, so a gmplayer link resolves for any provider. **Constraint:** these are the two classes one plugin family needed; other CloudStream app-module classes are still absent and still show up as `Missing class …` on the extension card.

- [APK] **A picture enhancer button in the player.**
- [APK] **Search list view has smaller posters, a synopsis, squarer tags and a dimmed banner.**

- [APK] **The update screen shows the version code of the build it is updating to.** `AvailableUpdate.versionCode` (new, nullable) is filled from the nightly manifest in `UpdateChecker`; `UpdateScreen` shows `1.2.10-nightly (2026120804)` after the arrow. Stable releases publish no code, so they show the name only.
- [APK] **Every supported language now covers all 46 translatable strings.** `app_name`, `app_tagline`, `download_channel_name` and `download_channel_description` existed only in `values/strings.xml`; the 14 `values-*` folders (`ar`, `bn`, `de`, `es`, `fr`, `hi`, `in`, `it`, `ja`, `ko`, `pt-rBR`, `ru`, `tr`, `zh-rCN`) now ship their own copy, so each language has all 46 keys of `strings.xml` and `ui_strings.xml` (checked with a key-parity script, 46/46 in every folder). **Constraint:** only these 46 keys go through Android resources; the rest of the UI text is written directly in Kotlin (`Text("...")`) and stays English until it is extracted, which is a separate, much larger change.
- [APK] **Developer options can turn the start-up animation off.** `AppearancePrefs.startupAnimation` (key `startup_animation`, default on) and a `Start-up animation` switch in `DeveloperOptionsScreen`; `MainActivity` now takes the first value of `showStartup` from it, so with the switch off the app opens straight on the content and the welcome / Christmas cards come up at once. The App icon screen's own preview still plays the animation.
- [APK] **Developer options can hold every seasonal theme off.** `AppearancePrefs.seasonalDisabled` (key `seasonal_theme_disabled`) with `setSeasonalDisabled`; the seasonal row in `DeveloperOptionsScreen` is now `Auto`, `Off`, then Christmas, Halloween and Easter. `Off` skips the calendar entirely: no seasonal accent, background or logo. Picking `Auto` or a season clears the flag, and so does turning Developer options off (`lockDeveloperOptions`), so no theme is left stuck on.
- [APK] **Developer options can force every background, including the seasonal ones.** A `Background animation` row in `DeveloperOptionsScreen` lists all `BackgroundStyle.entries` (None, Circles, Triangles, Material shapes, Cherry blossom, Snowfall, Cute bread, Halloween, Easter eggs) as chips and writes the pick through `AppearancePrefs.setBackgroundStyle`, so the snow, pumpkin and egg animations can be checked at any time. The Appearance picker itself still hides the seasonal styles.
- [APK] **A Bread launcher icon, a bread opening animation, and nine kinds of bread in the Cute bread background.** (1) `AppIcon.BREAD` ("Bread", alias `LauncherBread`, `ic_launcher_bread[_round].xml`, art `drawable-nodpi/ic_launcher_art_bread.png`): a toast slice with a pat of butter, the Anisu A in toasted brown on the crumb, pink cheeks and two sparkles on a warm dark background. (2) `StartupAnimation` for the Bread icon: the A pops up out of a toaster on a bouncy spring (`pop`, with a small tilt) on a slice of toast (`drawToastSlice`); the toast then slides away (`toastOut`) as the dark A turns white, and the letters of the name are cream and swell up from their baseline like dough (`RevealLetter(rise = true)`). `IconBackdrop` for Bread: warm brown gradient and glow, tiny toast slices, buns and crumbs drifting up (`breadDrift`) and wisps of steam over the logo (`steam`). (3) `BackgroundStyle.BREAD` now draws twenty breads from ten kinds in `BackgroundAnimation.kt` (`drawBread`): toast, bun, sandwich, croissant, baguette, pretzel, cinnamon roll, pan loaf, melon pan and bagel, all with the same face; `drawBreadFace` takes a `faceScale` so narrow breads get a smaller face. Not build-tested.
- [APK] **Each launcher icon opens the app on its own background.** `StartupAnimation` reads the active `AppIcon` and draws `IconBackdrop` behind the name: falling petals (Sakura), rising hearts (Kitty, Lavender), twinkling sparkles (Candy, Peach), and stars, a moon and a shooting star with a gold name (Midnight). Kitty also pops cat ears onto the A. The Classic icon keeps the plain black opening. App icon has a Preview opening animation row.
- [APK] **Choose your launcher icon (Settings > Appearance > App icon).** Seven icons: the classic one plus Sakura, Kitty, Candy, Lavender, Peach and Midnight. Each is an `activity-alias` in the manifest (`LauncherDefault`, `LauncherSakura` ...) with its own adaptive icon in `mipmap-anydpi-v26` and its art in `drawable-nodpi/ic_launcher_art_*.png`. The launcher intent filter moved from `MainActivity` to the aliases so only one icon shows; `AppIcons.apply` enables the chosen alias and disables the rest without killing the app.
- [APK] **The Streaming details page can open with a vertical hero.** `AppearancePrefs.verticalHero` (default off, key `vertical_hero`) and a `Vertical hero banner` toggle in Settings > Appearance > Details page, shown only with the Streaming layout. `StreamingDetailsScreen` passes the show's portrait cover (`details.posterUrl`, then `anime.posterUrl`) to `DetailsHero(vertical = true)`: a 3:4 frame (the wide hero is 4:3), cropped from the top, with the bottom fade starting lower so the cover's faces stay clear; a title with no cover keeps the wide banner. The Classic layout is untouched. Not build-tested.
- [APK] **The Streaming details page has Tags, Ratings and Popularity sections, and a new section order.** `AniListApi.getMediaDetails` also asks for `tags { name rank isMediaSpoiler }`, `rankings { rank type allTime year season }`, `stats { scoreDistribution { score amount } }`, `studios(isMain: true)` and the viewer's `mediaListEntry.score(format: POINT_10_DECIMAL)` in the same request; `AniListMediaDetails` gained `tags`, `rankings`, `scoreDistribution`, `studios` and `userScore` (all with defaults; spoiler tags are dropped). New `ui/details/DetailsInfoSections.kt`: `DetailsTagsSection` (outlined chips, five shown, a `+N more` chip expands the rest), `DetailsRatingsSection` (5-to-1 star bars, each star covering two of AniList's ten score points, a percent per bar, the number of ratings, and an `Add your rating` button), `RatingDialog` (five stars with half steps, saved as 0-10), `DetailsPopularitySection` (the all-time and whole-year ranking lines in one outlined box) and `DetailsStudiosSection` (icon tiles). No doughnut chart yet, on purpose. `StreamingDetailsScreen` Overview order is now: description, genres, Tags, Trailers, Ratings, Popularity, More from this Show (was Seasons & More), More Like This, Characters (was Cast), Staff, Studio. The rating is saved with the new `AniListApi.saveScore` (`scoreRaw`, which ignores the account's score format) through `AniListRepository.setScore` and `DetailsViewModel.setScore` (optimistic, reverted on failure); signed out, the button shows a toast asking to sign in, because ratings live on AniList and the on-device list has no score column (a Room migration was not worth it for this). The Ratings section is hidden for titles that are not released yet. The Classic layout is untouched. Not build-tested.
- [APK] **Sources behind a captcha can be solved by hand.** `CloudflareInterceptor` still tries its hidden WebView first (now waiting 20 s instead of 30); if that cannot get through, `CaptchaCoordinator` (new, one request per site, 60 s quiet period after a refusal) hands the request to `CaptchaOverlay` in `MainActivity`: a "Verification needed" card, then a full-screen WebView on the site using the same user agent as the requests. It closes by itself when `cf_clearance` appears (or on Done), and the blocked request is repeated with the cookie from the shared jar. Extensions > hold a source > **Verify in browser** opens the same page directly. Only Aniyomi-style sources go through this; Cloudstream plugins use the app's plain client, which has no Cloudflare handling.
- [APK] **Installed sources that need a captcha show a Verify button, and a notification announces them.** `SourceTester.checkSite` (already run for every installed source when the list opens) now sends the app's user agent and the Cloudflare cookie from the shared store, and reports `SiteStatus.NeedsVerification` for a `cf-mitigated: challenge` answer or a 403/503 from Cloudflare. The card then shows **Verify** beside Test (opens `CaptchaCoordinator.openManual`); solving a captcha bumps `CaptchaCoordinator.solved`, which re-runs the site check so the button goes away. `CaptchaNotifier` (new, channel `ansu_source_verification`) posts a system notification once per site when a source is first found to need it, and forgets the site when it checks out again. The "Verify in browser" entry in the hold menu now only appears for Aniyomi-style sources (Cloudstream plugins and the demo source cannot use the cookie).
- [APK] **Intro and outro are cut into the seek bar, whichever style is chosen.** `SeekMarker` carries a `SeekMarkerKind` set from the `SkipType` in `toSeekMarkers`. `Modifier.seekCuts` in `PlayerSeekBarStyles.kt` clears a small gap through the bar at the start and end of each intro / outro (offscreen layer, `BlendMode.Clear`) and tints the stretches between them with the accent at 32% (`BlendMode.SrcAtop`, so only the bar itself is painted), applied to the Classic bar and to `StyledSeekVisual`. Chapters skips it, since it already cuts the bar at the markers. The Settings previews show no markers.
- [APK] **The player's episode list falls back to the series art, and long episode descriptions collapse.** `EpisodeRow` takes `fallbackImageUrl` (`state.anime?.bannerUrl ?: posterUrl`) at its three call sites; `EpisodeInfoPane` limits the description to three lines with a More / Less toggle.
- [APK] **The details page has two layouts to choose from.** `DetailsScreen` is now a dispatcher over `ClassicDetailsScreen` (the previous page, unchanged) and `StreamingDetailsScreen` (the 1.2.8 page), picked by `AppearancePrefs.detailsLayout` (`DetailsLayout.CLASSIC` default / `STREAMING`). The Appearance screen has a "Details page" group with the two chips.
- [APK] **Comments under the player can be turned off when the Streaming layout is chosen.** `AppearancePrefs.portraitComments` (default on) gates `EpisodeCommentsSection` / `MovieCommentsSection` in `EpisodeInfoPane`; the toggle is only drawn while the layout is Streaming, and with Classic the comments always show.
- [APK] **Home rows can be reordered and hidden.** New `HomeLayoutPrefs` (order and hidden keys in SharedPreferences) and `HomeLayoutScreen` (route `Dest.HOME_LAYOUT`, opened from Settings). `HomeScreen` renders the sections after the hero in the saved order; the New Anime / New Movies banners stay attached to their Upcoming rows.
- [APK] **Each home row has an arrow beside its name that opens a vertical page of everything in it.** `ShelfHeader` takes `onSeeAll` and draws a chevron at the right end of the header, level with the name (the whole header is tappable); the Home rows pass it. New route `Dest.FEED` (`feed/{name}`, `feedRoute`) opens `FeedPageScreen` (`ui/home/FeedPageScreen.kt`): a poster grid with titles, 3 columns (6 in Tablet mode), its own `FeedPageViewModel` paging the same AniList feed 30 titles at a time as the last rows come into view, with a retry card if a page fails. Not build-tested.
- [APK] **Swiping to seek shows the time you will land on and how far that skips.** While a horizontal swipe is in progress `PlayerGestureLayer` shows a centred bubble with the target time and a signed skip (for example 12:34 and +0:45), kept on screen for the whole swipe instead of a small "+Ns" that faded after 700 ms; it is clamped to the video's length. `PlayerGestureLayer` takes `positionMs` and `durationMs` for this. The seek bar itself is unchanged. Not build-tested.

### Changed

- [APK] **Every reset button now asks for confirmation.**
  New `rememberResetConfirm` (`ui/components/ResetConfirm.kt`) shows a `GlassAlertDialog` before the eight reset actions: appearance, navigation bar, subtitle style, both frosted blur buttons, search filters, home layout and source order. Not build-tested.

- [APK] **Home asks AniList once for its lower rows, and Developer options counts requests.**
  `PREFETCH_CHUNK` is 8 on phones, falling back to groups of 4 if the combined request fails. `requestSummary()` is shown in `DeveloperOptionsScreen`. Not build-tested.

- [APK] **Pictures reload from cache and news articles skip ads.**
  `AnsuApp` sets `respectCacheHeaders(false)`; `NewsReader` answers requests to known ad hosts with an empty response. Not build-tested or measured.

- [APK] **Unused code is removed.**
  Unused imports, dead declarations, `PlayerSettings.kt` and `DemoSource.kt`. Found by static search; not build-tested.

- [APK] **Version is now 1.3.9 (version code 2026122401).**
  Lines 1 and 2 of `version.txt`; the channel is unchanged.

- [APK] **Settings icons sit on a scalloped Material shape instead of a circle.**
  New `ui/components/CookieShape.kt`, used in `SettingsScreen.kt`, `GlassSettings.kt` and `AboutScreen.kt`. The signed-out account placeholder uses it too. Not build-tested.

- [APK] **Loading screens show placeholder skeletons instead of a spinner.**
  New `ui/components/Skeletons.kt` (poster, grid, list, text and home shapes, using the existing `shimmer()`);
  used on Home, row pages, search, schedule, news, My Space, people, docs, contributors, commits, comments,
  source picker and the movie entry. Inline button and download spinners are unchanged. Not build-checked.


- [APK] **Size and Speed now say what they chose.** Pressing the Size (aspect ratio) or Speed button in the player shows a small pill at the top of the picture for about a second and a half: "Fit to screen", "Stretched" or "Zoomed to fill", or the speed on its own ("1.5x", "2x"). `ModeHintPill` in `PlayerScreen`, in the same style as the 2x hold pill.
- [APK] **The Minimal player's Episodes pill shows real thumbnails.** In place of the library icon, `EpisodeStack` draws a pile of three small cards: the thumbnail of the episode playing in front, then the next two (the previous ones near the end of the show) peeking out behind, each a little smaller and fainter. An episode without a thumbnail uses the show's banner (else its poster), the same fallback as the episode list, or a plain card when the show has neither.
- [APK] **The Classic seek bar floats its handle like the Minimal bar.** `ClassicSeekVisual` (new, in `PlayerSeekBarStyles.kt`) draws the played part, a small gap, the handle, a gap, then the rest of the track, with the old Classic sizes; `PlayerSeekBar` uses it for the Classic style.

- [APK] **CloudStream plugin support is built from the library sources in the repository instead of a JitPack artifact.**
  `settings.gradle.kts` includes the new `:cloudstream` module (`cloudstream/`, the GPL-3.0 library sources from recloudstream with `commonMain` and `androidMain` merged into `src/main/kotlin`), and `app/build.gradle.kts` depends on it with `implementation(project(":cloudstream"))`; the JitPack artifact and its pin are gone. `gradle/libs.versions.toml` now declares only the libraries that module compiles against (Jackson 2.13.1, ksoup, Ktor HTTP, Rhino, NewPipeExtractor, NiceHttp 0.4.18, cryptography, kotlinx-io and kotlinx-datetime). The toolchain moved with the newer sources: Gradle 8.13, AGP 8.13.0, Kotlin 2.4.0, KSP 2.3.12, and `compileSdk = 36` in both modules. **Constraint:** AGP's bundled R8 prints `kotlin metadata` warnings for the Kotlin 2.4 classes during `assembleRelease`; they are non-fatal and the release APK is produced.

- [APK] **Nightly users are offered stable releases too.**
  `UpdateChecker.check` on `UpdateChannel.NIGHTLY` now runs `checkNightlyAndReleases`: it reads `nightly.json` and the latest GitHub
  release, and offers the newer of the two by `compareVersions`, with the winner's own `channel`, notes, APK URL and version code.
  So a stable release reaches an install on the nightly channel, labelled `Stable release` in `UpdateScreen` and the notification
  (both already label by `AvailableUpdate.channel`). A candidate whose version name is older than the installed one is dropped, so a
  nightly is never offered as an upgrade over an installed stable release of the same version (every nightly has a different commit,
  so the old commit check alone would have offered it). One side failing does not hide the other; the check reports a failure only
  when neither side answers. The `RELEASES` channel is unchanged: releases only.

- [APK] **A stable release shows its version code on the update page, like a nightly.**
  A release tag carries no code the way `nightly.json` does, so `UpdateChecker.releaseVersionCode` reads line 2 of `version.txt` at
  the release tag (`raw.githubusercontent.com/Ansu216/Anisu/<tag>/version.txt`, the ref checked against `SAFE_REF`) and fills
  `AvailableUpdate.versionCode`; `UpdateScreen` then prints `1.3.0 (2026120805)` after the arrow instead of the name alone. It is
  best-effort: when the file cannot be read the release is still offered, with its name only.

- [APK] **Settings names are consistent and correct: sentence case, accurate descriptions, one Language entry.**
  Every title and group label in the Appearance sub-screens and in Playback is now sentence case ("Seek bar style", "Picture in picture",
  "Use a different font for subtitles"). English `playback_sub` and `appearance_sub` describe what the screens hold now (subtitles
  live under Appearance, Playback also has downloads and privacy). The duplicate Settings > Language row is gone: Appearance >
  Language reaches the same screen. The unlock toast now says Appearance (Player and Layout), and stale "Settings > ..." paths in
  comments were corrected. **Constraint:** the 14 translated `playback_sub` / `appearance_sub` strings and the now unused
  `language_sub` still carry the old wording until they are translated; **not build-tested.**

- [APK] **Downloads are faster: each parallel part gets its own connection.**
  New `AppContainer.downloadClient` (HTTP/1.1 only, 32-connection pool, 30 s read timeout) is handed to `DownloadsRepository`
  instead of `streamClient`; HTTP/2 had squeezed all parallel segments onto one TCP connection per CDN host. `SEGMENT_THREADS`
  10 to 16. Playback still uses `streamClient`. **Constraint:** single-file MP4 sources still download on one connection
  (Media3 `ProgressiveDownloader`); **not build-tested or speed-measured.**

- [APK] **Multi-colour UI options.** `AccentPalette` gets an optional second colour (`end`) and nine blended palettes: Sunset, Ocean, Aurora, Berry, Lava, Neon, Forest, Candy and Galaxy. Theme > UI colour is split into Solid and Multi-colour rows. `AnsuColors` gains `AccentEnd` and `AccentBrush`; the first colour stays `AnsuColors.Accent`, so every existing use is unchanged, and the blend is drawn on progress bars (Continue Watching, downloads, My Space), selected My Space pills, the player seek bar and the theme preview.
- [APK] **Playback settings are regrouped, and Double Tap To Seek and Hold To Speed have no switch any more.** `PlayerStreamingScreen` now reads Starting playback (Auto Source, Faster Start), Preferred stream (quality, language), Source Priority, Gestures (swipe to seek, swipe controls), Picture in picture, Downloads and Privacy. `PlayerScreen` always passes `doubleTapSeek = true` and `holdSpeed = true` to `PlayerGestureConfig`, so a saved "off" from before can no longer leave them stuck off. `PlayerPrefs.doubleTapSeek` and `holdSpeed` are left in place, unused.
- [APK] **Settings > Appearance is a menu of tiles, each opening its own screen.** `AppearanceScreen` now only lists Theme, Navigation bar, Frosted blur, Layout, Subtitles, Player and Language, plus Reset Appearance. The old single page is split into `ThemeSettingsScreen` (UI colour, AMOLED Black, Background Animation, App Font, with a live mock-app preview), `NavBarSettingsScreen`, `FrostedBlurScreen` (`GlassFineTuneCard`), `SubtitleSettingsScreen` (preview, colours, size, position, subtitle font), `PlayerAppearanceScreen` (seek bar style with a looping control-bar preview, skip duration, hide next/previous, cast button, orientation lock), `LayoutSettingsScreen` (tablet mode, details page) and `LanguageHubScreen` (app language, title language). Seven new `Dest.APPEARANCE_*` routes in `AnsuNavGraph`.
- [APK] **Playback no longer repeats the subtitle, seek bar, skip duration, orientation, next/previous and cast settings.** They live only under Appearance now; `PlayerStreamingScreen` keeps gestures, Incognito (own "Privacy" group), preferred stream, PiP, downloads and source priority.
- [APK] **Home layout reorders by dragging.** `HomeLayoutScreen` uses the same drag list as the source priority (handle, slide animation, edge auto-scroll) instead of up/down arrows. `HomeLayoutPrefs.setOrder` saves a whole order at once.
- [APK] **The player's buttons no longer play a one-shot icon motion.** `PlayerControls.kt` goes back to `BouncyIconButton` and plain clickables (lock, back, rotate, settings, cast, previous/next episode, seek glyphs, play/pause, the Subs/Audio/Sources pills). `DynamicIcons.kt` stays, since the navigation bar and the tablet rail still use `DynamicNavIcon`.
- [APK] **The Outline seek bar style is gone.** Removed from `SeekBarStyle` along with its drawing branch; a saved `outline` choice reads as Classic through `fromKey`.
- [APK] **The save picker's droplets sit on a half circle around the button, with their names always showing.** `ArcLayout` in `SaveStatusPicker.kt` is now a half circle (up to 200 dp radius) centred on the save button and bulging toward the middle of the screen, first droplet straight above the button, last straight below, as drawn in the sketch; it slides along the screen edge when the button is near the top or bottom and shrinks to leave room for the names. Droplets burst out of the button in straight lines. Every name sits on the outer side of its droplet from the moment the droplet lands (`DropletLabel`, fading in with it); the one under the finger turns white (red for Remove). The droplet for the list the title is saved under, and the one under the finger, are white rotating four-sided cookies. Not build-tested.
- [APK] **The save picker animates faster.** Droplets pour out in about a third of the time (stagger 22 ms instead of 45 ms, stiffer springs), the frost and cookie come in at 170 ms, closing retracts in about 160 ms, and the hover cookie and name highlight react quicker. Not build-tested.

### Fixed

- [APK] **The details page no longer stays blurred after backing out of the player.**
  With predictive back the page composes while the player is still on top, so `previousBackStackEntry` named the page itself and it blurred itself. `AnsuNavGraph.kt` now finds the entry under it (`entryIdUnder`); `PosterExpandContainer` also refuses to blur its own entry. Not build-tested.

- [APK] **The news reader no longer shows the "Listen to audio version" box.**
  `NewsReader.kt`: the reader script removes Instaread elements and `instaread.co` is blocked. Not build-tested.

- [APK] **The news reader's floating bar is no longer cut off at the bottom.**
  `NewsReader.kt`: the dialog now draws edge to edge at full size and pads its content with the app window's `safeDrawing` insets. Not build-tested.

- [APK] **Fix the build: add the missing heart pop and rolling text animations.**
  `PopHeart` and `RollingText` were called but never defined; both are in the new `ui/components/PopAndRoll.kt`. Not build-tested.

- [APK] **A hand-picked Sub or Dub stream starts on the matching audio track.**
  `selectSource` follows the card's label when the person chose it. Not build-checked.

- [APK] **Sub or Dub stays the same across episodes and fallbacks.**
  Hand-picked language is honoured, a fallback no longer sticks, dub wait is 15 s, English labels and audio tracks
  count, and the matching audio track is selected. Not build-checked.

- [APK] **Search can use several sources at once, and 18+ titles from them are matched.**
  `searchInSources` merges the chosen sources; unmatched titles are re-asked without the AniList token when the
  18+ switch is on or the source name is adult. Not build-checked.

- [APK] **Source verification never pops up any more; it sends a notification instead.** A source's own request that hits a captcha no longer opens the "Verification needed" card: `CaptchaCoordinator.awaitManual` calls `onNeeded` (wired in `AppContainer` to `CaptchaNotifier`, once per site until it is solved or checks out) and the request fails at once with a message pointing at Extensions > Verify. Solving it there (`openManual`, the only thing that still shows the verification page) calls `onSolved` and takes the notification down. `CloudflareInterceptor` also only reacts to a real challenge page (`cf-mitigated: challenge` or the challenge wording), leaves a valid `cf_clearance` cookie alone for ordinary 403/503 errors, and counts a page that loads with no challenge as a success.

- [APK] **CloudStream plugin settings no longer leave a dimmed empty screen.** `PluginSettingsActivity` no longer dims behind itself (`Theme.Ansu.PluginSettings`), closes when a plain dialog it hosted is dismissed (window focus returns with no fragment left), and closes after 1.5 s with a message when the plugin showed nothing.

- [APK] **The app compiles again: the vendored CloudStream module was missing its logger and three YouTube extractors.**
  `:cloudstream:compileDebugKotlin` stopped on dozens of `Unresolved reference 'Log'` (every extractor imports `com.lagradost.api.Log`) and on `ExtractorApi` not resolving `YoutubeMobileExtractor`, `YoutubeNoCookieExtractor` and `YoutubeShortLinkExtractor`. New `cloudstream/src/main/kotlin/com/lagradost/api/Log.kt` declares the object once (the merged module has no `expect`/`actual`) and forwards `d`/`i`/`w`/`e` to `android.util.Log`; `YoutubeExtractor.jvmCommon.kt` gained the three `: YoutubeExtractor()` subclasses, each overriding `mainUrl` as upstream does. The `D8: Invalid output: …mergeProjectDexDebug\<n>` failure that followed was leftover dex intermediates from an interrupted build; removing `app/build/intermediates/dex` cleared it. `./gradlew assembleDebug` and `./gradlew assembleRelease` both finish green, and `aapt dump badging` still reports `com.ansu.anime` / `Anisu`.

- [APK] **The Bread opening animation no longer shows the toast as a flat square while it pops up.**
  In `StartupAnimation` the A box that carries the toast has a `graphicsLayer` alpha below 1 during the fade-in, so Compose
  rendered it offscreen and clipped the 1.75x wide toast to the box. It now uses `CompositingStrategy.ModulateAlpha` for Bread.
  **Not build-tested.**

- [APK] **Glass cards are even from top to bottom, and Settings has no divider lines.** `FrostedGlassCard` faded its fill and its rim toward the bottom, which left a thicker, darker band along the top edge of every card (Settings groups, the info panel) even with Top Specular Sheen at 0. The fill and the rim are now one even strength; the sheen slider still adds its highlight when raised. The divider lines between rows in Settings (`SettingsRow`, `GlassRow`, `GlassToggleRow`, `GlassContentRow`) are gone; `showDivider` is kept so callers still compile.
- [APK] **The app no longer shows through the start of a themed opening animation.** The themed backdrop faded in over a transparent base, so for about 0.3 s the real Home screen and nav bar were visible before the animation. `StartupAnimation` now sits on an opaque black base and the backdrop fades in over it.
- [APK] **Switching from Home to My Space no longer ghosts or pops.** Tab moves fade through instead of cross-fading: the page being left fades out in the first 90 ms and the new one fades in over the rest of the 230 ms, so Home's full-bleed hero is not seen through My Space. My Space also kept nothing between visits, so it opened empty and its seven lists, loaded one after another, popped in late. It now opens with the lists from last time (`MySpaceCache`, per account), refreshes behind them, and asks for the seven lists together.
- [APK] **The icon opening animations are no longer a bright flash in the dark.** The Sakura, Candy, Lavender and Peach backdrops were full-screen pastel gradients; they are now deep dark tints of the same colours with a dim glow behind the logo, coloured petals, hearts and sparkles instead of white ones, and a gentle fade in from black. Kitty is a little deeper. Classic and Midnight are unchanged.
- [APK] **Your UI colour and background animation are no longer overwritten by the season.** On every launch the Christmas, Halloween or Easter theme (from the calendar, or forced in Developer options) replaced the saved choice in memory, so a pick looked forgotten. `AppearancePrefs.resolveTheme` now lets a season fill in only what was never chosen; once a colour or animation has been picked it wins in every season. A season forced from Developer options still shows right away, and the next launch returns to your pick. Reset Appearance now calls `clearThemeChoice()` so the defaults (or the current season) apply again.
- [APK] **`Modifier.systemGestureExclusion` is now a local helper.** The Compose BOM in use (2024.12.01) has no `androidx.compose.foundation.layout.systemGestureExclusion`, so `PlayerControls.kt` failed to compile. `player/SystemGestureExclusion.kt` does the same through `View.systemGestureExclusionRects` (Android 10+, no-op below) and the import was removed.
- [APK] **"Choose another stream" now lists the other sources.** The Sources panel only draws `PlayerUiState.sources`, and that list can reach the player part-filled: the source picker hands over what it had when a stream was tapped (`SourcePick`), and a look-ahead for the next episode asks nothing more once it has started, so after a failure the panel held only the failed stream. New `PlayerViewModel.ensureAllSources()` runs `resolveSources(track = false)` when the Sources panel or sheet opens and the full lookup has not run (`fullLookupDone`, reset in `loadSources`, set after the normal lookup), merging new streams into the list by `triedKey` and the source ranking without touching what plays. `isCompletingSources` (a new field, not `isLoadingSources`, which would put the buffering screen over the error card) drives a "Looking for more sources…" footer in `SourcesPanel`. Skipped for downloaded episodes. Not build-tested.
- [APK] **Navigation icons no longer freeze mid-animation when tabs change, and their motion is much smaller.** `DynamicNavIcon` played its motion from a `LaunchedEffect(selected)`; changing tabs cancelled it half-way and left the `Animatable` at a mid value (a raised Home icon, for one). Deselecting now snaps the progress back to rest. `applyIconMotion` was cut down to a nudge of about 2 dp, a few degrees, or a scale change of under 10% (no flips, full turns or squash).
- [APK] **A missing description, banner, poster or avatar from AniList no longer causes an error.** `AniListApi` reads those JSON fields with `contentOrNull` instead of `content`, which throws on a JSON null.
- [APK] **The save picker's names no longer sit on top of their droplets, and touch targets match what is drawn.** The droplet positions were computed before the curve's own constants were initialised, so every slot collapsed onto the button's column: the names and the touch test used those wrong points while the droplets drew in the right place. Positions are now computed after the fields they use. Not build-tested.

- [APK] **The glow behind a character or staff page no longer scrolls away, and its hard edge is gone.** `PersonScreen`'s `FlowingGradient` was translated up with the first list item, so it vanished after one scroll; it now stays behind the page. Its blobs were larger than its 520 dp box and the canvas did not clip, so what spilled below the closing fade showed as a straight line across the page; the canvas is now `clipToBounds()`. Not build-tested.
- [APK] **Backing out of a character or staff page returns to that same search panel.** `openPerson` closed the panel before navigating, and the Search screen's own state is lost when it leaves composition, so Back landed on the anime results for the typed name. `SearchSession` now carries `reopenPanel`, `people` and `peopleFor`: the screen reopens the panel already expanded on the same chip, with the same typed name and the same results (no refetch). Not build-tested.

### Removed

- [APK] **Dead code removed: unused screens, sheets, helpers and the built-in demo source.**
  Deleted `DemoSource.kt` and `ExtensionManager.registerBuiltIn`/`builtInSources`, the whole of `ui/player/PlayerSettings.kt`
  (old subtitle/stream sheets), `SourceSelectSheet`, `SourceChip`, `TrackSheet`, `CharacterStaffSheet`, `PosterRow`, `TopPicksGrid`,
  `TopPickCard`, `MotionIconButton`, `CatalogRepository.buildHomeShelves` (and the `Shelf` model plus the unused
  `HomeViewModel` constructor parameter), `findEpisodesAcrossSources`, `ArtworkRepository.prefetch`, and a dozen unused
  constants, getters and setters. Found by a name-reference scan and re-checked with grep against the original tree; no
  behaviour changes. **Not build-tested.**

## [1.2.5] - 2026-12-03
### Added

- [APK] **The Characters and Staff searches keep their own history.** `SearchHistoryPrefs` takes a file name (`DEFAULT_FILE`, `CHARACTERS_FILE`, `STAFF_FILE`); `AppContainer` adds `characterSearchHistory` and `staffSearchHistory` next to `searchHistory`. `SearchScreen` picks the store for the current chip (`historyStore`), saves a name when a result is opened or the keyboard's search key is pressed, and `SearchPanel` shows it like the anime history (header with Clear all, matching entries while typing); tapping an entry fills the bar and shows its results in the panel. Not build-tested.

- [APK] **Hold the save button on the details page: the page frosts over and the list droplets pour out of it.** New `ui/details/SaveStatusPicker.kt` (`ListPickerController`, `SaveListButton`, `ListStatusPickerOverlay`) replaces the save button's dropdown in `DetailsScreen.PlayLikeRow`. A hold (long-press timeout, tracked in the button's own `pointerInput` so the finger keeps reporting after the overlay opens) frosts the page (`blurWhile(listPicker.active)` on the page `LazyColumn` plus a dark scrim), turns the button into a slowly rotating four-lobed Material cookie (`cookieInto`, radius = 1 + 0.16 cos 4a, the real button fades out by `ListPickerController.morph` so the swap is invisible) and sends one droplet per list (Watching, Planning, Completed, Paused, Dropped, Repeating, plus a bin for Remove only when the title is in a list) along an arc (`ArcLayout`, bends toward the roomier side of the screen, radius shrinks to fit narrow screens) with staggered springs: each starts as a speck on the button, is stretched along its path while it travels and grows until it sits in its spot, its icon fading in last. Sliding the finger within 34 dp of a droplet morphs it into the rotating cookie (hover amp spring) and fades its name in beside it (left or right, whichever has room); the cookie never sticks, it goes back to a ring when the finger leaves. Lifting on a droplet chooses it; lifting elsewhere leaves the picker open to tap (press shows the same hover), and a tap outside or Back retracts the droplets into the button. A plain tap on the button opens the same picker. Icons follow the reference recording (play, clock, check, pause, repeat rings; bin for Remove); Dropped, which lost the bin to Remove, is a custom ring with a falling arrow (`DroppedIcon`). Every moving part is an `Animatable` read in a graphics-layer or draw lambda, so nothing recomposes per frame. Not build-tested.

### Fixed

- [APK] **The bottom bar no longer shows the results' colours while the search panel is open.** In `SearchScreen` the `backdropSource(backdrop)` that the bar blurs used to wrap only the results column, so the panel (a sibling drawn above it) was never part of what the bar frosted and the bar kept blurring the posters hidden under the panel. The source is now a `Box` around the results column and `SearchPanel`; `StatusBarBlurFade` moved after it and is skipped while the panel is visible (the panel covers the status bar itself, and it would otherwise sample the panel). Not build-tested.
- [APK] **Schedule, News and My List scroll as one page.** The Schedule/News title, the day pills and the whole My Space header (banner, shortcuts, "My List" row, tabs) used to sit above the list in a `Column`, so on My Space the shows scrolled inside a strip at the bottom of the screen. They are now the first items of the single `LazyColumn` (`ScreenTitle`, `DayPillBar`, `MySpaceHeader`; the tablet grid uses a full-span header item), so they scroll away with the content; Schedule and News lists run under the status bar with `StatusBarBlurFade` and keep their bottom padding for the bar. Items got `contentType`s, the day's entries are `remember`ed per date, and My Space's sync lambda moved to `onSync`. Per-card glass sampling is unchanged; if scrolling is still choppy the next step is `sampleBackground = false` on these cards. Not build-tested.

## [1.2.4] - 2026-12-01

### Added

- [APK] **Christmas: the Santa hat is on the start-up logo, and a one-time Christmas card.** `StartupAnimation(season = ...)` takes the season (`MainActivity` passes `appearancePrefs.seasonalTheme.value`); during Christmas the A is wrapped in a `Box` that also carries `ic_emblem_christmas`, which drops onto the A's tip with a bouncy spring after the A fades in (`hatDrop`, 40 x 27 dp, offset -17 dp) and moves and scales with the A. `WelcomeOverlay(christmas = true)` reuses the welcome card with a Christmas title, message, sign-off ("Merry Christmas, Anisu Team"), buttons and the hat on the rotating badge (`RotatingLogoBadge(hat = true)`). `WelcomePrefs.hasSeenChristmas` / `markChristmasSeen` keep a per-year flag (`christmas_seen_<year>`, early January counts as the year before), so the card comes back every Christmas; `MainActivity` shows it after the start-up animation and after the welcome card, with the same background blur. Not build-tested.
- [APK] **Discord is in About > Anisu Community and on the welcome and Christmas cards.** New `ic_discord.xml` (blurple disc, white mark, same 24 dp footprint as `ic_telegram`; mark scaled 0.58 inside a `<group>`). `AboutScreen` gets `DISCORD_URL` (`https://discord.gg/FNdncUGUK`) and a Discord `GlassRow` under Telegram in the community panel, and the Links row now says "Telegram, Discord, repository, licence, issues". `WelcomeGlassCard` (shared by the welcome and Christmas cards) has a second outlined button under Telegram: "Join us on Discord", or "Join the party on Discord" on the Christmas card.

### Changed

- [APK] **The GitHub workflows run again, the hourly nightly skips idle hours, and signing can use repository secrets.** `apk-nightly.yml`, `release-apk.yml` and `extract-fix-zip.yml` moved from `.github/disabled_workflows/` to `.github/workflows/`, the only folder GitHub runs. Nightly: the `plan` job gets a `fresh` step that, on the hourly `schedule` run only, reads `nightly.json` on the apk-nightly branch and sets `build_needed=false` when it already carries this commit and both APKs (so an idle hour costs seconds and a failed build is retried next hour); push and manual runs always build. The `build` matrix stays (release and debug build in parallel) and one `publish` job pushes whichever APKs were built in a single commit (`stage-nightly.sh` now stages `artifacts/apk-release` and `artifacts/apk-debug` and no longer merges with the branch). `cancel-in-progress` is now `github.event_name != 'schedule'`, so the hourly run no longer cancels a build in progress. Signing: both workflows get a step that writes the `KEYSTORE_BASE64` secret to `keystore/anisu.jks` when it is set (a warning otherwise) and pass `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` to Gradle as `ORG_GRADLE_PROJECT_ANSU_*`; `app/build.gradle.kts` ignores a blank override, so an unset secret keeps the committed key and nothing changes until the secrets exist. `keystore/README.md` has the steps and the one-time reinstall a new key causes.

## [1.2.3] - 2026-11-24

### Added

- [APK] **Characters and Staff chips in the open search panel, and a full character / staff page.** `SearchScreen.SearchPanel` now starts with Anime / Characters / Staff chips (`PanelModeChips`, mode kept in `SearchSession.panelMode`); the Characters and Staff chips search AniList (`AniListApi.searchCharacters` / `searchStaff`, 400 ms debounce) and list rounded-square pictures with a line under the name (`PersonRow`); the search field hint follows the chip. The cast and crew rows of the details page and the search rows open the new `ui/person/PersonScreen.kt` (route `Dest.PERSON` = `person/{kind}/{id}`, header preview handed over by `SelectionHolder.openPerson`) instead of the old bottom sheet: portrait over a slowly flowing gradient built from the portrait's own colours (`FlowingGradient`, `dominantColors`, no new dependency), name and Japanese name beside it, the short profile (facts card and bio via `parseBio`), then for a character the voice actors (picture, name, dub language) and its shows, and for staff the characters voiced and the shows dubbed or worked on. Heart toggles the AniList favourite (`ToggleFavourite(characterId/staffId)`), the second button shares the AniList link. New queries: `getCharacterDetails`, `getStaffDetails`. `CharacterStaffSheet.kt` is kept but no longer used.
- [APK] **Incognito Mode in Settings > Playback > Controls.** `PlayerPrefs.incognito` (key `incognito`, off by default). While on, `PlayerViewModel.startProgressLoop` skips `rememberSource` and `ContinueWatchingRepository.updateProgress` (so no Continue Watching row, no AniList `SaveMediaListEntry` progress, no `LocalListRepository.recordPlayback`), and `setManualPick` is skipped so a hand-picked source is not remembered for the show. Resuming an earlier, non-incognito position still works.

### Fixed

- [APK] **Later seasons listed the first season's episodes.** `SourceMatching.matchForQuery` ranked a source's search results with `similarity`, which cannot tell "X" from "X 2nd Season" (one contains the other, both 0.8, and 0.8 was `GOOD_MATCH_SCORE`), and `titleQueries` searched with the season stripped, so the first season's page won. Matching is now season-aware: `seasonNumberOf` reads the season from a title ("Season 2", "2nd Season", "S2", trailing "II" or digit, "第2期"), `scoreCandidate` scores a page by name when it names the wanted season, pushes a page naming another season far down and a page naming none below `MIN_MATCH_SCORE`, and `titleQueries(title, target)` searches "<name> Season N" / "<name> 2nd Season" (the second query, so it runs in the first stage). When no title names the season, `findEpisodesByTitle(seasonProvider = …)` waits up to `SEASON_LOOKUP_MS` for ani.zip's season (`DetailsViewModel` passes `artworkRepository.get(id).season`); the largest of the two wins. A wrong-season page is no longer offered as the single-episode fallback. `SourceMatchMemory` keys now start with `m2:` so pages remembered by the old matching (possibly the first season's) are not reused, and `rememberedMatch` drops a remembered page whose title names a different season.
- [APK] **Adult titles found no playable source.** The diagnostics log showed `Loading title details failed: NOT_FOUND` and `Loading alternate titles failed` for every 18+ title: AniList answers 404 to a signed-in account with adult content off. `AniListApi.execute` now retries a `Media(id:` read once without the token (`executeSigned(anonymous = true)`; ids that needed it are kept in `adultMediaIds` and read tokenless straight away afterwards), so `getMediaCore` returns the romaji, native and synonym titles and the source title search no longer runs on the English title alone, plus the MAL id (AniSkip) and episode titles.

## [1.2.1] - 2026-11-19

### Added

- [APK] **Orientation Lock in Settings > Playback > Controls.** `PlayerPrefs.orientationLock` (`landscape` default, `portrait`, `system`; key `orientation_lock`, bad values fall back to landscape). `PlayerStreamingScreen` gets an "Orientation Lock" `GlassRow` showing the current value that opens a `GlassModalBottomSheet` (`OrientationLockSheet`, tick on the chosen way). `PlayerScreen`'s opening `DisposableEffect` maps it to `SCREEN_ORIENTATION_SENSOR_LANDSCAPE` / `SENSOR_PORTRAIT` / `UNSPECIFIED`; the rotate button still switches by hand and leaving the player still resets to `UNSPECIFIED`.
- [APK] **Attach a picture to a comment.** The comment composer has an attach button (system photo picker, `PickVisualMedia.ImageOnly`, no storage permission) with a thumbnail, upload spinner, retry and remove. `data/upload/ImageUploader` (built on `AppContainer.imageUploader`, the shared `okHttpClient`) uploads anonymously to Catbox (20 MB cap, images only) because AniList has no upload of its own; `CommentsViewModel.send` writes the link as `img(link)` after the text and Send is enabled for a picture alone.

### Fixed

- [APK] **Pictures in comments are shown instead of the text "[image]".** `CommentBody` / `commentParts` (new `CommentBody.kt`) split a comment into words and pictures (`img(url)`, `img220(url)`, `img100%(url)`, markdown `![](url)`, `<img src>`; http links are upgraded to https) and draw each with Coil; a tap opens it full screen. `CommentRow` uses it; the 3-line preview in the player still shows "[image]" on purpose.
- [APK] **Spoiler pictures in comments stay hidden, GIFs animate, and the player preview shows a thumbnail.** `commentParts` marks a picture inside `~!...!~` as `spoiler`; `CommentBody` shows "Spoiler picture, tap to show" and does not download it until tapped. New dependency `coil-gif` (`libs.versions.toml` + `app/build.gradle.kts`), registered in `AnsuApp.newImageLoader` (`ImageDecoderDecoder` on API 28+, `GifDecoder` below). `EpisodeComments.PreviewComment` shows the first non-spoiler picture as a 64dp thumbnail (`firstOpenPicture`).
- [APK] **Comments can be sent as spoilers, and spoiler text is hidden too.** The composer has a spoiler toggle (eye icon, with a line saying it is on); `CommentsViewModel.send(text, spoiler, onPosted)` wraps the whole comment (text and picture) in AniList's `~!...!~`, and the toggle resets after sending. Typing `~!word!~` by hand works too. `commentParts` now splits on spoilers first, so `Words` and `Picture` both carry `spoiler`; `CommentBody` shows "Spoiler, tap to show" for hidden text (tap the revealed text to hide it again). `plainComment` now turns a spoiler into `[spoiler]` instead of printing its text, so the player's 3-line preview no longer leaks it.


## [1.2.0] - 2026-11-19

### Added

- [APK] **Extensions has a three-dot menu with "Show 18+ sources".** `ExtensionsScreen` top bar gets a `MoreVert` button after Search opening a `GlassDropdownMenu` with a checkbox row. `ExtensionManager.showNsfw` now defaults to on (nothing changes until it is switched off). It only filters the Available tab (`listedAvailable`); updates, the Installed tab and the loading and streaming of installed extensions are untouched, so no reload runs when it is toggled.

### Changed

- [APK] **Your Next Watch, New Anime and New Movies cards open with a two-stage animation.** Replaces the black-bars curtain (`BarsCurtain` and its constants removed). `PosterTransition.Origin.staged` / `posterTransitionOrigin(staged = true)`: stage one (progress 0 to 0.38) widens the window to the screen edges with 6 dp of extra height each side, stage two moves top and bottom to the corners, each with its own ease-out (`StageOneEasing`, `StageTwoEasing`). Open is 760 ms linear in time, close 560 ms eased; corner radius goes card, 10 dp, screen corner. The details page only fades (0.40 to 0.82), the card picture fades out by 0.82. A card with no banner passes a `NoImageBanner` cover.

### Fixed

- [APK] **Portrait player comments find discussions that AniList's search missed.** `AniListApi.getEpisodeThreads` tries "Episode N" then "Ep N" searches (10 pages each) and, if nothing matches, reads the show's whole thread list (20 pages) and matches titles locally with a wider pattern (Ep. 5, Episode #05, S2E5). `EpisodeCommentsViewModel` reports a failed comment load instead of "no comments yet". `EpisodeInfoPane` falls back to the episode's list position when the source gives no episode number, so the section is no longer hidden.

## [1.1.6] - 2026-11-17

### Added

- [APK] **Search > Filters has an NSFW switch, off by default.** New `nsfw` field on `AniListSearchFilters`. While it is off `AniListApi.searchMediaPage` adds `isAdult: false` to the query, so adult titles are not returned (the typo-tolerant retry in `CatalogRepository.fuzzyCandidates` goes through the same call); on, the limit is lifted. `SearchFilterSheet` shows it as a row with a `Switch` above "Sort by", `activeFilterChips` adds a removable "NSFW" chip, and Reset also clears it. `nsfw` is deliberately left out of `activeCount` / `isActive`, so turning it on does not turn the trending landing page into a popularity-sorted filter result. It lives in `SearchSession` only, so each app start begins with it off. Home rows still use `ContentFilter`, which blocks nothing.

### Changed

- [APK] **Dropdown menus follow the user's glass settings and blur what is behind them.** `GlassDropdownMenu` forced its fill to at least 92% opaque and skipped the window blur (a fixed blurred box behind a still-scaling menu looked wrong), so the menu settings had no effect on it. The fill is now `glassPopupFill()` as for sheets and dialogs, and `WindowBlurBehind` runs inside the popup at `GlassTuning.windowBlurDp`. The radius is ramped by `progress^4` and quantised to 4 px steps, so the blur only reaches full strength once the menu has grown to size (and drops as it starts to close) and the window is not re-laid-out every frame. **Constraint:** the window blur is a rectangle the size of the menu; its rounded corners are not clipped.
- [APK] **Settings (and every `FadingTopAppBar` screen) has a bigger header title and less space under it.** `FadingTopAppBar` wraps the title in a 28sp semibold `LocalTextStyle`, and its default `fadeBelow` went from 36 dp to 10 dp, so the content starts close under the header instead of leaving a gap.
- [APK] **The Schedule / News pill hides and returns with the navigation bar.** New `LocalNavBarHide` (a `State<Float>`, 0 shown to 1 hidden) and `NavBarHideDistance` (220 dp) in `AppBottomBar.kt`; `AnsuNavGraph` provides the bar's own `barHide` animation, and `SubTabToggle` translates by it, so the pill slides down and back on the same 220 ms tween as the bar.
- [APK] **My Space buttons bounce and their press highlight follows their shape.** New `Modifier.shapedClickable(shape, bounce, onClick)` in `ui/components/Bounce.kt` (`pressBounce`, then `clip(shape)`, then `clickable`). The Sync button, the list chips, the Settings / Your downloads boxes and the list cards use it; the cards pass `bounce = false` so they do not fight the poster-open animation. The Connect button gets `pressBounce`.

### Fixed

- [APK] **The background animation no longer shows through the Home hero banner.** The banner's bottom fade is a mask that makes the picture itself see-through, and the picture was also transparent until it loaded, so the animation showed through. `HeroSlide` now draws a solid page-colour backing that only thins out over the last 14% of the banner's height, so the animation fades in under the bottom edge rather than being cut off by a hard line.
- [APK] **The Schedule / News pill blurs the content behind it.** `SubTabToggle` did not pass `sampleBackground = !blurActive` to `FrostedGlassCard` as the navigation bar does, so the card painted the animated-background glass over the backdrop blur and hid it.

## [1.1.4] - 2026-11-16

### Added

- [APK] **The discussion list has no cap and shows how many discussions there are.** The comments sheet loaded only the first 20 threads of a show. `AniListApi.getMediaThreadsPage` now reads 50 at a time with the total from `pageInfo`, the list loads the next 50 whenever the reader reaches its end (`CommentsViewModel.loadMoreThreads`), and the header reads "N discussions on AniList". `getEpisodeThreads` also pages through every result instead of stopping at 50, and the episode preview says "Showing the busiest of N discussions about this episode" when more than one exists (back in the sheet opens the full list).
- [APK] **The portrait player has a "Comments" section under the episode description, per episode, from AniList.** AniList has no comments per episode, only forum threads, so `AniListApi.getEpisodeThreads` (wrapped by `AniListRepository.getEpisodeThreads`) asks for the show's threads that mention "Episode N" and keeps those whose title names exactly that number (`Episode 1` does not match `Episode 12`), busiest first. New `ui/player/EpisodeComments.kt`: `EpisodeCommentsViewModel` finds that thread and its comments, and `EpisodeCommentsSection` shows the three most-liked comments, the reply count, and "View all comments", which opens the existing `CommentsSheet` straight inside that thread (new `initialThread` parameter on `CommentsSheet` / `CommentsViewModel`; `timeAgo` and `plainComment` became `internal`). With no thread for the episode it says so, and a signed-in reader can start one ("<show> - Episode N Discussion"). `EpisodeInfoPane` takes the `AppContainer` and shows the section when the show has an AniList id.
- [APK] **The Extensions, Search and source-picker screens have the frosted, fading top too.** New `StatusBarBlurFade` in `ui/components/BlurFadeHeader.kt` (the status-bar part of `BlurFadeHeader`, with a `visible` switch that fades it in and out). Extensions: the title row and its search field moved into a `BlurFadeHeader` overlay (measured with `onSizeChanged`, lists get a `topInset`). Search: the results run up under the status bar (the bar row, chip spacer, list padding and `SearchPanel` add `topInset`) with a `StatusBarBlurFade` above them. The source picker has a full-bleed banner, so its only shows once the list has scrolled. Schedule, Home, My Space and Details were left as they were: nothing scrolls above their titles or banners.
- [APK] **Every settings screen has the frosted, fading top bar.** `FadingTopAppBar` (`ui/components/FadingTopBar.kt`) takes an optional `backdrop`; given one it renders through `BlurFadeHeader`, so the content scrolling under the bar is blurred behind the title and fades out at the bottom edge (without one it keeps the old solid-then-fade look). Each screen creates `rememberBackdropState()` as `topBackdrop`, passes it to the bar and marks its scrolling content with `.backdropSource(topBackdrop)` right after `.padding(padding.withoutTop())`: Settings, Appearance, System, Playback (`PlayerStreamingScreen`), Backup, Project docs, About, Commits, Licenses, Developer options, Notifications, Update and Updates. `ContributorsScreen` and `DownloadsScreen` moved from a plain `TopAppBar` to `FadingTopAppBar`; Downloads is now one `LazyColumn` (intro text and empty message are items) so everything scrolls under the bar.
- [APK] **Adult extensions say "18+" in their description line, with the version and language.**
  `plainLine` and `installedLine` in `ui/extensions/ExtensionsParts.kt` add a bold red `18+` after the version and
  language (`v17.16 · en · 18+`; on an installed row before "Update available" / "Disabled"). Available rows read it
  from `ExtensionRepoEntry.isAdult()`; installed rows from `InstalledSource.adult`, set in `ExtensionsScreen.kt` when
  the extension flags itself NSFW (`InstalledExtension.isNsfw`) or it, or one of its sources, has an adult name
  (`ContentFilter.isAdultName`). They only show while the NSFW checkbox is on.
- [APK] **Dropdown lists grow out of what opened them.** `GlassDropdownMenu` (`ui/components/GlassPopups.kt`) is now a plain `Popup` with its own animation instead of Material's `DropdownMenu`: it scales up from the anchor's corner on a soft spring while a blur clears and the rows fade in, and closing shrinks, blurs and fades it back into the anchor (reference recording). `GlassMenuPositionProvider` puts it under the anchor with its right edge on the anchor's, flips it above when there is no room and reports the corner to grow from. The player's subtitle menu (`CastOverlay.kt`) uses it too. The window-level blur is not used on menus any more (a fixed blurred box behind a scaling menu looked wrong), so the fill is at least 92% instead.
- [APK] **The manual source picker shows each stream's size.**
  New `ui/sources/StreamSizeProbe.kt`, fed by `SourcePickerViewModel.probeSizes` (four at a time, through
  `container.streamClient`, an 8 s call timeout each). A plain file is sized exactly from its `Content-Length`
  (HEAD, or a one-byte ranged GET when HEAD is refused). HLS is estimated and shown with a `~`: a master playlist
  gives the variant nearest the stream's resolution (average bandwidth) times the variant playlist's running time,
  a media playlist gives the first segment's byte length times the number of segments. The size is a chip on the
  source card after the quality and Sub/Dub chips. **Constraint:** a stream that the extension lists without
  resolving (Aniyomi library 16 hosters) has no link until it is picked, so it shows no size; resolving them all
  just to measure them would bring back the slow picker.

### Changed

- [APK] **The portrait player's ambient glow is smooth, like YouTube's.** `ui/player/AmbientGlow.kt` was rewritten. The old glow retargeted five colour blobs every 350 ms with a 900 ms linear tween, so it stepped and lagged. Now the video is read at 64x36 every 250 ms into a 16x6 grid of colours (`AmbientColors`), and `AmbientGlowBackdrop` eases a drawn copy towards each reading on every frame (exponential smoothing, redrawn at most 30 times a second, asleep when settled or paused), stretches it into a small bitmap scaled up with filtering, blurs it (`BlurEffect`, Android 12+) and fades it to black below the video. Black bars around a 4:3 or ultra-wide picture are detected and left out of the colours, so they no longer darken the glow. The glow fades in with the first reading and out when it stops. A video on a `TextureView` is read too. `PlayerScreen.kt` is unchanged: `rememberAmbientColors` and `AmbientGlowBackdrop` keep their names and arguments, only the type passed between them changed.

### Fixed
- [APK] **Playback finds sources on a slow connection instead of saying "No playable sources found".**
  The title search that finds an episode in the other sources gave each source 8 s for the search plus up to
  three episode-list fetches. On a slow link every request was cancelled ("IOException: Canceled" in the
  diagnostics) and the player reported no sources, while the Extensions test (20-45 s budgets) passed.
  `SourceMatching.kt`: `SOURCE_TIMEOUT_MS` 8 s -> 25 s, remembered-page fetch gets its own
  `REMEMBERED_TIMEOUT_MS` (12 s) so a hung remembered page cannot eat the whole budget, and
  `FAILURE_COOLDOWN_MS` 10 min -> 2 min so one slow attempt does not skip a source for the next ten minutes.
  A fast source is still used the moment it answers (`onPartial`), so nothing waits for the slowest one.

- [APK] **The build compiles again: four compile errors that broke the debug and release builds are fixed.**
  CI run 118765405622 failed in `compileDebugKotlin` / `compileReleaseKotlin`. `GlassPopups.kt` lacked the `androidx.compose.animation.core.animateFloat` import for the new dropdown animation (the other errors there, `targetState` and the uninferred lambda parameters, followed from it); `AmbientGlow.kt` lacked `androidx.compose.ui.unit.dp`; `AniListApi.threadFrom` used `return null` inside an expression body, so it is a block body now; `ExtensionsScreen.kt` declared `val density` twice (the second, left over from the frosted-header change, was removed). 1.1.4 was never published, so the entry sits in its section.
- [APK] **The Links panel, the welcome card and the error card no longer show the page sharp through the card.** The shared glass copy only holds the animated background, never the screen content, so cards in full-screen panels were see-through to sharp text. `HeavyGlassCard` has an `overlay` flag (tint at least `OVERLAY_MIN_TINT`, 90%, ignoring the card-tint clamp) that `WelcomeOverlay`, `ErrorGlassCard` and the About `LinksOverlay` set. New `Modifier.blurWhile` (`ui/components/OverlayBlur.kt`) blurs the About page while the Links panel is open; the welcome/outage blur in `MainActivity` went from 18dp to 22dp.
- [APK] **Choosing "None" for the background animation clears the shapes still showing in blurred cards; the animation also moves on the details page.** `BackgroundAnimation` returned early for `BackgroundStyle.NONE`, so the element carrying `recordGlassBackground` left the tree and the recorded + blurred glass layers kept the last frame of the old animation (a frozen shape in every card). It now composes an empty `Box(modifier)`, so the layers are re-recorded empty. The frame clock was held while `PosterTransition.blurBehindEntryId` was set, and that stays set for as long as a details page is open, which froze the details page's own animation; a new `settledOnly` parameter (used by `DetailsScreen`) holds only while `blurProgress` is below 1, i.e. during the open/close motion.
- [APK] **Home banner fades smoothly into the page; the background animation is no longer cut off under it.** `HeroSlide` in `ui/components/Common.kt` used to paint the opaque page colour over the artwork's bottom, which hid the animated background behind the banner and chopped its shapes along the banner's bottom edge. The artwork, its reading scrim and the fade now share one offscreen layer, and the fade is a `DstIn` mask on that layer (the picture becomes see-through towards the bottom), so the animation shows through continuously. `HeroSlideCover` (details close animation) reuses `HeroSlide`, so it matches.

## [1.1.1] - 2026-11-14

### Added

- [APK] **An NSFW checkbox in a three-dot menu on the Extensions screen.**
  `ui/extensions/ExtensionsScreen.kt`: the top bar now ends with Search and a `MoreVert` button; the
  button opens a `GlassDropdownMenu` with one row, `NSFW`, and a checkbox. `ExtensionManager.showNsfw`
  (persisted as `show_nsfw` in the `extension_sources` prefs, off by default) decides whether 18+
  extensions are listed in Available (`ExtensionRepo.parseEntries` no longer drops them; the screen
  filters with `isAdult()`), may be installed, and are loaded. Switching it off only hides installed
  18+ extensions (they are skipped, no longer deleted), switching it on runs `reloadAll()` and they
  return. The title filter is untouched and always on: `isAdult: false` and `genre_not_in: ["Hentai"]`
  in `AniListApi.kt` and `ContentFilter.isAdultGenres` still keep hentai out of Search, Home and
  Details, and source-chip search results are still matched to AniList titles.
- [APK] **Commits now lists the repository's real history, not just the build's SHA.**
  `data/update/GitHubCommits.kt` reads `https://api.github.com/repos/Ansu216/Anisu/commits?branch=main&per_page=50`
  through the shared `OkHttpClient` (same `User-Agent` rule as `GitHubStats`), keeps the first
  non-blank line of each message, formats the author date as `d MMM yyyy`, and caches the answer for
  the app run. `ui/about/CommitsScreen.kt` presents it the way vivi-music's `CommitScreen` does —
  subject, author, date and the seven-character SHA, the author's GitHub avatar on the right, each
  row opening the commit on GitHub — but as a `GlassGroup` of `GlassRow`s, so the list is black
  glass rather than Material surfaces. The build's own commit stays in a `This build` card above
  the list; loading, empty and failure states each have a row, and the top bar's refresh forces a
  new request.

### Changed

- [APK] **The settings top bars fade out at their bottom edge instead of ending in a hard line.**
  New `ui/components/FadingTopBar.kt`: `FadingTopAppBar` is a `TopAppBar` with a transparent container and an
  eased vertical gradient of `AnsuColors.Background` (solid behind the status bar and title, then fading to
  clear over its last 8 dp and 36 dp past its bounds, drawn with `drawBehind`, so it follows the AMOLED switch).
  `PaddingValues.withoutTop()` lets the scrolling content start under the bar: each screen now pads the column
  with `padding.withoutTop()` and adds the scaffold's top padding inside the scroll, so the page scrolls under the
  fade rather than being cut off at the bar. Applied to Appearance, Settings, System, Backup, Playback, About,
  Licenses, Updates, Update, Notifications, Commits, Developer options and the project doc screen. Your
  downloads keeps its plain bar (its header sits in a fixed column above the list).
- [APK] **Updates is called Updates, sits in the app bar, and no longer shows the package name.**
  `ui/about/UpdatesScreen.kt`: the content heading `Update Settings` moved into the `TopAppBar` as
  `Updates` (the same treatment Notifications already had), and the `Package` row was removed from
  the first card, leaving System update and App version. `Icons.Filled.Numbers` went with it.
- [APK] **The download counters are back under The project, and Developer options unlock from App version.**
  `ui/about/AboutScreen.kt`: the `Version` row is gone from The project, so the page ends with
  `Downloads` (and `Nightly Downloads` on a nightly build) as it did in 1.0.3, and the Links panel
  no longer repeats them — it is Telegram, Repository, License and Report an issue again.
  `ui/about/UpdatesScreen.kt`: the seven quick taps moved to the `App version` row (two-second
  window between taps, `Developer options unlocked` toast), because the version code is no longer
  shown in About; the hidden Seasonal theme control still appears on About once unlocked.
- [APK] **About and Playback put their titles in the app bar too.**
  `ui/about/AboutScreen.kt` and `ui/playersettings/PlayerStreamingScreen.kt` lost their large
  in-content headings; `About` and `Playback` are the `TopAppBar` titles now, matching
  `NotificationsScreen`. The About page starts with the hero card under the bar; Playback starts
  with its `Gestures` label.
- [APK] **The seasonal logo wears vector art instead of emoji: a Santa hat, a witch hat and bunny ears.**
  `data/prefs/SeasonalTheme.kt` stores `@DrawableRes emblemRes` instead of the `🎄`/`🎃`/`🐣`
  strings. Three new drawables replace them: `ic_emblem_christmas.xml` is a red Santa hat with a
  white fur trim and pompom that sits on top of the Anisu badge, exactly where VLC's cone wears its
  hat; `ic_emblem_halloween.xml` is a purple witch hat with an orange band, also on top;
  `ic_emblem_easter.xml` is a pair of bunny ears that stands behind the badge, so the circle hides
  their base. `AboutScreen.HeroCard` overlays the Easter ears before the clipped logo and the hats
  after it, 11–12dp above it, so nothing is cut by the badge's circle. The themes stay secret:
  they are still driven by the calendar and only forceable from Developer options after seven taps
  on the version code. **Constraint:** VLC only dresses its icon for Christmas (20 December–1
  January); Anisu keeps its wider 1 December–6 January window and its Halloween/Easter windows,
  which VLC does not have.
- [APK] **The update subscreen now carries the app's mark, like vivi's updater.**
  `ui/about/UpdateScreen.kt`: the three slowly turning hexagons are still there, but the Anisu
  logo (`splash_logo_a`, 72dp, transparent) is drawn on top of them, centred, so the page opens on the
  app's identity before the version and the Download/Install action. The rest of the page — status
  pill, version comparison, download bar, `What's new?` card and `Check for update` — is unchanged.
- [APK] **Notification settings all live in Updates, and Developer options have a category of their own with an off switch.**
  `ui/settings/SettingsScreen.kt` lost its `Notifications` group: Release Notifications and
  Watching List Alerts now sit in `ui/about/NotificationsScreen.kt`, under the update switches, so
  every notification control is in one place (Updates → Notification setting). When Developer
  options are unlocked, Settings shows a new `Developer` category right under About; it opens the
  new `ui/about/DeveloperOptionsScreen.kt` (route `Dest.DEVELOPER_OPTIONS`), which holds the
  seasonal picker and a `Developer options` switch. Turning it off calls the new
  `AppearancePrefs.lockDeveloperOptions()`: it hides the category, clears the forced season and
  pops the screen, so a season can never stay forced with no way to change it. The seasonal
  controls were removed from About, which keeps the public page free of test switches.
- [APK] **Build logs and scratch files live in `.ignore/`.**
  `CLAUDE.md` gained §4.6: agents write Gradle output, test logs and temporary screenshots into the
  gitignored `.ignore/` folder instead of the repository root, which keeps `git status` clean and
  keeps `fix.zip` free of them. `screenshots/` remains the deliberate exception, because
  `ScreenshotTest` writes the visual proofs there.

### Fixed

- [APK] **The search bar is a visible pill again.**
  `SearchField` in `ui/search/SearchScreen.kt` drew its pill as a translucent black fill (optionally over a blur of
  the results behind it). On the AMOLED black page that is black on black, so only the magnifier and the hint showed.
  It now sits on `HeavyGlassCard` with a `CircleShape`, the card the list/grid and filter buttons next to it already
  use (page-dark fill with a light rim), so the pill reads the same on every background.

## [1.1.0] - 2026-11-13

### Added

- [APK] **Hidden seasonal themes: Christmas, Halloween and Easter.** `data/prefs/SeasonalTheme.kt` decides the window from the calendar (1 December–6 January, 20 October–2 November, and the week either side of Easter Sunday, computed with the anonymous Gregorian algorithm), and `AppearancePrefs` applies that season's accent and background in memory at launch — never to disk, so the person's own choice comes back when the window closes. Halloween and Easter got their own animations (`BackgroundStyle.HALLOWEEN` with carved pumpkins, `BackgroundStyle.EASTER` with painted eggs), both filtered out of `BackgroundAnimationPicker`, and the About hero draws the season's emblem (🎄/🎃/🐣) on the Anisu logo. A new Version row in About unlocks Developer options after seven quick taps and offers Auto/Christmas/Halloween/Easter, which forces a season at any time for testing.
- [APK] **The update has a screen of its own, and its download is separate from its install.**
  `ui/about/UpdateScreen.kt` is new: route `Dest.UPDATE = "update"` in `AnsuNavGraph.kt`, opened from the System update row. It draws the build on offer over three slowly turning hexagons (`UpdaterBlobs`, a `Canvas` path rather than a shape library), the version comparison line, the Material 3 Expressive bar (`UpdateProgressBar`: 14dp rounded track, the active indicator stopping 6dp short of the end and the 4dp stop indicator on the right) and one action that follows the state — `Download`, then the progress, then `Install` — with the notes of the build underneath. `UpdateManager.downloadAndInstall()` was split into `download()` and `installDownloaded()`: the first leaves the completed APK on disk, the second hands it to `UpdateInstaller.install()`. `UpdateState` gained `downloadedApk`, filled by the new `UpdateInstaller.cachedApk(update)` when a check finds the file already downloaded, and cleared by the install, by `clearCachedApks()` and whenever the offered build changes, so `Install` never appears for a different build than the one on disk. The nightly download counter still runs beside the install, never in front of it. With nothing on offer the same screen shows `Anisu <version>`, the `Up to date` pill and an explanation card.
- [APK] **Live status while sources load and test.** The Extensions list now checks every installed source's website when it opens and shows, as each answers, whether it is online (with the time it took), down (for example "HTTP 530", which means the site's own server is unreachable), or can't be found at all (the domain doesn't exist or your DNS blocks it). Pressing Test now shows the step it is on as it happens: checking the site, loading the catalogue, listing episodes, asking for servers, resolving a stream. The buffering screen likewise lists what is going on in plain words under "Buffering…" (looking for sources, "AniLab: 2 servers found", "Reading the stream (HLS)…", a source that failed and the next one being tried), the newest line brightest. It follows the playback log, so what you see there is what the diagnostics report will say.
- [APK] **Subtitle translation.** The player's Subtitle settings panel has a new "Translate subtitles" box: switch it on, pick the language to translate into, and every subtitle line is translated before it is drawn. It uses Google's free web translation, so it needs an internet connection while it translates and adds nothing to the APK size (an on-device version was tried and added tens of megabytes). The language of the subtitle track in use is read from its name ("English", "Spanish"), falling back to English; the target starts as the phone's language. Translated lines are cached, so a line that shows again costs nothing, and a line that cannot be translated is shown as it was. **Constraint:** the subtitle text is sent to Google to be translated, picture-based subtitles (PGS/VobSub) cannot be translated, styling inside a translated line (italics, colours) is dropped, and subtitles sent to a TV while casting are the original files, not the translated text.
- [APK] **Blur when a poster opens and closes, and one switch for all the frosted glass.** Opening a details page from a poster now softens the page behind it while the poster grows, and sharpens it again as the page shrinks back, like a phone's home screen behind an app. A new Appearance > Glass > Frosted blur switch (on by default) controls every frosted effect: that blur, the blur behind the bars, menus and sheets, and a frosted sheen and light edge on glass cards and buttons. Off keeps the plain translucent glass everywhere. **Constraint:** the real blur needs Android 12 or newer (older phones keep the dimmed page), and cards and buttons that sit on the plain background get the frosted sheen rather than a see-through blur, because there is nothing behind them to blur.

### Changed
- [APK] **Update Settings is vivi-music's screen, drawn in Anisu's black glass.**
  `ui/about/UpdatesScreen.kt` now follows `UpdateSettings.kt` from vivizzz007/vivi-music card for card: System update (Update/Up to date) · App version · Package; Automatic update check · Nightly Updates · Notification setting; Clear downloaded updates (with the "N APKs found" line and the ⓘ dialog); Changelog ("View version history") · Commits ("View commit history"). The two subscreens vivi routes to are new: `NotificationsScreen` (the description, the big Enable Notifications capsule and the Update/Download/Nightly toggles) and `CommitsScreen` (the build's commit and the commit history), wired as `Dest.UPDATE_NOTIFICATIONS` and `Dest.UPDATE_COMMITS`. `UpdateScreen` keeps the download/install action and now labels its notes "What's new?" and its retry "Check for update", as vivi does. Everything is built from `GlassGroup`/`GlassRow`/`GlassToggleRow`, so no card is a Material 3 surface.
- [APK] **The search bar blurs what scrolls behind it, the way Telegram's does.**
  `ui/search/SearchScreen.kt` no longer wraps the pill in the opaque `HeavyGlassCard`: with the Appearance > Frosted blur switch on (and Android 12+), the field draws a live backdrop blur of the results behind it (`Modifier.frostedBackdrop`) under a light black tint, and keeps the plain dark glass when the switch is off or the phone is older.
- [APK] **The nightly APK is always a nightly, whatever `version.txt` says.**
  `apk-nightly.yml`'s `plan` job no longer reads line 3: it hardcodes `CHANNEL=nightly`, names the build `${VERSION}-nightly`, and the matrix build step passes `-Pchannel=nightly` next to `-PversionName` / `-PversionCode`, so `BuildConfig.RELEASE_CHANNEL` is `nightly` on every nightly and the nightly-only rows in `AboutScreen.kt` (`onNightly`) and `UpdatesScreen.kt` show. Lines 1-2 are still read for the version and the code, and `release-apk.yml` still reads the channel. Verified locally with the workflow's exact property set (`RELEASE_CHANNEL="nightly"` over a file that says `stable`) and without it (`"stable"`).
- [APK] **Smaller APK.** The release APK now carries native libraries for phones only (arm64 and 32-bit ARM) and stores them compressed, drops unused resources, and keeps English strings only for the libraries it uses.
- [APK] **Casting now looks like the sketch.** Tapping the Cast button opens a "Casting" panel in the same style as Sources / Audio / Subtitles (a side panel in landscape, a bottom sheet in portrait) instead of the system dialog. It says "Searching…" with a Cast icon and magnifier while it looks, "No device found" with a crossed-out Cast icon when nothing answers after about 8 seconds, and lists every TV it finds as a card with a circle that fills in on the connected one; tapping a card connects. It closes by itself once a TV connects, and the Cast icon on the casting screen opens it again to switch TV. The casting screen is now black with the anime's banner colours flowing through it like water (six soft lights, one per region of the banner, each drifting on its own slow looping path and adding up where they cross) with a Cast badge, "Casting to <TV>", the title logo (plain title when it has none) and "Ep 12 : Episode name" (just "Ep 12" without a real name, nothing for a movie). Subtitles, the rewind / play / forward buttons and Stop casting moved into one bottom row under the seek bar to make room. **Constraint:** the flow is drawn without blur, so it looks the same on every Android version; with no readable banner the lights use the accent colour. On a phone without Google Play services the panel says Chromecast isn't available, replacing the old toast.
- [APK] **Updates is a page of settings rows again, with the nightly channel as a plain switch.**
  `ui/about/UpdatesScreen.kt` rewritten around the app's own glass pieces (`GlassGroup`, `GlassGroupLabel`, `GlassRow`, `GlassToggleRow`): a large `Updates` title, then System update (the state pill from `updateStatus`/`UpdateStatusPill`, which opens the new screen and runs the check itself), App version, Checks (Auto check, Nightly channel — off by default, so the updater follows tagged releases until it is turned on — and Notifications, which opens Android's notification screen), Storage (Clear downloaded updates, with the ⓘ `GlassAlertDialog` explaining what is kept) and History (Changelog, which now opens `Dest.CHANGELOG` instead of a browser tab). The `Check for updates` and `Test notification` rows are gone: the check runs on opening System update and from the top bar's refresh button, and the test notification lives only in Android's notification screen. The `Options` disclosure and `InlineChannelSelector` went with them.
- [APK] **A docs-only push no longer starts a nightly build.**
  `apk-nightly.yml`'s `push` trigger now carries `paths-ignore` for `docs/**` and `**.md`, so a commit that only edits documentation costs no runner and produces no new nightly. Everything that reaches the APK still triggers it, including a commit that mixes a doc edit with code, a Gradle file, a workflow, `version.txt` or an asset: `paths-ignore` skips a push only when every changed file matches it. The hourly `cron` and the manual dispatch are unaffected.
- [APK] **About is the identity page from the preview: hero, developer, contributors, support, links and the download counters.**
  `ui/about/AboutScreen.kt` rewritten around the same glass rows: the hero is a horizontal card with the launcher logo (seven taps still unlock Cast and Tablet mode), the name and the installed build, and a GitHub button; the developer row draws the GitHub avatar on a 7-lobed Material cookie (`Cookie7Shape`/`cookie7Path`, a `Shape` built from the star-bumped circle) with a Material 3 Expressive "Lead developer" badge and opens the profile; Contributors keeps the row but now stacks the GitHub avatars on the right; the Support row carries the GitHub star count and opens the repository to star; the Links row opens a welcome-style panel (`LinksOverlay`) with Telegram, Repository (star count), License (inside the app, `Dest.LICENSES`) and Issues; Downloads and, on nightlies, Nightly Downloads close the page. The version-code row, the install date and the Credits block are gone — the AniList/source affiliation now lives in `LicensesScreen` — and the hero's Version/Changelog pills are removed. The top-bar "About" label is dropped in favour of the large in-page title, so the page no longer shows two titles. Version bumped to 1.1.0 in `version.txt`.
- [APK] **Content cards are opaque, so the animated background no longer shows through them, and Updates shows one title instead of two.**
  `components/GlassSurface.kt` raises `GLASS_MIN_TINT` to `1f` and `FrostedGlassCard` uses a fully opaque fill when the tint is that high, so `HeavyGlassCard`/`GlassGroup` cards no longer let the petals/ghosts of `BackgroundAnimation` bleed through them (they keep their light edge). In `ui/about/UpdatesScreen.kt` the `TopAppBar` title is removed, leaving the back arrow, the refresh action and the large `Updates` heading as the only title, matching the About page.
- [APK] **About wears the real GitHub and Telegram marks, and its Links card closes on Back.**
  `ui/about/AboutScreen.kt` now draws `ic_github` (a new vector drawable) in the hero button and in the links panel, keeps the Telegram logo beside the Telegram row, renames the row and panel to "Anisu Community", replaces the repository star count with "Stable downloads" and "Nightly downloads", and handles system Back (`BackHandler`) so the first press closes the links card instead of leaving About. The large "About" title sits lower, clear of the back button.
- [APK] **Updates is laid out like vivi-music's updater, with the build commit and changelog on the page.**
  `ui/about/UpdatesScreen.kt` reordered into one card (System update + Commit), then Update channel (a Stable/Nightly chip pair), Checks, Notifications, Storage and History; `UpdateScreen` stays the subscreen that carries the download and install. The `TopAppBar` title is gone, so the page shows one title.
- [APK] **Content cards are dark again.**
  `components/GlassSurface.kt` fills the opaque `HeavyGlassCard` with `BackgroundElevated`, the page's own dark colour, instead of the lighter glass tint, so cards read as dark as 1.0.2 while the animated background still never shows through them.
- [APK] **Playback gets the same one-title page as the rest of the settings.**
  `ui/playersettings/PlayerStreamingScreen.kt` drops the `TopAppBar` title and shows a large in-page "Playback" heading, over the same dark cards.
- [APK] **Autorelease builds debug and release on separate branches and publishes only the release APK.**
  `.github/workflows/release-apk.yml` is renamed "Anisu Autorelease": `build-release` and `build-debug` are two independent one-variant matrix jobs that start together and need not finish together, and the `autorelease` job depends only on `build-release` and attaches only `Ansu-<version>.apk` — a debug APK is never published.
- [APK] **Version code moved to 2026111304.** `version.txt` only; the version name stays 1.1.0.

### Removed
- [APK] **Preload Last Episode is gone.**
  It buffered about a minute of the last-watched episode at launch, over the network and without being asked. Deleted `data/player/Prefetcher.kt`, its `AppContainer.prefetcher` wiring and the `container.prefetcher.prefetchOnLaunch()` call in `MainActivity.onCreate`; `PlayerPrefs.prefetchEnabled` / `setPrefetchEnabled` / `KEY_PREFETCH` (`prefetch_enabled`) and the `Preload` group in `ui/playersettings/PlayerStreamingScreen.kt`; the Settings subtitle no longer lists preload. `MediaCache` stays, because `PlayerViewModel` still plays through `mediaCache.dataSourceFactory()` / `upstreamWithHeaders()`. A saved `prefetch_enabled` value is simply never read again. The stale `fix/` snapshot tree that carried the old code is deleted with it.
- [APK] **The Halloween background animation is gone.** The pumpkins, bats and ghosts are removed from the background picker. If it was your background, the app now shows the plain one until you pick another.
- [APK] **Four settings are gone.** Ambient Mode, Pause Screen and Scale With Video no longer have switches: the glow under the video in the portrait player, the pause screen that dims the video and shows what you are watching, and subtitles that follow the size of the picture all simply stay on. Pause On Low Battery is removed completely, switch and behaviour: downloads no longer hold themselves when the battery is low, and only Pause all stops the queue. A saved value for any of them is ignored.

### Fixed
- [APK] **A nightly published a moment ago is offered at the next check.**
  `raw.githubusercontent.com` is served through a CDN that keeps a copy of `nightly.json` for about five minutes, so reopening the app and pressing check inside that window read the manifest from before the build and answered "up to date", which made a fresh nightly look undetected. `UpdateChecker.checkNightly` now appends a per-request `?refresh=<millis>` (a URL the CDN has not seen, so the request goes to the origin) and `get()` sends `Cache-Control: no-cache`. The commit comparison itself is unchanged, and the About / Updates rows are untouched.
- [APK] **The CloudStream pin is one JitPack actually publishes.**
  `gradle/libs.versions.toml` asked for `com.github.recloudstream.cloudstream:library:v4.5.4`, which never existed: JitPack's `maven-metadata.xml` lists `4.5.4` and `4.5.2`-`4.8.0`, but `4.5.4`, `v4.5.4`, `4.6.0` and `v4.6.0` all answer 404, so `:app:checkDebugAarMetadata` / `:app:checkReleaseAarMetadata` failed before a single line was compiled. The pin is now `4.5.3`, whose POM and `library-jvm-4.5.3.module` resolve. **Constraint:** the newer artifacts that do exist are not usable here: `v4.7.0` needs compileSdk 36, `v4.8.0` and `master-SNAPSHOT` need 37, and AGP 8.7.2 tops out at 35, so moving up means a toolchain bump, not a version bump.
- [APK] **`NiceHttp` is declared explicitly, because the library only leaks it at runtime.**
  CloudStream's `library-jvm` declares its real dependencies (`NiceHttp 0.4.13`, `jackson-module-kotlin 2.13.1`, `kotlinx-coroutines-core 1.10.1`, `fuzzywuzzy 1.4.0`, `rhino 1.8.0`, `NewPipeExtractor v0.24.6`, `tmdb-java 2.11.0`) as `implementation`, so they reach the runtime classpath but not the compile one. `CloudStreamRuntime.install` sets `app.baseClient` on nicehttp's `Requests`, and `compileDebugKotlin` failed with *Cannot access class 'com.lagradost.nicehttp.Requests'*. `libs.versions.toml` now has `niceHttp = "0.4.13"` plus `libs.nicehttp` (`com.github.Blatzar:NiceHttp`), declared in `app/build.gradle.kts` next to the CloudStream library.
- [APK] **The JDK instruction in `CLAUDE.md` §4.1 was wrong and is corrected.**
  Gradle does not read `org.gradle.java.home` from `local.properties` (only AGP reads that file, for `sdk.dir`). With the property sitting there, Gradle launched on the machine's JDK 25 and died inside the Kotlin DSL before configuring: `java.lang.IllegalArgumentException: 25.0.5` from `JavaVersion.parse`. The documented fix is now `JAVA_HOME` pointing at JDK 21, or `org.gradle.java.home` in a gitignored `gradle.properties`.
- [APK] **Navigation bar hides while scrolling and returns when you scroll back.** Dragging a list up slides the bar down out of view; dragging down brings it back, and it always returns when you change tab or leave a page. The bar's own code, look and blur are exactly as before: the heavier glass tint now applies only to content cards (a new `HeavyGlassCard`), not to the bar.
- [APK] **Smoother animations overall.** A baseline profile is added so Android compiles the app's screens, Compose and the image loader at install (the first open/close after an install or update no longer runs on the slower warm-up path), and the navigation bar's blur effect is set once instead of on every frame.
- [APK] **Cloudstream plugin errors name the missing piece.** A plugin that calls a CloudStream app class Anisu does not carry used to show a cut-off "NoClassDefFoundError: Failed r..."; the Test line now says "Missing class <name>" and may use up to five lines, so the exact class can be added.
- [APK] **Smoother details open and close.** The blur behind the opening poster was redrawn over the whole page on every frame (and the drifting background shapes redrew it again); it now moves in a few steps and reaches full strength halfway, so most frames reuse the finished blur, and the background shapes hold still while the page opens or closes. Strength is 18dp (was 22dp in the last build).
- [APK] **Glass cards, menus and sheets are as heavy as the navigation bar.** Cards and buttons were too see-through over posters and art; no glass card is now lighter than the navigation bar's weight, menus, sheets and dialogs have a firmer tint and a stronger blur behind them, and the small age-rating and season labels on posters are darker. **Constraint:** cards that sit inside a screen cannot blur the screen they are part of (only bars and pop-ups can), so they get the firmer tint rather than a see-through blur.
- [APK] **The Frosted blur switch is gone; the blur is always on.** Turning it off used to remove the blur from the navigation bar, the Extensions bar and card, menus, sheets and the long-press cards. Now none of it can be switched off: the poster open/close blur always runs (a little stronger, the same radius as the navigation bar's), and the heart and save buttons keep their frosted glass (haze and light edge) everywhere. The navigation bar still has its own Backdrop blur switch.
- [APK] **The pause screen now shows every time.** A paused stream keeps loading ahead and keeps flipping to "buffering", and that kept resetting the pause screen's timer, so on a slower connection it often never appeared. Buffering now only holds it back while playback is meant to be running. Its logo, season and episode details also no longer stay missing after one failed lookup of the show's artwork: the lookup is repeated a few times, a little later each time, until it answers. The episode's own description (synopsis) was missing whenever the page the player was opened from had no episode details, which happens when the details service times out and always when you open from Continue Watching; the player now looks it up itself and asks again a few times, and falls back to the show's description only when there really is none.
- [APK] **Chromecast search is sturdier and now tells you why it finds nothing.** The search asks the router for both plain discovery and an active scan, starts over every time the Casting panel opens, and re-reads the device list every two seconds instead of waiting for the router to announce changes. "No device found" now says why when it can (not on Wi-Fi, a VPN is on), shows a "Search again" button, and a small line with what the scan saw (routes seen / Cast routes / usable), so a report of a missing TV says where the search stopped. **Constraint:** if the line reads "0 routes seen", the phone's Cast service is not answering at all rather than the TV being missed.
- [APK] **The thin white line through the nav bar's selector pill is fixed for good when the bar is made rounded.** The earlier fix (one fill instead of three) did not touch the real cause: at high roundness the corner radius became exactly half the height, a perfect stadium with a zero-height straight band, and the GPU's rounded-rect drawing leaves a hairline seam through the middle of that shape. It only showed when Appearance > Nav bar roundness was turned up, which is why the default look never had it. The bar itself and the pill now stop a hair short of that shape (the bar at 49% instead of 50%, the pill 1dp under half its height), which looks the same but always keeps a straight band for the caps to meet on. The Extensions Available/Installed pill and the Schedule/News pill used the same radius and got the same fix. **Constraint:** at the default roundness nothing changes visually.
- [APK] **The Cast button now appears in the player.** Two things kept it hidden. The manifest lacked the two Wi-Fi permissions Chromecast discovery needs (`ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE`), so the Cast framework could never see a TV. And the button only showed after a device had been found, but the framework only searches while its own route button is on screen, which the player never had, so nothing ever searched. The player now asks the media router for an active scan while it is open, and the button always shows; tapping it opens the device picker, which searches too. **Constraint:** the button now always shows while Settings > Player and streaming > Cast Button is on, even before a TV is found or without Google Play services; in that case the Casting panel says Chromecast isn't available instead of listing TVs.
- [APK] **The build works again.** Every debug and release build stopped before compiling anything, because the CloudStream library that lets Anisu load `.cs3` plugins was pinned to a version JitPack never managed to publish. It now uses the last version of that library line the repository really serves, and the small HTTP library the plugins make their requests through is included so the app compiles. **Constraint:** newer CloudStream releases need a newer Android SDK than this app builds against, so plugins stay on that version for now.

## [1.0.3] - 2026-10-29

### Added
- [APK] **"No image" picture for titles without a wide banner.** One fixed gradient with "No image" written on it now stands in for the banner on the Continue Watching and Your Next Watch cards, the top of the details page, the movie row and the source picker. The picker and the movie row used to show an empty box. The home hero keeps its own gradient design, since it shows the portrait cover.
- [APK] **Chromecast.** A Cast button in the player's top bar, between the autoplay switch and the lock, sends the playing stream to a TV. While casting, the player shows its own controls (play/pause, skip, seek bar, Stop casting) and the phone's video stays paused; stopping carries on from where the TV was. Settings > Player and streaming > Cast Button turns the button off. Subtitles go to the TV too: the phone fetches each subtitle file, converts SRT/ASS to WebVTT and serves it on the local network, and a Subtitles menu on the casting screen switches or turns them off. Streams that need special request headers, and episodes stored on the phone, can't be played by a TV.
- [APK] **Orion Store badge in the README.** The header and the Install section now carry the "Get it on Orion Store" badge linking to Anisu's Orion Store page.

### Fixed
- [APK] **No more thin white line inside the nav bar's selector pill while it moves.** The pill was drawn as three translucent fills stacked on the same rounded shape, and the faint seam through the middle of that shape added up three times while the pill stretched between tabs. It is now one fill with the colours blended up front, and its outline sits inside the edge.

## [1.0.2] - 2026-10-28

### Added
- [APK] **Cute bread background.** A new "Cute bread" choice in Appearance > Background animation: little toast and buns with sleepy faces floating behind the screens.
- [APK] **Seek bar styles.** Pick Classic, Cookie, Dot or Outline in Settings > Playback > Controls > Seek Bar Style.

### Fixed
- [APK] **The clock no longer runs past the end of the bar.** Some streams report a shorter length than what plays; the bar now never ends before the current position.

## [1.0.1] - 2026-10-27

### Added
- [APK] **Hold the video for 2x speed.** Pressing and holding anywhere on the video plays at 2x, shows a small "2x" pill at the top, and returns to the previous speed the moment the finger lifts. Dragging for brightness or volume still works and cancels the hold. **Constraint:** a new "Hold To Speed" switch in Player and streaming turns it off; it is on by default.
- [APK] **Skip times from the stream itself.** When a source reports intro, outro or recap times for a stream, the player uses them first, and AniSkip only fills in the segment types the source did not give. The skip button still appears only while one of these segments is playing.
- [APK] **Failed extension requests are written to the diagnostics log.** Extensions often swallow their own errors and return nothing, so the log never said why a source gave no videos. Every extension request that fails now logs its status or exception, with host and path only and never the query, capped per minute so a dead host cannot flood the log.

### Removed
- [APK] The unused "Skip outro" jump to the next episode that belonged to the old last-two-minutes fallback.

### Fixed
- [APK] **The number inside the skip button is centred.** It was drawn as ordinary text and sat high, because the replay icon's circle is centred below the icon's box. It is now drawn by hand on the circle's centre, whatever the font.
- [APK] **AniSkip is asked again with the episode length.** AniSkip picks the matching submission by episode length, which was never sent. When the first answer is empty, the app now waits for the real length and asks once more, and empty answers made without a length are no longer remembered for the whole session. A title that AniList has no MyAnimeList id for is now logged instead of failing silently.

## [1.0.0] - 2026-10-24

### Added
- [APK] **A one-time welcome card on first launch.** After the start-up animation, a frosted card in the style of the error card greets the person with the logo on a slowly rotating Material shape, a short welcome message a "Join us on Telegram" button and a sign-off from the Anisu Team, while the app behind it is blurred. It closes with its button and is never shown again.
- [APK] **A "Movies" section on a movie's page, under Comments.** Movies used to show only the "Play movie" button. Now a "Movies" header sits under Comments with a row laid out like an episode, minus the episode badge: the thumbnail, the movie's name, its release date and a short description. A tap plays the movie, and holding it opens the same menu as an episode (download, or play with the source picker / on auto). The release date comes from AniList's full start date, so the details request now asks for the month and day too.
- [APK] **Deleting a download now asks first.** Tapping the bin on the Downloads screen opens a small confirmation card with Cancel and Delete, so a stray tap no longer removes an episode.
- [APK] **Downloads and stars counters in About.** A new "The project" group shows how many times Anisu's APKs have been downloaded — every asset of every published release, summed — and how many stars the repository has, both read live from the public GitHub API the updater already uses. Each row opens the page it counts. The numbers count up when they arrive, `…` marks the wait and `—` a lookup that failed, so GitHub being unreachable never reads as an empty project. **Constraint:** asked once per app run, both because the answer does not change while the app is open and to stay well inside GitHub's unauthenticated rate limit.
- [APK] **Nightly download counter, shown only on the nightly channel.** GitHub counts downloads only for release assets, and nightly APKs live on the `apk-nightly` branch, where the API exposes no counter at all — so the number did not exist. Anisu now counts its own: every nightly update the app downloads adds one to a free public counter, and About reads the total back into a "Nightly Downloads" row under Downloads. It is anonymous — no id, no device, no session, just one number — and best-effort in both directions: a counter that cannot be reached shows `—` instead of failing the screen, and a download that cannot be recorded still installs. The row exists only in a nightly APK, because which build you are running comes from the channel line of `version.txt`, baked into the APK when it is built: switching to the nightly channel inside a stable install changes what the app looks for, it does not make that install a nightly. **Constraint:** it counts the nightly downloads made through the app, which is the path the nightly channel exists for; an APK fetched by hand from the branch cannot be counted.
- [APK] **The changelog and the licence are readable inside the app.** Two new rows in About open the project's own `CHANGELOG.md` and `LICENSE`, read live from the repository exactly the way the Contributors screen reads its list, with the copy from the last launch served when there is no connection and a refresh button for a forced re-read. The changelog is drawn with the few Markdown rules the file uses (headings, bullets, bold) instead of pulling in a Markdown engine, a bullet written over several lines is joined back into one bullet rather than leaving its second half as a paragraph of its own, and the licence, which is wrapped at 70-odd columns in the file, is joined back into paragraphs so the screen does the wrapping instead of drawing one short line per block. **Constraint:** no bundled copy — the text is always the one the repository publishes, so a note edited on GitHub shows up without a new APK.
- [APK] **Design credits** on the License and attribution screen: Nuvio for the animations and navigation bar, CornCastle for the details and schedule screens. Both cards link to their source, and the README credits them too.

### Changed
- [APK] **About links to Telegram instead of Discord.** The row now opens https://t.me/anisu_anime_app, with Telegram's own logo on it instead of a generic chat-bubble icon.
- [APK] **`CLAUDE.md` records the AniList query split.** The details query is the heavy one (characters, staff, relations, recommendations) and stays on the details page only; episodes, the player and the source search keep their own lighter requests. The rule is written down so a later change does not move episode fields into the details query and put the heavy answer back on the path to streaming.
- [APK] **Clearer disclaimer and credits.** The README and the License screen now say plainly that Anisu is free and non-commercial, hosts no video and ships no sources, credit Aniyomi and Tachiyomi (Apache 2.0) and AniList, and the add-repository box tells people Anisu provides no repos.

### Fixed
- [APK] **Search finds shows even when the title is misspelled.** The typo tolerance only ranked titles the app had already shown, so a mistyped title ("narto", "shingeki no kyojn") that AniList could not match returned nothing. When the first page has no close title, the search now retries with two shortened forms of what was typed, ranks everything it finds by how close it is to what was typed, and shows the close ones first.
- [APK] **The app logo now looks the same with a custom Android colour palette.** The launcher icon declared a monochrome layer, so with themed icons switched on Android drew only a tinted letter A instead of the logo. The layer is removed from both launcher icons, so the real logo shows in every palette. **Constraint:** the icon is no longer tinted by the system theme.

## [0.5.5] - 2026-10-22

### Added
- [APK] **Screens open without a connection.** Every answer AniList gives is now also kept on the device (in `files/anilist-cache`, one small file per request, at most 300 answers, dropped after 7 days), not only in memory for as long as the app runs. Home, search, the details page and the lists therefore still open with the last content they had when the phone is offline or AniList cannot be reached at all, and a small "Showing saved data · no connection" bar says so until a request works again. The bar disappears by itself the moment AniList answers. **Constraint:** a saved answer is only used for a request the app would cache anyway (feeds, details, search, lists); a mutation is never replayed from the cache.
- [APK] **Logging can be turned off.** Settings › System has a "Keep logs" switch. It is on by default; switched off, nothing new is written to the device (a crash is still recorded so the next launch can say what ended the last one), and the choice survives a restart. The in-memory session log is cleared when it is switched off.
- [APK] **Notifications show the app's real logo.** Android draws a notification's header with the icon it has cached for the package, and with Material You theming that icon is recoloured into the wallpaper palette (a red badge with a dark A, while the app still shows the dark logo). Every notification — downloads, update and new episode — now sets the app logo itself as its large icon, so the shade shows the same mark as the app whatever the system icon theme does. The adaptive icon also declares a monochrome layer now, so a themed launcher uses the A itself instead of a shape generated from the artwork.
- [APK] **Discord link in About.** The Links group now has a Discord row (`discord.gg/Qhn6B76Z3`), next to the repository and the issue tracker.
- [APK] **Old log entries delete themselves.** At every launch, lines older than 7 days are removed from both diagnostics files, together with their stack traces, so the report never carries weeks of history.

### Changed
- [APK] **The details page keeps its extra data on a separate request.** The MyAnimeList id (trailers) and the show's other titles (source search) are fetched by their own small query, in parallel with the details, exactly as in 0.5.4. Folding them into the details answer saved one request, but it put the heavy answer on the path the player needs; the split is the rule now (see `CLAUDE.md`, the AniList query split), so the details query stays heavy and everything around it asks what it needs. The page still writes one log line with the elapsed time and how many AniList requests the session has sent, so the cost of opening it can be read from an exported report.

## [0.5.4] - 2026-10-22

### Added
- [APK] **Start-up animation.** The logo's A fades in alone on black, slides left as the letters of the name appear one after another in bold white, then fades into the app. It plays once per launch and is skipped when the system's animations are off.
- [APK] **Faster downloads.** Several episodes download at the same time (Settings > Playback > Downloads, 1 to 3, two by default) and each one fetches several parts of itself in parallel.
- [APK] **Download queue controls.** Pause all and Resume all on the Downloads screen, move a waiting download up, down or to the front, and a Retry button on failed ones.
- [APK] **Retry with backoff.** A failed download tries again after 5, 15 and 45 seconds. An expired or refused link (HTTP 401, 403, 404, 410) asks the source for a fresh one; a busy server or a network error tries the same link again. A failure that is about to be retried raises no notification.
- [APK] **Download next episodes.** A button above the episode list on the details page queues the next 1, 3, 5, 10 or all episodes from the one you are on.
- [APK] **Download quality.** Settings > Playback > Downloads picks Ask, Same as streaming, or a fixed 1080p, 720p, 480p or 360p. With Ask, a dialog offers the quality for each download.
- [APK] **Wi-Fi only and pause on low battery** for downloads (Settings > Playback > Downloads). Low battery means 15% or under while not charging; downloads carry on by themselves afterwards.
- [APK] **Faster Start** (Settings > Playback > Preferred stream). When a stream is picked automatically, the best few sources are opened at once and whichever answers first plays. A server that failed in the last few minutes is tried last.
- [APK] **Subtitles scale with the video.** Subtitle text follows the height of the picture on screen, smaller in the portrait player and larger on a big screen; the Text Size setting is the size on a phone held sideways. Scale With Video in Settings > Playback turns it off.
- [APK] **Auto Source setting (Settings > Player and streaming > Preferred stream).** When on, tapping an episode on the details page skips the source list and starts playing straight away; the player chooses the stream from the preferred quality, preferred language, remembered source and source priority, exactly as it already does for Continue Watching. The Sources panel in the player still lets you switch stream, and "Play manually" in the Continue Watching menu still opens the list. It is off by default.
- [APK] **Search by source, in the filter sheet.** The filter sheet has a "Search in source" section with "All" (the default, the normal search) and one chip per installed, switched-on source. Picking a source searches only that source (with no text it lists what the source has on its popular page), and each result is matched to its AniList title so it opens the usual details page, with that source asked first for streams. It is off until chosen, so the normal search makes no extra requests. The choice is remembered across restarts and shows as a "Source: name" chip under the search bar, whose cross switches it off. A title the source has that cannot be matched to AniList is left out, and the sheet's AniList filters are not applied while a source is chosen. A source that is switched off or removed falls back to "All" until it is back.
- [APK] **Download progress in the notification.** The running download notification now names the episode ("Show · E5"), shows a real progress bar with the percent and the size saved, says "Waiting for a connection…" when the network is missing and counts the episodes still queued. While the app is still finding the stream, a "Preparing download…" notification stands in, so there is feedback from the first tap. When an episode finishes, or fails, a separate notification says so and opens the app. **Constraint:** a notification only shows once the notification permission is granted.
- [APK] **Buffering screen when a source is chosen.** From the moment a stream is picked until its first picture is out, the player shows the show's artwork dimmed, its title logo (or name) in the middle, "Buffering…" under it and a back button, instead of a black screen with a spinner. It also shows while the sources are still being looked up, covers the small video box in the portrait layout, and fades away when the video starts. **Constraint:** a stream chosen in the player's own Sources panel does not bring it back, since the video is already on screen.
- [APK] **"Play manually" in the Continue Watching hold menu.** Holding a Continue Watching card now offers Go to details, Play manually and Remove. Play manually opens the source picker for the episode that card would resume (the next episode when the card says Next Up), so you choose the stream yourself instead of the app picking it; hold a stream there to download it.
- [APK] **Source picker when you tap an episode.** Tapping an episode (or Play / Play movie) on a show's page now opens a
  source screen instead of starting the stream blindly: the episode's picture and name on top, chips for All and each
  extension that answered (plus a refresh button), then one card per stream with the extension and server, the
  quality and Sub/Dub chips and the number of subtitle and audio tracks. Streams appear as each extension answers, so
  a slow extension never holds the list back. Tap a card to play it; hold a card for a menu with **Download**, which
  downloads exactly that stream (and its subtitles) rather than the one the app would have picked. The stream you tap
  is remembered for the show's next episodes, like a pick in the player's Sources panel, and the player reuses the
  list, so it does not ask every extension a second time. **Constraint:** only the details page opens the picker;
  Continue Watching and Downloads still start playing directly.
- [APK] **"Next Up" Continue Watching cards.** The card keeps its layout (title and episode under the picture) and gains a glass
  chip in the picture's top-right corner. While an episode is still going the chip shows the time left (for example
  "12m left") and the progress bar stays. Once an episode has 30 seconds or less to go, the card switches to **Next Up**:
  the chip reads "Next Up", the picture is the next episode's thumbnail (the show's horizontal banner when there is none
  or it fails to load), the line under the title names the next episode, and a tap starts it from the beginning. When the
  next episode has not aired yet, the chip shows "Airs in N days", and for the last 24 hours a live HH:MM:SS countdown;
  a tap opens the show's page. The air time comes from AniList's next-airing data (cached for five minutes), the episode
  thumbnail from the existing episode-details lookup. **Constraint:** movies show only the time left, and a card keeps
  its old look until the lookup answers, so it never flickers or shows a wrong episode when offline.
- [APK] **Episode downloads, with every subtitle.** Each episode row on a show's page has a download icon (an arrow, a
  progress ring while it downloads, a tick when saved). The stream is picked the way the player picks it (Preferred
  quality and language, source priority). An HLS or DASH stream keeps one video quality plus every audio and subtitle
  track it carries, and every external subtitle file the source lists is saved next to it. Downloads keep running in
  the background with a notification. **Your downloads** (My Space) lists them with progress and size, plays them
  without a connection (with all saved subtitles in the player's Subtitles list) and deletes them.
- [APK] **My Space redesign.** The page now follows the sketch: your AniList banner behind the picture and name (a slowly
  colour-changing gradient when the account has no banner), a Settings box, a Your downloads box, then "My [AniList
  logo] List" with Sync. The chips read Favourites, Watching, Planning, Dropped, then the rest. Each card shows the
  title, the release date, a progress bar with the episode count above it and the percentage under it.
- [APK] **"New Anime" and "New Movies" banners on Home.** Two horizontal banners in the "Your Next Watch" style, one right above
  Upcoming Anime and one above Upcoming Movies. They show titles that premiered in the last 30 days, at most seven,
  with what came out today first, then yesterday, and so on (the most popular first within a day). Each card says
  "Released today", "Released yesterday" or "Released N days ago". A banner is hidden when nothing came out.
- [APK] **Optional "Swipe To Seek" gesture.** Swiping right across the video goes ahead and swiping left goes back (a swipe
  across the whole width is about two minutes), with a live "+23s" label and the seek applied on release. It is a
  toggle in Settings > Player and streaming, off by default, and is ignored while the controls are locked.
- [APK] **YouTube-style double-tap skip feedback.** Double tapping the left or right side now shows a soft half-disc on that
  side with three running chevrons and "N seconds". Further single taps on the same side within 0.7 s keep skipping and
  the seconds add up (10, 20, 30...), as on YouTube. Tapping the other side ends the run.

### Changed
- [APK] **Video playback and downloads use OkHttp** (HTTP/2, pooled connections) instead of Media3's own HTTP source, so many small segment requests no longer each open a new connection.
- [APK] **The pause screen no longer resumes the video when touched.** A touch only takes it away and shows the controls, and every touch on the player restarts its timer.
- [APK] **The app opens sooner.** Scanning the installed extensions reads every package on the phone and loads their code; it ran on the main thread inside `Application.onCreate`, so the first frame waited for it. It now runs in the background while the start-up animation plays, the scheduled update check, backup and notification jobs are queued the same way instead of on the main thread, and the pre-load of the last-watched episode waits four seconds so it no longer competes with Home's first requests and with the animation. Anything that needs a source (details, source picker, pre-load) waits for the scan instead of finding an empty list.
- [APK] **Searching inside a source is several times faster.** Matching a source's page to AniList used one title search per result, and every request waits 350 ms for the one before it, so a page took around seven seconds before anything showed. The titles are now matched five at a time in one combined AniList request (with the old one-by-one search kept as a fallback if the combined query is refused), so a page needs three or four requests instead of twenty.
- [APK] **Animations no longer rebuild the screens they sit on.** The animated background used to redraw the whole app 60 times a second; its shapes drift a few pixels a second, so it now updates 30 times a second with no visible difference and half the work. The profile banner's colour drift (`ShiftingGradient`) and the player's skip chevrons read their animated value while composing, which recomposed those views on every frame for as long as the animation ran; both read it while drawing instead, so a frame now costs a repaint rather than a recomposition.
- [APK] **The AniList response cache stays a fixed size.** It kept one lock per request ever made and a search creates a new one, so a long session grew it without bound; the locks are now 32 fixed stripes chosen by key, and an expired answer is dropped when it is looked up instead of sitting in the cache until the next eviction.
- [APK] **"Your downloads" is now the heading beside the back button.** It was a large title under the top bar; it now sits in the bar itself, with the description right below.
- [APK] **Continue Watching chip is darker and squarer.** The chip in the top-right of a card (time left, "Next Up", air countdown) now uses the same dark glass as the hold menu and softer corners like the player's subtitle bars, instead of a light, pill-shaped chip.

### Removed
- [APK] **The source catalogue rows are gone from Home.** The rows built from the installed sources (and the hero's fall-back
  to the first of them) no longer appear, and Home no longer fetches them.

### Fixed
- [APK] **Notifications show the app's current logo.** The small icon every notification uses (downloads, updates, new releases) was still the old ring-and-play mark drawn before the A, so the shade and the status bar showed a logo the app no longer has. It is now the A with its star, drawn full-bleed for the 24 dp silhouette Android keeps from it.
- [APK] **About and License and attribution have their title in the top bar.** Both screens drew an empty bar with only the back arrow, and put a large heading underneath it, so the header looked cut off at the top and left a coloured band under the status bar. The title now sits beside the back button like the other sub-screens ("About", "Licenses"), and the bar no longer paints over the page background.
- [APK] **New error card design.** Errors now show as a centred frosted-glass card: a caution-triangle badge, bold title, grey message and a wide "Try again" button, with a soft red wash. The "AniList is down" card sits in the middle of the screen with the whole app blurred and dimmed behind it (Android 12+; older versions dim only). Tap outside the card or the close button to dismiss it. Home row errors use a smaller version of the same card.
- [APK] **"AniList is down" card now appears during a real outage.** While AniList was down it answered with 401/403-style errors, which the app read as an expired session and used to reset the outage check, so only the per-row "Couldn't load this row" cards showed. Such ambiguous failures now trigger one token-free test request (shared across rows for 15 s): if that fails too, the outage card shows at once; if it works, it is a genuine session or request problem and the usual message is kept.
- [APK] **The "Buffering..." screen no longer stays up while the episode is playing.** The starting screen could be raised again after playback had already begun, and nothing cleared it, so the sound played behind a frozen buffering screen. It now clears as soon as the player is ready and playing, and re-selecting the source that is already playing no longer brings it back.
- [APK] **The blur is even across the whole screen.** The frosted areas (pop-up menus, bottom bar) only blurred where a poster or card was, so they looked like blotches. The blurred copy now includes the page colour underneath.
- [APK] **The autoplay switch lines up with the lock icon** in the player's top bar.
- [APK] **The background animation now shows on the Search and Details pages** as well.
- [APK] **The account banner extends to the top of the screen** instead of leaving a black strip under the status bar.
- [APK] **Posters at the sides and corners no longer shift when the details page opens from them.** The opening animation started from the poster's visible rectangle (boundsInRoot), which is cut off where a poster is partly outside the screen or its list, so those posters gave a smaller, offset starting point. It now starts from the poster's full position and size. The same rectangle also sizes the poster picture drawn inside the window: for edge and corner posters it differed from the size the poster was loaded at, so the picture missed the image cache and was decoded again just as the animation started, which made it lag. The poster picture inside the window is also no longer dropped once the page is open and composed again on the first frame of the close, which delayed the start of the close. **Constraint:** the starting rectangle may extend past the screen edge, exactly as the poster does.
- [APK] **Automatic source mode no longer gives up on the first source.** When the stream that started failed or never got ready, the player is meant to move on to the next listed source, but it looked the playing stream up in the Sources list by its resolved copy while the list held the unresolved entry, so it found nothing and stopped with an error (the log showed 'did not get ready in 25s' and then nothing). The lookup now follows the entry that was selected, and a failed server's other qualities are skipped so the next server is reached sooner. A source that arrived after the failure was also never tried, because the 'an earlier stream failed' flag was read after being cleared; it is now read first. **Constraint:** a stream picked by hand is still reported, not swapped.
- [APK] **A downloaded (or streamed) episode no longer stops with a playback error when a subtitle track cannot load.** Media3 threw an IllegalStateException from inside a subtitle track's loader (ERROR_CODE_FAILED_RUNTIME_CHECK), which took the whole video down; it happened on episodes resumed from a saved position, online and offline. The player now starts the same stream again from where it was with one subtitle track (English if there is one), and with none if that fails too, and the log names the tracks involved. **Constraint:** the cause inside Media3 is not fixed; only its effect is contained.
- [APK] **The Extensions screen no longer crashes when you scroll through many installed sources.** The crash was `Key "src:..." was already used`. Each row in the Installed list was keyed by its source id, and two installed packages can expose a source with the same id (the same name and language from two different repos; a package can even list one twice). Compose only checks keys when a row is drawn, so nothing happened until the list was scrolled far enough to show both rows, and then the app closed. Every row key is now made unique (the package name is part of it, and any remaining repeat gets a "#2", "#3" suffix), so duplicates simply show as two rows. **Constraint:** two sources that share an id still share their enabled/disabled switch and their saved health result, because both are stored by source id; only the crash is fixed, not the clash itself.
- [APK] **The source list now fills in much faster.** It used to run the title search across every installed source (up to 8 s each) and only then ask any source for streams, so nothing appeared until the slowest source had answered, and one stuck extension kept the spinner up for 60 s. The episode's own source is now asked at once, the search for the same episode in the other sources runs alongside it, and each source starts listing streams the moment the search finds it. An extension that has not answered after 25 s (it was 60 s) is dropped; what it already sent is kept. Streams found for an episode are also remembered for 3 minutes, so going back to the list opens it instantly; the refresh button always asks again. **Constraint:** the 3-minute limit is deliberate, because stream links expire.
- [APK] **Dubbed episodes now download with their subtitles.** Two causes. A dub that lists no subtitle files of its own now borrows the same extension's sub streams' files (same server first, up to three tried). And when the player could not read an HLS stream and the playlist was read directly, only one picture quality was taken, which dropped subtitles carried inside the stream (they stream fine but were never saved); a playlist with embedded subtitles is now kept whole. The log also says how many embedded subtitle tracks a stream carries. **Constraint:** borrowed subtitles are timed to the sub, so a dub with a different intro can be a few seconds off (the Subtitles panel's offset fixes that); keeping a whole playlist makes that download larger.
- [APK] **Downloads now save every subtitle the source offers.** Subtitles were fetched one after another under a single 20 s limit, with the stream's Referer sent to the subtitle host (which many refuse), and a timeout threw away all of them. They are now fetched four at a time, each retried without the stream's headers if refused, and the ones that finished are kept when the 30 s limit hits.
- [APK] **Less buffering during playback.** After a stall the player resumed on only 3 s of video, so a weak connection stalled again within seconds; it now waits for 6 s (and starts on 2 s). The in-memory window was five minutes ahead and five behind with the memory cap overridden, which could squeeze low-memory phones into stutter; it is now two minutes ahead and one behind, with the cap respected. Streams also get 15 s connect and read timeouts (the stock 8 s failed slow servers outright) and follow redirects between http and https.
- [APK] **A stream that never loads no longer leaves the buffering screen up forever.** Only errors used to move playback on, so a link that hung without failing buffered endlessly. If a stream is not ready after 25 s the next listed source is tried; for a stream picked by hand the player says that source is not responding so another can be picked.
- [APK] **Downloads screen now moves live.** Media3 updates each download's progress inside the same object, so the list saw "no change" and stayed frozen (0% · 2 MB) while the notification kept counting. Progress is now copied out as plain values every half second, so the percent, size and bar on Your downloads follow the notification.
- [APK] **The nav pill stays on My Space (or any tab) when Settings or Your downloads opens.** While the bar fades out the route is no longer a tab, and the pill fell back to Home. It now keeps the last tab it was on.
- [APK] **A disabled source can be switched back on.** The long-press menu on an installed source kept the row it saw first, so it kept offering "Disable". The press handler now follows the row's current state, and Enable reads the live disabled list.
- [APK] **The video no longer keeps playing after picture-in-picture is closed or the app is left while loading.** Closing the floating window left the app stopped but the video running, because the player only paused on a stop that happened outside picture-in-picture. It now also pauses when picture-in-picture ends while the app is not on screen. A stream that finished loading after the person had already left the app used to start by itself in the background; it now waits, and starts when the app comes back.
- [APK] **Tapping left then right quickly no longer skips the video.** The player paired any two quick taps as a double tap,
  whatever side they landed on. A double tap now needs both taps on the same side; a tap on the other side just starts a
  new first tap.
- [APK] **"360p" in Settings > Playback no longer breaks into "3 / 6 / 0p".** The five quality chips shared one row and the
  last was squeezed into a sliver. They now sit in a wrapping row with labels that never break, so 360p drops to a
  new line when it does not fit.
- [APK] **Preferred Language "Dub" now starts a dub.** Playback began on the best-ranked source the moment it answered,
  and a dub usually answers later, so the sub started and the dub was never considered (the same happened when
  resuming from the remembered source). The first pick now waits for a stream in the chosen language: it starts as
  soon as one appears, when every source has answered, or after 15 seconds, so a show without a dub still plays.
  A dub is also recognised from the server or extension name and the audio list, not only the stream label.
  **Constraint:** a stream picked by hand for the show still wins over the language preference.
- [APK] **Bottom sheets (characters, trailers, comments, menus) no longer show the page sharp behind them, and no thin
  white box lines appear.** The window blur was requested while the sheet was still composing, before its window
  existed, so it silently never applied; it is now requested once the window is attached. On phones that switch
  window blur off (battery saver, low-end devices) the popups now use a nearly solid glass fill instead of a 66%
  see-through one, so text behind never overlaps. The sheet's hairline edge was a full `border`, which also stroked
  the straight sides and bottom of the sheet; it is now drawn along the top edge and corners only.
  **Constraint:** real blur still needs Android 12+ and the phone's window blur enabled.

## [0.5.2] - 2026-10-20

### Added
- [APK] **Sakura accent colour**, a soft cherry-blossom pink. Text on light accents is now dark so it stays readable.
- [APK] **Three new background animations:** Cherry blossom (drifting petals), Snowfall, and Halloween (pumpkins, bats and ghosts). The animation picker scrolls to fit them.

## [0.5.1] - 2026-10-20

### Added
- [APK] **Background animation** (Appearance > Background > Background Animation): None, Circles, Triangles or Material shapes drift slowly behind the screens. They are drawn behind everything, so posters, cards and sheets stay fully opaque and the shapes only show in the empty space. Off by default; the loop pauses when the app is in the background.
- [APK] **Autoplay switch in the player.** A YouTube-style pill in the player's top bar (landscape and portrait); when on, the next episode starts when one ends. Hide Next And Previous in Settings > Player and streaming removes those two buttons from the controls, and the play and seek buttons spread out to fill the gap.

### Changed
- [APK] Autoplay is controlled only from the player, not from Settings.

### Removed
- [APK] Haptic feedback: the vibration on taps, switches and holds, its Settings switch and the VIBRATE permission.
- [APK] YouTube from the License and attribution screen.

## [0.4.5] - 2026-10-18

### Added
- [APK] **Your own font (Settings > Appearance > Font).** Tap "Add your font" and pick a .ttf or .otf file: all text in the
  app switches to it, and the box turns into a card with the font's name and a bin to remove it again. Below it,
  **Use Different Font For Subtitle** reveals a second box for a font used by subtitles only; with it off, subtitles
  follow the app font. **Constraint:** the font is copied into the app's own storage, so deleting the original file
  does not affect it; a file that is not a font is refused with a message. A font with a single weight shows
  headings in the platform's synthetic bold.
- [APK] **Ambient mode in the portrait player.** The area under the video glows in the colours of what is playing, like
  YouTube's ambient mode, and the colours drift as the picture changes. It is read from the video a few times a
  second (once while paused) and can be switched off under Settings > Playback > Portrait player > Ambient Mode.
  **Constraint:** portrait only; if the phone refuses to hand the frames over (a protected stream) the glow stays off.
- [APK] **Frosted glass menus and sheets.** The dropdown menu, every bottom sheet (episodes, sources, subtitles, audio,
  player settings, search filters, comments, trailers, characters, extension settings) and the extension setting
  dialogs now use the same translucent glass as the Continue Watching "Remove" card, with the screen behind blurred
  on Android 12+ phones that allow blurring between windows. **Constraint:** on older phones, or with that
  blur turned off in the system, they keep the translucent glass without the blur. The landscape side panels are unchanged.
- [APK] **"Any" for Preferred Quality (Settings > Playback).** Asking for a particular resolution can mean waiting for the
  source that has it. With **Any**, playback starts on the first stream in your chosen language (Sub or Dub) that
  answers, with no wait for a better-ranked source or a higher resolution. A stream picked by hand for a show still
  wins. **Constraint:** the language preference is kept; only the resolution is given up.
- [APK] **"Your Next Watch" cards open their details with black bars.** Tapping a card now grows a black bar up out of its
  top edge and another down out of its bottom edge; each also grows across the card, so the two meet in the middle and
  the whole screen is black, and then the details page shows up out of the black. Going back plays it in reverse:
  the page goes, the bars start from the full screen and pull in to the card's edges. **Constraint:** only these cards
  use the bars; posters, list rows and the hero banner keep their window-grows-out-of-the-poster animation.
- [APK] **Preferred stream: quality and language, in Settings > Playback.** A new "Preferred stream" group has **Preferred
  Quality** (1080p, 720p, 480p, 360p) and **Preferred Language** (Sub or Dub). When a show starts playing, the app now
  picks its stream by them instead of just taking the first one: the language first (the other one only when the show
  has no match), then the closest resolution (the best stream at or below your choice, a higher one only when nothing
  at or below exists, and a stream that names no resolution last). Streams that still tie fall back to the source this
  show last played from and then to your source priority. **Constraint:** only the streams that have arrived when
  playback starts are compared, so a slow source that answers later is not considered, and the choice is read from the
  stream's label, so a source that labels neither quality nor Sub/Dub is treated as an unknown-quality sub. A stream
  chosen by hand in the Sources panel sticks: for the next 3 days that show's episodes start on the same stream (same
  extension, server, language and, when the exact one is not listed, the closest resolution), ahead of the preferred
  quality and language; picking another stream by hand replaces it.
- [APK] **"Your Next Watch" banner on Home.** Under Continue Watching there is now a horizontal banner of wide cards that
  loops endlessly and slides on by itself every few seconds (the centred card is full size, its neighbours peek in
  smaller and dimmer, and the text lags behind the picture as it slides). Each card shows the title on top and, at the
  bottom, "Because you watched ..." with the show of yours it was suggested by. The suggestions are AniList's own
  recommendations for what is in Continue Watching plus your Watching and Completed lists (AniList's when signed in,
  the device's otherwise), one from each show in turn, never a show you already watch, never an adult title. It stays
  hidden until there is something to base it on. **Constraint:** the banner is rebuilt when the set of shows changes,
  not while an episode plays.
- [APK] **Pause screen in the player, in the style of Nuvio.** Two and a half seconds after you pause, the controls leave and
  the frozen video dims under "You're watching", the show's logo (its plain title when there is none), the episode as
  "S2E5", the episode name and its synopsis, bottom left; the text fades and rises into place. A tap on it resumes.
  Movies show no episode line, and an episode a source only calls "Episode 5" gets no name line. Portrait has a smaller
  version over the video. Settings > Playback has a **Pause Screen** switch (on by default).
- [APK] **Release and new-episode notifications, with an inbox.** A small bell at the top right of the home banner grows,
  the way the search bar opens, into a list of every notification received so far (newest first, with poster, message
  and time; a dot on the bell while something is unread). A tap on a row opens that show; the cross or Back folds it
  and marks everything read, and "Clear" empties it. The inbox is filled even when the system cannot show the
  notification. Notifications themselves: an unreleased show you asked about is announced the moment it releases, and
  everything on your Watching list (AniList or on-device) or followed gets one per new episode. Upcoming shows'
  details page says **Notify me** (then "Notifying you") where it used to say "No episodes yet". A background check
  runs about every three hours with a network; the first time a show is seen it only records where it is, so nothing
  fires for episodes that were already out. A tap on the system notification opens that show's details page.
  Settings > Notifications has a master switch and a Watching-list switch; the notifications use their own
  "New episodes & releases" channel. **Constraint:** AniList only knows a show's next episode, so a notification can
  arrive a few hours after the episode aired, and Android 13+ needs the notification permission the app already asks
  for at launch.
- [APK] **Soft haptic feedback, with an on/off switch.** The phone now gives a short, gentle vibration when you tap a poster or
  card, flip a switch, change tab (the nav-bar pill also ticks as you drag it across tabs), pick a chip or detail tab,
  press play/pause or seek in the player, use the player's side panels, and when a press-and-hold opens the Continue
  Watching or Extensions menu. The pulses are deliberately light - the soft "low tick" primitive on phones that have it,
  a very short low-amplitude pulse elsewhere - and the old sharp system long-press buzz was replaced with them.
  Settings > Feedback > "Haptic feedback" turns all of it off. **Constraint:** the system's own "touch feedback" setting
  is respected too, so nothing vibrates if the phone has that off; the auto-rotating home banner never vibrates on its own.
- [APK] **11 more accent colours.** Red, Crimson, Coral, Pink, Purple, Indigo, Blue, Cyan, Teal, Brown and Slate join the
  palette in Appearance (the row already scrolls sideways). **Constraint:** all are mid-tones so the white text on
  accent buttons stays readable; saved choices keep their keys.
- [APK] **Each source remembers its last test.** The Extensions list now shows "Streams OK" or "Streaming failed" with how long
  ago it was tested, so you can see which sources work without testing again. **Constraint:** informational only;
  sources are not hidden or reordered automatically.
- [APK] **License and attribution screen** (Settings > Info, above About). A card for every service Anisu uses (AniList,
  MyAnimeList / Jikan, TMDB, ani.zip, Kitsu, AniSkip, YouTube, Anime News Network, Aniyomi and the open-source libraries)
  with its logo, what Anisu uses it for, the credit line it asks for (including TMDB's required notice) and a link.
  Logos are the services' own icons fetched when the screen opens, over a coloured letter badge that shows offline.
- [APK] **Comments on the details page, through your AniList account.** A new "Comments" card opens a sheet with the show's
  AniList discussions (its forum threads). Pick one to read its comments with the replies nested under them, and load
  more as you scroll. Signed in with AniList you can write a comment, reply to one, like or un-like it, and start a
  discussion when the show has none; your comment shows at once where it belongs. Signed out you can read everything
  and are told that writing needs the AniList sign-in. Locked threads are read-only. **Constraint:** comments are AniList's
  own, so a show without an AniList id has no Comments card, and the text is shown as plain words (images, videos and
  spoilers appear as "[image]", "[video]" and "[spoiler: ...]").
- [APK] **A "Clear anime details cache" button on the Backup screen.** It forgets everything the details page keeps:
  the saved episode lists (memory and disk), episode titles, thumbnails and synopses, logos and backdrops, trailer
  lists and the AniList answers, so the next details page fetches them fresh. That is the fix for a title stuck on
  an old or wrong episode list. **Constraint:** nothing of the user's is touched: lists, watch progress, settings and
  backups stay as they are, and no pictures are removed.
- [APK] **Trailers now play inside the app, from YouTube's own stream, instead of YouTube's embedded player.** Many
  trailers refuse the embedded player and showed "video unavailable". The app now asks YouTube for the video's stream
  the way its own apps do and plays it with the app's player: playback controls, buffering indicator, a fullscreen
  button that turns the video landscape, and a pause when the app leaves the screen. It prefers an adaptive HLS
  stream, then a single mp4 with sound, then a picture file and a sound file joined (up to 1080p). If YouTube gives
  no stream, or the stream fails to play, the sheet falls back to the embedded player as before, and the button in
  the sheet still opens the video in YouTube. **Constraint:** YouTube changes which app identities it accepts from time
  to time; `YouTubeStreamResolver` keeps them in one list, and a trailer that goes back to the embedded player is the
  sign that list needs updating.
- [APK] **A fix archive pushed with the wrong commit title now says so instead of passing in silence.**
  The extraction only runs for a commit title starting with `Maygodblastyou`, `fix` or `n`, and a
  title that missed all three produced a run that was simply skipped — indistinguishable, in the
  Actions list, from an archive that had been applied. Such a push now reports the archive it did
  not apply as a warning annotation and in the run summary, naming the file and the title it read,
  and a push that changed no archive at all no longer starts the workflow.
- [APK] **Search suggests titles as you type, and shows the top results in your chosen layout.** AniList only finds
  titles that match what is typed exactly, so a small typo or a half-typed word turned up nothing useful. While the
  search panel is open it now lists your earlier searches that match, then up to five titles close to what you typed
  (a missing or swapped letter still counts), then the top results: nine as a grid or five as a list, following the
  grid/list switch. **Constraint:** suggestions are ranked from the titles this session has already shown, so a title
  AniList never returns for a badly misspelled query cannot be suggested.
- [APK] **Anisu now backs itself up: one `.anisu` archive a day, the last three kept.** Nobody should have to remember
  to tap **Create backup**, so a daily job writes a copy into app-private storage and drops the oldest one as a
  new one lands. Settings → Backup shows the switch, when the last copy was written, a **Back up now** action,
  and a **Restore** beside every kept copy. The job runs while the app is closed and needs no network, no
  permission and no account.
- [APK] **Updates can empty the APKs it already downloaded, and open the changelog.** "Clear downloaded updates"
  counts the update APKs sitting in the cache and deletes them on a tap, and "Changelog" opens the project's
  `CHANGELOG.md` in the browser.
- [APK] **The notification row in Updates says whether Android would really deliver an alert, and opens the switch.**
  It reports On/Off and goes straight to Anisu's own notification settings, which used to be reachable only
  after a test notification had failed.
- [APK] **Backup has its own row in Settings, right beside System, and a screen of its own.** Saving and
  restoring your settings, watch progress and local library into an `.anisu` file used to be buried at
  the bottom of Settings → System, under the diagnostics card, so it was easy to miss. It is now a
  **Backup** row in the App group that opens a dedicated `Backup` screen; System keeps only the
  diagnostics tooling. The two actions, the file picker and the "Anisu restarts itself to apply the
  restore" behaviour are unchanged — only where you find them moved.

### Changed
- [APK] **Resuming a show now tries the source it last played from.** While a stream plays, the app remembers which extension, server and quality it came from, and keeps that for 3 days after it last played. Resuming from Continue Watching (or opening the next episode of that show) starts with the same source as soon as it answers, waits up to 8 seconds for it if it is slow, and only then falls back to your source ranking. Pre-load warms that same source. Removing a show from Continue Watching forgets its source, and after 3 days without playing the memory expires on its own. **Constraint:** if the remembered source does not have the episode or fails, the normal ranking takes over, and the exact server is only matched when it is listed for that episode.
- [APK] **The app version is now 0.4.2 (version code 2026101703).** `version.txt` is the single source for both. The code is one above 2026101702 (0.4.1), so the update installs over it. **Constraint:** the code is a date-style number that must stay above this one from now on.
- [APK] **The app version is now 0.4.1 (version code 2026101702).** `version.txt` is the single source for both. The code is higher than the previous 2026101503 and than 2026101701, so the update installs over either build. **Constraint:** the code is a date-style number that must stay above this one from now on.
- [APK] **Every settings screen now has the same shape: heading outside, a box, a line between rows, a description under each title.** Player & Streaming is rebuilt from your sketch as Player gestures (skip amount, double tap to skip, one "swipe to adjust volume & brightness" switch), Picture in picture, Pre-load, Subtitle and Streaming priority. The subtitle live preview stays, as the first row of the Subtitle box. Appearance is split the same way (Title, Color palette, Navigation bar, Reset) with its sliders, presets and blur switch as rows, System's log buttons are rows with descriptions, and the headings on Settings, About, Updates and Backup are now plain sentence-case text instead of small capitals. Shared pieces `GlassContentRow` and `GlassSliderRow` were added, and `GlassToggleRow` no longer needs an icon. **Constraint:** the two gesture switches are now one, so brightness and volume swipes turn on and off together.
- [APK] **TMDB logos, posters and backdrops load much faster.** Answers (ani.zip mapping plus the TMDB images) are now kept on the phone for 14 days, so a show seen once opens with its art instantly, even after a restart. Two screens asking for the same show share one request instead of making two, the slow Kitsu cover can no longer hold the rest up (it gets 4 seconds), every artwork request has a 10 second limit, and Home starts the lookups for the whole carousel as soon as it is known, a few at a time. A failed TMDB call is never stored, so a bad moment does not stick. **Constraint:** the stored answers are dropped when a TMDB key is added or removed, and "clear cache" wipes them too.
- [APK] **Extensions screen redesigned.** A floating, frosted Available / Installed bar (the Home nav bar's twin: same glass, spring pill and hold-to-drag) sits at the bottom with a circle beside it. The circle opens an "Add extension" card that rises from under the screen over a frosted blur (the plus turns into a close cross); it lists your repos with an on/off switch and a delete button each. On Installed, when an extension has a newer build, the circle becomes a download arrow that opens an "Update sources" card with Update per source, Update all and Not now. Installed rows have a Test button, and holding one floats it over a live blur like Continue Watching, with Configuration, Disable / Enable and Delete. The old stacked page (repository box, long lists, test dropdown) is gone. **Constraint:** deleting a source removes its whole extension when that extension bundles several sources.
- [APK] **Home hero banner loops endlessly.** Swiping past the last slide now continues to the first (and backwards from the
  first to the last) instead of stopping at the ends; the dots and the auto-rotation follow the loop.
- [APK] **Search list mode: the whole card opens the page out of its poster.** Like My Space cards, a tap anywhere on a
  list-mode result (title, tags, empty space) now starts the poster-expands-into-details animation; before only a
  tap on the poster itself did, and any other tap opened the page with a plain fade.
- [APK] **Player subtitles: one joined box.** A multi-line subtitle's rounded bars now join into a single stepped shape
  (corners between neighbouring lines are squared off, only the outer corners stay rounded). With the rounded
  background off, the plain rectangle hugs the text instead of stretching across the whole video width.
- [APK] **Extensions: choose which repo "Available sources" shows.** With more than one repo added, a chip row above the
  search box offers **All** (the default, repos merged) and one chip per repo (e.g. "yuzono/anime-repo (120)");
  picking a repo lists only its extensions, and "Update all" then covers just that list.
- [APK] **Extensions: "Available sources" folds.** The catalogue starts collapsed (tap its header to open; typing in the
  search box opens it). A new **Update all (N)** button, visible even while folded, downloads and installs every
  installed extension that has a newer build in a repo, one after another, with a progress line and any failures shown.
- [APK] **Extensions "Test sources".** Every source in the picker now shows its language and extension version
  ("Anikoto · EN · v16.11"), so two sources with the same name can be told apart. Several sources can be ticked and
  tested in one run, and a "Test all" button runs every installed source one after another with a progress line, a
  "N of M working" summary and one result card per source.
- [APK] **Movies on the details page.** A movie (AniList format MOVIE) shows its running time (e.g. "1h 52m", from AniList)
  in the stats row instead of an episode count, the main button reads "Play movie" / "Continue movie · 12:30" /
  "Rewatch movie" instead of "Play Ep. 1", and the Episodes section is removed entirely.
- [APK] **Subtitle backgrounds are softer, with a "Rounded subtitle background" switch.** The bars behind each line were
  nearly pill-shaped; they now have gently rounded corners, a little more side padding, and the bars of a two-line cue
  touch. A new switch (Settings > Player and streaming > Subtitles, and the player's subtitle panel) turns it off, and
  the subtitles then sit in one plain rectangle box.
- [APK] **The Trailers row lists every trailer.** AniList's own, Jikan's promos and a YouTube search for the show's trailers, PVs,
  teasers and sub / dub versions (short videos that name the show) are merged without duplicates.
- [APK] **Subtitles have rounded corners.** The background behind the subtitle text was a square block, and the player's
  subtitle view cannot draw anything else. Each line of a cue now gets its own rounded bar, as wide as the line, in the
  background colour and opacity chosen in the Subtitles panel (a fully transparent background still gives the
  outline-only look). **Constraint:** the subtitle file's own colours, fonts and sizes are still ignored, as before; picture
  subtitles (bitmap formats) keep their own look.
- [APK] **Subtitles are on by default, and your choice is remembered for the session.** A stream with subtitles used to
  start with them off, so they had to be switched on for every episode and every source. Now subtitles turn on by
  themselves when the stream has them (the English track if there is one, otherwise the first), and once you
  pick a track or turn them off, that choice is used for every following episode and source until the app is closed.
  **Constraint:** the choice is kept for the run of the app only; a fresh start begins with subtitles on again.
- [APK] **Your AniList lists are now kept cached while the app is open.** My Space and the home banner's hearts
  used to ask AniList when you first looked, and again once the two-minute cache had run out. The six lists
  (Watching, Planning, Completed, Paused, Dropped, Repeating) and your favourites are now fetched as soon as the
  app opens and fetched again every 90 seconds, a little inside the cache's lifetime, so they are always ready.
  It runs only while the app is on screen and only while signed in. **Constraint:** the lists are read one after
  the other, so the refresh stays far below AniList's request limit.
- [APK] **Switching tabs is now a soft cross-fade instead of a slide.** Home, Search, Schedule and My Space used to
  travel sideways as one sheet; the page you leave now fades out while the next one fades in, in place, like
  the reference recording. The bar still waits `TAB_TRANSITION_MILLIS` before it accepts the next queued tab.
- [APK] **The details page now closes into the home banner as the banner itself.** Opened from the hero banner, the
  page used to shrink to the banner's size showing a bare picture, and only when the transition ended did the
  gradient and title pop in. The banner's own slide (artwork, fade to the page colour, logo or title, genres,
  buttons) is now drawn under the shrinking window, so it lands looking exactly like the banner and the
  hand-over is invisible; the open starts from the same picture. The banner's logo is remembered once it has
  been prepared, so the copy under the window shows the lettering at once instead of the plain title first.
  **Constraint:** posters and list cards keep the picture-only morph; only the banner uses its own cover.
- [APK] **Nightly builds are named `0.3.0-nightly`, without the timestamp.** The `-2026.10.11.1846` suffix made every
  hourly build look like a different app and put a clock reading where a version belongs. What identifies a build
  is now the commit it was made from, which CI records and the updater compares.
- [APK] **Updates leads with the answer and keeps every setting one tap away.** The screen was six groups of rows —
  install, check, version, channel, automatic checks, storage — so "is there something to install?" and the
  button that installs it were things to hunt for, and taking a new build meant scrolling past settings nobody
  opened the screen for. It opens with one status card now: the installed build, what the updater is doing and
  the single button that acts on it (download and install when there is a build, check when there is not, its
  own progress while the file comes down), with the build's notes inside that card and the version code in its
  small print. Everything that is a setting sits behind one "Options" row that opens in place, and the channel
  is a two-option switch on a row instead of a card. About and the rows themselves still use the shared pieces
  in `ui/components/GlassSettings.kt` on the app's 16dp grid. **Constraint:** the behaviour is untouched — same
  GitHub check, same resumable `.part` download, same signature-verified install, same channel preference.
- [APK] **Backup is one compact card instead of three, and the long explanation folds away.** The switch, the last
  run, a manual copy and the kept copies sat in three separate groups with a paragraph of prose above them, so
  the screen opened on a wall of text and what a person comes for — that backups happen, and when the last one
  landed — was the part that had scrolled. It is one card now, with the two file-picker actions side by side at
  the bottom and what an archive holds (and that the AniList sign-in is deliberately left out) behind a
  "What's inside" row that opens in place. The new `GlassDisclosureRow` is shared, so any settings screen can
  fold a long explanation the same way. **Constraint:** restoring still closes the database first and
  relaunches Anisu, exactly as before.
- [APK] **A fix archive can be any format, and a push applies only the archives it brought in.** The extractor read a
  zip at the repository root and nothing else, so a `.7z`, a `.rar` or a `.tar.gz` was ignored; and it applied
  whatever `fix.zip` happened to be lying there, so an archive written before a version bump would have put an
  older `version.txt` back over a newer one. Anything named `fix.*` at the root is read now (7z and rar through a
  7-Zip binary the workflow installs when the runner has none), and a push extracts only the archive that push
  changed. A manual run still applies every archive present, because that is what "re-apply my archive" means.
- [APK] **The version rule now lives in one place, with every reader of the file listed.** How the
  version and the version code travel through the project — which reader takes which line, and that
  a `-P` value on the command line is a build input rather than a second source — was spread across
  the build script, the two workflows and the notes in `version.txt` itself. It is one section now,
  and it states the rule plainly: an update edits `version.txt` and `CHANGELOG.md`, and no other file
  repeats the number.

### Fixed
- [APK] **Poster open and close animation no longer stutters now and then.** The details page used to receive its data
  (artwork, AniList details, episode list; usually straight from the cache) in the middle of the animation, and each
  arrival rebuilt the hero and the whole episode list in a frame that also had to move the window, so some opens were
  smooth and some were not, depending on how fast the cache answered. The page now holds that data back until the
  motion has finished and applies it in one go. Two smaller causes are fixed as well: the window's outline built a
  new native path on every frame (it is reused now), and the home banners kept sliding on by themselves while a
  details page was opening over them (they now wait until the home screen is in front again).
- [APK] **The "Add extension" / "Update sources" card no longer flashes twice when it closes.** On the frame where the close
  started, the frosted scrim and the card were removed for a moment (the screen was checking whether the close
  animation was running, and it had not started yet) and then came back at full strength to animate out, which showed
  as two flashes. They are now kept on screen by the animation's own progress, so the card slides away and the blur
  fades out in one motion. The card is also present from the first frame of opening.
- [APK] **Switching tabs while one is still loading no longer leaves the old tab drawn on the new one.** All four tab
  screens recorded their content into one shared layer for the nav bar's blur, and each also drew that layer back as
  its own content. During a tab change two screens are alive at once, so the screen that was not redrawing showed the
  other screen's picture (a stuck spinner) until a touch or scroll redrew it. Each screen now records into its own
  layer, and the bar blurs whichever screen appeared last; a screen fading out can no longer take that from the one
  fading in.
- [APK] **Nav bar: the pill now comes to a pressed tab immediately.** Holding a tab that was not selected left the pill
  where it was until the finger moved, then it jumped under the finger. A press now sends the pill to that tab with
  the usual stretchy spring, and dragging only moves the pill's target, so there is no jump. Releasing settles it on the
  tab under the finger.
- [APK] **Kohi-den repo adds work again (it moved off GitHub).** `raw.githubusercontent.com/Kohi-den/extensions/...` now returns
  HTTP 404 for every branch; the index is published on `kohiden.xyz`. Any Kohi-den link is now also tried there first.
  The error also lists every address that was tried, instead of only the last fallback branch.
  **Constraint:** other repos are untouched; only Kohi-den links get the mirror.
- [APK] **Test results keep every title's failure.** A streaming test tries two titles and used to show only the second
  one's reason, which hid why the first failed.
- [APK] **Extensions built for library 17 (e.g. Kohi-den's Anikoto) listed no episodes.** Their listing entries can be
  "Seasons" containers whose episodes live in `getSeasonList`; Anisu dropped `fetch_type` / `memo` / `season_number`
  when it handed an entry back to the source and never asked for seasons. The adapter now keeps the source's own
  entry, reads the type from the details call, and gathers the episodes of every season (also as a fallback when a
  plain episode list comes back empty).
- [APK] **Adding a repo from `raw.githubusercontent.com/<user>/<repo>/main/index.min.json` gave HTTP 404.** Extension repos
  publish the index on the `repo` branch, so a `main`/`master` link now also tries `refs/heads/repo` and `repo`, and a
  bare `github.com/<user>/<repo>` link resolves to that branch.
- [APK] **Adding a repo gave "Unexpected JSON token ... �".** The index came back as gzip bytes; the repo reader now unpacks
  gzip before parsing (and drops a UTF-8 BOM).
- [APK] The Extensions "Test a source" episode-list step waits 45 s instead of 20 s, so large lists (One Piece) are not
  reported as timed out.
- [APK] **The home banner's heart now shows a liked title as liked.** Favourites were read before the AniList profile had
  loaded (so the first read was empty) and only the first 50 were fetched. They now wait for the profile and load every page.
- [APK] **"Start discussion" no longer fails with "The server rejected that request".** List values in the request were sent as
  a quoted string instead of a JSON array, and AniList also needs a forum category. Both are fixed.
- [APK] **The navigation bar's frosted blur works on My Space.** The screen's recorded backdrop had no background, so there was
  nothing solid to blur.
- [APK] **Switching tabs while My Space is loading no longer leaves it drawn over another tab.** The bar now waits for the
  navigation host to report that the previous tab move has finished instead of waiting a guessed time, and My Space shows
  its spinner from the first frame.
- [APK] **Trailers that buffered and then went blank now play.** Every stream YouTube offers is collected (HLS first); one that
  errors, does not start within 12 s or freezes for 10 s moves on to the next, and the embedded player is the last resort.
- [APK] **Upcoming shows and movies show an English title.** When AniList has no English title yet, a Latin-lettered synonym is
  used before the romaji title. **Constraint:** if AniList lists no English name at all, the romaji title stays.
- [APK] **The News tab now shows real, current news.** It listed five fixed sample articles dated September 2026 and never
  changed. It now reads Anime News Network's feed (MyAnimeList's news when ANN cannot be reached), newest first, with
  plain-text summaries, categories and dates, and tapping an article opens it in the browser. The news is fetched when
  the tab is opened and again whenever the copy in memory is over ten minutes old; if a fetch fails the last good copy
  stays on screen, and an empty tab now says it could not load instead of "check back soon".
- [APK] **Switching Home, My Space and back quickly no longer leaves My Space drawn over Home with a spinner.** Tapping My
  Space while it was still loading and then Home again could leave My Space's loading screen on top of Home until
  the screen was touched or scrolled. The bar kept the next tab move waiting for a fixed time after the last one, but a
  screen that is slow to appear (My Space while it loads) starts its fade late, so the next move could begin over a fade
  that was still running, and a move started over a running one leaves the earlier screen composed on top of the
  new one. The tab screens now tell the bar when their fade really starts and ends, and the next move waits for that
  (with time limits, so a move that never animates cannot block the bar).
- [APK] **The home banner's heart now shows whether you have liked the title.** It was a per-session toggle that
  started empty, so a title already in your favourites (One Piece) showed an empty heart, and the heart reset every
  time you left Home. The banner now reads your real favourites (AniList's when signed in, the device's otherwise),
  fills the heart for liked titles and keeps it in step when you tap it; a heart change that AniList refuses is put back.
- [APK] **My Space cards for shows still airing now have a progress bar.** A show with no announced episode total
  (One Piece) showed only "Ep 1174" and no bar. The bar is now measured against the episodes aired so far, which the
  list queries fetch, and a started title with no usable count at all still gets a dimmed full bar so the card keeps its
  shape. **Constraint:** the label stays "Ep N" when the total is not announced, since the aired count is an estimate.
- [APK] **My Space cards open with the poster animation wherever you tap them.** Only a tap on the small poster set the
  animation's starting point; a tap on the title or the rest of the card opened the page with a plain fade. A touch
  anywhere on the card now starts the same open and close as the posters, growing out of the card's poster.
- [APK] **Playing a title from Continue Watching now loads its episodes.** The episode list handed to the player came
  only from the details page, which that path skips, so the player had no episode picker and no previous/next
  after a fresh start. The player now builds the list itself when it has none: AniList's episode count (the same
  rule as the details page, so unaired episodes are left out), with episode titles and thumbnails, and the
  sources' saved list when AniList cannot say how many episodes there are.
- [APK] **Dragging a source to the top or bottom of the Streaming Priority list now scrolls the page.** Holding a row
  near either edge of the screen scrolls the page under it, faster the closer to the edge, and the row keeps
  swapping places as it passes the others, so a long list can be reordered in one drag.
- [APK] **A manual release with no tag takes its version from `version.txt` instead of inventing a date.**
  Leaving the tag empty used to tag the release `v2026.10.12.1846`, which no `## [...]` heading in
  `CHANGELOG.md` matches, so the release came out with a placeholder body and a version nobody ever
  chose. The tag is now `v` plus line 1 of `version.txt` — the single source the nightlies and the
  build itself read — and a file missing that line fails the run with an explicit message.
  **Constraint:** a tag typed in or pushed still decides the release name, and the version code stays
  on line 2 for both channels.
- [APK] **A tab change no longer shows the screen twice, and a fast switch no longer leaves the previous tab stuck.**
  The move slid each screen a sixth of the width *and* faded both of them at once, so two full screens were
  drawn on top of each other for the whole transition — which is what "everything shows up twice" was. It is a
  plain full-width slide now, so the animation is still there, and the bar runs one tab move at a time: a tab
  tapped during a slide is applied the moment that slide ends instead of overlapping it.
- [APK] **The nightly channel can be offered a new build again.** Every nightly now carries the same version name and
  the same version code by design, so a check that compared either of them answered "up to date" for every build
  after the first one. A check compares the commit instead, and the "announced once" rule uses it too, so each
  nightly is announced once rather than only the very first one ever.
- [APK] **New builds install again as a normal upgrade over an older one.** The version code had been changed to the
  small number `126`, which is *below* the code already on people's phones, so Android refused every install
  and reported only "the package appears to be invalid". Line 2 of `version.txt` is `2026101201` now — above
  every code already published — and counts up from there. **Constraint:** the counter is shared by the nightly
  and the stable channel, so consecutive nightlies carry the same code until a release moves it, and it must
  never go down: a lower one is exactly what the installer refuses.
- [APK] **Settings uses one consistent padding grid.** The group labels started 10dp from the edge while the rows
  under them started at 16dp, the icon-to-text gap was 14dp here and 12dp on Appearance, Player and streaming
  and Updates, the rows sat at 14dp while two groups were 4dp apart, and a wrapped description had no gap under
  its title. Everything is on the app's grid now — 16dp, a 12dp icon gap and the same 2dp under a title — so
  moving between the settings screens no longer shifts the layout.
- [APK] **About no longer looks like it carries two versions.** The header ended with two pills side by side —
  `Version 0.2.0-nightly-2026.10.11.1900` and `2026101201 · Nightly` — which read as two different builds. The
  name and the code are different things, so there is one row naming the installed build and a labelled second
  one carrying the version code; the rebuilt Updates screen follows the same rule, its header naming the build
  alone.
- [APK] **Switching tabs quickly no longer leaves two screens drawn over each other.** The tab bar waited exactly as
  long as the slide lasted before it allowed the next tab. A frame of slack was missing, so a fast second tap began
  the next slide while the old screen was still on its way out, and the two showed at once. The bar now holds the
  next tab for a short settle time after each slide.
- [APK] **A pushed fix archive is applied again — the extraction had silently stopped running.** The workflow started
  only for an account named `Maygodblastyou`, and no account with that name can push to `main` any more: every run
  of these days, a `Maygodblastyou`-titled push and a manual dispatch alike, finished as `skipped` in a second,
  having done nothing. The gate is now the commit's title (`Maygodblastyou`, `fix` or `n`) or a manual run, which
  always starts; no login is checked, since only someone who can already push to `main` reaches this job.

## [0.1.1] - 2026-10-11

### Added
- [APK] **The last episode you were watching is pre-loaded when the app opens.** A "Pre-load" switch in Settings → Player and streaming (on by default) makes Anisu resolve that show's source at launch and buffer about a minute from where you left off into a shared cache, so opening it starts already filled instead of waiting on the network.
- [APK] **Picture in picture, with a switch in Settings → Player and streaming.** With the switch on (the default), pressing Home or using the gesture while an episode is playing shrinks the video into a floating window that keeps playing; the controls and panels are hidden there, and the window has its own play/pause button.
- [APK] **Episodes picker in the landscape player, with two styles.** The Episodes button now slides in a side panel like Sources, Subtitles and Audio (the video shrinks to make room, the pill drops and the seek bar moves down, then everything returns on close).
- [APK] **Press and hold a Continue Watching card to open its actions.** The card squeezes under your finger, then floats from the row to the middle of the screen over a frosted blur of the live screen (the hero banner keeps moving behind it), with its title, episode line and a small menu: Go to details and Remove.
- [APK] **Search history, with the search bar opening into a full-screen panel.** Tapping the search bar now grows a dark panel out of the bar, with rounded corners that square off, until it reaches the edges of the screen; the magnifier turns into a back arrow, the grid and filter buttons fold away so the bar takes the whole row, and the history fades in.
- [APK] **Bottom navigation bar has a real frosted blur, with a switch in Appearance.** The old Blur slider only softened the bar's own flat tint, so it was invisible.
- [APK] **My Space cards show how far through a show you are.** Every card in My List now has "11/12" and a thin progress bar at the bottom (just "Ep 11" when the episode total is unknown).
- [APK] **The details page shows a season chip under the hero.** The chip appears only for a second or later season ("Season 2"), with the part added when the title names one ("Season 2 · Part 2", or just "Part 2" for a first season split in parts).
- [APK] **English mode on the details page now shows AniList's own artwork with the plain English title on it.** Without a TMDB key there is no source of English logos, and ani.zip's first logo was often Japanese.
- [APK] **English mode now shows an English title logo, or the plain English title, instead of a Japanese-lettered logo.** The details hero and the home carousel always used the first `clearlogo` ani.zip lists, which for many shows (Yuru Camp, for one) is the Japanese logo, whatever the Title language setting said.
- [APK] **Built-in 18+ filter: no hentai in Search, and no adult sources.** The filter is always on and has no switch.
- [APK] **Subtitle offset can go negative.** The Subtitles panel only moved subtitles later (0 to +10 s) because the player hands over a cue only when playback reaches it.
- [APK] **Details pages have a Trailers row between the synopsis and the episodes.** It lists the show's trailers and PVs (Jikan, keyed by the MyAnimeList id; AniList's own trailer is used when Jikan has none) as 16:9 thumbnails.
- [APK] **The screen now stays on while an episode is streaming.** The player never told Android to keep the display awake, so the phone's sleep timer could blank the screen mid-episode.
- [APK] **Details pages now open out of the tapped poster and close back into it.** Tapping a poster (home rows, hero banner, search grid/list, My Space, schedule, "More from this Show" and related rows) grows the details page from that poster's position to full screen with rounded window corners that square off, like an app opening from its icon; going back shrinks it into the same poster.
- [APK] **The bottom navigation bar now moves with a held drag.** While the selection pill is held, the whole bar leans up to 10dp toward the pill and swells slightly, then settles back on release.
- [APK] **The bottom bar's selection pill now slides between tabs, swells when held and can be dragged.** The pill used to jump to the tapped tab.
- [APK] **Subtitle colours and background, with a live preview in Settings > Player and streaming.** A new Subtitles box has a preview, text colour and background colour swatches, a background density slider, and size and height sliders.
- [APK] **Portrait player: Sources, Subtitles and Audio open as bottom sheets with the same design as the landscape panels.** The portrait player used plain Material sheets with a different look and extra controls the landscape panels do not have.
- [APK] **Sources, Audio and Subtitles open as a small tab on the right of the fullscreen player.** Tapping one in the pill now slides a panel in from the right (380 ms) instead of a bottom sheet.
- [APK] **Subtitles panel with separate boxes.** One box holds the on/off toggle, the stream's source and the language (tap to pick another track); offset, size and height each get their own box with a minus/plus stepper.
- [APK] **Sources panel with chips, quality/sub-dub tags and latency.** Chips are built from the extensions that answered ("All" plus one per source), each stream is a card with its resolution and Sub/Dub tag when the label has them, and a latency measured with a tiny ranged request when the panel opens.
- [APK] **Audio panel with language cards.** Every audio track is a card with its name and, when the player reports them, channels and bitrate; the playing one is outlined.
- [APK] **Extensions now install inside Ansu instead of on the phone.** Tapping Install on an available source used to download the APK and open Android's package installer, which put a separate app on the device.
- [APK] **Extension settings.** Every source that declares settings (preferred server, domain, quality, API keys; for example AnimeKai, Anikoto, AnimeOnsen) now has a gear button next to its delete button in Extensions.
- [APK] **Aniyomi/Keiyoushi extensions built for extension API 17 now load, and streaming follows Aniyomi's own rules.** Ansu accepted API 12-16 only, so every extension published against 17 was rejected as "Built for extension API 17".
- [APK] **The Extensions screen can now search a repo's catalogue instead of only scrolling it.** A search field above "Available Sources" filters as you type by extension name, source name, package or language, and shows "No extension matches …" when nothing does.
- [APK] **The Updates screen can post a real system notification on demand.** A **Test notification** row next to the automatic-check switch posts exactly the kind of alert a new build uses, so you can confirm on your own device that Ansu notifications arrive without waiting for a build to be published.
- [APK] **Automatic update checks now also run in the background, so the "update available" notification can arrive while the app is closed.** A `WorkManager` job (`UpdateCheckWorker`) re-checks roughly every 12 hours, only when there is a connection, and posts the same native Android notification the startup check already sent; it calls the same `UpdateManager` code, so the stored channel and the once-per-build rule are shared instead of duplicated.
- [APK] **Pushing a file named `fix.zip` to `main` now extracts it into the repository and rebuilds the APKs.** A new workflow (`.github/workflows/extract-fix-zip.yml`, using `.github/scripts/unpack-fix-zip.py`) runs on that push, writes every file of the archive to the path the archive itself carries (for example `app/src/main/java/com/ansu/anime/...`), through all of its folders and sub-folders, and commits the result as the Actions bot with the message *extract fix.zip and updated the app*.
- [APK] **Settings > Appearance can now switch anime titles between Romaji and English.** A new "Titles" choice (default Romaji, the old behaviour) is saved in `AppearancePrefs`.
- [APK] **A new update is now announced both by a native Android notification and by a banner inside the app.** The updater posts a system notification (channel "App updates", created on demand) the first time a check finds a newer build, and shows the same news as a compact glass banner pinned over whatever screen is open; the "Update" button in either one opens the Updates screen, and a tap on the notification lands there directly.
- [APK] **Settings → System → Export logs produces a complete diagnostic report.** Ansu now keeps a local black box (`Diagnostics`) that records every crash (with its stack trace), playback event, tap, navigation move, update check and network failure, buffered for the session and appended to a rotating file so it survives a crash and a restart.
- [APK] **A new Contributors screen credits the people behind Ansu and is read live from the repository.** `contributorsansu.json` at the root of the project (`Ansu216/Anisu`) lists each person; the screen fetches it when it opens, with the copy bundled in `assets/` used only as an offline fallback, so a name can be added or fixed without shipping a new APK.
- [APK] **About and the updater are rebuilt as two focused screens.** About now leads with the app identity and installed version, then quick actions into Updates and Contributors, the lead-developer card and the repository links.
- [APK] **Appearance has a new Blur control for the floating bar.** It applies a real platform blur to the bar's glass layer on Android 12+ and is ignored on Android 8–11, which have no such effect, so the bar simply keeps its frosted look there.
- [APK] **Anime titles now show in their own poster lettering on the home hero and the details banner.** Until now the title was plain white text.
- [APK] **API errors are now handled in one place and shown to the user.** Before, every failed AniList request was swallowed (`runCatching { ...
- [APK] **Settings > Appearance > Navigation bar has a Frostiness slider for the floating bar's background.** It goes from 0% (clear glass, the page shows through) to 100% (heavily frosted, almost solid) and defaults to 50%, which is exactly the look the bar had before.
- [APK] **Search has a filter button with a full filter sheet, and can browse with no search text.** The button next to the search bar opens a sheet with Sort by, Format (TV, TV Short, Movie, Special, OVA, ONA, Music), Status (Airing, Finished, Upcoming, Hiatus, Cancelled), Season and year, Genres, and Tags split into collapsible categories (Demographic, Themes, Setting, Cast & characters, Sports & games), plus a "Show 18+ titles" switch.
- [APK] **Search results can be switched between a grid and a list with the button beside the search bar.** The grid shows three posters per row with the title over the bottom of each poster.
- [APK] **Every poster card now carries a small frosted-glass age-rating chip in its top-left corner.** The chip (`AgeRatingChip`) is on all `AnimeCard` posters (home rows, Search) and on both Search layouts.
- [APK] **My Space has a Sync button, and the details-page bookmark now manages your AniList lists when you are signed in.** A "Sync" pill sits on the right of the "My List" header and appears only while connected to AniList.
- [APK] **Favourites and the Watching, Planning and Completed lists are now saved on the device when you are not signed in to AniList.** Before, the heart on the details page and the home hero did nothing while signed out, and My Space just asked you to connect.
- [APK] **Long shows on the details page are split into groups of 50 episodes with selector chips.** When a show has more than 50 episodes, a row of pill chips (1-50, 51-100, 101-150, …) appears under the "Episodes" heading; the selected chip is white with dark text, the others are dark, and tapping one shows only that group.
- [APK] **The home screen has nine catalogue rows that never run out.** Trending Now, Currently Airing, Trending Movies, All-Time Popular Anime, All-Time Popular Movies, Upcoming Anime, Upcoming Movies, Top Rated Anime and Top Rated Movies are all AniList queries (`AniListFeed`, `AniListApi.getMediaPage`).
- [APK] **The diagnostics report can be saved to the device, not only shared.** Settings → System has a new **Save logs to device** button that opens the system file picker and writes the report wherever you choose (Downloads, Drive, …), next to the existing Share button.
- [APK] **Full settings and library backup and restore as a single `.anisu` file.** Settings → System can write everything Anisu keeps on the device — appearance, player and streaming settings, search history, update settings, the added extension repos, the switched-off sources, and the Room database with your local library and Continue Watching — into one `.anisu` archive, and restore it on the same or a new install.
- [APK] **Switching between the four bottom-bar tabs now slides the screens.** Home, Search, Schedule and My Space move in from the side they sit on instead of a plain fade, so the change of tab has a direction.
- [APK] **A nightly build now ships its changelog, and the version comes from `version.txt`.** `version.txt` in the repository root is the single source of truth for the version; a nightly build is `<base>-nightly-<stamp>` (for example `0.1.0-nightly-2026.10.11.0930`).

### Changed
- [APK] **System, Updates and About are rebuilt from scratch with a leading header and grouped cards.** Each now opens with a header that leads with the identity or the installed build over a soft accent glow, then puts the diagnostics, the updater and the links in their own black-glass cards, so the page reads top to bottom instead of as one long list.
- [APK] **The bottom bar's selection pill no longer stutters when you change tab.** The bar read the pill's spring values while it composed itself, so the whole bar rebuilt on every animation frame; those values are now read only while drawing, which keeps the move smooth.
- [APK] **Playback now holds a big window in RAM, the way Netflix does.** Up to about five minutes ahead and five behind are kept in memory, bounded by a memory cap, so seeking back and resuming are instant instead of re-loading from the source.
- [APK] **The bottom navigation bar now stays still while the tabs slide.** The four tab screens each drew their own copy of the bar inside the screen, so a tab change carried the bar along with the page.
- [APK] **The four tabs now slide with the movement instead of against it.** Going right (Home → Search → Schedule → My Space) the new screen comes in from the left and the old one leaves to the right, and going left everything mirrors, so the page follows the direction of the swipe or of the dragged pill.
- [APK] **The version, the version code and the channel all come from `version.txt` now.** The file carries three value lines in the same shape as vivi-music-de — line 1 version, line 2 version code, line 3 channel, with `#` lines ignored — and `app/build.gradle.kts`, `apk-nightly.yml` and `release-apk.yml` all read it as their single source: the channel decides how a build is named (`nightly` gives `<version>-nightly-<YYYY.MM.DD.HHMM>`, anything else the plain `<version>`), and the version code is a plain build number shared by both channels and bumped by one per release, instead of being derived from the clock, the date or the workflow run number.
- [APK] **The Home carousel now uses TMDB's portrait picture first, with AniList's cover as the fallback.** TMDB has no portrait backdrops (its backdrops are all 16:9, which the tall pager would crop to a thin slice), so the carousel uses TMDB's portrait poster instead, a textless one when TMDB has it and otherwise the English poster, taken from the same TMDB lookup as the logo and backdrop.
- [APK] **The details banner now uses TMDB's backdrop first, with AniList as the fallback.** The hero used ani.zip's backdrop, then AniList's banner.
- [APK] **A show's episode list now comes from AniList, not from searching your sources.** The details page used to search every installed source and show whatever they returned, which was the slow part and made the list depend on each source's naming.
- [APK] **AniList answers are now reused for a few minutes, and a show's small facts come in one request.** Every visit used to send the same queries again: opening a details page sent four separate requests for the same show (details, MAL id, alternate titles, episode titles), and My Space sent seven (favourites plus one per list status).
- [APK] **Episodes load faster: each source remembers which page matched, and the search starts without waiting on AniList.** Every details page searched every installed source with up to five title variants each, waited for the slowest source (up to 12 seconds), and only started after an alternate-titles request had come back.
- [APK] **The player's play/pause button turns into the loading spinner.** Buffering and source loading used to show a stock circular spinner on top of the controls.
- [APK] **The nav bar's selection pill stretches and squeezes like a drop of glass when it moves.** The pill used to slide as one rigid block.
- [APK] **Closing a details page now shrinks the whole page into the poster, the way opening grows out of it.** The close only cropped the page with a shrinking frame, so the content stayed full size and was cut off at the sides.
- [APK] **Opening and closing a details page now morphs smoothly out of, and back into, the tapped poster.** The old animation stretched the whole page from the poster's rectangle with different horizontal and vertical scales, so the page looked squashed mid-flight and every frame redrew a full-screen layer with a changing clip and alpha.
- [APK] **Source tests say why a source returned no videos.** A source whose catalogue loads but whose streams come back empty (Toonstream) only reported "no_hoster_list: no playable video".
- [APK] **Player and streaming settings are grouped into separate boxes, like Appearance.** The screen was one long list of headings.
- [APK] **The home banner now runs edge to edge behind the status bar, is taller, and fades into the page.** The list under the banner was padded by the status-bar height, which left a black strip above it.
- [APK] **Banner slides now glide with a parallax image and text that travels with the page.** The title, genres and buttons used to swap instantly while only the poster slid.
- [APK] **Posters and thumbnails load from a shared, longer-lived cache.** The app now configures one image loader with a 200 MB disk cache and a 20% memory cache, and reuses a cached image without asking the server whether it changed.
- [APK] **The app is now named "Anisu".** The launcher label and every user-visible string inside the app — About, Updates, the update notification and banner, the diagnostics report, the login screen, the contributors screen, the extensions screens and the extension-load error messages — now say *Anisu* instead of *Ansu*.
- [APK] **The launcher icon is now the project's `logo.jpg`.** The image is installed at every density for the legacy icon and its round variant, and as the adaptive-icon foreground on Android 8+, so the home screen shows the logo instead of the old vector play mark.
- [APK] **An APK that is not signed can no longer be published.** Both workflows already signed every build; the signature is now also asserted with an explicit `::error::` before a build is uploaded (it must verify and carry a signer certificate) and again in every publishing job — the two nightly branch jobs and the GitHub Release job — right before anything is written out.
- [APK] **The details page shows six episodes first, with a "More episodes" chip for the rest.** A show with 50 episodes used to draw all of them at once.
- [APK] **The details page loads faster.** Everything on it used to wait for the slowest part, the title search across every installed source, so the synopsis, stats and episode list all appeared together and only after the slowest source answered or timed out.
- [APK] **The nightly build now publishes the release and the debug APK independently.** `apk-nightly.yml` splits publishing into `publish-release` and `publish-debug`: each runs as soon as its own build leg produced an APK, so a failure on one side no longer holds back the other.
- [APK] **A `fix.zip` is now extracted only when it is pushed by `Maygodblastyou`.** `extract-fix-zip.yml` is guarded on `github.actor == 'Maygodblastyou'`, so any other pusher — a collaborator, a fork or the Actions bot — is skipped and cannot rewrite the project through an archive.
- [APK] **`CLAUDE.md` now specifies exactly what the end-of-chat `fix.zip` must contain.** The archive carries `app/` (without its `build/` folder), `gradle/`, `keystore/`, `.gitignore`, `AGENTS.md`, `CHANGELOG.md`, `gradle.properties`, the root `build.gradle.kts`, `gradlew`, `gradlew.bat`, `how-to-compile.md`, `local.properties`, `README.md` and `settings.gradle.kts`, and nothing else; any additional documentation written during a chat goes in `docs/`.
- [APK] **`contributorsansu.json` credits `@PrussianBlueStar`.** The new entry names them an amazing app tester and the creator of Ansu's new logo; because the Contributors screen reads the file live, no new APK is needed for it to show.
- [APK] **`CHANGELOG.md` is reorganized into the Keep a Changelog order.** The `[Unreleased]` section had grown duplicate and out-of-order `### Added`, `### Changed` and `### Fixed` blocks; each category now appears once, in the order Added → Changed → Fixed, with every entry kept verbatim.
- [APK] **The Updates screen now says what a build contains, not only which commit it is — on both channels.** The Nightly channel reads the commit a build was made from out of `nightly.json` and showed nothing but its short SHA; the Stable channel's release notes carried the same bare SHA on their "built automatically from commit …" line.
- [APK] **Contributors is now reachable only from About.** The duplicate row under Settings → Info is gone, so the screen the About page already links to is the single way in.
- [APK] **The details banner is now chosen per season and per movie, not per show.** ani.zip's backdrop describes the whole series, so every season of a show (and its movies) opened with the same banner.
- [APK] **The home hero now uses AniList's own portrait poster, and title logos are cleaned up and drawn larger.** The hero no longer swaps in the ani.zip poster; it shows AniList's `extraLarge` cover (the banner stays only as a fallback).
- [APK] **Settings is reorganized into labelled sub-categories instead of one flat list.** The rows now sit in frosted-glass group cards under clear section labels — *Account* (the AniList profile and Connect/Log out), *Personalization* (Appearance), *Content & sources* (Extensions, Addons), *App (Updates, System)* and *Info* (Contributors, About) — so a setting is found by the kind of thing it changes rather than by scanning every row.
- [APK] **The floating bar's "Frostiness" control is now "Frostiness (Opacity)" and can reach a fully opaque bar.** The slider used to stop at a 95% tint; it now maps 0–100% to 5%–100% background opacity, so the bar can be made completely solid while its icons stay crisp.
- [APK] **Screen transitions are about 50% faster.** The navigation graph now uses explicit short fades (175 ms in, 150 ms out) instead of the platform default, which makes moving between tabs and screens noticeably snappier.
- [APK] **Updates are downloaded through a resumable `.part` file.** The updater streams the APK into `ansu-update-<version>.apk.part` and only renames it to `.apk` — and hands it to the system installer — once it is complete, resuming an interrupted download with an HTTP `Range` request when the server supports it.
- [APK] **The home hero now uses a sharper poster when one is available.** The hero stretched AniList's cover (its largest size is only about 460 px wide) across the whole screen width, so it looked soft.
- [APK] **The details page banner now fades into the page like the home hero.** The frame is 4:3 instead of 16:9 and the bottom gradient is a longer, eased fade that ends in the page colour, so there is no hard edge under the banner.
- [APK] **The details page banner is now horizontal (16:9) instead of a cropped vertical poster.** The hero was a fixed 320dp box, and when a show had no banner it stretched the portrait poster into it, cutting off the sides.
- [APK] **The synopsis on the details page is now laid out as short paragraphs instead of one block.** New `parseSynopsis` reads the AniList description (which uses `<br>`, HTML and Markdown), keeps each line as its own paragraph, splits paragraphs over about 380 characters at sentence ends, shows "- item" lines as a bulleted list under a bold lead-in line (e.g.
- [APK] **The home hero banner is brighter.** The artwork gets about +12% brightness, the bottom gradient is lighter in its middle (`BottomScrim` gained `midAlpha` and `midStop`, with defaults equal to the old look), and the top status-bar shade is softer.
- [APK] **Unreleased episodes no longer leave big blank rows on the details page.** An episode counts as unreleased when its air date is in the future, or when it has no date and follows an unreleased one.
- [APK] **The character and staff sheet is cleaned up and laid out in paragraphs.** AniList bios contain Markdown that was printed literally (`__Height:__`, `~!...!~` spoiler marks, `[Luffy](https://anilist.co/character/40)` links).
- [APK] **Titles in My Space lists show year, episodes and format instead of "Details".** Each row now reads like "2021 · 13 EP · TV"; a part AniList does not know (episode count of a running show, for instance) is left out.
- [APK] **The search bar is redesigned as a pill-shaped glass field.** It has a search icon, a "Search anime..." hint and a clear button while there is text, and pressing the keyboard's search key dismisses the keyboard.
- [APK] **Search hides 18+ titles by default.** The old search asked AniList for adult titles too; it now excludes them unless "Show 18+ titles" is switched on in the filter sheet, matching the home rows, which already excluded them.
- [APK] **Episode rows on the details page now show an "E1" badge and the air date instead of "Episode 1 - " in the title.** The title line is just the episode's name (or "Untitled" when no name is known); underneath it sit a small rounded badge with the episode number (E1, E2, …) and the air date (e.g.
- [APK] **The Schedule tab date bar is now a single pill showing each day's date.** The old row of seven separate weekday chips is replaced by one rounded pill of the next 7 days starting today, each showing the weekday over its date number (e.g.
- [APK] **The home hero banner now starts at the very top of the screen and shows the full poster.** The frosted "Ansu" header with its search button is gone (Search already has its own tab in the navigation bar), so the hero extends up behind the status bar instead of sitting under a header.
- [APK] **The bottom navigation bar is now a compact, icon-only floating pill.** It used to span the screen width with a label under every icon; it now wraps four 70dp x 40dp slots with 24dp icons and no labels (content descriptions are kept for accessibility), and sits closer to the bottom edge.
- [APK] **The Extensions screen is one clean, sectioned page.** Repositories, Available sources, Installed sources and Test source each sit in their own bordered card with a heading, the repository manager moved to a top-bar button, and the two lists no longer scroll inside the page.
- [APK] **The Updates screen is split into clear cards.** Installed build, Channel, Automatic checks and Status are now separate frosted cards instead of one long column, with the same channel switch, automatic-check toggle, test notification and download/install flow as before.

### Removed
- [APK] **Addons are gone from the app.** The Stremio/Nuvio-protocol addon client, its Settings → Addons screen and route, its entry on the Extensions screen and in the source tester, the addon shelves on Home and the addon branches of the details and player view models were deleted, along with `MediaOrigin.Addon`, the `addon/` package and the Retrofit dependency that only the addon client used.
- [APK] **The "Show 18+ titles" switch in the Search filters is gone.** Adult titles are now always hidden by the built-in filter, so the switch and its "18+ shown" chip no longer exist.

### Fixed
- [APK] **The bottom bar's frosted blur now shows from the first frame after launch.** The bar drew its blur from layout positions that were not observed, so if the bar was drawn before the screen behind it had been laid out (always the case at startup) it stayed unblurred until something else, like a scroll, redrew it.
- [APK] **The Schedule / News switch now matches the bottom bar.** It was a separate flat glass pill; it now uses the nav bar's roundness, frostiness and live backdrop blur from Appearance, has the same glass indicator that slides between the two options (stretching as it travels, with the accent glow) and swells while held.
- [APK] **The details page now opens with its full animation.** Composing the page on the first frame used up part of the animation's clock, so the window appeared already half open, while the close (nothing to compose) played fully.
- [APK] **Two subtitles on screen at once no longer overlap.** Every text cue was forced onto the same line, so a character's dialogue and a translated on-screen sign were drawn on top of each other.
- [APK] **The player remembers where you left off, and changing source keeps your place.** The saved position was applied with a seek before the stream was loaded, which the player discards, so Continue Watching always started at 0:00; changing source also restarted the episode.
- [APK] **Holding the navigation pill now visibly expands it.** The pill was drawn inside the bar's clipped glass, so its growth was cut off at the bar's edge.
- [APK] **The details title no longer waits on the artwork lookup in English mode.** The text title was only drawn once the ani.zip/TMDB lookup had finished, so a slow or failed lookup left the hero with no title at all.
- [APK] **Dragging a source in Streaming Priority is smooth.** Each row was rebuilt by position, so swapping two rows restarted the drag gesture in the middle of the drag and the row stuttered or lost your finger.
- [APK] **The home banner no longer changes height or aspect ratio while rotating or loading.** Its height followed whatever the current poster's image size was, so it jumped between slides and while images loaded.
- [APK] **Subtitle height now works in the landscape player.** Subtitle formats with their own line positions made the player ignore the height setting; it is now applied to every text cue.
- [APK] **Opening a side panel in the landscape player no longer keeps the controls up or closes on a tap.** The controls hide after 3 seconds as usual, and tapping the shrunken video no longer closes the panel (the close button and Back still do).
- [APK] **Sources list shows the extension and server name (e.g. "Anikoto · HD-1") instead of the stream label.** The card title used to repeat the quality and Sub/Dub text that the chips below already show, and the picked stream lost its extension name when it was resolved, so it showed the full label while the others showed only "Anikoto".
- [APK] **The video no longer keeps playing after you leave the app.** Pressing Home, switching apps or locking the screen left the stream playing in the background.
- [APK] **The nightly APK is built and published again.** The `plan` job of `apk-nightly.yml` read `version.txt` without checking the repository out first, so every run since the version file landed died on `version.txt: No such file or directory` before a single APK was built.
- [APK] **Installing a new APK no longer fails with "invalid package".** Two causes: the version code could go *down* (a locally built APK carried `1` and a tagged release carried the workflow run number, both far below the date-coded `2026101113` the nightly workflow published, and Android refuses to install over a higher code), and a download that was cut off mid-transfer was still renamed to `.apk` and handed to the installer.
- [APK] **The English title logo, the TMDB banner and the TMDB poster now load.** ani.zip reports the TMDB id as a *string* (`"37854"`), and the lookup read it as a number, so it was null for every show and TMDB was never asked at all: no English title logo, no textless backdrop and no TMDB poster ever appeared.
- [APK] **The details title is never missing.** The plain title was drawn only once the artwork lookup had finished, so a title logo that was slow, stalled or rejected left the hero with no title at all.
- [APK] **Backing out of a result's details no longer empties the Search tab.** The query, filters, results, paging and scroll position were plain screen state, so opening a result threw them away and the tab came back as the trending list.
- [APK] **The updater no longer reports "up to date" while a newer build is published — on either channel.** The **Nightly** channel compared only the manifest's `versionCode`, which the nightly workflow derives from the *hour* (`YYYYMMDDHH`); two builds in the same hour therefore shared a number and the second was never offered.
- [APK] **A release now installs over a nightly instead of being refused as a downgrade.** The nightly workflow numbers its builds by date (`versionCode` = `YYYYMMDDHH`, e.g.
- [APK] **The launcher icon is drawn smaller, so it no longer overflows the edge — including the round icon.** The logo filled 0.81 of the canvas radius, past the ~0.66 safe zone of an adaptive icon, so on a round or squircle mask its outer ring was clipped.
- [APK] **The APKs are now signed with both the v2 and the v3 signature schemes.** Every build was already signed (v2) with the committed `keystore/anisu.jks`, so Android could install it; v3 is added for the modern key-rotation path and for installers that prefer it.
- [APK] **The About screen shows the real logo instead of a solid white square.** The identity card drew the launcher logo with `Icon(...)`, which paints a single tint colour over the whole bitmap; since the logo is an opaque full-colour raster, the tint covered it entirely and left a plain block.
- [APK] **The in-app update banner is slimmer, hides itself after four seconds, and shows its countdown as a thin outline.** It used to stay pinned at the top of whatever screen was open until dismissed by hand.
- [APK] **The "Completed" chip in My List no longer wraps onto two lines.** On narrower screens the four chips (Liked, Watching, Planning, Completed) shared one row and the last label broke into "Complete" and "d".
- [APK] **The details screen compiles again.** `DetailsViewModel` called the cross-source `findEpisodesByTitle` helper without importing it, so `compileDebugKotlin` and `compileReleaseKotlin` both failed with `Unresolved reference 'findEpisodesByTitle'` and the follow-on type-inference errors.
- [APK] **The build is warning-free again.** `CloudflareInterceptor` set the long-deprecated `WebSettings.databaseEnabled`, which has been a no-op since API 19 (the Web SQL Database API was removed) and produced a compiler warning on every build.
- [APK] **Episode lists of lib-16 sources (AnimeKai, Anichi and others) no longer fail with `NoSuchMethodError: get$default`.** Catalogue and search worked but opening an anime failed because the extensions call the suspend `OkHttpClient.get(url, headers, cache)` helper from `eu.kanade.tachiyomi.network.Requests`, which Ansu did not provide.
- [APK] **Library 16 sources that passed the test but showed no video in the player now stream the way Aniyomi streams them.** The Test button only asked a source for its popular list, so a green result said nothing about hosters or videos; and the player's stream path differed from Aniyomi's in three ways that each made a library 16 source come back empty.
- [APK] **Search no longer lists the same show twice.** A result straight from an extension (the "NR" cards) was shown next to the catalogue entry for the same title, and only the catalogue entry gathers streams from every installed source.
- [APK] **Streams that don't name their container no longer fail with `ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED` (AniWaves/Vidplay).** The player guessed the container from the URL and forced MP4 on any address containing "cdn", "stream", "video" or "media", so an HLS stream on such a URL was rejected.
- [APK] **Extensions built against OkHttp 5 (AnimeKai, Anikoto) no longer crash with `NoSuchMethodError ... CacheControl$Builder.maxAge`.** Ansu shipped OkHttp 4.12.0 while Aniyomi's extensions are compiled against 5.x, which has the `maxAge(Duration)` call they use.
- [APK] **The build no longer stops on two compile errors in the player and continue-watching code.** `ContinueWatchingRepository` took an `ExtensionManager` it never used, so `AppContainer` passed its arguments one place off, and `PlayerViewModel` called `findEpisodesByTitle` without importing it.
- [APK] **The player no longer fails to compile.** `PlayerViewModel.loadSources` declared `val anime` twice and called `ContinueWatchingRepository.cacheAnime`, a function that does not exist; the duplicate declaration and the call are removed, and continue-watching still saves progress through `updateProgress` as before.
- [APK] **The build compiles again after Media3 dropped two MIME constants.** `PlayerViewModel.detectMimeType` called `MimeTypes.VIDEO_QUICKTIME` and `MimeTypes.VIDEO_3GPP`, which do not exist in the Media3 version the app ships, so `compileDebugKotlin` failed with two `Unresolved reference` errors and both CI legs failed.
- [APK] **The nightly updater can no longer be pointed at the debug APK.** `UpdateChecker` refuses any `nightly.json` name that mentions `debug` and falls back to the published release name (`Ansu-nightly.apk`), so the Nightly channel always offers the minified release build, exactly as the Stable channel already does.
- [APK] **AllAnime, Anikoto and other extensions no longer fail with `NoClassDefFoundError: kotlinx/serialization/json/okio/OkioStreamsKt` or `NoSuchMethodError: CacheControl$Builder.maxAge-...`, and a failing extension no longer closes the app when you play an episode.** Extensions use the okio flavour of kotlinx.serialization (`decodeFromStream`) and OkHttp 5's `maxAge(Duration)`, and bundle neither.
- [APK] **Extensions no longer fail with "InjektionException: No registered instance or factory for type ...".** Extensions look up `Application` and `NetworkHelper` through Injekt, which builds its lookup key from the generic signature of an anonymous `TypeReference`.
- [APK] **Extensions no longer fail with `LinkageError: ... overrides final method`.** The release build's keep rules for `eu.kanade.tachiyomi.**` (and the other libraries extensions use) were `-keep,allowoptimization`, which lets R8 mark methods `final` when nothing inside Ansu overrides them.
- [APK] **The delete button on an installed extension now works.** `ExtensionManager.uninstall` sends `ACTION_DELETE`, which Android ignores for apps that do not declare `REQUEST_DELETE_PACKAGES`; the permission is now in the manifest, so the system uninstall dialog appears.
- [APK] **The OkHttp response body extension functions now compile.** `OkHttpExtensions.kt` and `JsoupExtensions.kt` called `.body.string()` on nullable `okhttp3.ResponseBody?` without asserting non-null, so Kotlin rejected them.
- [APK] **The build no longer fails resolving Injekt.** `com.github.inorichi.injekt:injekt-core:65b0440` does not exist.
- [APK] **An older build is no longer told it is up to date.** The version comparison kept only the numeric components of a version, so `0.1.0-nightly` collapsed to `0.1.0` and compared equal to the released `0.1.0`: an install older than the published build was answered "up to date" and never offered the new one.
- [APK] **The Stable update channel works again, and it can no longer hand you the debug APK.** `releases/latest` deliberately ignores pre-releases and every build published so far is one, so the GitHub API answered 404 and the Stable channel reported "no releases published yet" while the builds were sitting right there; `UpdateChecker` now falls back to the full release list and takes its newest non-draft entry.
- [APK] **The "update available" notification is now posted reliably, and it looks like a notification.** `UpdateNotifier.notifyUpdate` reports whether the system really accepted the post, and `UpdateManager` only records a build as announced when it did; before, a check that finished before you granted the Android 13 `POST_NOTIFICATIONS` permission was marked as announced anyway, so that build was never announced again — and since the permission is asked for at the same moment as the startup check, that was the normal case on a fresh install.
- [APK] **Home hero title logos are now consistent: no poster in place of a title, and no tiny logos.** Some hero titles showed a small poster thumbnail where the lettering should be, and others rendered very small.
- [APK] **The details page no longer crashes when it is scrolled.** The episode list and the character, staff, related and "More from this Show" rows key every item by its id, and AniList (and some sources) can return the same node twice, which made a `LazyColumn`/`LazyRow` throw `Key … was already used` the moment the repeated row scrolled into view.
- [APK] **The home screen can no longer crash when two shelves share a title.** Shelves are keyed by title, and the same addon serving both series and movies (or an extension and an addon with the same name) produced two identical keys; the key now includes the shelf's position.
- [APK] **The app can no longer be taken down at startup by the AniList token store.** `EncryptedSharedPreferences.create` can throw on some ROMs and after a backup restore; the `runCatching` fallback to plain prefs was missing again and is restored, so `Application.onCreate` can never crash there.
- [APK] **Unsafe `!!` casts on AniList responses are gone.** The viewer, list progress/status and schedule entries are now read defensively, so a schema change or a partial payload degrades the extra data instead of throwing.
- [APK] **The details page lists every episode of a show instead of stopping at 12.** The built-in demo source returned a hard-coded 12 episodes for every title.
- [APK] **Search now works with no extension or addon installed.** `CatalogRepository.search` only asked installed sources, and the built-in demo source ran its blocking HTTP call on the main thread, which threw and was swallowed, so every search came back empty.
- [APK] **Episode rows on the details page now show real titles, thumbnails and synopses.** Every row used to show the show's own synopsis and a blank thumbnail because sources only supply episode numbers.
- [APK] **The black strip around the floating navigation bar is gone.** Each screen's `Scaffold` padded its content by the bar height, leaving an empty black band behind the transparent slot.
- [APK] **The build compiles again.** The Appearance screen's colour preview called a `Modifier.paddingTop` that does not exist, which failed both the debug and release compile; it now uses `Modifier.padding(top = 8.dp)`.
- [APK] **Opening the same title a second time no longer crashes the app.** The details screen's `rawEpisodes` and `episodeMeta` were declared below the `init` block, so the episode list coming from the cache was published before those fields existed (a null `map` crash), and they were then reset to empty once the constructor finished.
- [APK] **The build is green again.** `DetailsViewModel` passed the per-source progress callback as a trailing lambda after naming the last parameter, so Kotlin bound it to the wrong argument and failed both variants with *Too many arguments* and the follow-on *Suspension functions can only be called within coroutine body*.
- [APK] **The bottom bar's selection pill no longer replays its move.** Tapping a tab animated the pill in the gesture handler and then again when the destination's own bar took over from the remembered position, so the pill slid twice.
- [APK] **Closing a details page no longer leaves a half-transparent picture floating.** During the close the shrinking page faded out before the tapped poster had faded back in, so part of the animation showed neither clearly.
- [APK] **The Extensions screen no longer nests two scrolling areas.** The Available and Installed lists scrolled inside the page that already scrolls, which fought the finger and could stall the list.

## [0.1.0] - 2026-09-28

### Added
- [APK] **The whole catalogue and library experience, built on AniList's public GraphQL
  API.** `AniListApi` talks to `graphql.anilist.co` directly (no SDK, no wrapper
  library) with OkHttp + Retrofit + `kotlinx.serialization`, and `AniListRepository`
  exposes it to the UI through `Flow`s. Signing in is an OAuth2 implicit-grant
  flow opened in a Custom Tab, with the redirect (`ansu://anilist-auth`) handled
  back in `MainActivity`; the token lives in `EncryptedSharedPreferences`. The
  favourite heart on the details page writes straight back to AniList, and
  watching progress is pushed when an episode passes ~90%. **Constraint:** the
  GraphQL schema is used read-mostly — list sync writes only the fields the app
  itself displays, so a schema change on AniList's side degrades the extra data
  and never the playback path.
- [APK] **An extension system, so content is not baked into the app.** An extension is
  a separate APK that declares an empty `<receiver>` with an intent-filter for
  `com.ansu.anime.extension.ANIME_SOURCE` and a `<meta-data>` entry naming its
  source classes; `ExtensionManager` discovers them through `PackageManager` and
  loads them with a `PathClassLoader` + reflection into the `AnimeCatalogueSource`
  interface. This is the same mechanism Keiyoushi/Aniyomi extensions use, so
  existing extension authoring knowledge transfers. `DemoSource` ships inside the
  app (AniList metadata + a public Apple HLS test stream) so the app has content
  on first launch and there is a working example to copy. **Constraint:** a broken
  extension can only break its own shelf — loading is per-extension and wrapped,
  so one bad APK cannot take the home screen down.
- [APK] **A Stremio-protocol addon client.** Any URL serving a `manifest.json` /
  `catalog` / `meta` / `stream` endpoint can be added from Settings → Addons.
  Nuvio Streams addons speak the same protocol, so one client (`AddonManager`,
  `StremioAddonApi`) serves both.
- [APK] **A home screen that mixes every source.** Frosted top bar, a swipeable hero
  carousel built from what is trending, the continue-watching row, a *Trending
  Now* row, a *Top Picks For You* grid for the current season, then one shelf per
  installed extension, per addon and (when signed in) per AniList list. The
  trending and current-season queries (`getTrending`, `getTopThisSeason`, using
  AniList's `season` / `seasonYear` arguments) were added to `AniListApi` and
  `AniListRepository` for this screen.
- [APK] **A CornCastle-shaped details page rather than a thin poster + play.** Banner
  with a centred title, a large Play button next to the AniList favourite heart,
  a score/episodes/year/format stat row, genre chips, an expandable synopsis, a
  vertical episode list, **Characters** and **Staff** grids that open a bottom
  sheet with the person's bio, role and voice actor, and a *More Like This* row.
  Episodes come from whichever extension or addon supplied the show; the cast,
  crew, stats, related titles and the favourite toggle come from AniList through
  `anilistId`. **Constraint:** a title with no `anilistId` (most addon-only
  content) still gets episodes and playback, just without the cast/crew sections —
  the page degrades instead of failing.
- [APK] **Playback with fully custom controls.** `ui/player/` is a Media3 `ExoPlayer`
  with its own overlay controls (the default Android controller is never used) and
  a source-picker sheet for switching between the results an addon or extension
  returned for the same episode.
- [APK] **A Schedule screen that also carries the news feed.** One screen, two tabs:
  AniList's real airing schedule grouped by weekday with day chips for jumping
  between days, and a news feed behind `NewsRepository`.
- [APK] **Search, My Space and Appearance.** Search over the AniList catalogue; a *My
  Space* profile tab with the Liked / Watching / Completed lists; and an
  Appearance screen storing the bottom bar's roundness in `SharedPreferences`,
  applied live through a `CompositionLocal` (`LocalNavBarRoundness`) so every
  screen's bar follows the slider without a restart. Settings also renders the
  identical, non-navigating bar as a live preview.
- [APK] **Continue watching, persisted in Room.** `ContinueWatchingRepository` +
  `AppDatabase` feed the home row, and the saved position is drawn as a progress
  bar onto each thumbnail so the row reads at a glance.
- [APK] **A built-in updater inside About.** `data/update/` checks two real channels —
  tagged GitHub **Releases** (`releases/latest`) and the hourly **`apk-nightly`**
  branch through its machine-readable `nightly.json` — compares versions
  numerically, and offers the release notes plus one-tap *Download & install*
  with a progress bar. The APK is downloaded into `cacheDir` and handed to
  Android's installer through the same `FileProvider` + package-installer intent
  the extension installs already used, so no new permission was needed
  (`REQUEST_INSTALL_PACKAGES` was already declared for extensions). Automatic
  checking on launch is on by default and can be turned off.
- [APK] **A dark, glassy Material 3 look.** A near-black background, one white accent
  and translucent surfaces (`AnsuColors`, `GlassSurface`/`FrostedGlassCard`,
  `BottomScrim`), a frosted bottom navigation bar and a deliberate type/shape
  scale using the system font — no custom font files are bundled.
- [APK] **Signing that works with zero setup.** A keystore is committed at
  `keystore/anisu.jks` and **both** build types use it, so the debug and release
  APKs, the nightly release/debug pair and the tagged releases all install as
  upgrades over each other instead of demanding an uninstall. Credentials can be
  overridden from the command line or CI without editing the build file
  (`-PANSU_STORE_PASSWORD`, `-PANSU_KEY_ALIAS`, `-PANSU_KEY_PASSWORD`).
- [APK] **Continuous integration with parallel builds.** `apk-nightly.yml` rebuilds and
  force-publishes `Ansu-nightly.apk`, `Ansu-nightly-debug.apk`, `nightly.json`
  and a generated `README.md` to the `apk-nightly` branch every hour and on every
  push to `main`; `release-apk.yml` attaches `Ansu-<version>.apk` and
  `Ansu-<version>-debug.apk` to a GitHub Release on a `v*` tag. In both, the two
  variants are built by **parallel matrix legs** on separate runners and a single
  final job collects them, so the published set is always one consistent build
  and a half-finished run can never publish a partial one.
- [APK] **Documentation for humans and agents.** `README.md` (architecture tour and
  setup), `how-to-compile.md` (click-by-click build guide, signing included),
  `keystore/README.md` (what the committed keystore is and how to rotate it) and
  `CLAUDE.md` — the complete rulebook for AI agents: the exact build procedure,
  the traps that have broken this build, the branding rules and the mandatory
  changelog/SemVer rules. `AGENTS.md` is deliberately reduced to a pointer at
  `CLAUDE.md`, so a tool that looks for the older convention still lands on the
  rules instead of on an out-of-date copy.

### Changed
- [APK] **The project was rebranded to Ansu.** The application id is `com.ansu.anime`,
  the launcher label is `Ansu`, the deep-link scheme is `ansu://` and the colour
  resources are `ansu_*`. Every earlier `kernel` / `Anisu` / `StreamHub` name was
  removed from class names, paths, resources and docs. **Constraint:** the signing
  identity was deliberately *not* renamed — the keystore file stays
  `keystore/anisu.jks` with the key alias `anisu` and the certificate stays
  `CN=Anisu`, because renaming them would change the signing certificate and
  every existing installation would stop accepting upgrades. The GitHub repository
  slug (`Ansu216/Anisu`) is fixed for the same reason: it is what the updater and
  the nightly badges point at.
- [APK] **`minSdk` raised from 24 to 26 (Android 8.0).** The updater, the extension
  installer and the encrypted-preferences fallback all assume APIs that are
  guarded below 26 for no benefit, and 26 is the oldest level with a sane
  `FileProvider` + package-installer combination to build the update flow on.
  `targetSdk`/`compileSdk` remain 35.
- [APK] **One implementation per screen.** A UI overhaul had been landed half-applied,
  leaving two parallel screen sets in the tree (`Anisu*` and the older
  `*StreamHub` files duplicating the `Ansu*` ones). The orphan designs that were
  worth keeping — the glass top bar + hero carousel + Top Picks home layout, and
  the day-chip + news-card schedule layout — were folded into the wired
  `ui/home` and `ui/schedule` screens and backed by the real repositories and view
  models, and the superseded files were deleted. The dead `LibraryScreen` (which
  referenced a `Dest.LIBRARY` route that no longer existed, already replaced by
  *My Space*) went with them.
- [APK] **Version metadata is injectable again.** `app/build.gradle.kts` reads
  `versionCode` / `versionName` from Gradle properties, which is what lets both
  workflows stamp the nightly (`2026.09.28.1500` / `2026092815`) and the release
  (the tag's version) without patching the build file. Defaults stay `1` /
  `0.1.0`.

### Fixed
- [APK] **The build compiles again.** The half-applied overhaul produced a wall of
  `Redeclaration`, `Conflicting overloads` and `@Composable invocations can only
  happen from the context of a @Composable function` errors (the follow-on errors
  were pure noise caused by the duplicate symbols), and it had silently dropped
  the `signingConfigs` block and the version-property wiring from
  `app/build.gradle.kts`. Removing the duplicates and restoring the build file
  brought the project back to zero errors.
- [APK] **The build is warning-free too.** Seven `Icons.Filled.ArrowBack` /
  `Icons.Filled.ViewList` uses were deprecated in favour of the auto-mirrored
  variants; they now use `Icons.AutoMirrored.Filled.*`, so a clean build reports
  **0 errors and 0 warnings** for both variants. This is the bar every later
  change has to keep.
- [APK] **The floating bottom navigation bar no longer sits under the system navigation
  bar.** The app draws edge to edge (`enableEdgeToEdge()`), and a Material 3
  `Scaffold` places its `bottomBar` slot flush against the window instead of
  padding it. Because the bar is a custom glass card rather than a Material
  `NavigationBar`, nothing applied the navigation-bar inset, so on devices with a
  gesture pill or three-button bar the card was overlapped and its labels were
  partly unreachable. `AppBottomBar` now applies
  `Modifier.windowInsetsPadding(WindowInsets.navigationBars)` on the outside of
  the card, keeping its own 8dp gap and floating it clear of the system bar.
  **Constraint:** the inset is applied to the navigable bar only, not to
  `NavBarSurface`, so the copy Settings renders as a *preview* inside a scrolling
  column is not pushed around by insets it does not need.
- [APK] **The updater can no longer be broken by renaming the published APK.**
  `nightly.json` now carries the published file name in `apk` (and the debug one
  in `apkDebug`), and `UpdateChecker` reads that field instead of assuming
  `Ansu-nightly.apk`. The branch still served `Anisu-nightly.apk` from a run
  predating the rebrand, which would have made the nightly channel report "no
  update" for every build; an older manifest without the field still falls back
  to the default name.
- [APK] **Stale branding in the resources.** `colors.xml` / `themes.xml` still declared
  `kernel_*` colours and a `Kernel` theme name; they are now `ansu_*` with a
  matching theme.
- [APK] **The nightly workflow actually verifies what it publishes.** Both APKs are
  checked with `apksigner verify --print-certs` before the branch is pushed, and
  the publish job fails loudly instead of pushing a partial set when an expected
  APK is missing.

### Security
- [APK] **No credentials are stored in the repository.** GitHub Actions needs none at
  all — the updater and the badges read the public repository, and the committed
  keystore is what signs every build — so nothing is read from secrets except the
  automatic `GITHUB_TOKEN`. The AniList client id is a `buildConfigField`
  placeholder meant to be filled in per developer, and no token ever reaches a log
  or a commit message.
- [APK] **The AniList token is encrypted at rest, with a working fallback.**
  `AniListAuthManager` keeps it in `EncryptedSharedPreferences`, but constructing
  that can throw on some ROMs and after a backup restore; the
  `runCatching { … }.getOrElse { plain prefs }` fallback is deliberate, because
  anything built in `Application.onCreate` must never be able to crash the app.
- [APK] **An update can only ever be the same app.** Installing a downloaded APK relies
  on Android's own signature check, which refuses an APK not signed with the key
  that signed the installed app — so a hijacked download URL cannot silently
  replace Ansu with something else.
