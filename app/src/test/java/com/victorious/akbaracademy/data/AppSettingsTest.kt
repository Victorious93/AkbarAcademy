package com.victorious.akbaracademy.data

import com.victorious.akbaracademy.prayer.TimeName
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsTest {
    @Test
    fun zoneIsPhoneZoneWhenNotChosenOrInvalid() {
        assertEquals(ZoneId.systemDefault(), AppSettings().zone)
        assertEquals(ZoneId.systemDefault(), AppSettings(timeZoneId = "Bad/Zone").zone)
    }

    @Test
    fun chosenZoneIsUsed() {
        assertEquals(ZoneId.of("Asia/Riyadh"), AppSettings(timeZoneId = "Asia/Riyadh").zone)
    }

    @Test
    fun defaultAlertsAreFivePrayersWithoutSunrise() {
        val s = AppSettings()
        assertEquals(5, s.alertsEnabled.size)
        assertTrue(TimeName.SUNRISE !in s.alertsEnabled)
    }

    @Test fun advanceAndSeparateChannelsAreOptIn() {
        assertEquals(0, AppSettings().advanceMinutes)
        assertTrue(AppSettings().customChannels.isEmpty())
    }
}
