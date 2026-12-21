package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.R

private val HEX_COLOR_REGEX = Regex("^#?([0-9A-Fa-f]{6})$")

internal fun String.toBestImageColor(): Color? {
    val match = HEX_COLOR_REGEX.matchEntire(trim()) ?: return null
    return Color(0xFF000000L or match.groupValues[1].toLong(16))
}

internal fun Color.toHexCode(): String = "#%06X".format(toArgb() and 0xFFFFFF)

@Composable
internal fun BestImageHexColorField(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf(color.toHexCode()) }
    var focused by remember { mutableStateOf(false) }
    val parsed = text.toBestImageColor()
    // Skip while focused only when the text matches the external color, so slider changes
    // still update the field without normalizing in-progress typing.
    LaunchedEffect(color, focused) {
        if (!focused || parsed != color) text = color.toHexCode()
    }

    val isError = text.isNotBlank() && parsed == null
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            it.toBestImageColor()?.let(onColorChange)
        },
        label = { Text(stringResource(R.string.database_best_image_theme_color_hex_label)) },
        trailingIcon = {
            Box(
                Modifier
                    .size(24.dp)
                    .background(color),
            ) {}
        },
        supportingText =
            if (isError) {
                { Text(stringResource(R.string.database_best_image_theme_color_hex_error)) }
            } else {
                null
            },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
        modifier = modifier.onFocusChanged { focused = it.isFocused },
    )
}
