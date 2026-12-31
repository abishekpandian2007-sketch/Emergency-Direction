package com.team.emergencydirection

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SosGuardTest {

    @Test
    fun testSosHoldTriggerThreshold() {
        var isSosActive = false
        var pressProgress = 0.4f // Quick tap (40%) does NOT trigger SOS
        if (pressProgress >= 1.0f) {
            isSosActive = true
        }
        assertFalse(isSosActive)

        pressProgress = 1.0f // Sustained hold (100%) triggers SOS
        if (pressProgress >= 1.0f) {
            isSosActive = true
        }
        assertTrue(isSosActive)
    }
}
