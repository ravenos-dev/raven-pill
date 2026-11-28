package dev.ravenos.pill

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Colours of a [PillTextField]: one container colour and no indicator line, which a pill has no place for. */
@Composable
fun pillTextFieldColors(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
): TextFieldColors = TextFieldDefaults.colors(
    focusedContainerColor = containerColor,
    unfocusedContainerColor = containerColor,
    disabledContainerColor = containerColor,
    errorContainerColor = containerColor,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    errorIndicatorColor = Color.Transparent,
)

/**
 * A single-line Material 3 text field shaped as a pill [height] tall, with optical padding: the text gets
 * `radius * (1 - π/4)` more room at an end without an icon, and the leading and trailing icons sit concentric with
 * the round ends. Built from Material's own BasicTextField + TextFieldDefaults.DecorationBox, as Material's TextField
 * is. Icon slots are at least 48 dp (the touch target); larger content, like a 48 dp button, keeps its size.
 *
 * [height] is the pill's real height: the radius, the optical padding and the icon positions are computed from it.
 * Make the field taller or shorter with [height], not with `Modifier.height`, or the icons end up off-centre.
 * [visualTransformation] (e.g. `PasswordVisualTransformation()`) and [isError] work as on Material's TextField.
 */
@Composable
fun PillTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    colors: TextFieldColors = pillTextFieldColors(),
    height: Dp = TextFieldDefaults.MinHeight,
    interactionSource: MutableInteractionSource? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalTextSelectionColors provides colors.textSelectionColors) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.defaultMinSize(minWidth = TextFieldDefaults.MinWidth, minHeight = height),
            enabled = enabled,
            textStyle = pillTextStyle(colors, enabled, isError, source),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
            visualTransformation = visualTransformation,
            interactionSource = source,
            cursorBrush = SolidColor(if (isError) colors.errorCursorColor else colors.cursorColor),
            decorationBox = { inner ->
                PillDecoration(
                    value.text, inner, enabled, isError, visualTransformation, source, placeholder, leadingIcon,
                    trailingIcon, colors, height,
                )
            },
        )
    }
}

/** [PillTextField] for plain string state. */
@Composable
fun PillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    colors: TextFieldColors = pillTextFieldColors(),
    height: Dp = TextFieldDefaults.MinHeight,
    interactionSource: MutableInteractionSource? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalTextSelectionColors provides colors.textSelectionColors) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.defaultMinSize(minWidth = TextFieldDefaults.MinWidth, minHeight = height),
            enabled = enabled,
            textStyle = pillTextStyle(colors, enabled, isError, source),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = true,
            visualTransformation = visualTransformation,
            interactionSource = source,
            cursorBrush = SolidColor(if (isError) colors.errorCursorColor else colors.cursorColor),
            decorationBox = { inner ->
                PillDecoration(
                    value, inner, enabled, isError, visualTransformation, source, placeholder, leadingIcon,
                    trailingIcon, colors, height,
                )
            },
        )
    }
}

/** The touch-target size Material gives text field icons; the icon is centred in it. */
private val IconSlot = 48.dp

/** Material's minimum text line height in a text field (its internal MinTextLineHeight). */
private val TextLine = 24.dp

@Composable
private fun pillTextStyle(
    colors: TextFieldColors,
    enabled: Boolean,
    isError: Boolean,
    source: MutableInteractionSource,
): TextStyle {
    val focused by source.collectIsFocusedAsState()
    val color = when {
        !enabled -> colors.disabledTextColor
        isError -> colors.errorTextColor
        focused -> colors.focusedTextColor
        else -> colors.unfocusedTextColor
    }
    return LocalTextStyle.current.merge(TextStyle(color = color))
}

@Composable
private fun PillDecoration(
    text: String,
    innerTextField: @Composable () -> Unit,
    enabled: Boolean,
    isError: Boolean,
    visualTransformation: VisualTransformation,
    source: MutableInteractionSource,
    placeholder: (@Composable () -> Unit)?,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    colors: TextFieldColors,
    height: Dp,
) {
    val padding = PillDefaults.Padding
    val vertical = ((height - TextLine) / 2).coerceAtLeast(0.dp)
    TextFieldDefaults.DecorationBox(
        value = text,
        innerTextField = innerTextField,
        enabled = enabled,
        singleLine = true,
        visualTransformation = visualTransformation,
        isError = isError,
        interactionSource = source,
        placeholder = placeholder,
        leadingIcon = leadingIcon?.let { { IconSlot(height, PillSide.Start, it) } },
        trailingIcon = trailingIcon?.let { { IconSlot(height, PillSide.End, it) } },
        shape = CircleShape,
        colors = colors,
        // Material places the text this far from an end without an icon; after an icon it subtracts the slot's slack.
        contentPadding = TextFieldDefaults.contentPaddingWithoutLabel(
            start = if (leadingIcon == null) PillDefaults.textInset(height, padding) else padding,
            end = if (trailingIcon == null) PillDefaults.textInset(height, padding) else padding,
            top = vertical,
            bottom = vertical,
        ),
    )
}

/** Material puts an icon slot flush with the field's edge; this moves it to be concentric with the round end. */
@Composable
private fun IconSlot(height: Dp, side: PillSide, icon: @Composable () -> Unit) = Box(
    Modifier.pillEdgeIcon(height, side).sizeIn(minWidth = IconSlot, minHeight = IconSlot),
    contentAlignment = Alignment.Center,
) { icon() }
