package dev.ravenos.pill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ChipColors
import androidx.compose.material3.ChipElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Material 3 [AssistChip], fully rounded, with optical padding. Material lays the chip out itself, so the insets are
 * applied to its slots: a text end gets `radius * (1 - π/4)` on top of the chip's own 16 dp, and an icon (size
 * AssistChipDefaults.IconSize) is moved to sit concentric with its round end.
 */
@Composable
fun PillChip(
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    colors: ChipColors = AssistChipDefaults.assistChipColors(),
    elevation: ChipElevation? = AssistChipDefaults.assistChipElevation(),
    border: BorderStroke? = AssistChipDefaults.assistChipBorder(enabled),
    interactionSource: MutableInteractionSource? = null,
) {
    val height = AssistChipDefaults.Height
    val compensation = PillDefaults.textCompensation(height)
    AssistChip(
        onClick = onClick,
        label = {
            Box(
                Modifier.padding(
                    start = if (leadingIcon == null) compensation else 0.dp,
                    end = if (trailingIcon == null) compensation else 0.dp,
                ),
            ) { label() }
        },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon?.let { icon ->
            { Box(Modifier.pillEdgeIcon(height, PillSide.Start, hostInset = ChipEdgePadding)) { icon() } }
        },
        trailingIcon = trailingIcon?.let { icon ->
            { Box(Modifier.pillEdgeIcon(height, PillSide.End, hostInset = ChipEdgePadding)) { icon() } }
        },
        shape = CircleShape,
        colors = colors,
        elevation = elevation,
        border = border,
        interactionSource = interactionSource,
    )
}

/**
 * Where Material's chip places its icons from the edge (its private HorizontalElementsPadding; the label adds as much
 * again). The render test pins it, so a Material change fails the test instead of shifting icons silently.
 */
private val ChipEdgePadding = 8.dp
