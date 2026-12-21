package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import xyz.sevive.arcaeaoffline.R
import xyz.sevive.arcaeaoffline.ui.components.TextItem
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageThemeConfig
import xyz.sevive.arcaeaoffline.ui.components.dialogs.DialogConfirmButton
import xyz.sevive.arcaeaoffline.ui.components.dialogs.DialogConfirmButtonDefaults
import xyz.sevive.arcaeaoffline.ui.components.dialogs.DialogDismissTextButton
import xyz.sevive.arcaeaoffline.ui.theme.spacing

private val EditorDialogMaxWidth = 480.dp

private const val EDITOR_DIALOG_WIDTH_FRACTION = 0.92f

private val EditorDialogCorner = 28.dp

private val EditorDialogElevation = 6.dp

private const val EDITOR_CONTENT_MAX_HEIGHT_FRACTION = 0.85f

private const val EDITOR_PAGE_TRANSITION_DURATION_MILLIS = 220

private enum class EditorPage(
    @StringRes val titleRes: Int,
    val isRoot: Boolean,
) {
    HOME(R.string.database_best_image_theme_editor_title, isRoot = true),
    PRESETS(
        R.string.database_best_image_theme_presets_label,
        isRoot = false,
    ),
    VARIANTS(
        R.string.database_best_image_theme_variant_label,
        isRoot = false,
    ),
    CUSTOM_COLOR(R.string.database_best_image_theme_custom_color, isRoot = false),
}

@Composable
internal fun BestImageThemeEntryRow(
    config: BestImageThemeConfig,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val modeRes =
        if (config.isDark) {
            R.string.database_best_image_theme_dark
        } else {
            R.string.database_best_image_theme_light
        }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(MaterialTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
        ) {
            Icon(Icons.Outlined.Palette, contentDescription = null)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.database_best_image_theme_entry_label),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xs),
                ) {
                    Box(
                        Modifier
                            .size(16.dp)
                            .background(config.seed, CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    )

                    val seed = config.seed.toHexCode()
                    val mode = stringResource(modeRes)
                    val variant = config.variant.label()
                    val specVersion = config.specVersion.label()

                    Text(
                        text = "$seed / $mode / $variant ($specVersion)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/**
 * The theme editor dialog.
 *
 * @param onStyleUpdate applies the config and persists it debounced, for continuous edits.
 * @param onStyleCommit applies the config and persists it immediately, for discrete picks.
 */
@Composable
internal fun BestImageThemeEditorDialog(
    config: BestImageThemeConfig,
    onStyleUpdate: (BestImageThemeConfig) -> Unit,
    onStyleCommit: (BestImageThemeConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    var page by rememberSaveable { mutableStateOf(EditorPage.HOME) }

    fun handleBack() {
        if (page.isRoot) onDismiss() else page = EditorPage.HOME
    }

    Dialog(
        onDismissRequest = { handleBack() },
        properties =
            DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
    ) {
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
        ) {
            val cardWidth = minOf(maxWidth * EDITOR_DIALOG_WIDTH_FRACTION, EditorDialogMaxWidth)

            // While the custom color page is open the scrim is inert, so a stray tap cannot
            // leave it.
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { if (page.isRoot) onDismiss() },
            )

            // Swallow taps on the card so they do not reach the scrim.
            Surface(
                shape = RoundedCornerShape(EditorDialogCorner),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = EditorDialogElevation,
                shadowElevation = EditorDialogElevation,
                modifier =
                    Modifier
                        .width(cardWidth)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {},
            ) {
                AnimatedContent(
                    targetState = page,
                    transitionSpec = {
                        val content =
                            fadeIn(tween(EDITOR_PAGE_TRANSITION_DURATION_MILLIS)) togetherWith
                                fadeOut(
                                    tween(EDITOR_PAGE_TRANSITION_DURATION_MILLIS),
                                )
                        content.using(SizeTransform { _, _ -> tween(EDITOR_PAGE_TRANSITION_DURATION_MILLIS) })
                    },
                    label = "editorPage",
                ) { currentPage ->
                    EditorPageContent(
                        page = currentPage,
                        config = config,
                        maxHeight = maxHeight,
                        onStyleUpdate = onStyleUpdate,
                        onStyleCommit = onStyleCommit,
                        onNavigate = { page = it },
                        onDismiss = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorPageContent(
    page: EditorPage,
    config: BestImageThemeConfig,
    maxHeight: Dp,
    onStyleUpdate: (BestImageThemeConfig) -> Unit,
    onStyleCommit: (BestImageThemeConfig) -> Unit,
    onNavigate: (EditorPage) -> Unit,
    onDismiss: () -> Unit,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.xs, vertical = MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { if (page.isRoot) onDismiss() else onNavigate(EditorPage.HOME) },
            ) {
                Icon(
                    if (page.isRoot) Icons.Default.Close else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                )
            }

            Text(
                stringResource(page.titleRes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        when (page) {
            EditorPage.HOME -> {
                EditorHomePage(
                    config = config,
                    onStyleUpdate = onStyleUpdate,
                    onStyleCommit = onStyleCommit,
                    onNavigate = onNavigate,
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight * EDITOR_CONTENT_MAX_HEIGHT_FRACTION)
                        .verticalScroll(rememberScrollState()),
                )
            }

            EditorPage.PRESETS -> {
                BestImageColorPresetsContent(
                    selectedColor = config.seed,
                    onSelect = { onStyleCommit(config.copy(seed = it)) },
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight * EDITOR_CONTENT_MAX_HEIGHT_FRACTION)
                        .verticalScroll(rememberScrollState()),
                )
            }

            EditorPage.VARIANTS -> {
                BestImageColorVariantContent(
                    config = config,
                    onStyleCommit = onStyleCommit,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxHeight * EDITOR_CONTENT_MAX_HEIGHT_FRACTION),
                )
            }

            EditorPage.CUSTOM_COLOR -> {
                BestImageColorPickerContent(
                    initialColor = config.seed,
                    onColorChanged = { onStyleUpdate(config.copy(seed = it)) },
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight * EDITOR_CONTENT_MAX_HEIGHT_FRACTION)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MaterialTheme.spacing.pagePadding)
                        .padding(bottom = MaterialTheme.spacing.pagePadding),
                )
            }
        }
    }
}

@Composable
private fun EditorHomePage(
    config: BestImageThemeConfig,
    onStyleUpdate: (BestImageThemeConfig) -> Unit,
    onStyleCommit: (BestImageThemeConfig) -> Unit,
    onNavigate: (EditorPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetConfirmDialog by rememberSaveable { mutableStateOf(false) }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            icon = {
                Icon(
                    Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = {
                Text(
                    stringResource(R.string.database_best_image_theme_reset_dialog_title),
                    color = MaterialTheme.colorScheme.error,
                )
            },
            text = { Text(stringResource(R.string.database_best_image_theme_reset_dialog_message)) },
            confirmButton = {
                DialogConfirmButton(
                    onClick = {
                        onStyleCommit(BestImageThemeConfig.DEFAULT)
                        showResetConfirmDialog = false
                    },
                    colors = DialogConfirmButtonDefaults.dangerColors,
                )
            },
            dismissButton = {
                DialogDismissTextButton(onClick = { showResetConfirmDialog = false })
            },
        )
    }

    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.pagePadding)
                .padding(bottom = MaterialTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
        ) {
            BestImageHexColorField(
                color = config.seed,
                onColorChange = { onStyleUpdate(config.copy(seed = it)) },
                Modifier.weight(1f),
            )

            IconButton(
                onClick = { onNavigate(EditorPage.CUSTOM_COLOR) },
                Modifier.padding(top = 8.dp),
            ) {
                Icon(Icons.Default.Palette, contentDescription = null)
            }
        }

        TextItem(
            title = stringResource(R.string.database_best_image_theme_presets_label),
            leadingIcon = Icons.Default.FormatColorFill,
            leadingIconTint = MaterialTheme.colorScheme.primary,
            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            onClick = { onNavigate(EditorPage.PRESETS) },
        )

        TextItem(
            title = stringResource(R.string.database_best_image_theme_variant_label),
            content = "${config.variant.label()} (${config.specVersion.label()})",
            leadingIcon = Icons.Default.FormatPaint,
            leadingIconTint = MaterialTheme.colorScheme.primary,
            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            onClick = { onNavigate(EditorPage.VARIANTS) },
        )

        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = MaterialTheme.spacing.pagePadding,
                    vertical = MaterialTheme.spacing.lg,
                ),
        ) {
            SegmentedButton(
                selected = !config.isDark,
                onClick = { onStyleCommit(config.copy(isDark = false)) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) {
                Text(stringResource(R.string.database_best_image_theme_light))
            }
            SegmentedButton(
                selected = config.isDark,
                onClick = { onStyleCommit(config.copy(isDark = true)) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) {
                Text(stringResource(R.string.database_best_image_theme_dark))
            }
        }

        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.error,
        ) {
            TextItem(
                title = stringResource(R.string.database_best_image_theme_reset),
                leadingIcon = Icons.Default.RestartAlt,
                leadingIconTint = MaterialTheme.colorScheme.error,
                onClick = { showResetConfirmDialog = true },
            )
        }
    }
}
