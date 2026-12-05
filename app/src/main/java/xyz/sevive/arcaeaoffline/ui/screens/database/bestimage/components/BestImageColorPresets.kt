package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaRatingClassDisplay
import xyz.sevive.arcaeaoffline.ui.components.RadioItem
import xyz.sevive.arcaeaoffline.ui.theme.ratingClassColor

private data class ColorPreset(
    val color: Color,
    val label: String,
)

private val StaticColors =
    listOf(
        ColorPreset(Color(0xFF61526D), "Purple"),
        ColorPreset(Color(0xFF27A6E5), "Blue"),
        ColorPreset(Color(0xFF616616), "616"),
        ColorPreset(Color(0xFF9E9E9E), "Gray"),
        ColorPreset(Color(0xFF4FBAAF), "Saya (ALTER EGO)"),
        ColorPreset(Color(0xFF7D7FB4), "Insight (Arghena)"),
        ColorPreset(Color(0xFF47BEF8), "Nai"),
        ColorPreset(Color(0xFF232445), "Tairitsu"),
        ColorPreset(Color(0xFF1A648A), "Tempestissimo"),
    )

@Composable
private fun colorPresets(): List<ColorPreset> {
    val appPrimary = ColorPreset(MaterialTheme.colorScheme.primary, "App")
    val ratingColors =
        ArcaeaRatingClassDisplay.entries.map {
            ColorPreset(ratingClassColor(it), it.toDisplayString())
        }

    return listOf(appPrimary) + StaticColors + ratingColors
}

@Composable
internal fun BestImageColorPresetsContent(
    selectedColor: Color,
    onSelect: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        colorPresets().forEach {
            RadioItem(
                selected = selectedColor == it.color,
                onSelect = { onSelect(it.color) },
                title = it.label,
                description = it.color.toHexCode(),
                trailingSlot = {
                    Box(
                        Modifier
                            .size(24.dp)
                            .background(it.color, CircleShape),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
