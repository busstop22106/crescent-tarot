package com.crescent.tarot.app

import com.crescent.tarot.app.data.MoonPhase
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonPhaseTest {

    @Test
    fun referenceNewMoonIsDarkAndNamedSak() {
        val info = MoonPhase.forInstant(Instant.parse("2000-01-06T18:14:00Z"))
        assertTrue(info.ageDays < 0.01)
        assertTrue(info.illumination < 0.001)
        assertEquals("삭", info.phaseName)
    }

    @Test
    fun halfMonthLaterIsNearFullMoon() {
        val info = MoonPhase.forInstant(Instant.parse("2000-01-21T12:00:00Z"))
        assertTrue(info.illumination > 0.98)
        assertEquals("보름달", info.phaseName)
    }

    @Test
    fun phaseNamesFollowAgeBands() {
        assertEquals("초승달", MoonPhase.phaseName(3.0))
        assertEquals("상현달", MoonPhase.phaseName(7.5))
        assertEquals("차오르는 볼록달", MoonPhase.phaseName(11.0))
        assertEquals("보름달", MoonPhase.phaseName(15.0))
        assertEquals("기우는 볼록달", MoonPhase.phaseName(18.0))
        assertEquals("하현달", MoonPhase.phaseName(21.5))
        assertEquals("그믐달", MoonPhase.phaseName(25.0))
        assertEquals("삭", MoonPhase.phaseName(28.5))
    }

    @Test
    fun ageAndIlluminationStayInRange() {
        var instant = Instant.parse("2026-11-30T00:00:00Z")
        repeat(60) {
            val info = MoonPhase.forInstant(instant)
            assertTrue(info.ageDays >= 0.0 && info.ageDays < MoonPhase.SYNODIC_MONTH_DAYS)
            assertTrue(info.illumination in 0.0..1.0)
            instant = instant.plusSeconds(86_400L)
        }
    }
}
