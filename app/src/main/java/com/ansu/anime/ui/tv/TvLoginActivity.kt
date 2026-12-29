package com.ansu.anime.ui.tv

import android.app.Activity
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ansu.anime.AnsuApp
import com.ansu.anime.ui.backup.restartApp
import fi.iki.elonen.NanoHTTPD
import java.io.DataInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.URL
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

private const val BASE64_FLAGS = Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
private const val IV_BYTES = 12

private fun cipher(mode: Int, key: ByteArray, iv: ByteArray) = Cipher.getInstance("AES/GCM/NoPadding").apply {
    init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
}

/** TV side: shows a QR code and waits for the phone to send the sign-in over the local network. */
class TvLoginActivity : ComponentActivity() {

    private var server: NanoHTTPD? = null

    // Only ever shown on the TV screen (inside the QR code), so only someone looking at it can sign this TV in.
    private val key = ByteArray(32).also { SecureRandom().nextBytes(it) }

    override fun onStart() {
        super.onStart()
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val ip = localIp()
        val started = ip?.let { runCatching { LoginServer(47822).apply { start(60_000, false) } }.getOrNull()
            ?: runCatching { LoginServer(0).apply { start(60_000, false) } }.getOrNull() }
        if (ip == null || started == null) {
            setContent { TvLoginScreen(url = null) }
            return
        }
        server = started
        // The key sits after '#', which browsers never send over the network.
        val url = "http://$ip:${started.listeningPort}/#${Base64.encodeToString(key, BASE64_FLAGS)}"
        setContent { TvLoginScreen(url) }
    }

    override fun onStop() {
        server?.stop()
        server = null
        super.onStop()
    }

    private fun localIp(): String? = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback && !it.isVirtual }
            .sortedBy { n -> if (n.name.startsWith("wlan")) 0 else if (n.name.startsWith("eth")) 1 else 2 }
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { it is Inet4Address && it.isSiteLocalAddress }
            ?.hostAddress
    }.getOrNull()

    @Volatile
    private var setupReceived = false

    private inner class LoginServer(port: Int) : NanoHTTPD(port) {
        private fun receiveSetup(session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
            val ok = runCatching {
                val length = session.headers.getValue("content-length").toInt()
                require(length in (IV_BYTES + 1)..MAX_SETUP_BYTES)
                val data = ByteArray(length)
                DataInputStream(session.inputStream).readFully(data)
                // Decrypting also proves the sender scanned this TV's code; nothing is written if it fails.
                val zip = cipher(Cipher.DECRYPT_MODE, key, data.copyOfRange(0, IV_BYTES))
                    .doFinal(data, IV_BYTES, length - IV_BYTES)
                val container = (application as AnsuApp).container
                val file = File(cacheDir, "tv-setup.anisu").apply { writeBytes(zip) }
                runCatching { container.database.close() }
                container.backupManager.restoreFrom(file).getOrThrow()
                container.extensionManager.repairNativeLibs()
                file.delete()
            }.isSuccess
            setupReceived = ok
            return newFixedLengthResponse(
                if (ok) Response.Status.OK else Response.Status.INTERNAL_ERROR,
                MIME_PLAINTEXT,
                if (ok) "OK" else "Setup failed",
            )
        }

        override fun serve(session: IHTTPSession): Response {
            if (session.method != Method.POST) return newFixedLengthResponse(Response.Status.OK, "text/html", PAGE)
            if (session.uri == "/setup") return receiveSetup(session)
            val token = runCatching {
                val files = HashMap<String, String>()
                session.parseBody(files)
                val data = Base64.decode(files.getValue("postData").trim(), BASE64_FLAGS)
                val plain = cipher(Cipher.DECRYPT_MODE, key, data.copyOfRange(0, IV_BYTES))
                    .doFinal(data.copyOfRange(IV_BYTES, data.size))
                String(plain)
            }.getOrNull()
                ?: return newFixedLengthResponse(Response.Status.FORBIDDEN, MIME_PLAINTEXT, "Wrong code")
            // The code just scanned also pairs the two devices for syncing.
            DeviceLink.pair(applicationContext, key, host = null)
            runOnUiThread {
                val container = (application as AnsuApp).container
                if (!setupReceived) DeviceLink.startServer(applicationContext, container)
                if (token.isNotBlank()) container.aniListAuthManager.saveToken(token)
                if (setupReceived) {
                    // Settings and the database are cached in memory, so a fresh process has to read them.
                    Toast.makeText(this@TvLoginActivity, "Setup copied. Restarting Anisu", Toast.LENGTH_LONG).show()
                    window.decorView.postDelayed({ restartApp(applicationContext) }, 2_000)
                } else {
                    MainScope().launch { container.aniListRepository.refreshViewer() }
                    Toast.makeText(this@TvLoginActivity, "Signed in", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
            return newFixedLengthResponse("OK")
        }
    }

    private companion object {
        const val MAX_SETUP_BYTES = 150 * 1024 * 1024

        const val PAGE = """<!doctype html><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>
body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;background:#07080b;color:#fff;font-family:sans-serif;overflow:hidden}
i{position:fixed;width:90vmax;height:90vmax;border-radius:50%;opacity:.4;animation:drift 14s ease-in-out infinite alternate}
i:nth-of-type(1){background:radial-gradient(#8b6cff,transparent 65%);top:-40vmax;left:-40vmax}
i:nth-of-type(2){background:radial-gradient(#ff6fb5,transparent 65%);bottom:-45vmax;right:-40vmax;animation-delay:-5s}
i:nth-of-type(3){background:radial-gradient(#4fc3ff,transparent 65%);bottom:-30vmax;left:-50vmax;animation-delay:-9s}
@keyframes drift{to{transform:translate(18vmax,12vmax) scale(1.15)}}
main{position:relative;margin:24px;padding:36px 24px;border-radius:28px;background:#ffffff12;border:1px solid #ffffff1f;text-align:center}
p{color:#ffffffb0;line-height:1.5}
a{display:inline-block;margin-top:12px;padding:16px 44px;border-radius:40px;color:#0b0d16;font-weight:bold;text-decoration:none;background:linear-gradient(90deg,#8b6cff,#ff6fb5,#4fc3ff,#8b6cff);background-size:300% 100%;animation:flow 6s linear infinite}
@keyframes flow{to{background-position:300% 0}}
@media(prefers-reduced-motion:reduce){i,a{animation:none}}
</style>
<i></i><i></i><i></i>
<main><h2>Set up your TV</h2><p>Anisu must be installed and signed in on this phone.</p><a id="go">Open Anisu</a></main>
<script>document.getElementById('go').href='ansu://tv-login?host='+location.hostname+'&port='+location.port+'&key='+location.hash.slice(1)</script>"""
    }
}

/** Phone side: asks first, then sends this phone's AniList sign-in to the TV, encrypted with the key from its QR code. */
class TvApproveActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val link: Uri? = intent.data
        val host = link?.getQueryParameter("host").orEmpty()
        val port = link?.getQueryParameter("port")?.toIntOrNull()
        val key = runCatching { Base64.decode(link?.getQueryParameter("key"), BASE64_FLAGS) }.getOrNull()
        // Home-network addresses only, so a link from the internet can't collect the sign-in.
        val local = Regex("(10|192\\.168|172\\.(1[6-9]|2\\d|3[01]))(\\.\\d{1,3}){2,3}").matches(host)
        val token = (application as AnsuApp).container.aniListAuthManager.accessToken.value
        if (!local || port == null || key?.size != 32) return done("That TV code isn't valid")
        AlertDialog.Builder(this)
            .setTitle("Set up your TV?")
            .setMessage("This sends your AniList sign-in to the TV at $host. Copying your setup also replaces the TV's settings, library and extensions with this phone's. The two will then stay in sync on your Wi-Fi. Only continue if you just scanned the code on your own TV.")
            .setPositiveButton("Copy setup") { _, _ -> send(host, port, key, token.orEmpty(), withSetup = true) }
            .setNeutralButton("Sign in only") { _, _ ->
                if (token == null) done("Sign in to AniList on this phone first")
                else send(host, port, key, token, withSetup = false)
            }
            .setNegativeButton("Cancel") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }

    private fun send(host: String, port: Int, key: ByteArray, token: String, withSetup: Boolean) {
        Toast.makeText(this, "Sending to TV", Toast.LENGTH_SHORT).show()
        Thread {
            val ok = runCatching {
                if (withSetup) {
                    val container = (application as AnsuApp).container
                    val setup = checkNotNull(container.backupManager.buildSetupFile())
                    try {
                        check(post("http://$host:$port/setup", seal(key, setup.readBytes())))
                    } finally {
                        setup.delete()
                    }
                }
                val sealed = Base64.encodeToString(seal(key, token.toByteArray()), BASE64_FLAGS)
                post("http://$host:$port/", sealed.toByteArray())
            }.getOrDefault(false)
            if (ok) DeviceLink.pair(applicationContext, key, host)
            runOnUiThread { done(if (ok) "Sent to your TV" else "Couldn't send. Use the same Wi-Fi and try again") }
        }.start()
    }

    private fun seal(key: ByteArray, plain: ByteArray): ByteArray {
        val iv = ByteArray(IV_BYTES).also { SecureRandom().nextBytes(it) }
        return iv + cipher(Cipher.ENCRYPT_MODE, key, iv).doFinal(plain)
    }

    private fun post(url: String, body: ByteArray): Boolean {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 60_000
        connection.doOutput = true
        connection.setFixedLengthStreamingMode(body.size)
        connection.setRequestProperty("Content-Type", if (url.endsWith("/setup")) "application/octet-stream" else "text/plain")
        connection.outputStream.use { it.write(body) }
        return connection.responseCode == 200
    }

    private fun done(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }
}
