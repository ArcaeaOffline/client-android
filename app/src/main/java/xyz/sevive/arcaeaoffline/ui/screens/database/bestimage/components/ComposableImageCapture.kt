package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View.MeasureSpec
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.graphics.createBitmap
import co.touchlab.kermit.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.time.measureTime

private const val LOG_TAG = "ComposableImageCapture"

/**
 * Renders [content] into an [ImageBitmap] at [scale] times the default density, with font scale
 * forced to 1 so the output is layout-stable across user font settings.
 *
 * The content composes into a [ComposeView] attached to the activity's decor view. Composition,
 * the two measure passes, layout, and drawing all run synchronously on the main thread inside a
 * single dispatch: the frame that would present the view never runs, so the content is never
 * visible and never intercepts input.
 *
 * Rasterization is software (`View.draw` into a [Bitmap]); a GPU graphics-layer pipeline was
 * measured slower end-to-end here, because the PNG encoder needs CPU pixels and the GPU→CPU
 * readback costs more than the software rasterization it replaces.
 *
 * The width comes from the content itself: measured once with unconstrained width (fixed-track
 * grids report their natural track width), then re-measured at exactly that width so
 * fillMaxWidth children expand to the grid. Height always follows the content.
 *
 * @param scale Density multiplier, 1 for the logical dp size of the content.
 */
suspend fun renderComposableToImageBitmap(
    activity: ComponentActivity,
    scale: Float,
    content: @Composable () -> Unit,
): ImageBitmap =
    withContext(Dispatchers.Main.immediate) {
        val decorView = activity.window.decorView as ViewGroup
        val composeView = ComposeView(activity)
        var captured: ImageBitmap? = null

        decorView.addView(composeView)
        try {
            val composeDuration =
                measureTime {
                    composeView.setContent {
                        CompositionLocalProvider(LocalDensity provides Density(scale, fontScale = 1f)) {
                            content()
                        }
                    }
                }

            var width = 0
            var height = 0
            val measureDuration =
                measureTime {
                    composeView.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED)
                    width = composeView.measuredWidth

                    composeView.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.UNSPECIFIED)
                    height = composeView.measuredHeight
                }

            val layoutDuration = measureTime { composeView.layout(0, 0, width, height) }

            val drawDuration =
                measureTime {
                    val bitmap = createBitmap(width, height)
                    composeView.draw(Canvas(bitmap))

                    captured = bitmap.asImageBitmap()
                }

            val image =
                captured ?: error("The composable capture produced no bitmap")
            Logger.withTag(LOG_TAG).d {
                "Captured composable at ${image.width}x${image.height}px (scale $scale): " +
                    "compose $composeDuration, measure $measureDuration, layout $layoutDuration, " +
                    "draw $drawDuration"
            }
            image
        } finally {
            decorView.removeView(composeView)
        }
    }
