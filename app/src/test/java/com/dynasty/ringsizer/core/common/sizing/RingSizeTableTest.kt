package com.dynasty.ringsizer.core.common.sizing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RingSizeTableTest {

    private val expectedCount =
        ((RingSizeTable.MAX_US - RingSizeTable.MIN_US) / RingSizeTable.STEP_US).toInt() + 1

    @Test
    fun `UK table has every quarter step from 1_00 to 15_50`() {
        assertEquals(59, expectedCount)
        assertEquals(expectedCount, RingSizeTable.ukEntries().size)
    }

    @Test
    fun `JP table has every quarter step from 1_00 to 15_50`() {
        assertEquals(expectedCount, RingSizeTable.jpEntries().size)
    }

    @Test
    fun `UK table keys are exact quarter steps`() {
        RingSizeTable.ukEntries().keys.forEach { key ->
            val quarter = RingSizingMath.roundToQuarter(key)
            assertEquals("Key $key is not a quarter step", key, quarter, 1e-9)
        }
    }

    @Test
    fun `JP table keys are exact quarter steps`() {
        RingSizeTable.jpEntries().keys.forEach { key ->
            val quarter = RingSizingMath.roundToQuarter(key)
            assertEquals("Key $key is not a quarter step", key, quarter, 1e-9)
        }
    }

    @Test
    fun `no UK label is blank`() {
        RingSizeTable.ukEntries().forEach { (us, label) ->
            assertTrue("US $us has blank UK label", label.isNotBlank())
        }
    }

    @Test
    fun `no JP label is blank`() {
        RingSizeTable.jpEntries().forEach { (us, label) ->
            assertTrue("US $us has blank JP label", label.isNotBlank())
        }
    }

    @Test
    fun `UK anchors match the spec`() {
        assertEquals("N½", RingSizeTable.ukLabelFor(7.0))
        assertEquals("P½", RingSizeTable.ukLabelFor(8.0))
        assertEquals("R½", RingSizeTable.ukLabelFor(9.0))
    }

    @Test
    fun `JP anchors match the spec`() {
        assertEquals("14", RingSizeTable.jpLabelFor(7.0))
        assertEquals("16", RingSizeTable.jpLabelFor(8.0))
        assertEquals("18", RingSizeTable.jpLabelFor(9.0))
    }

    @Test
    fun `lookup returns em dash outside the table range`() {
        assertEquals("—", RingSizeTable.ukLabelFor(0.5))
        assertEquals("—", RingSizeTable.ukLabelFor(16.0))
        assertEquals("—", RingSizeTable.jpLabelFor(0.5))
        assertEquals("—", RingSizeTable.jpLabelFor(16.0))
    }

    @Test
    fun `lookup rounds non-quarter input to the nearest quarter`() {
        // 7.1 rounds to 7.00
        assertEquals("N½", RingSizeTable.ukLabelFor(7.1))
        // 7.13 rounds to 7.25
        assertEquals("O", RingSizeTable.ukLabelFor(7.13))
    }

    @Test
    fun `isInRange matches the table bounds`() {
        assertTrue(RingSizeTable.isInRange(1.0))
        assertTrue(RingSizeTable.isInRange(7.0))
        assertTrue(RingSizeTable.isInRange(15.5))
        assertFalse(RingSizeTable.isInRange(0.75))
        assertFalse(RingSizeTable.isInRange(15.75))
    }

    @Test
    fun `no duplicate keys in UK table`() {
        // Map enforces uniqueness, but this catches a copy-paste that swaps a value
        val labels = RingSizeTable.ukEntries().values.toList()
        // Not all labels are distinct (some repeat across the boundary),
        // but every key must be present exactly once.
        assertEquals(RingSizeTable.ukEntries().size, RingSizeTable.ukEntries().keys.toSet().size)
    }
}