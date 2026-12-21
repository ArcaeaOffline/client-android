package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import org.koin.compose.viewmodel.koinViewModel
import xyz.sevive.arcaeaoffline.R
import xyz.sevive.arcaeaoffline.helpers.context.findActivity
import xyz.sevive.arcaeaoffline.permissions.storage.SaveImageToGallery
import xyz.sevive.arcaeaoffline.ui.SubScreenContainer
import xyz.sevive.arcaeaoffline.ui.common.PermissionRequiredDialog
import xyz.sevive.arcaeaoffline.ui.components.ImagePreviewDialogFullscreen
import xyz.sevive.arcaeaoffline.ui.navigation.DatabaseSubScreen
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components.BestImageBottomActionsBar
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components.BestImagePreviewArea
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components.BestImageThemeEditorDialog
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components.BestImageThemeEntryRow
import xyz.sevive.arcaeaoffline.ui.theme.spacing

@Composable
fun DatabaseBestImageScreen(vm: DatabaseBestImageViewModel = koinViewModel()) {
    val context = LocalContext.current
    val res = LocalResources.current
    val activity = remember(context) { context.findActivity() as? ComponentActivity }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val renderState by vm.renderUiState.collectAsStateWithLifecycle()
    val playerName by vm.playerName.collectAsStateWithLifecycle()
    val style by vm.style.collectAsStateWithLifecycle()
    val preferencesLoaded by vm.preferencesLoaded.collectAsStateWithLifecycle()
    val scale by vm.scale.collectAsStateWithLifecycle()

    // Not saveable: a restored URI would point at a cache file the new ViewModel
    // session already cleared.
    var previewUriString by remember { mutableStateOf<String?>(null) }
    var showSavePermissionDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeEditor by rememberSaveable { mutableStateOf(false) }

    val data = uiState.rendererData
    val ready = renderState.ready
    // A product whose signature no longer matches the current inputs gives way to the skeleton,
    // and saving it is blocked: what gets saved must be what is shown.
    val stale = ready == null || ready.signature != DatabaseBestImageViewModel.RenderSignature(data, playerName, style)
    val canRender =
        preferencesLoaded &&
            data != null &&
            data.playResultsCalculated.isNotEmpty() &&
            !uiState.isLoading &&
            !renderState.isBusy &&
            playerName.isNotBlank()
    val canSave = preferencesLoaded && ready != null && !stale && !renderState.isRendering && !renderState.isSaving

    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(vm, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            vm.events.collect { event ->
                snackbarHostState.showSnackbar(event.asString(res), withDismissAction = true)
            }
        }
    }

    // The capture runs on the main thread and freezes it. Resuming one frame after the
    // recomposition that shows the hint means that frame's draw has been submitted, so the
    // hint is on screen before the freeze begins.
    LaunchedEffect(renderState.hintRequest) {
        val requestId = renderState.hintRequest
        if (requestId != 0) {
            withFrameNanos { }
            vm.onBusyHintDrawn(requestId)
        }
    }

    val onSaveImage = {
        if (activity != null && data != null) {
            if (SaveImageToGallery.checkPermission(context)) {
                vm.save(activity, data, playerName, style)
            } else {
                showSavePermissionDialog = true
            }
        }
    }
    // The permission result arrives in a later composition; save with the inputs current then.
    val currentOnSave by rememberUpdatedState(onSaveImage)
    val requestWriteStoragePermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { if (it) currentOnSave() }

    if (showSavePermissionDialog) {
        PermissionRequiredDialog(
            onDismiss = { showSavePermissionDialog = false },
            onConfirm = {
                requestWriteStoragePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                showSavePermissionDialog = false
            },
            functionName = stringResource(R.string.permission_function_save_image),
            permissions = listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
        )
    }

    val onRender = {
        if (activity != null && data != null) vm.render(activity, data, playerName, style)
    }

    SubScreenContainer(
        title = stringResource(DatabaseSubScreen.BestImage.title),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BestImageBottomActionsBar(
                saveEnabled = canSave,
                // The resolution menu also stays disabled while the persisted value is not loaded yet.
                busy = renderState.isBusy || !preferencesLoaded,
                scale = scale,
                onScaleChange = vm::setScale,
                onSave = onSaveImage,
            )
        },
    ) {
        // No scrolling: the preview takes all the space the options leave, so the effect of an
        // option change stays visible while editing. The options only scroll when the screen is
        // too short for them (landscape, or the keyboard open).
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val optionsMaxHeight = maxHeight * OPTIONS_MAX_HEIGHT_FRACTION

            Column(Modifier.fillMaxSize()) {
                BestImagePreviewArea(
                    style = style,
                    data = data,
                    ready = ready,
                    isLoading = uiState.isLoading,
                    stale = stale,
                    busy = renderState.isBusy,
                    capturing = renderState.isSaving || renderState.isRendering,
                    onOpenPreview = { ready?.previewFile?.let { previewUriString = it.toString() } },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                )

                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = optionsMaxHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MaterialTheme.spacing.pagePadding)
                        .padding(vertical = MaterialTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.lg),
                ) {
                    if (ready != null && !stale) {
                        Text(
                            stringResource(R.string.database_best_image_preview_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Locked only while exporting. The preview encodes off the main thread, and the field must
                    // stay editable during that phase.
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = vm::setPlayerName,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.database_best_image_player_name_label)) },
                        singleLine = true,
                        enabled = preferencesLoaded && !renderState.isSaving,
                    )

                    BestImageThemeEntryRow(
                        config = style,
                        enabled = preferencesLoaded && !renderState.isSaving,
                        onClick = { showThemeEditor = true },
                    )

                    Button(onClick = onRender, enabled = canRender, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(
                                if (ready == null) {
                                    R.string.database_best_image_render
                                } else {
                                    R.string.database_best_image_update_preview
                                },
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showThemeEditor) {
        BestImageThemeEditorDialog(
            config = style,
            onStyleUpdate = vm::updateStyle,
            onStyleCommit = vm::commitStyle,
            onDismiss = { showThemeEditor = false },
        )
    }

    previewUriString?.let { uriString ->
        ImagePreviewDialogFullscreen(
            onDismissRequest = { previewUriString = null },
            uri = uriString.toUri(),
        )
    }
}

/** Share of the available height the options may take at most; the rest stays with the preview. */
private const val OPTIONS_MAX_HEIGHT_FRACTION = 0.6f
