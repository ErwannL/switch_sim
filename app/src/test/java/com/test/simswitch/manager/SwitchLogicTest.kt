package com.test.simswitch.manager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SwitchLogicTest {

    @Test
    fun desiredStates_matchEachMode() {
        assertEquals(Pair(true, false), SwitchLogic.desiredStates(SimMode.PERSONAL_ONLY))
        assertEquals(Pair(false, true), SwitchLogic.desiredStates(SimMode.PROFESSIONAL_ONLY))
        assertEquals(Pair(true, true), SwitchLogic.desiredStates(SimMode.DUAL_MODE))
        assertNull(SwitchLogic.desiredStates(SimMode.UNKNOWN))
    }

    @Test
    fun modeFromSlots_isSlotAware() {
        assertEquals(SimMode.DUAL_MODE, SwitchLogic.modeFromSlots(setOf(0, 1)))
        assertEquals(SimMode.PERSONAL_ONLY, SwitchLogic.modeFromSlots(setOf(0)))
        assertEquals(SimMode.PROFESSIONAL_ONLY, SwitchLogic.modeFromSlots(setOf(1)))
        assertEquals(SimMode.UNKNOWN, SwitchLogic.modeFromSlots(emptySet()))
    }

    @Test
    fun availableModes_neverOffersADirectSingleToSingleSwitch() {
        assertTrue(SwitchLogic.availableModes(1, SimMode.PERSONAL_ONLY).isEmpty())
        assertEquals(
            listOf(SimMode.PERSONAL_ONLY, SimMode.DUAL_MODE),
            SwitchLogic.availableModes(2, SimMode.PERSONAL_ONLY)
        )
        assertEquals(
            listOf(SimMode.DUAL_MODE, SimMode.PROFESSIONAL_ONLY),
            SwitchLogic.availableModes(2, SimMode.PROFESSIONAL_ONLY)
        )
        assertEquals(3, SwitchLogic.availableModes(2, SimMode.DUAL_MODE).size)
    }

    @Test
    fun parseMode_rejectsUnknownAndGarbage() {
        assertEquals(SimMode.DUAL_MODE, SwitchLogic.parseMode("DUAL_MODE"))
        assertNull(SwitchLogic.parseMode("UNKNOWN"))
        assertNull(SwitchLogic.parseMode("dual_mode"))
        assertNull(SwitchLogic.parseMode(null))
        assertNull(SwitchLogic.parseMode("'; rm -rf /"))
    }

    @Test
    fun labelMatchScore_prefersExactAndRejectsContains() {
        assertEquals(2, SwitchLogic.labelMatchScore("SIM 1", "SIM 1"))
        assertEquals(2, SwitchLogic.labelMatchScore("  sim 1 ", "SIM 1"))
        assertEquals(1, SwitchLogic.labelMatchScore("SIM 1 · Free", "SIM 1"))
        assertEquals(0, SwitchLogic.labelMatchScore("SIM 10", "SIM 1"))
        assertEquals(0, SwitchLogic.labelMatchScore("Appels : SIM 1", "SIM 1"))
        assertEquals(0, SwitchLogic.labelMatchScore("", "SIM 1"))
    }
}
