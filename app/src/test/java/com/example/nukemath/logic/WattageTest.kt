package com.example.nukemath.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The box wattage chips and the 500–1500 W stepper, which match the iOS app. */
class WattageTest {
    @Test
    fun boxPresetsMatchTheIosApp() {
        assertEquals(listOf(700, 800, 900, 1000, 1100, 1200), Wattage.boxPresets)
        assertEquals(1100, Wattage.DEFAULT_BOX_WATTS)
        assertEquals(1000, Wattage.DEFAULT_MICROWAVE_WATTS)
    }

    @Test
    fun stepsBy50Watts() {
        assertEquals(1000, Wattage.increment(950))
        assertEquals(900, Wattage.decrement(950))
    }

    @Test
    fun staysBetween500And1500Watts() {
        assertEquals(1500, Wattage.increment(1450))
        assertEquals(1500, Wattage.increment(1500))
        assertEquals(500, Wattage.decrement(550))
        assertEquals(500, Wattage.decrement(500))
    }

    @Test
    fun stepButtonsDisableAtTheLimits() {
        assertFalse(Wattage.canIncrement(1500))
        assertTrue(Wattage.canIncrement(1450))
        assertFalse(Wattage.canDecrement(500))
        assertTrue(Wattage.canDecrement(550))
    }
}
