# Signing keystore

`anisu.jks` is the signing key used for **both** the debug and the release APK, so
that every APK we publish (nightly and release) has the same signature and installs
as a normal upgrade over the previous one.

> The file name, key alias and certificate subject say "Anisu", which is also the
> app's user-visible name. They are kept exactly as they are on purpose — changing
> them would change the signing certificate, and then no existing install could
> ever be updated in place. The application id is, and stays, `com.ansu.anime`.

| Field | Value |
|---|---|
| File | `keystore/anisu.jks` |
| Format | PKCS12 |
| Key alias | `anisu` |
| Store password | `android` |
| Key password | `android` |
| Certificate | `CN=Anisu, OU=Anisu, O=Anisu` |

## Why is it committed?

So that `./gradlew assembleRelease` and the GitHub Actions workflows can produce a
**signed** APK with zero setup — no secrets to configure, no keystore to generate.
CI runners get the same key as your local machine, which is what makes the nightly
APK installable as an update.

## Security note

`android` is a well-known password. Because the keystore is in this repository, anyone
with read access can build APKs signed with this certificate. That is fine for a personal / nightly
project, but **do not ship this to the Play Store** — Play requires a private upload key.

### Signing with repository secrets (already wired into the workflows)

`apk-nightly.yml` and `release-apk.yml` look for these repository secrets and use them when they exist.
Nothing changes until you add them: without `KEYSTORE_BASE64` the build falls back to the committed
keystore above and prints a warning.

| Secret | What it holds |
|---|---|
| `KEYSTORE_BASE64` | the new keystore, from `base64 -w0 my-new.jks` |
| `STORE_PASSWORD` | its store password |
| `KEY_ALIAS` | the key alias |
| `KEY_PASSWORD` | the key password |

1. Make a private key, for example
   `keytool -genkeypair -v -keystore my-new.jks -alias anisu -keyalg RSA -keysize 4096 -validity 10000`.
   Keep `my-new.jks` somewhere safe and never commit it: losing it means nobody can update the app again.
2. Add the four secrets under Settings > Secrets and variables > Actions.
3. Run the nightly workflow once; the log should say "Signing with the keystore from the KEYSTORE_BASE64 secret".
4. When you are happy, delete `keystore/anisu.jks` from the repository and add `keystore/*.jks` to `.gitignore`
   (local `assembleRelease` then needs `-PANSU_STORE_PASSWORD=...` and a keystore of your own).

> **One-time cost:** the new key has a different signature, so Android will not install it over an APK
> signed with the old key. Everyone who already has Anisu has to uninstall and reinstall once (back up
> first). After that, updates work normally. Do it before the user base grows, and announce it.
