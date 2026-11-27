package dev.ravenos.pill

import kotlin.math.PI

/** What sits at one end of a pill: each kind owns the room at that edge. */
enum class PillEnd { Text, Icon }

/**
 * Optical padding for fully rounded pills, in any length unit (dp or px). Pure Kotlin, so it is unit-tested on the JVM.
 *
 * A pill's round ends steal space from what sits at its edges, so equal padding looks wrong in two ways:
 *
 * - **Text** looks closer to the edge than it is, because the curve cuts away both corners of that end. Each corner
 *   loses `r² - πr²/4 = r²(1 - π/4)`; spreading the two corners' loss over the end's height (`2r`) gives
 *   `r(1 - π/4)` of extra inline padding at a text end. A 32 dp pill (r = 16) needs about 3.4 dp more, or its text
 *   reads as 12 dp from the edge instead of 16.
 * - **Icons** look pushed off-centre. An icon at an end sits concentric with the round end: the same space above,
 *   below and at the edge, `(height - iconSize) / 2`. Usually that is less than the padding, so the icon is pulled
 *   into it (a negative inset).
 *
 * The radius is always the real one, `height / 2`, never a CSS-style `999`. Because the insets are derived, they stay
 * right when the height or the padding changes. An icon-only pill gets the icon inset on both sides and so becomes a
 * plain circle with the icon centred.
 */
object PillMath {
    /** Share of a corner square that a quarter circle cuts away: `1 - π/4`, about 0.2146. */
    const val CORNER_LOSS: Float = (1.0 - PI / 4.0).toFloat()

    /** The real corner radius of a fully rounded pill. */
    fun radius(height: Float): Float = height / 2f

    /** Extra inline padding a text end needs: `radius * (1 - π/4)`. */
    fun textCompensation(height: Float): Float = radius(height) * CORNER_LOSS

    /** Distance from the pill's edge to text that ends there: the padding plus [textCompensation]. */
    fun textInset(height: Float, padding: Float): Float = padding + textCompensation(height)

    /** Distance from the pill's edge to an icon that ends there, concentric with the round end. */
    fun iconInset(height: Float, iconSize: Float): Float = ((height - iconSize) / 2f).coerceAtLeast(0f)

    /** The inset of one end; [iconSize] is only read for [PillEnd.Icon]. */
    fun inset(end: PillEnd, height: Float, padding: Float, iconSize: Float = 0f): Float = when (end) {
        PillEnd.Text -> textInset(height, padding)
        PillEnd.Icon -> iconInset(height, iconSize)
    }
}
