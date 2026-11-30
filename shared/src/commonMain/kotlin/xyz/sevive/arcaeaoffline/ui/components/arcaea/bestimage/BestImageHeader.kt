package xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

internal data class BestImageHeaderPart(
    val label: String,
    val value: String,
    val isNumeric: Boolean,
)

@Composable
internal fun BestImageHeader(
    parts: List<BestImageHeaderPart>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        parts.forEach {
            Row(verticalAlignment = Alignment.Top) {
                VerticalDivider(Modifier.height(24.dp).padding(end = 8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(it.label, style = BestImageResultCardStyles.artist)
                    Text(it.value, style = BestImageResultCardStyles.title.copy(fontFeatureSettings = if (it.isNumeric) "tnum" else null))
                }
            }
        }
    }
}

@Preview(name = "Light", group = "BestImage")
@Composable
private fun BestImageHeaderPreview() {
    BestImageTheme(BestImageThemeConfig(isDark = false)) {
        Surface {
            BestImageHeader(
                listOf(
                    BestImageHeaderPart(label = "Player", value = "283375", isNumeric = false),
                    BestImageHeaderPart(label = "B50", value = "12.345", isNumeric = true),
                    BestImageHeaderPart(label = "Wow", value = "testing", isNumeric = false),
                ),
                Modifier.padding(8.dp),
            )
        }
    }
}
