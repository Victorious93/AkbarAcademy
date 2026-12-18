package com.victorious.akbaracademy

import android.app.Activity
import android.app.Instrumentation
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
            finish(Activity.RESULT_OK, Bundle().apply { putString("stream", "Verified strict adhan fixture descriptor access.") })
        } catch (failure: Exception) {
            finish(Activity.RESULT_CANCELED, Bundle().apply { putString("stream", "Adhan fixture descriptor failed: $failure") })
        }
    }
}
