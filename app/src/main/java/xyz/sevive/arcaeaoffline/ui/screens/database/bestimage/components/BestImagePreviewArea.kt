package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import xyz.sevive.arcaeaoffline.R
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageSkeleton
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageThemeConfig
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.DatabaseBestImageViewModel
import xyz.sevive.arcaeaoffline.ui.theme.spacing
import kotlin.math.min
import kotlin.math.roundToInt

private const val LOADING_ITEM_COUNT = 50

/**
 * The preview slot. It fills the bounds [modifier] gives it and centers its content, scaled down to
 * fit so the whole image stays visible: the captured image while the capture matches the current
 * inputs, and a skeleton colored by the current [style] while there is no capture or the inputs
 * changed under it. The slot thus never holds an outdated image and never changes size late.
 *
 * @param stale Whether no capture exists or it no longer matches the current inputs.
 * @param busy Whether a capture, encoding or export is running; shown as a progress bar on top.
 * @param capturing Whether a capture is starting or running and will freeze the main thread; an
 *   opaque overlay with the rendering notice covers the content while it lasts.
 */
@Composable
internal fun BestImagePreviewArea(
    style: BestImageThemeConfig,
    data: DatabaseBestImageViewModel.RendererData?,
    ready: DatabaseBestImageViewModel.ReadyRender?,
    isLoading: Boolean,
    stale: Boolean,
    busy: Boolean,
    capturing: Boolean,
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemCount = data?.playResultsCalculated?.size ?: 0

    Box(modifier, contentAlignment = Alignment.Center) {
        when {
            data == null && isLoading -> {
                BestImageSkeleton(style, LOADING_ITEM_COUNT)
            }

            itemCount == 0 -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.database_best_image_empty))
                }
            }

            stale -> {
                BestImageSkeleton(style, itemCount)
            }

            else -> {
                val image = checkNotNull(ready).image
                Image(
                    bitmap = image,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier =
                        Modifier
                            .fitImage(image)
                            .clickable(onClick = onOpenPreview),
                )
            }
        }

        if (busy) {
            LinearProgressIndicator(
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            )
        }

        if (capturing) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier.padding(horizontal = MaterialTheme.spacing.pagePadding),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        stringResource(R.string.database_best_image_rendering_hint_title),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.database_best_image_rendering_hint_body),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Sizes the content to [image], scaled down to fit the incoming bounds; never scales up. */
private fun Modifier.fitImage(image: ImageBitmap): Modifier =
    layout { measurable, constraints ->
        var scale = 1f
        if (constraints.maxWidth != Constraints.Infinity) scale = min(scale, constraints.maxWidth / image.width.toFloat())
        if (constraints.maxHeight != Constraints.Infinity) scale = min(scale, constraints.maxHeight / image.height.toFloat())
        val width = (image.width * scale).roundToInt()
        val height = (image.height * scale).roundToInt()

        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(width, height) { placeable.place(0, 0) }
    }
