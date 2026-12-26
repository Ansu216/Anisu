# fix.zip report

Published automatically by the [`Anisu Nightly APK`](https://github.com/Ansu216/Anisu/actions/workflows/apk-nightly.yml) workflow when a `fix.zip` was extracted into the project.

**The APKs next to this file were built from the fix below.**

## Extraction

- **Commit:** [`1115a39`](https://github.com/Ansu216/Anisu/commit/1115a391a712da99d2c1069bdd47df120541538a) — extract fix.zip and updated the app
- **Committed by:** github-actions[bot] <41898282+github-actions[bot]@users.noreply.github.com> on 2026-12-26T04:36:08Z
- **fix.zip pushed by:** Ansuman sahu <ansumansahu216@gmail.com> in [`d94d7f9`](https://github.com/Ansu216/Anisu/commit/d94d7f9cd11993c9a78ecaa6b0537fa7ef59ced8) on 2026-12-26T10:05:52+05:30

## Build

- **Version:** `1.4.0-nightly` (code `2026122503`)
- **Variant(s):** both
- **APK(s):** `Ansu-nightly.apk`, `Ansu-nightly-debug.apk`
- **Published:** 2026-12-26T04:36:21Z
- **Workflow run:** https://github.com/Ansu216/Anisu/actions/runs/51897599805

## Changed files (143; +7576 / -2486)

| Status | File | +/- |
|---|---|---|
| modified | `app/build.gradle.kts` | +258 / -256 |
| modified | `app/src/main/AndroidManifest.xml` | +27 / -0 |
| modified | `app/src/main/java/com/ansu/anime/AnsuApp.kt` | +21 / -0 |
| modified | `app/src/main/java/com/ansu/anime/MainActivity.kt` | +10 / -2 |
| modified | `app/src/main/java/com/ansu/anime/anilist/AniListAuthManager.kt` | +109 / -96 |
| added | `app/src/main/java/com/ansu/anime/core/util/Tx.kt` | +11 / -0 |
| modified | `app/src/main/java/com/ansu/anime/data/backup/BackupManager.kt` | +200 / -185 |
| modified | `app/src/main/java/com/ansu/anime/data/download/DownloadNotifications.kt` | +10 / -9 |
| modified | `app/src/main/java/com/ansu/anime/data/notify/ReleaseNotifier.kt` | +7 / -6 |
| modified | `app/src/main/java/com/ansu/anime/data/prefs/HomeLayoutPrefs.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/data/update/UpdateNotifier.kt` | +7 / -7 |
| modified | `app/src/main/java/com/ansu/anime/extension/CaptchaNotifier.kt` | +5 / -4 |
| modified | `app/src/main/java/com/ansu/anime/extension/ExtensionManager.kt` | +8 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/AboutScreen.kt` | +31 / -30 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/CommitsScreen.kt` | +14 / -12 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/DeveloperOptionsScreen.kt` | +30 / -32 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/LicensesScreen.kt` | +4 / -7 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/NotificationsScreen.kt` | +19 / -19 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/UpdateScreen.kt` | +16 / -17 |
| modified | `app/src/main/java/com/ansu/anime/ui/about/UpdatesScreen.kt` | +39 / -41 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/AppIconScreen.kt` | +10 / -8 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/AppearanceScreen.kt` | +22 / -20 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/BackgroundAnimationPicker.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/FramesScreen.kt` | +13 / -11 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/FrostedBlurScreen.kt` | +9 / -7 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/LanguageHubScreen.kt` | +11 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/LayoutSettingsScreen.kt` | +16 / -14 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/NavBarSettingsScreen.kt` | +19 / -17 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/PlayerAppearanceScreen.kt` | +23 / -22 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/PlayerPreview.kt` | +5 / -3 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/SubtitleSettingsScreen.kt` | +28 / -26 |
| modified | `app/src/main/java/com/ansu/anime/ui/appearance/ThemeSettingsScreen.kt` | +21 / -19 |
| modified | `app/src/main/java/com/ansu/anime/ui/auth/AniListLoginScreen.kt` | +5 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/backup/BackupScreen.kt` | +30 / -32 |
| added | `app/src/main/java/com/ansu/anime/ui/components/AniMotion.kt` | +73 / -0 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/ApiOutageOverlay.kt` | +11 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/Bounce.kt` | +2 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/CaptchaOverlay.kt` | +7 / -6 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/ChristmasFx.kt` | +457 / -455 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/Common.kt` | +29 / -17 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/ContinueWatchingActions.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/DownloadControls.kt` | +15 / -13 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/ErrorGlassCard.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/GlassSurface.kt` | +11 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/NotificationInbox.kt` | +8 / -6 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/ResetConfirm.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/ResumeCardInfo.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/SavedDataNotice.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/SwipeActions.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/TabletLayout.kt` | +1 / -0 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/TabletNavRail.kt` | +364 / -309 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/UpdateBanner.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/WatchedFeedback.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/components/WelcomeOverlay.kt` | +11 / -17 |
| modified | `app/src/main/java/com/ansu/anime/ui/contributors/ContributorsScreen.kt` | +7 / -6 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/CharacterStaffSheet.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/ClassicDetailsScreen.kt` | +43 / -40 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/CommentBody.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/CommentsSheet.kt` | +31 / -29 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/CommentsViewModel.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/DetailsInfoSections.kt` | +12 / -10 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/DetailsViewModel.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/SaveStatusPicker.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/StreamingDetailsScreen.kt` | +57 / -54 |
| modified | `app/src/main/java/com/ansu/anime/ui/details/TrailerSheet.kt` | +5 / -3 |
| modified | `app/src/main/java/com/ansu/anime/ui/docs/ProjectDocScreen.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/downloads/DownloadsScreen.kt` | +22 / -20 |
| modified | `app/src/main/java/com/ansu/anime/ui/extensions/ExtensionSettingsSheet.kt` | +7 / -5 |
| modified | `app/src/main/java/com/ansu/anime/ui/extensions/ExtensionsBottomBar.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/extensions/ExtensionsParts.kt` | +19 / -17 |
| modified | `app/src/main/java/com/ansu/anime/ui/extensions/ExtensionsScreen.kt` | +15 / -13 |
| modified | `app/src/main/java/com/ansu/anime/ui/home/FeedPageScreen.kt` | +7 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/home/HomeScreen.kt` | +16 / -13 |
| modified | `app/src/main/java/com/ansu/anime/ui/home/HomeViewModel.kt` | +5 / -3 |
| modified | `app/src/main/java/com/ansu/anime/ui/home/NextWatchBanner.kt` | +6 / -3 |
| modified | `app/src/main/java/com/ansu/anime/ui/myspace/MySpaceScreen.kt` | +20 / -19 |
| modified | `app/src/main/java/com/ansu/anime/ui/navigation/AnsuNavGraph.kt` | +8 / -5 |
| modified | `app/src/main/java/com/ansu/anime/ui/person/PersonScreen.kt` | +11 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/CastOverlay.kt` | +10 / -8 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/CastPanel.kt` | +9 / -7 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/EpisodeComments.kt` | +21 / -19 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/MinimalPlayerControls.kt` | +10 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PausedOverlay.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PictureEnhancer.kt` | +11 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerControls.kt` | +25 / -22 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerEpisodes.kt` | +19 / -17 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerEpisodesPanel.kt` | +5 / -3 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerGestures.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerScreen.kt` | +54 / -9 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerSidePanels.kt` | +44 / -34 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/PlayerViewModel.kt` | +15 / -13 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/StartingScreen.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/player/SubtitleStyleControls.kt` | +4 / -2 |
| modified | `app/src/main/java/com/ansu/anime/ui/playersettings/PlayerStreamingScreen.kt` | +43 / -41 |
| modified | `app/src/main/java/com/ansu/anime/ui/playersettings/SeekBarStylePicker.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/schedule/NewsReader.kt` | +39 / -22 |
| modified | `app/src/main/java/com/ansu/anime/ui/schedule/ScheduleScreen.kt` | +6 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/search/SearchFilterSheet.kt` | +20 / -18 |
| modified | `app/src/main/java/com/ansu/anime/ui/search/SearchScreen.kt` | +162 / -54 |
| added | `app/src/main/java/com/ansu/anime/ui/search/TvSearch.kt` | +168 / -0 |
| modified | `app/src/main/java/com/ansu/anime/ui/settings/HomeLayoutScreen.kt` | +8 / -6 |
| modified | `app/src/main/java/com/ansu/anime/ui/settings/LanguageScreen.kt` | +141 / -91 |
| modified | `app/src/main/java/com/ansu/anime/ui/settings/SettingsScreen.kt` | +21 / -4 |
| modified | `app/src/main/java/com/ansu/anime/ui/sources/SourcePickerScreen.kt` | +12 / -10 |
| modified | `app/src/main/java/com/ansu/anime/ui/sources/SourcePickerViewModel.kt` | +5 / -3 |
| modified | `app/src/main/java/com/ansu/anime/ui/sources/StreamSizeProbe.kt` | +3 / -1 |
| modified | `app/src/main/java/com/ansu/anime/ui/system/SystemScreen.kt` | +22 / -23 |
| added | `app/src/main/java/com/ansu/anime/ui/tv/DeviceLink.kt` | +240 / -0 |
| added | `app/src/main/java/com/ansu/anime/ui/tv/TvLoginActivity.kt` | +220 / -0 |
| added | `app/src/main/java/com/ansu/anime/ui/tv/TvLoginScreen.kt` | +183 / -0 |
| added | `app/src/main/java/com/ansu/anime/ui/tv/TvSupport.kt` | +188 / -0 |
| added | `app/src/main/res/drawable/tv_banner.xml` | +8 / -0 |
| added | `app/src/main/res/values-ar/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-ar/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-bn/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-bn/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-de/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-de/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-es/strings_app.xml` | +92 / -0 |
| added | `app/src/main/res/values-es/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-fr/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-fr/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-hi/strings_app.xml` | +92 / -0 |
| added | `app/src/main/res/values-hi/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-in/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-in/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-it/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-it/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-ja/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-ja/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-ko/strings_app.xml` | +545 / -0 |
| added | `app/src/main/res/values-ko/strings_settings.xml` | +295 / -0 |
| added | `app/src/main/res/values-pt-rBR/strings_app.xml` | +92 / -0 |
| added | `app/src/main/res/values-pt-rBR/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-ru/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-ru/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-tr/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-tr/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values-zh-rCN/strings_app.xml` | +90 / -0 |
| added | `app/src/main/res/values-zh-rCN/strings_settings.xml` | +46 / -0 |
| added | `app/src/main/res/values/strings_app.xml` | +545 / -0 |
| added | `app/src/main/res/values/strings_settings.xml` | +295 / -0 |
| modified | `version.txt` | +1 / -1 |
