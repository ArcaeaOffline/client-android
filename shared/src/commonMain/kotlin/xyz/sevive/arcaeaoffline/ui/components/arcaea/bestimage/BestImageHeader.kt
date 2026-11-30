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
    playerName: String,
    parts: List<BestImageHeaderPart>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(playerName, style = BestImageHeaderStyles.playerName)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            parts.forEachIndexed { i, it ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        it.label,
                        style = BestImageHeaderStyles.label,
                        color = BestImagePalette.current.textDim,
                    )
                    Text(
                        it.value,
                        style = BestImageHeaderStyles.value.copy(fontFeatureSettings = if (it.isNumeric) "tnum" else null),
                    )
                }

                if (i < parts.size - 1) {
                    VerticalDivider(Modifier.height(36.dp))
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
                playerName = "283375",
                parts =
                    listOf(
                        BestImageHeaderPart(label = "B50", value = "12.345", isNumeric = true),
                        BestImageHeaderPart(label = "Wow", value = "testing", isNumeric = false),
                    ),
                Modifier.padding(8.dp),
            )
        }
    }
}
