package com.victorious.akbaracademy.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class AngleDiffTest {
    @Test
    fun wrapsAroundNorth() {
        assertEquals(20f, angleDiff(10f, 350f), 0.001f)
        assertEquals(-20f, angleDiff(350f, 10f), 0.001f)
        assertEquals(0f, angleDiff(58f, 58f), 0.001f)
    }
}
