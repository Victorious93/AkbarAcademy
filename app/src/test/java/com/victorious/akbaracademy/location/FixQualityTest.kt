package com.victorious.akbaracademy.location

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FixQualityTest {
    @Test fun acceptsFreshPreciseAndApproximateFixes() {
        assertTrue(usableFix(40.0, -75.0, 12f, 1_000_000L))
        assertTrue(usableFix(40.0, -75.0, 2_000f, 120_000_000_000L))
    }

    @Test fun rejectsStaleFutureInvalidAndVeryImpreciseFixes() {
        assertFalse(usableFix(40.0, -75.0, 12f, 120_000_000_001L))
        assertFalse(usableFix(40.0, -75.0, 12f, -1L))
        assertFalse(usableFix(Double.NaN, -75.0, 12f, 0L))
        assertFalse(usableFix(40.0, 181.0, 12f, 0L))
        assertFalse(usableFix(40.0, -75.0, Float.NaN, 0L))
        assertFalse(usableFix(40.0, -75.0, 30_000f, 0L))
    }
}
