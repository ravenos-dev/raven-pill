package dev.ravenos.pill

import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import kotlin.math.max
import kotlin.math.roundToInt

/** Dp forms of [PillMath] and the defaults the wrappers share. */
object PillDefaults {
    /** Inline padding of a plain pill before optical compensation (Material's text field and chip label padding). */
    val Padding: Dp = 16.dp

    /** Space between neighbouring parts (icon and text). */
    val Gap: Dp = 8.dp

    /** Extra inline padding a text end needs: `height / 2 * (1 - π/4)`. */
    fun textCompensation(height: Dp): Dp = PillMath.textCompensation(height.value).dp

    /** Distance from the pill's edge to text that ends there. */
    fun textInset(height: Dp, padding: Dp): Dp = PillMath.textInset(height.value, padding.value).dp

    /** Distance from the pill's edge to an icon that ends there, concentric with the round end. */
    fun iconInset(height: Dp, iconSize: Dp): Dp = PillMath.iconInset(height.value, iconSize.value).dp
}

/** Marks the parts of a [PillContent]. Children without a mark are text. */
@LayoutScopeMarker
@Immutable
interface PillScope {
    /** This child is an icon: at an end of the pill it sits concentric with the round end. */
    fun Modifier.pillIcon(): Modifier

    /** This child takes the width left over, like a text field. It counts as text at an end. */
    fun Modifier.pillFill(): Modifier
}

/**
 * Lays its children out in a row inside a fully rounded pill, with optical padding at both ends: a text end gets
 * [padding] plus `radius * (1 - π/4)`, an icon end puts the icon concentric with the round end. Each part owns its
 * edge room, so an icon at the start, at the end, at both ends or alone (a circle) all come out right.
 *
 * The pill is [height] tall at least, or taller if its constraints or children ask for it; the radius is half the
 * actual height. Extra width (from [minWidth] or the incoming constraints) centres the parts, as Material's Button
 * does. [minWidth] does not apply to an icon-only pill, which stays a circle.
 */
@Composable
fun PillContent(
    modifier: Modifier = Modifier,
    height: Dp = Dp.Unspecified,
    padding: Dp = PillDefaults.Padding,
    gap: Dp = PillDefaults.Gap,
    minWidth: Dp = Dp.Unspecified,
    content: @Composable PillScope.() -> Unit,
) {
    Layout(content = { PillScopeInstance.content() }, modifier = modifier) { measurables, constraints ->
        val parts = measurables.map { it.parentData as? PillPart ?: PillPart() }
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = arrayOfNulls<Placeable>(measurables.size)
        measurables.forEachIndexed { i, m -> if (!parts[i].fill) placeables[i] = m.measure(loose) }

        // Fill parts are single-line text in practice, so the fixed parts and the minimum decide the height (and so
        // the radius) before the fill part's width is known.
        var pillHeight = maxOf(
            constraints.minHeight,
            if (height.isSpecified) height.roundToPx() else 0,
            placeables.maxOfOrNull { it?.height ?: 0 } ?: 0,
        ).coerceAtMost(constraints.maxHeight)

        val paddingPx = padding.toPx()
        fun insetOf(index: Int): Int {
            val end = if (parts[index].icon) PillEnd.Icon else PillEnd.Text
            val size = placeables[index]?.width?.toFloat() ?: 0f
            return PillMath.inset(end, pillHeight.toFloat(), paddingPx, size).roundToInt()
        }
        // A fixed part that measured zero wide (a conditionally empty icon slot) takes no gap and is no end: the
        // pill must look the same as without it. Fill parts always count, their width is decided below.
        val shown = measurables.indices.filter { parts[it].fill || (placeables[it]?.width ?: 0) > 0 }
        val start = shown.firstOrNull()?.let(::insetOf) ?: 0
        val end = shown.lastOrNull()?.let(::insetOf) ?: 0
        val gapPx = gap.roundToPx()
        val gaps = gapPx * (shown.size - 1).coerceAtLeast(0)
        val fixed = placeables.sumOf { it?.width ?: 0 }

        val fillCount = parts.count { it.fill }
        if (fillCount > 0) {
            val room = if (constraints.hasBoundedWidth) constraints.maxWidth - start - end - gaps - fixed else Constraints.Infinity
            measurables.forEachIndexed { i, m ->
                if (parts[i].fill) {
                    val width = if (room == Constraints.Infinity) Constraints.Infinity else (room / fillCount).coerceAtLeast(0)
                    placeables[i] = m.measure(loose.copy(maxWidth = width, minWidth = if (width == Constraints.Infinity) 0 else width))
                }
            }
            pillHeight = max(pillHeight, placeables.maxOf { it!!.height }).coerceAtMost(constraints.maxHeight)
        }

        val iconOnly = shown.size == 1 && parts[shown[0]].icon
        val contentWidth = start + placeables.sumOf { it!!.width } + gaps + end
        val minWidthPx = if (!iconOnly && minWidth.isSpecified) minWidth.roundToPx() else 0
        val width = maxOf(contentWidth, constraints.minWidth, minWidthPx).coerceAtMost(constraints.maxWidth)

        layout(width, pillHeight) {
            var x = start + (width - contentWidth) / 2
            placeables.forEachIndexed { i, p ->
                p!!.placeRelative(x, (pillHeight - p.height) / 2)
                if (i in shown) x += p.width + gapPx
            }
        }
    }
}

/** Which end of a pill an edge part sits at; mirrored in right-to-left layouts. */
enum class PillSide { Start, End }

/**
 * For an icon in a slot that Material lays out itself (a text field's leading or trailing icon, a chip's icon):
 * moves the slot so the icon is concentric with the pill's round end. [hostInset] is how far the host already places
 * the slot from that edge. The move can be negative, pulling the icon into the host's padding, which plain
 * `padding` cannot do. The slot's content must be centred in it (an `Icon`, or a `Box` with centred content).
 */
fun Modifier.pillEdgeIcon(pillHeight: Dp, side: PillSide, hostInset: Dp = 0.dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0))
    val target = PillMath.iconInset(pillHeight.toPx(), placeable.width.toFloat())
    val shift = (target - hostInset.toPx()).roundToInt()
    val width = (placeable.width + shift).coerceIn(0, constraints.maxWidth)
    layout(width, placeable.height) {
        placeable.placeRelative(if (side == PillSide.Start) shift else 0, 0)
    }
}

private data class PillPart(val icon: Boolean = false, val fill: Boolean = false)

private class PillPartModifier(private val icon: Boolean, private val fill: Boolean) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any {
        val part = parentData as? PillPart ?: PillPart()
        return part.copy(icon = part.icon || icon, fill = part.fill || fill)
    }

    override fun equals(other: Any?) = other is PillPartModifier && other.icon == icon && other.fill == fill

    override fun hashCode() = 31 * icon.hashCode() + fill.hashCode()
}

private object PillScopeInstance : PillScope {
    override fun Modifier.pillIcon(): Modifier = then(PillPartModifier(icon = true, fill = false))

    override fun Modifier.pillFill(): Modifier = then(PillPartModifier(icon = false, fill = true))
}
