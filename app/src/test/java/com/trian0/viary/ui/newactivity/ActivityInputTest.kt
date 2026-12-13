package com.trian0.viary.ui.newactivity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActivityInputTest {

    @Test
    fun `parses hours and minutes in common formats`() {
        assertEquals(90, parseDuration("1h 30m"))
        assertEquals(90, parseDuration("1h30"))
        assertEquals(60, parseDuration("1h"))
        assertEquals(45, parseDuration("45m"))
        assertEquals(45, parseDuration("45 min"))
        assertEquals(90, parseDuration("90"))
        assertEquals(90, parseDuration("1:30"))
        assertEquals(120, parseDuration(" 2H "))
    }

    @Test
    fun `rejects blank, zero and nonsense durations`() {
        assertNull(parseDuration(""))
        assertNull(parseDuration("0"))
        assertNull(parseDuration("abc"))
        assertNull(parseDuration("1h 30x"))
    }

    @Test
    fun `rejects durations that overflow or exceed a day`() {
        assertNull(parseDuration("99999999999:00"))
        assertNull(parseDuration("99999999999h"))
        assertNull(parseDuration("3000000h"))
        assertNull(parseDuration("25h"))
        assertEquals(24 * 60, parseDuration("24h"))
    }

    @Test
    fun `formats minutes back to the same style`() {
        assertEquals("1h 30m", formatDuration(90))
        assertEquals("45m", formatDuration(45))
        assertEquals("2h", formatDuration(120))
    }

    @Test
    fun `parses cost with dot or comma and rejects bad values`() {
        assertEquals(80.5, parseCost("80,50")!!, 0.0)
        assertEquals(120.0, parseCost(" 120 ")!!, 0.0)
        assertNull(parseCost("abc"))
        assertNull(parseCost("-5"))
        assertNull(parseCost("1.500,50"))
        assertNull(parseCost(""))
    }

    @Test
    fun `cost input is formatted back with the locale separator`() {
        assertEquals("80,5", formatCostInput(80.5, ','))
        assertEquals("150", formatCostInput(150.0, ','))
        assertEquals("1234.25", formatCostInput(1234.25, '.'))
        assertEquals(80.5, parseCost(formatCostInput(80.5, ',')))
    }
}
