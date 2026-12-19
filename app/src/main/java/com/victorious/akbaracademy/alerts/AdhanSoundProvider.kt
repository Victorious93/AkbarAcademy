package com.victorious.akbaracademy.alerts

import android.content.ContentProvider
import android.content.ContentValues
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.net.Uri
import java.io.FileNotFoundException

/** Only checksum-verified packaged recordings are readable. No runtime files are exposed. */
class AdhanSoundProvider : ContentProvider() {
    private val verified by lazy {
        context?.assets?.let(PackagedAdhanCatalog::load).orEmpty()
    }

    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String? =
        AdhanSoundIdentity.resolve(uri.toString(), verified)?.let { "audio/ogg" }

    override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor {
        if (mode != "r") throw FileNotFoundException("Adhan assets are read-only")
        val track = AdhanSoundIdentity.resolve(uri.toString(), verified)
            ?: throw FileNotFoundException("No matching packaged adhan asset")
        return context?.assets?.openFd(track.assetPath)
            ?: throw FileNotFoundException("Adhan assets are unavailable")
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("Adhan assets are read-only")

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Adhan assets are read-only")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Adhan assets are read-only")
}
