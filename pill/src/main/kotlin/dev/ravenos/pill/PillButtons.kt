package dev.ravenos.pill

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// Thin wrappers over Material 3's buttons: same colours, elevation, states, ripple and touch target. Material's own
// content padding is replaced by PillContent, which starts from the same horizontal padding and adds the optical
// insets. Mark icons with Modifier.pillIcon() (size ButtonDefaults.IconSize).

/** Material 3 [Button] with optical padding at its round ends. */
@Composable
fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable PillScope.() -> Unit,
) = Button(
    onClick = onClick,
    modifier = modifier.allowCircle(),
    enabled = enabled,
    shape = ButtonDefaults.shape,
    colors = colors,
    elevation = elevation,
    border = border,
    contentPadding = NoPadding,
    interactionSource = interactionSource,
) { ButtonPill(ButtonDefaults.ContentPadding.horizontal(), content) }

/** Material 3 [OutlinedButton] with optical padding at its round ends. */
@Composable
fun PillOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable PillScope.() -> Unit,
) = OutlinedButton(
    onClick = onClick,
    modifier = modifier.allowCircle(),
    enabled = enabled,
    shape = ButtonDefaults.outlinedShape,
    colors = colors,
    border = border,
    contentPadding = NoPadding,
    interactionSource = interactionSource,
) { ButtonPill(ButtonDefaults.ContentPadding.horizontal(), content) }

/**
 * Material 3 [TextButton] with optical padding at its round ends. Its pill only shows while pressed or focused, but
 * the label is centred in that pill all the same.
 */
@Composable
fun PillTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable PillScope.() -> Unit,
) = TextButton(
    onClick = onClick,
    modifier = modifier.allowCircle(),
    enabled = enabled,
    shape = ButtonDefaults.textShape,
    colors = colors,
    contentPadding = NoPadding,
    interactionSource = interactionSource,
) { ButtonPill(ButtonDefaults.TextButtonContentPadding.horizontal(), content) }

private val NoPadding = PaddingValues(0.dp)

private fun PaddingValues.horizontal(): Dp = calculateStartPadding(LayoutDirection.Ltr)

/** Material's button row; its height (ButtonDefaults.MinHeight) is the pill's height, so radius = height / 2. */
@Composable
private fun ButtonPill(padding: Dp, content: @Composable PillScope.() -> Unit) = PillContent(
    height = ButtonDefaults.MinHeight,
    padding = padding,
    minWidth = ButtonDefaults.MinWidth,
    content = content,
)

/**
 * Material's button row has a 58 dp minimum width unless the button already has a minimum width; giving it the
 * height lets an icon-only pill be a circle. PillContent applies the 58 dp itself to every other pill.
 */
private fun Modifier.allowCircle(): Modifier = widthIn(min = ButtonDefaults.MinHeight)
