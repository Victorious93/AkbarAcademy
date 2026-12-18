package com.victorious.akbaracademy.alerts

/** Stable identity for an exact reviewed asset, independent of APK resource IDs. */
internal object AdhanSoundIdentity {
    private const val PREFIX = "content://com.victorious.akbaracademy.adhan/v1/"
    private val id = Regex("[a-z][a-z0-9_]{0,31}")
    private val digest = Regex("[a-f0-9]{64}")

    fun uri(track: AdhanTrack): String? =
        if (id.matches(track.id) && digest.matches(track.sha256)) {
            PREFIX + track.id + "/" + track.sha256
        } else {
            null
        }

    /** Compare canonical identities from the verified catalog, never turn caller paths into filenames. */
    fun resolve(request: String, verified: List<AdhanTrack>): AdhanTrack? =
        verified.singleOrNull { uri(it) == request }
}
