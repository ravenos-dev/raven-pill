package dev.ravenos.pill.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.ravenos.pill.PillButton
import dev.ravenos.pill.PillChip
import dev.ravenos.pill.PillContent
import dev.ravenos.pill.PillScope
import dev.ravenos.pill.PillTextField

/**
 * Side by side: plain padding (left) against raven-pill's optical padding (right). "Round-end guides" draws the
 * circle of each round end, so concentric icons and the extra text room are visible.
 */
class SampleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val scheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = scheme) {
                Surface(Modifier.fillMaxSize()) { Showcase() }
            }
        }
    }
}

@Composable
private fun Showcase() {
    var guides by rememberSaveable { mutableStateOf(true) }
    Column(
        Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Pill padding", style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Round-end guides", Modifier.weight(1f))
            Switch(guides, { guides = it })
        }
        Row(Modifier.fillMaxWidth()) {
            Text("Plain padding", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Text("Optical padding", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
        }
        Compare(32.dp, guides) { Text("Services") }
        Compare(32.dp, guides) { SampleIcon(Icons.Filled.Check); Text("Approve") }
        Compare(40.dp, guides) { Text("Next"); SampleIcon(Icons.AutoMirrored.Filled.ArrowForward) }
        Compare(40.dp, guides) { SampleIcon(Icons.Filled.Add); Text("Add"); SampleIcon(Icons.Filled.Check) }
        Compare(40.dp, guides) { SampleIcon(Icons.Filled.Add) }

        Spacer(Modifier.height(8.dp))
        Text("Material 3 and the wrappers", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {}, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                Icon(Icons.Filled.Check, null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(8.dp))
                Text("Review")
            }
            PillButton(onClick = {}) {
                Icon(Icons.Filled.Check, null, Modifier.size(ButtonDefaults.IconSize).pillIcon())
                Text("Review")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AssistChip(
                onClick = {},
                label = { Text("Tailnet") },
                leadingIcon = { Icon(Icons.Filled.Check, null, Modifier.size(AssistChipDefaults.IconSize)) },
                shape = CircleShape,
            )
            PillChip(
                onClick = {},
                label = { Text("Tailnet") },
                leadingIcon = { Icon(Icons.Filled.Check, null, Modifier.size(AssistChipDefaults.IconSize)) },
            )
        }
        var query by rememberSaveable { mutableStateOf("") }
        PillTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search apps") },
            leadingIcon = { Icon(Icons.Filled.Search, null, Modifier.size(20.dp)) },
        )
        var ask by rememberSaveable { mutableStateOf("") }
        PillTextField(
            value = ask,
            onValueChange = { ask = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ask Raven") },
            trailingIcon = {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", Modifier.padding(10.dp))
                }
            },
        )
    }
}

@Composable
private fun PillScope.SampleIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) =
    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp).pillIcon())

/** One case twice: a Row with plain 16 dp padding, then PillContent with the same 16 dp. */
@Composable
private fun Compare(height: Dp, guides: Boolean, content: @Composable PillScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            SamplePill(guides) {
                Row(
                    Modifier.height(height).padding(PaddingValues(horizontal = 16.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) { PlainScope.content() }
            }
        }
        Column(Modifier.weight(1f)) {
            SamplePill(guides) { PillContent(height = height, padding = 16.dp, content = content) }
        }
    }
}

/** The plain side ignores the part marks. */
private object PlainScope : PillScope {
    override fun Modifier.pillIcon(): Modifier = this

    override fun Modifier.pillFill(): Modifier = this
}

@Composable
private fun SamplePill(guides: Boolean, content: @Composable () -> Unit) {
    val guide = MaterialTheme.colorScheme.error
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.drawWithContent {
            drawContent()
            if (guides) {
                val r = size.height / 2f
                val stroke = Stroke(width = 1.dp.toPx())
                drawCircle(guide.copy(alpha = 0.7f), r - stroke.width / 2f, Offset(r, r), style = stroke)
                drawCircle(guide.copy(alpha = 0.7f), r - stroke.width / 2f, Offset(size.width - r, r), style = stroke)
            }
        },
    ) { content() }
}
