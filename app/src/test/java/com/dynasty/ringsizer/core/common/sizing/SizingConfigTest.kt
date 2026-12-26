package com.dynasty.ringsizer.core.common.sizing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SizingConfigTest {

    @Test
    fun `defaults match the spec`() {
        val c = SizingConfig.DEFAULT
        assertEquals(0.3, c.calibratedErrorMm, 0.0)
        assertEquals(1.0, c.estimatedErrorMm, 0.0)
        assertEquals(12.4, c.usualMinDiameterMm, 0.0)
        assertEquals(24.0, c.usualMaxDiameterMm, 0.0)
        assertEquals(10.0, c.sliderMinDiameterMm, 0.0)
        assertEquals(27.0, c.sliderMaxDiameterMm, 0.0)
        assertEquals(39.0, c.usualMinCircumferenceMm, 0.0)
        assertEquals(76.0, c.usualMaxCircumferenceMm, 0.0)
        assertEquals(32.0, c.sliderMinCircumferenceMm, 0.0)
        assertEquals(90.0, c.sliderMaxCircumferenceMm, 0.0)
    }

    @Test
    fun `slider range contains usual range for diameter`() {
        val c = SizingConfig.DEFAULT
        assertTrue(c.sliderMinDiameterMm <= c.usualMinDiameterMm)
        assertTrue(c.usualMinDiameterMm < c.usualMaxDiameterMm)
        assertTrue(c.usualMaxDiameterMm <= c.sliderMaxDiameterMm)
    }

    @Test
    fun `slider range contains usual range for circumference`() {
        val c = SizingConfig.DEFAULT
        assertTrue(c.sliderMinCircumferenceMm <= c.usualMinCircumferenceMm)
        assertTrue(c.usualMinCircumferenceMm < c.usualMaxCircumferenceMm)
        assertTrue(c.usualMaxCircumferenceMm <= c.sliderMaxCircumferenceMm)
    }

    @Test
    fun `estimated error is at least calibrated error`() {
        val c = SizingConfig.DEFAULT
        assertTrue(c.estimatedErrorMm >= c.calibratedErrorMm)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects zero calibrated error`() {
        SizingConfig.DEFAULT.copy(calibratedErrorMm = 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects estimated error smaller than calibrated error`() {
        SizingConfig.DEFAULT.copy(calibratedErrorMm = 0.5, estimatedErrorMm = 0.3)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects usual range outside slider range`() {
        SizingConfig.DEFAULT.copy(usualMinDiameterMm = 9.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects inverted usual range`() {
        SizingConfig.DEFAULT.copy(
            usualMinDiameterMm = 24.0,
            usualMaxDiameterMm = 12.4
        )
    }
}