package dev.ravenos.pill

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the composables and measures them: icons concentric with the round ends, text insets equal to the formula.
 * At xxhdpi one pixel is a third of a dp, so layout rounding stays within [TOLERANCE].
 */
@RunWith(RobolectricTestRunner::class)
// Native graphics measure text for real; the legacy mode gives text almost no width.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [29], qualifiers = "w400dp-h800dp-xxhdpi")
class PillRenderTest {
    @get:Rule val rule = createComposeRule()

    private fun bounds(tag: String): DpRect = rule.onNodeWithTagUnmerged(tag).getBoundsInRoot()

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onNodeWithTagUnmerged(tag: String) =
        onNode(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true)

    private fun near(expected: Dp, actual: Dp, what: String) =
        assertEquals(what, expected.value, actual.value, TOLERANCE)

    private fun show(rtl: Boolean = false, content: @Composable () -> Unit) = rule.setContent {
        MaterialTheme {
            // The touch-target padding is Material's business; measure the visible pill.
            CompositionLocalProvider(
                LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) { Box { content() } }
        }
    }

    @Composable
    private fun PillScope.TestIcon(tag: String) =
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp).testTag(tag).pillIcon())

    /** A bare PillContent in a pill-shaped Surface of the given height. */
    @Composable
    private fun Pill(height: Dp, padding: Dp = 16.dp, content: @Composable PillScope.() -> Unit) =
        Surface(shape = CircleShape, modifier = Modifier.testTag("pill")) {
            PillContent(height = height, padding = padding, content = content)
        }

    private fun assertTextEnds(height: Dp, padding: Dp, start: Boolean, end: Boolean) {
        val pill = bounds("pill")
        val text = bounds("text")
        near(height, pill.height, "pill height")
        val inset = PillDefaults.textInset(height, padding)
        if (start) near(inset, text.left - pill.left, "text start inset")
        if (end) near(inset, pill.right - text.right, "text end inset")
    }

    private fun assertConcentric(iconTag: String, start: Boolean) {
        val pill = bounds("pill")
        val icon = bounds(iconTag)
        val above = icon.top - pill.top
        val below = pill.bottom - icon.bottom
        val edge = if (start) icon.left - pill.left else pill.right - icon.right
        near(above, below, "$iconTag: above vs below")
        near(above, edge, "$iconTag: edge vs above")
        near(PillDefaults.iconInset(pill.height, icon.height), edge, "$iconTag: edge inset")
    }

    @Test
    fun textOnly_bothEndsGetTheCompensation() {
        show { Pill(32.dp) { Text("Label", Modifier.testTag("text")) } }
        assertTextEnds(32.dp, 16.dp, start = true, end = true)
        // 16 dp of padding plus 16 * (1 - pi/4) = 19.43 dp.
        near(19.43.dp, bounds("text").left - bounds("pill").left, "reel example")
    }

    @Test
    fun startIcon_isConcentric_andTextEndCompensated() {
        show { Pill(32.dp) { TestIcon("icon"); Text("Label", Modifier.testTag("text")) } }
        assertConcentric("icon", start = true)
        assertTextEnds(32.dp, 16.dp, start = false, end = true)
    }

    @Test
    fun endIcon_isConcentric_andTextStartCompensated() {
        show { Pill(40.dp) { Text("Label", Modifier.testTag("text")); TestIcon("icon") } }
        assertConcentric("icon", start = false)
        assertTextEnds(40.dp, 16.dp, start = true, end = false)
    }

    @Test
    fun iconsAtBothEnds_areConcentric() {
        show { Pill(40.dp) { TestIcon("a"); Text("Label", Modifier.testTag("text")); TestIcon("b") } }
        assertConcentric("a", start = true)
        assertConcentric("b", start = false)
    }

    @Test
    fun iconOnly_isACircleWithTheIconCentred() {
        show { Pill(40.dp) { TestIcon("icon") } }
        val pill = bounds("pill")
        near(pill.height, pill.width, "circle")
        assertConcentric("icon", start = true)
        assertConcentric("icon", start = false)
    }

    @Test
    fun insetsFollowHeightAndPadding() {
        show { Pill(56.dp, padding = 24.dp) { Text("Label", Modifier.testTag("text")) } }
        assertTextEnds(56.dp, 24.dp, start = true, end = true)
    }

    @Test
    fun rightToLeft_mirrorsTheEnds() {
        show(rtl = true) { Pill(40.dp) { TestIcon("icon"); Text("Label", Modifier.testTag("text")) } }
        val pill = bounds("pill")
        val icon = bounds("icon")
        near(PillDefaults.iconInset(40.dp, 18.dp), pill.right - icon.right, "icon at the right edge")
        near(PillDefaults.textInset(40.dp, 16.dp), bounds("text").left - pill.left, "text at the left edge")
    }

    @Test
    fun pillButton_textAndIcon_onMaterialButton() {
        show {
            PillButton(onClick = {}, modifier = Modifier.testTag("pill")) {
                Icon(Icons.Filled.Check, null, Modifier.size(ButtonDefaults.IconSize).testTag("icon").pillIcon())
                Text("Approve", Modifier.testTag("text"))
            }
        }
        near(ButtonDefaults.MinHeight, bounds("pill").height, "button height")
        assertConcentric("icon", start = true)
        // Material's own button padding (24 dp) plus 20 * (1 - pi/4).
        val padding = ButtonDefaults.ContentPadding.calculateStartPadding(LayoutDirection.Ltr)
        near(24.dp, padding, "Material button padding")
        assertTextEnds(ButtonDefaults.MinHeight, padding, start = false, end = true)
    }

    @Test
    fun pillButton_shortLabelKeepsMaterialMinWidth_iconOnlyIsACircle() {
        show {
            androidx.compose.foundation.layout.Column {
                PillButton(onClick = {}, modifier = Modifier.testTag("ok")) { Text("OK") }
                PillButton(onClick = {}, modifier = Modifier.testTag("pill")) {
                    Icon(Icons.Filled.Add, null, Modifier.size(ButtonDefaults.IconSize).testTag("icon").pillIcon())
                }
            }
        }
        assert(bounds("ok").width >= ButtonDefaults.MinWidth - 0.01.dp) { "min width ${bounds("ok").width}" }
        near(ButtonDefaults.MinHeight, bounds("pill").width, "icon-only button is a circle")
        assertConcentric("icon", start = true)
    }

    @Test
    fun pillTextButton_usesTextButtonPadding() {
        show { PillTextButton(onClick = {}, modifier = Modifier.testTag("pill")) { Text("Keep running", Modifier.testTag("text")) } }
        assertTextEnds(ButtonDefaults.MinHeight, 12.dp, start = true, end = true)
    }

    @Test
    fun pillChip_onMaterialAssistChip() {
        show {
            PillChip(
                onClick = {},
                label = { Text("Services", Modifier.testTag("text")) },
                leadingIcon = { Icon(Icons.Filled.Check, null, Modifier.size(AssistChipDefaults.IconSize).testTag("icon")) },
                modifier = Modifier.testTag("pill"),
            )
        }
        near(AssistChipDefaults.Height, bounds("pill").height, "chip height")
        assertConcentric("icon", start = true)
        assertTextEnds(AssistChipDefaults.Height, 16.dp, start = false, end = true)
    }

    @Test
    fun pillChip_textOnly() {
        show { PillChip(onClick = {}, label = { Text("Services", Modifier.testTag("text")) }, modifier = Modifier.testTag("pill")) }
        assertTextEnds(AssistChipDefaults.Height, 16.dp, start = true, end = true)
    }

    @Test
    fun pillTextField_trailingButtonConcentric_placeholderCompensated() {
        show {
            PillTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.size(320.dp, 56.dp).testTag("pill"),
                placeholder = { Text("Ask Raven", Modifier.testTag("text")) },
                // A 48 dp touch target around a 40 dp visible button, like the launcher's send button.
                trailingIcon = {
                    Box(Modifier.size(48.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Box(Modifier.size(40.dp).testTag("send"))
                    }
                },
            )
        }
        assertConcentric("send", start = false)
        near(8.dp, bounds("pill").right - bounds("send").right, "40 dp button in a 56 dp pill")
        assertTextEnds(56.dp, 16.dp, start = true, end = false)
    }

    @Test
    fun pillTextField_leadingIconConcentric_textEndCompensated() {
        show {
            PillTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.size(320.dp, 56.dp).testTag("pill"),
                placeholder = { Text("Search apps", Modifier.testTag("text")) },
                leadingIcon = { Icon(Icons.Filled.Add, null, Modifier.size(20.dp).testTag("icon")) },
            )
        }
        assertConcentric("icon", start = true)
    }

    @Test
    fun zeroWidthChild_takesNoGapAndIsNoEnd() {
        // A conditionally empty icon slot at the start must leave the pill exactly as text-only.
        show {
            Pill(32.dp) {
                Box(Modifier.pillIcon())
                Text("Label", Modifier.testTag("text"))
                Box(Modifier)
            }
        }
        assertTextEnds(32.dp, 16.dp, start = true, end = true)
    }

    @Test
    fun pillTextField_passesVisualTransformationAndError() {
        show {
            PillTextField(
                value = "hunter2",
                onValueChange = {},
                modifier = Modifier.size(320.dp, 56.dp).testTag("pill"),
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                isError = true,
            )
        }
        rule.onNodeWithTagUnmerged("pill")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
        rule.onNodeWithTagUnmerged("pill").assert(
            SemanticsMatcher("text is masked") { node ->
                node.config.getOrNull(SemanticsProperties.EditableText)?.text?.contains("hunter2") == false
            }
        )
    }

    private companion object {
        /** Half a dp: layout snaps to whole pixels (a third of a dp at xxhdpi) at each edge. */
        const val TOLERANCE = 0.5f
    }
}
