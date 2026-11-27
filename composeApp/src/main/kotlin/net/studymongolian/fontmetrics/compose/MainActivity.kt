package net.studymongolian.fontmetrics.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            ) {
                FontMetricsScreen()
            }
        }
    }
}

private data class DemoFont(@param:StringRes val label: Int, val family: FontFamily)

private val demoFonts = listOf(
    DemoFont(R.string.font_default, FontFamily.Default),
    DemoFont(R.string.font_noto_sans, FontFamily(Font(R.font.noto_sans))),
    DemoFont(R.string.font_noto_serif, FontFamily(Font(R.font.noto_serif))),
    DemoFont(R.string.font_noto_mono, FontFamily(Font(R.font.noto_sans_mono)))
)

@Composable
private fun FontMetricsScreen() {
    var sample by rememberSaveable { mutableStateOf("Hgj Áé\nBaseline") }
    var fontIndex by rememberSaveable { mutableIntStateOf(0) }
    val fontSize = rememberSliderState(value = 36f, trackRange = 12f..60f)
    val lineHeight = rememberSliderState(value = 1.5f, trackRange = 1f..2.5f)
    var customHeight by rememberSaveable { mutableStateOf(true) }
    var includePadding by rememberSaveable { mutableStateOf(false) }
    var trim by rememberSaveable { mutableStateOf(false) }

    val trimEnabled = customHeight && !includePadding
    val style = TextStyle(
        fontFamily = demoFonts[fontIndex].family,
        fontSize = fontSize.value.roundToInt().sp,
        lineHeight = if (customHeight) lineHeight.value.em else TextUnit.Unspecified,
        platformStyle = PlatformTextStyle(includeFontPadding = includePadding),
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = if (trimEnabled && trim) LineHeightStyle.Trim.Both else LineHeightStyle.Trim.None
        )
    )

    Scaffold { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .consumeWindowInsets(insets)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                stringResource(R.string.heading),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            MetricsPreview(sample, style)

            OutlinedTextField(
                value = sample,
                onValueChange = { sample = clampSample(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.sample)) },
                maxLines = 3
            )
            FontPicker(fontIndex) { fontIndex = it }

            val sizeLabel = stringResource(R.string.font_size)
            Text(stringResource(R.string.font_size_value, sizeLabel, fontSize.value.roundToInt()))
            Slider(
                state = fontSize,
                onValueChange = { fontSize.value = it },
                modifier = Modifier.semantics { contentDescription = sizeLabel }
            )

            SettingSwitch(R.string.line_height_custom, customHeight) { customHeight = it }
            if (customHeight) {
                val lineLabel = stringResource(R.string.line_height)
                Text(stringResource(R.string.line_height_value, lineLabel, lineHeight.value))
                Slider(
                    state = lineHeight,
                    onValueChange = { lineHeight.value = it },
                    modifier = Modifier.semantics { contentDescription = lineLabel }
                )
            }
            SettingSwitch(R.string.include_padding, includePadding) { includePadding = it }
            SettingSwitch(R.string.trim, trimEnabled && trim, enabled = trimEnabled) { trim = it }
            if (!trimEnabled) {
                Text(
                    stringResource(R.string.trim_disabled),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                stringResource(R.string.measurement_note),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun FontPicker(selection: Int, onSelected: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(
                stringResource(
                    R.string.font_picker,
                    stringResource(R.string.font),
                    stringResource(demoFonts[selection].label)
                )
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            demoFonts.forEachIndexed { index, font ->
                DropdownMenuItem(
                    text = { Text(stringResource(font.label)) },
                    onClick = {
                        onSelected(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    @StringRes label: Int,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

private fun clampSample(value: String): String {
    if (value.length <= MAX_SAMPLE_LENGTH) return value
    val cutsSurrogatePair = value[MAX_SAMPLE_LENGTH - 1].isHighSurrogate() &&
        value[MAX_SAMPLE_LENGTH].isLowSurrogate()
    return value.take(if (cutsSurrogatePair) MAX_SAMPLE_LENGTH - 1 else MAX_SAMPLE_LENGTH)
}

private const val MAX_SAMPLE_LENGTH = 256
