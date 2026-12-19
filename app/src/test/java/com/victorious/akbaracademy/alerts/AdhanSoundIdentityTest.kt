package com.victorious.akbaracademy.alerts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdhanSoundIdentityTest {
    private val track = AdhanTrack("voice_1", "Fixture", "Fixture", "CC0-1.0", "a".repeat(64), AdhanKind.STANDARD)
    private val uri = "content://com.victorious.akbaracademy.adhan/v1/voice_1/" + "a".repeat(64)

    @Test fun exactSoundSurvivesDisplayEditsButNeverByteReplacement() {
        assertEquals(uri, AdhanSoundIdentity.uri(track))
        assertEquals(uri, AdhanSoundIdentity.uri(track.copy(name = "New label", credit = "New credit")))
        assertEquals(track, AdhanSoundIdentity.resolve(uri, listOf(track)))
        assertNull(AdhanSoundIdentity.resolve(uri, listOf(track.copy(sha256 = "b".repeat(64)))))
        assertNull(AdhanSoundIdentity.resolve(uri, listOf(track, track)))
        assertNull(AdhanSoundIdentity.resolve(uri, emptyList()))
    }

    @Test fun neverAcceptsAliasesOrUnverifiedPaths() {
        listOf(uri + "?x=1", uri + "#fragment", uri + "/",
            uri.replace("voice_1", "%76oice_1"), uri.replace("/v1/", "/../v1/"),
            uri.replace(".adhan/", ".other/"),
        ).forEach { assertNull(AdhanSoundIdentity.resolve(it, listOf(track))) }
        assertNull(AdhanSoundIdentity.uri(track.copy(id = "../voice_1")))
        assertNull(AdhanSoundIdentity.uri(track.copy(sha256 = "unknown")))
    }
}
