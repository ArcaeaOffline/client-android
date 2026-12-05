package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalGridApi
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.GridTrackSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.scheme.Variant
import xyz.sevive.arcaeaoffline.R
import xyz.sevive.arcaeaoffline.ui.components.RadioItem
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImagePalette
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageThemeConfig
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.supportsSpec2025
import xyz.sevive.arcaeaoffline.ui.theme.ArcaeaOfflineTheme
import xyz.sevive.arcaeaoffline.ui.theme.isSystemInDarkTheme
import xyz.sevive.arcaeaoffline.ui.theme.spacing

internal fun Variant.label(): String =
    when (this) {
        Variant.MONOCHROME -> "Monochrome"
        Variant.NEUTRAL -> "Neutral"
        Variant.TONAL_SPOT -> "Tonal Spot"
        Variant.VIBRANT -> "Vibrant"
        Variant.EXPRESSIVE -> "Expressive"
        Variant.FIDELITY -> "Fidelity"
        Variant.CONTENT -> "Content"
        Variant.RAINBOW -> "Rainbow"
        Variant.FRUIT_SALAD -> "Fruit Salad"
    }

internal fun ColorSpec.SpecVersion.label(): String =
    when (this) {
        ColorSpec.SpecVersion.SPEC_2021 -> "2021"
        ColorSpec.SpecVersion.SPEC_2025 -> "2025"
    }

private val PreviewCardSize = DpSize(36.dp, 24.dp)
private val PreviewCardShape = RoundedCornerShape(4.dp)

@Composable
internal fun BestImageColorVariantContent(
    config: BestImageThemeConfig,
    onStyleCommit: (BestImageThemeConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        SpecSelector(
            config = config,
            onStyleCommit = onStyleCommit,
            modifier =
                Modifier.padding(
                    horizontal = MaterialTheme.spacing.pagePadding,
                    vertical = MaterialTheme.spacing.sm,
                ),
        )

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Variant.entries.forEach { variant ->
                VariantItem(config, variant, onStyleCommit)
            }
        }
    }
}

@Composable
private fun SpecSelector(
    config: BestImageThemeConfig,
    onStyleCommit: (BestImageThemeConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    val is2025Supported = config.variant.supportsSpec2025

    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
    ) {
        Text(
            stringResource(R.string.database_best_image_theme_spec_label),
            style = MaterialTheme.typography.labelLarge,
        )

        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !is2025Supported || config.specVersion == ColorSpec.SpecVersion.SPEC_2021,
                onClick = { onStyleCommit(config.copy(specVersion = ColorSpec.SpecVersion.SPEC_2021)) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) {
                Text(ColorSpec.SpecVersion.SPEC_2021.label())
            }
            SegmentedButton(
                selected = config.specVersion == ColorSpec.SpecVersion.SPEC_2025,
                onClick = { onStyleCommit(config.copy(specVersion = ColorSpec.SpecVersion.SPEC_2025)) },
                enabled = is2025Supported,
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) {
                Text(ColorSpec.SpecVersion.SPEC_2025.label())
            }
        }
    }
}

@Composable
private fun VariantItem(
    config: BestImageThemeConfig,
    variant: Variant,
    onStyleCommit: (BestImageThemeConfig) -> Unit,
) {
    val specVersion = if (variant.supportsSpec2025) config.specVersion else ColorSpec.SpecVersion.SPEC_2021
    val palette =
        remember(config.seed, config.isDark, specVersion, variant) {
            BestImagePalette.of(config.copy(variant = variant, specVersion = specVersion))
        }

    RadioItem(
        selected = config.variant == variant,
        onSelect = {
            onStyleCommit(config.copy(variant = variant, specVersion = specVersion))
        },
        title = variant.label(),
        description = if (variant.supportsSpec2025) "2021 / 2025" else "2021",
        trailingSlot = {
            ColorVariantPreview(palette = palette)
        },
    )
}

@Composable
private fun ColorVariantPreview(
    palette: BestImagePalette,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(PreviewCardSize * 2)
            .background(palette.background, PreviewCardShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, PreviewCardShape),
    ) {
        Card(
            Modifier
                .size(PreviewCardSize)
                .align(Alignment.Center),
            shape = PreviewCardShape,
            border = BorderStroke(1.dp, palette.cardOutline),
            colors =
                CardDefaults.cardColors(
                    containerColor = palette.cardBackground,
                ),
        ) {
            Box(Modifier.fillMaxHeight()) {
                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Box(
                        Modifier
                            .size(24.dp, 4.dp)
                            .background(palette.text),
                    )
                    Box(
                        Modifier
                            .size(16.dp, 3.dp)
                            .background(palette.textDim),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGridApi::class)
@Preview
@Composable
private fun ColorVariantPreviewPreview() {
    val palettes =
        Variant.entries
            .flatMap {
                buildList {
                    add(it to ColorSpec.SpecVersion.SPEC_2021)
                    if (it.supportsSpec2025) {
                        add(it to ColorSpec.SpecVersion.SPEC_2025)
                    }
                }
            }.map {
                BestImagePalette.of(
                    BestImageThemeConfig(
                        isDark = isSystemInDarkTheme(),
                        seed = Color(0xFF27A6E5),
                        variant = it.first,
                        specVersion = it.second,
                    ),
                )
            }

    ArcaeaOfflineTheme {
        Surface {
            Grid(
                {
                    repeat(4) {
                        column(GridTrackSize.MaxContent)
                    }

                    rowGap(8.dp)
                    columnGap(8.dp)
                },
            ) {
                palettes.forEach {
                    ColorVariantPreview(palette = it)
                }
            }
        }
    }
}
