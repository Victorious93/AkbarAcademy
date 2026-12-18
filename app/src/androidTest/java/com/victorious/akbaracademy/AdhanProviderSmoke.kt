package com.victorious.akbaracademy

import android.app.Activity
import android.app.Instrumentation
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Bundle
import java.io.FileNotFoundException
import java.security.MessageDigest

/** Runs only against the disposable fixture APK. Never calls MediaPlayer or posts a notification. */
class AdhanProviderSmoke : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        try {
            val expected = "Test-only adhan preference fixture 5\n".toByteArray()
            val hash = MessageDigest.getInstance("SHA-256").digest(expected)
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            val identity = "content://com.victorious.akbaracademy.adhan/v1/fixture_5/$hash"
            val resolver = targetContext.contentResolver
            checkNotNull(resolver.openAssetFileDescriptor(Uri.parse(identity), "r")) { "No verified fixture descriptor" }
                .use { descriptor -> descriptor.createInputStream().use { check(it.readBytes().contentEquals(expected)) } }
            fun rejects(uri: String, mode: String) {
                try {
                    resolver.openAssetFileDescriptor(Uri.parse(uri), mode)?.use {}
                } catch (_: FileNotFoundException) {
                    return
                } catch (_: SecurityException) {
                    return
                }
                error("Provider accepted an invalid path or mode: $uri / $mode")
            }
            rejects(identity, "rw")
            rejects(identity + "?alias=true", "r")
            rejects(identity.replace("fixture_5", "fixture_4"), "r")
            rejects(identity.replace(hash, "0".repeat(64)), "r")
            verifyChannel(Uri.parse(identity))
            finish(Activity.RESULT_OK, Bundle().apply {
                putString("stream", "Verified strict adhan fixture descriptor access. Verified silent notification-channel preflight.")
            })
        } catch (failure: Exception) {
            finish(Activity.RESULT_CANCELED, Bundle().apply { putString("stream", "Adhan fixture descriptor failed: $failure") })
        }
    }
    private fun verifyChannel(uri: Uri) {
        val manager = checkNotNull(targetContext.getSystemService(NotificationManager::class.java))
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val fixture = NotificationChannel("adhan_ci_fixture_preflight", "CI fixture only", NotificationManager.IMPORTANCE_DEFAULT)
        fixture.setSound(uri, attrs)
        try {
            manager.createNotificationChannel(fixture)
            val stored = checkNotNull(manager.getNotificationChannel(fixture.id)) { "Fixture channel was not registered" }
            check(stored.sound == uri) { "Android replaced or refused the fixture URI: ${stored.sound}" }
            check(!stored.canBypassDnd()) { "A fixture channel must not bypass Do Not Disturb" }
            check(stored.audioAttributes?.usage == AudioAttributes.USAGE_NOTIFICATION)
        } finally {
            manager.deleteNotificationChannel(fixture.id)
        }
    }
}
