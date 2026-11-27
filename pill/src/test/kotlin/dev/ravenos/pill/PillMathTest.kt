package dev.ravenos.pill

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI

class PillMathTest {
    private val eps = 1e-4f

    @Test
    fun cornerLossIsOneMinusQuarterPi() {
        assertEquals(1f - PI.toFloat() / 4f, PillMath.CORNER_LOSS, eps)
        assertEquals(0.2146f, PillMath.CORNER_LOSS, eps)
    }

    @Test
    fun textInsetIsPaddingPlusRadiusTimesCornerLoss() {
        // The reel's example: a 32 dp pill has a 16 dp radius, so 16 dp of padding needs about 3.4 dp more.
        assertEquals(16f, PillMath.radius(32f), eps)
        assertEquals(16f * (1f - PI.toFloat() / 4f), PillMath.textCompensation(32f), eps)
        assertEquals(3.4336f, PillMath.textCompensation(32f), eps)
        assertEquals(19.4336f, PillMath.textInset(32f, 16f), eps)
    }

    @Test
    fun usesTheRealRadiusNotACssMaxValue() {
        // A 999 "radius" would ask for 214 dp of padding; the real radius of a 40 dp pill is 20.
        assertEquals(20f * PillMath.CORNER_LOSS, PillMath.textCompensation(40f), eps)
        assertEquals(PillMath.textCompensation(40f) * 2f, PillMath.textCompensation(80f), eps)
    }

    @Test
    fun followsHeightAndPadding() {
        assertEquals(24f + 24f * PillMath.CORNER_LOSS, PillMath.textInset(48f, 24f), eps)
        assertEquals(16f + 28f * PillMath.CORNER_LOSS, PillMath.textInset(56f, 16f), eps)
        assertEquals(12f + 20f * PillMath.CORNER_LOSS, PillMath.textInset(40f, 12f), eps)
    }

    @Test
    fun iconIsConcentricWithTheRoundEnd() {
        assertEquals(7f, PillMath.iconInset(32f, 18f), eps) // chip
        assertEquals(11f, PillMath.iconInset(40f, 18f), eps) // button
        assertEquals(8f, PillMath.iconInset(56f, 40f), eps) // send button in the ask bar
        // Same space at the edge as above and below: the icon's centre is one radius from the edge.
        val h = 40f
        val s = 18f
        assertEquals(PillMath.radius(h), PillMath.iconInset(h, s) + s / 2f, eps)
    }

    @Test
    fun iconPullsIntoThePaddingButNeverPastTheEdge() {
        // 11 dp against Material's 24 dp button padding: a negative inset of 13 dp.
        assertEquals(-13f, PillMath.iconInset(40f, 18f) - 24f, eps)
        assertEquals(0f, PillMath.iconInset(20f, 24f), eps)
    }

    @Test
    fun eachEndOwnsItsRoom() {
        val h = 40f
        val pad = 16f
        val icon = 18f
        fun ends(start: PillEnd, end: PillEnd) =
            PillMath.inset(start, h, pad, icon) to PillMath.inset(end, h, pad, icon)

        assertEquals(PillMath.textInset(h, pad) to PillMath.textInset(h, pad), ends(PillEnd.Text, PillEnd.Text))
        assertEquals(PillMath.iconInset(h, icon) to PillMath.textInset(h, pad), ends(PillEnd.Icon, PillEnd.Text))
        assertEquals(PillMath.textInset(h, pad) to PillMath.iconInset(h, icon), ends(PillEnd.Text, PillEnd.Icon))
        assertEquals(PillMath.iconInset(h, icon) to PillMath.iconInset(h, icon), ends(PillEnd.Icon, PillEnd.Icon))
    }

    @Test
    fun iconOnlyIsACircleWithTheIconCentred() {
        for ((h, s) in listOf(40f to 18f, 32f to 18f, 56f to 24f)) {
            val side = PillMath.inset(PillEnd.Icon, h, 16f, s)
            assertEquals(h, side + s + side, eps)
        }
    }
}
