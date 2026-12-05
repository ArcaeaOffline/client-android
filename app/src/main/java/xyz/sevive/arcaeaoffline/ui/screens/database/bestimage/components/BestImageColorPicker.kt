package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.HueSlider
import com.github.skydoves.colorpicker.compose.SaturationSlider
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import xyz.sevive.arcaeaoffline.ui.theme.spacing
import android.graphics.Color as AndroidColor

private const val PICKER_DEBOUNCE_MILLIS = 300L

@Composable
internal fun BestImageColorPickerContent(
    initialColor: Color,
    onColorChanged: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val controller = rememberColorPickerController()
    controller.debounceDuration = PICKER_DEBOUNCE_MILLIS

    LaunchedEffect(controller) {
        controller.getColorFlow().collect {
            if (it.fromUser) onColorChanged(it.color)
        }
    }

    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
    ) {
        HueSlider(
            controller = controller,
            initialColor = initialColor,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(28.dp),
        )
        SaturationSlider(
            controller = controller,
            initialColor = initialColor,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(28.dp),
        )
        BrightnessSlider(
            controller = controller,
            initialColor = initialColor,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(28.dp),
        )

        BestImageHexColorField(
            color = controller.selectedColor.value,
            onColorChange = { color ->
                // selectByColor moves hue and saturation only when a picker canvas (HsvColorPicker) has been composed.
                // Only sliders are composed here, so set each component separately.
                val hsv = FloatArray(3)
                AndroidColor.colorToHSV(color.toArgb(), hsv)
                controller.setHue(hsv[0] / 360f, fromUser = false)
                controller.setSaturation(hsv[1], fromUser = false)
                controller.setBrightness(hsv[2], fromUser = false)
                onColorChanged(color)
            },
            Modifier.fillMaxWidth(),
        )
    }
}
