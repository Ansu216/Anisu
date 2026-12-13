# CloudStream extension support

Anisu loads CloudStream plugins (`.cs3`) next to Aniyomi/Keiyoushi APKs.

* Add a repo on the Extensions screen with any of: a `repo.json` URL, a `plugins.json` URL, a
  `cloudstreamrepo://...` link or a cutt.ly short code. Plugins marked down, NSFW, or without an
  Anime/AnimeMovie/OVA type are not listed (the built-in 18+ filter applies as for Aniyomi).
* Plugins are downloaded into private storage (`files/exts/cs3.<internalName>.ext`) and loaded with a
  `PathClassLoader` whose parent is Anisu, which carries the CloudStream library.
* Code: `extension/cloudstream/` (runtime, loader, `CloudStreamSourceAdapter`), shim
  `com/lagradost/cloudstream3/plugins/Plugin.kt`, repo parsing in `ExtensionRepo.kt`.

## The library
`:cloudstream` holds CloudStream's `library` sources (GPL-3.0). To update, copy commonMain, jvmCommonMain and androidMain over
`cloudstream/src/main/kotlin`, remove `expect`/`actual` again (move default arguments onto the real declarations) and match the
dependency versions in upstream `libs.versions.toml`. File names are kept so JVM class names match what plugins were built against.
`extractors/GMPlayer.kt` and `network/CloudflareKiller.kt` are the exception: they come from CloudStream's `app/` module, not
from `library/`, and exist only here — keep them when copying a new upstream snapshot.

## Not supported
Plugin settings screens, plugin code that reaches into CloudStream's app module (`AcraApplication`, `CommonActivity`,
UI classes), torrents/magnets, dub-vs-sub choice (subbed episodes are used first), search filters.

The two app-module classes plugins reach for most often are shipped anyway, because a plugin that references a missing
class is dropped whole: `com.lagradost.cloudstream3.extractors.GMPlayer` (SoraStream and the plugins built on its
`SoraExtractor`) and `com.lagradost.cloudstream3.network.CloudflareKiller` (replays `cf_clearance` cookies from the
WebView jar; it does not solve a challenge itself). Other app-module classes still fail as "Missing class …" on the
extension card.

## Repo names
The Add extension card shows each repo's name above its link. A CloudStream `repo.json` supplies its own `name`;
other repos get `user/repo` (GitHub/Forgejo links) or the host, worked out in `repoDisplayName()` (ExtensionRepo.kt).
Names are stored in the `extension_repos` preferences (`repo_names`) and refreshed whenever a repo is re-read.
