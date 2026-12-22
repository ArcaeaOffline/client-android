package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import xyz.sevive.arcaeaoffline.R
import xyz.sevive.arcaeaoffline.core.constants.ArcaeaScoringMode
import xyz.sevive.arcaeaoffline.core.database.entities.DifficultyWithSong
import xyz.sevive.arcaeaoffline.core.database.entities.PlayResultCalculated
import xyz.sevive.arcaeaoffline.core.database.repositories.ChartInfoRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.DifficultyWithSongRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.PotentialGroups
import xyz.sevive.arcaeaoffline.core.database.repositories.PotentialRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.PropertyRepository
import xyz.sevive.arcaeaoffline.datastore.BestImagePreferences
import xyz.sevive.arcaeaoffline.datastore.BestImagePreferencesRepository
import xyz.sevive.arcaeaoffline.datastore.toThemeConfig
import xyz.sevive.arcaeaoffline.helpers.formatAsLocalizedDateTime
import xyz.sevive.arcaeaoffline.permissions.storage.SaveImageToGallery
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.ArcaeaBestImageRenderer
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.ArcaeaBestImageRendererState
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageThemeConfig
import xyz.sevive.arcaeaoffline.ui.helpers.UiDisplayChartCacheHolder
import xyz.sevive.arcaeaoffline.ui.helpers.UiEvent
import xyz.sevive.arcaeaoffline.ui.helpers.UiEventChannel
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components.renderComposableToImageBitmap
import java.io.File
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.time.measureTime

class DatabaseBestImageViewModel(
    context: Context,
    propertyRepo: PropertyRepository,
    potentialRepo: PotentialRepository,
    difficultyWithSongRepo: DifficultyWithSongRepository,
    chartInfoRepo: ChartInfoRepository,
    bestImagePreferencesRepository: BestImagePreferencesRepository,
) : ViewModel() {
    /** Everything the renderer needs except the player name, which is an input, and the timestamp. */
    data class RendererData(
        val scoringMode: ArcaeaScoringMode,
        val potentialGroups: PotentialGroups,
        val playResultsCalculated: List<PlayResultCalculated>,
        val difficultyWithSongs: List<DifficultyWithSong>,
    )

    /**
     * Identifies the render inputs a product was produced from. When the current inputs no longer
     * equal a product's signature, the product is outdated and must not be saved.
     */
    data class RenderSignature(
        val rendererData: RendererData?,
        val playerName: String,
        val style: BestImageThemeConfig,
    )

    /**
     * The preview on screen. [previewFile] lands after the PNG encoding finishes and is what the
     * full-screen viewer opens; [generatedAt] is reused for the export so the saved image carries
     * the same footer timestamp as the preview.
     */
    data class ReadyRender(
        val image: ImageBitmap,
        val signature: RenderSignature,
        val generatedAt: Instant,
        val previewFile: Uri? = null,
    )

    data class RenderUiState(
        /** The capture is running; the main thread is frozen for its duration. */
        val isRendering: Boolean = false,
        /** The preview PNG encoding and cache write are running off the main thread. */
        val isEncoding: Boolean = false,
        /** The export is being captured, encoded and written to the gallery. */
        val isSaving: Boolean = false,
        /**
         * ID of the capture request currently waiting for the busy hint to get on screen. The
         * UI keys its confirmation effect on it.
         */
        val hintRequest: Int = 0,
        val ready: ReadyRender? = null,
    ) {
        val isBusy: Boolean get() = isRendering || isEncoding || isSaving
    }

    data class UiState(
        val isLoading: Boolean = false,
        val rendererData: RendererData? = null,
        val render: RenderUiState = RenderUiState(),
    )

    private val appContext = context.applicationContext
    private val logger = Logger.withTag(LOG_TAG)

    private val preferencesRepository = bestImagePreferencesRepository

    private val _playerName = MutableStateFlow("")
    val playerName: StateFlow<String> = _playerName.asStateFlow()

    private var playerNameCommitJob: Job? = null

    fun setPlayerName(name: String) {
        _playerName.value = name
        playerNameCommitJob?.cancel()
        // A blank name is not persisted. The image requires a name, so the last saved one stays in place.
        if (name.isBlank()) return
        playerNameCommitJob =
            viewModelScope.launch {
                delay(PREFERENCES_COMMIT_DELAY)
                preferencesRepository.setPlayerName(name)
            }
    }

    private val _style = MutableStateFlow(BestImageThemeConfig.DEFAULT)
    val style: StateFlow<BestImageThemeConfig> = _style.asStateFlow()

    private var styleCommitJob: Job? = null

    /**
     * Applies [config] and persists it after a short quiet period, so continuous edits such as
     * color drags do not write on every change.
     */
    fun updateStyle(config: BestImageThemeConfig) {
        _style.value = config
        styleCommitJob?.cancel()
        styleCommitJob =
            viewModelScope.launch {
                delay(PREFERENCES_COMMIT_DELAY)
                preferencesRepository.setThemeConfig(config)
            }
    }

    /**
     * Applies [config] and persists it immediately, for discrete picks such as preset taps and
     * menu selections.
     */
    fun commitStyle(config: BestImageThemeConfig) {
        styleCommitJob?.cancel()
        styleCommitJob = null
        _style.value = config
        viewModelScope.launch { preferencesRepository.setThemeConfig(config) }
    }

    /** Capture scale of the export. The preview is always captured at [PREVIEW_SCALE]. */
    private val _scale = MutableStateFlow(BestImagePreferences.DEFAULT_EXPORT_SCALE)
    val scale: StateFlow<Float> = _scale.asStateFlow()

    fun setScale(newScale: Float) {
        _scale.value = newScale
        viewModelScope.launch { preferencesRepository.setExportScale(newScale) }
    }

    private val _preferencesLoaded = MutableStateFlow(false)

    /**
     * Whether the persisted settings have arrived. The form stays disabled before that, so its
     * controls never show the in-memory defaults as if they were the saved state.
     */
    val preferencesLoaded: StateFlow<Boolean> = _preferencesLoaded.asStateFlow()

    private val eventChannel = UiEventChannel()
    val events = eventChannel.events

    private val _renderUiState = MutableStateFlow(RenderUiState())
    val renderUiState = _renderUiState.asStateFlow()

    private val cacheDir = File(appContext.cacheDir, CACHE_DIR_NAME)

    /** Last known [RendererData], kept across reloads so the UI can keep showing it. */
    private var lastRendererData: RendererData? = null

    init {
        // Files here never outlive the ViewModel: clear leftovers from a crashed
        // previous session before this session renders its own.
        clearCacheDir()
        viewModelScope.launch {
            val preferences = preferencesRepository.preferencesFlow.first()
            _playerName.value = preferences.playerName
            _scale.value = preferences.exportScale
            _style.value = preferences.toThemeConfig()
            _preferencesLoaded.value = true
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState> =
        combine(propertyRepo.scoringMode(), potentialRepo.groups()) { scoringMode, groups ->
            val items =
                when (scoringMode) {
                    ArcaeaScoringMode.B30_R10 -> groups.b30.items
                    ArcaeaScoringMode.B50 -> groups.b50.items
                }
            scoringMode to (groups to items)
        }.transformLatest { (scoringMode, groupsAndItems) ->
            val (groups, items) = groupsAndItems

            // Keep the last known data visible while refreshing, so a database
            // invalidation does not flash the preview to a spinner.
            emit(UiState(isLoading = true, rendererData = lastRendererData))

            val cacheHolder = UiDisplayChartCacheHolder()
            cacheHolder.updateCache(
                items.map { it.songId to it.ratingClass },
                difficultyWithSongRepo,
                chartInfoRepo,
            )
            val difficultyWithSongs =
                items.mapNotNull { cacheHolder.get(it.songId, it.ratingClass)?.difficultyWithSong }

            val data =
                RendererData(
                    scoringMode = scoringMode,
                    potentialGroups = groups,
                    playResultsCalculated = items,
                    difficultyWithSongs = difficultyWithSongs,
                )
            lastRendererData = data

            emit(UiState(isLoading = false, rendererData = data))
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            UiState(isLoading = true),
        )

    private var renderJob: Job? = null

    /**
     * Monotonic id of the render request. A canceled render must not write back state after its
     * replacement already started (cancellation is delivered asynchronously between dispatches).
     */
    private var renderToken = 0

    private var nextHintRequestId = 0
    private var pendingHintRequest: PendingHintRequest? = null

    private class PendingHintRequest(
        val id: Int,
        val drawn: CompletableDeferred<Unit> = CompletableDeferred(),
    )

    private suspend fun PendingHintRequest.awaitDrawn() {
        try {
            drawn.await()
        } finally {
            // Only clear the hint state if a newer request has not replaced this one.
            if (pendingHintRequest === this) pendingHintRequest = null
        }
    }

    /**
     * Marks the request as busy and returns the pending hint confirmation. The UI echoes the
     * request id so a superseded confirmation cannot release a newer request.
     */
    private fun beginBusyHint(busy: (RenderUiState) -> RenderUiState): PendingHintRequest {
        val request = PendingHintRequest(++nextHintRequestId)
        pendingHintRequest = request
        _renderUiState.update { busy(it).copy(hintRequest = request.id) }
        return request
    }

    /** Called by the UI after the busy hint of [requestId] has been drawn to the screen. */
    fun onBusyHintDrawn(requestId: Int) {
        val request = pendingHintRequest ?: return
        if (request.id == requestId) request.drawn.complete(Unit)
    }

    fun render(
        activity: ComponentActivity,
        data: RendererData,
        playerName: String,
        style: BestImageThemeConfig,
    ) {
        if (_renderUiState.value.isSaving) return
        val token = ++renderToken
        renderJob?.cancel()
        val hint = beginBusyHint { it.copy(isRendering = true) }
        renderJob =
            viewModelScope.launch {
                try {
                    hint.awaitDrawn()
                    val generatedAt = Clock.System.now()
                    val bitmap = capture(activity, data, playerName, style, generatedAt, PREVIEW_SCALE)
                    val ready = ReadyRender(bitmap, RenderSignature(data, playerName, style), generatedAt)

                    // The preview can show the bitmap right away; the slower PNG encoding
                    // runs off the main thread and fills in [ReadyRender.previewFile] afterward.
                    _renderUiState.update { it.copy(isRendering = false, isEncoding = true, ready = ready) }

                    val previewFile = withContext(Dispatchers.IO) { encodeToCacheFile(bitmap, PREVIEW_FILE_BASE_NAME) }
                    if (token == renderToken) {
                        _renderUiState.update { state ->
                            state.copy(
                                isEncoding = false,
                                ready =
                                    state.ready?.let {
                                        if (it === ready) it.copy(previewFile = Uri.fromFile(previewFile)) else it
                                    },
                            )
                        }
                    }
                } catch (e: CancellationException) {
                    if (token == renderToken) {
                        _renderUiState.update { it.copy(isRendering = false, isEncoding = false) }
                    }
                    throw e
                } catch (e: OutOfMemoryError) {
                    logger.e(e) { "Failed to render the best image" }
                    if (token == renderToken) {
                        _renderUiState.update { it.copy(isRendering = false, isEncoding = false) }
                        eventChannel.send(UiEvent.StringRes(R.string.database_best_image_render_failed_oom))
                    }
                } catch (e: Exception) {
                    logger.e(e) { "Failed to render the best image" }
                    if (token == renderToken) {
                        _renderUiState.update { it.copy(isRendering = false, isEncoding = false) }
                        eventChannel.send(UiEvent.StringRes(R.string.database_best_image_render_failed))
                    }
                }
            }
    }

    /**
     * Exports the previewed image. The export is a fresh capture of the same inputs
     * (and the same footer timestamp), so it is the preview at a higher pixel density; the layout
     * does not depend on the capture scale.
     */
    fun save(
        activity: ComponentActivity,
        data: RendererData,
        playerName: String,
        style: BestImageThemeConfig,
    ) {
        val state = _renderUiState.value
        val ready = state.ready ?: return
        // What gets saved must be what is shown; the screen only enables the button while this holds.
        if (ready.signature != RenderSignature(data, playerName, style)) return
        if (state.isRendering || state.isSaving) return
        val hint = beginBusyHint { it.copy(isSaving = true) }

        viewModelScope.launch {
            val scoringMode = data.scoringMode
            try {
                hint.awaitDrawn()
                val bitmap = capture(activity, data, playerName, style, ready.generatedAt, scale.value)
                val file = withContext(Dispatchers.IO) { encodeToCacheFile(bitmap, EXPORT_FILE_BASE_NAME) }
                // The export bitmap is never drawn; release its pixels before the gallery write.
                bitmap.asAndroidBitmap().recycle()

                withContext(Dispatchers.IO) {
                    try {
                        SaveImageToGallery.saveImageFile(
                            appContext,
                            fileName = buildFileName(scoringMode),
                            file = file,
                            dateTakenMillis = Clock.System.now().toEpochMilliseconds(),
                            mimeType = "image/png",
                        )
                    } finally {
                        file.delete()
                    }
                }
                eventChannel.send(UiEvent.StringRes(R.string.database_best_image_saved))
            } catch (e: CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                // High resolution exports can use a great amount of memory (>100 MB).
                logger.e(e) { "Failed to save the best image" }
                eventChannel.send(UiEvent.StringRes(R.string.database_best_image_save_failed_oom))
            } catch (e: Exception) {
                logger.e(e) { "Failed to save the best image" }
                eventChannel.send(UiEvent.StringRes(R.string.database_best_image_save_failed))
            } finally {
                _renderUiState.update { it.copy(isSaving = false) }
            }
        }
    }

    override fun onCleared() {
        clearCacheDir()
    }

    private fun clearCacheDir() {
        cacheDir.listFiles()?.forEach { it.delete() }
    }

    private suspend fun capture(
        activity: ComponentActivity,
        data: RendererData,
        playerName: String,
        style: BestImageThemeConfig,
        generatedAt: Instant,
        scale: Float,
    ): ImageBitmap =
        renderComposableToImageBitmap(activity, scale) {
            // The renderer owns its theme and its solid background. Wrapping it
            // in ArcaeaOfflineTheme here would make exports depend on the ambient
            // scheme.
            ArcaeaBestImageRenderer(
                ArcaeaBestImageRendererState(
                    playerName = playerName,
                    potentialGroups = data.potentialGroups,
                    scoringMode = data.scoringMode,
                    playResultsCalculated = data.playResultsCalculated,
                    difficultyWithSongs = data.difficultyWithSongs,
                    generatedAt = generatedAt,
                ),
                style,
                formatDateTime = { it.formatAsLocalizedDateTime() },
            )
        }

    /**
     * Encodes [bitmap] as PNG into the cache directory under a `[baseName]_<timestamp>.png` file.
     * Preview files are pruned to the newest one, since the directory only ever needs the render
     * the UI is currently showing; anything else is an orphan of a canceled or crashed render.
     */
    private suspend fun encodeToCacheFile(
        bitmap: ImageBitmap,
        baseName: String,
    ): File =
        withContext(Dispatchers.IO) {
            cacheDir.mkdirs()
            val file = File(cacheDir, "${baseName}_${Clock.System.now().toEpochMilliseconds()}.png")

            val writeDuration =
                measureTime {
                    file.outputStream().buffered().use { bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
                    if (baseName == PREVIEW_FILE_BASE_NAME) {
                        cacheDir.listFiles()?.forEach { if (it.name.startsWith(PREVIEW_FILE_BASE_NAME) && it != file) it.delete() }
                    }
                }
            logger.d { "Encoded ${file.name} (${file.length()} bytes) in $writeDuration" }

            file
        }

    private fun buildFileName(scoringMode: ArcaeaScoringMode): String {
        val now = Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone())
        val formatter =
            LocalDateTime.Format {
                year()
                monthNumber()
                day()
                char('_')
                hour()
                minute()
                second()
            }
        return "ArcaeaOffline_${scoringMode.name.replace("_", "")}_${now.format(formatter)}.png"
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5000L
        private const val LOG_TAG = "DatabaseBestImageVM"
        private const val CACHE_DIR_NAME = "best_image"
        private const val PREVIEW_FILE_BASE_NAME = "preview"
        private const val EXPORT_FILE_BASE_NAME = "export"

        const val PREVIEW_SCALE = 1f

        val exportScales = listOf(1f, 2f, 3f)

        val PREFERENCES_COMMIT_DELAY = 300.milliseconds
    }
}
