package com.dynasty.ringsizer.core.common.sizing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RingSizingMathTest {

    // ── Anchor rows from the spec ────────────────────────────────────────

    @Test
    fun `us7 anchor row matches spec`() {
        val result = RingSizingMath.convertFromDiameter(17.32)
        assertEquals("7", result.usLabel)
        assertEquals("N½", result.ukLabel)
        assertEquals("54½", result.euLabel)
        assertEquals("14", result.jpLabel)
        assertFalse(result.isOutOfRange)
    }

    @Test
    fun `us8 anchor row matches spec`() {
        val us8 = RingSizingMath.convertFromDiameter(18.13)
        assertEquals("8", us8.usLabel)
        assertEquals("P½", us8.ukLabel)
        assertEquals("57", us8.euLabel)
        assertEquals("16", us8.jpLabel)
    }

    @Test
    fun `us9 anchor row matches spec`() {
        val us9 = RingSizingMath.convertFromDiameter(18.95)
        assertEquals("9", us9.usLabel)
        assertEquals("R½", us9.ukLabel)
        assertEquals("59½", us9.euLabel)
        assertEquals("18", us9.jpLabel)
    }

    // ── Round-trip: every quarter step US 1.00..15.50 ───────────────────

    @Test
    fun `every quarter step round-trips through diameter`() {
        var us = 1.0
        while (us <= 15.5 + 1e-9) {
            val diameter = RingSizingMath.usToDiameterMm(us)
            val conversion = RingSizingMath.convertFromDiameter(diameter)
            assertEquals(
                "US $us should round-trip to $us",
                us,
                conversion.usSize,
                0.001
            )
            us += 0.25
        }
    }

    @Test
    fun `every quarter step has a UK label`() {
        var us = 1.0
        while (us <= 15.5 + 1e-9) {
            val label = RingSizeTable.ukLabelFor(us)
            assertTrue(
                "US $us missing from UK table",
                label != "—"
            )
            us += 0.25
        }
    }

    @Test
    fun `every quarter step has a JP label`() {
        var us = 1.0
        while (us <= 15.5 + 1e-9) {
            val label = RingSizeTable.jpLabelFor(us)
            assertTrue(
                "US $us missing from JP table",
                label != "—"
            )
            us += 0.25
        }
    }

    // ── Reverse conversion ───────────────────────────────────────────────

    @Test
    fun `usToDiameterMm is the inverse of diameterToUsRaw`() {
        assertEquals(17.32, RingSizingMath.usToDiameterMm(7.0), 0.01)
        assertEquals(18.13, RingSizingMath.usToDiameterMm(8.0), 0.01)
        assertEquals(18.95, RingSizingMath.usToDiameterMm(9.0), 0.01)
    }

    @Test
    fun `convertFromUs matches convertFromDiameter`() {
        val fromUs = RingSizingMath.convertFromUs(7.0)
        val fromDiameter = RingSizingMath.convertFromDiameter(RingSizingMath.usToDiameterMm(7.0))
        assertEquals(fromUs.usLabel, fromDiameter.usLabel)
        assertEquals(fromUs.ukLabel, fromDiameter.ukLabel)
        assertEquals(fromUs.euLabel, fromDiameter.euLabel)
        assertEquals(fromUs.jpLabel, fromDiameter.jpLabel)
    }

    // ── Paper strip ──────────────────────────────────────────────────────

    @Test
    fun `paper strip length converts accurately to diameter`() {
        val diameter = RingSizingMath.stripLengthToDiameterMm(54.41)
        assertEquals(17.32, diameter, 0.02)
    }

    // ── Likely range ─────────────────────────────────────────────────────

    @Test
    fun `likely range calibrated is plus minus a quarter size`() {
        val (low, high) = RingSizingMath.likelyUsRange(17.32, isCalibrated = true)
        assertEquals("6¾", low)
        assertEquals("7¼", high)
    }

    @Test
    fun `likely range estimated is wider`() {
        val (low, high) = RingSizingMath.likelyUsRange(17.32, isCalibrated = false)
        // ±1.0 mm around 17.32 mm → roughly 6 to 8.25
        assertEquals("6", low)
        assertEquals("8¼", high)
    }

    // ── Band width advice ────────────────────────────────────────────────

    @Test
    fun `wide band advice adjusts quarter sizes properly`() {
        assertEquals("7", RingSizingMath.suggestedUsForBandWidth(7.0, BandWidth.NARROW))
        assertEquals("7¼", RingSizingMath.suggestedUsForBandWidth(7.0, BandWidth.MEDIUM))
        assertEquals("7½", RingSizingMath.suggestedUsForBandWidth(7.0, BandWidth.WIDE))
    }

    // ── Out-of-range bounds ──────────────────────────────────────────────

    @Test
    fun `out of range bounds trigger warning flag`() {
        assertTrue(RingSizingMath.isOutOfRange(12.3))
        assertFalse(RingSizingMath.isOutOfRange(12.4))
        assertFalse(RingSizingMath.isOutOfRange(24.0))
        assertTrue(RingSizingMath.isOutOfRange(24.1))
    }

    @Test
    fun `isOutOfRange uses config values`() {
        val custom = SizingConfig.DEFAULT.copy(usualMaxDiameterMm = 20.0)
        assertTrue(RingSizingMath.isOutOfRange(21.0, custom))
        assertFalse(RingSizingMath.isOutOfRange(19.0, custom))
    }

    // ── formatFraction ───────────────────────────────────────────────────

    @Test
    fun `formatFraction handles quarter steps and rounding`() {
        assertEquals("7", RingSizingMath.formatFraction(7.0))
        assertEquals("7¼", RingSizingMath.formatFraction(7.25))
        assertEquals("7½", RingSizingMath.formatFraction(7.5))
        assertEquals("7¾", RingSizingMath.formatFraction(7.75))
        assertEquals("8", RingSizingMath.formatFraction(7.99))
        assertEquals("8", RingSizingMath.formatFraction(8.0))
    }
}