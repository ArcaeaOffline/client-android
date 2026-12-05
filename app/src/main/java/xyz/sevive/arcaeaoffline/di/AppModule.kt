package xyz.sevive.arcaeaoffline.di

import android.content.Context
import com.github.panpf.sketch.Sketch
import com.github.panpf.sketch.cache.MemoryCache
import com.github.panpf.sketch.util.Logger
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import org.koin.dsl.module
import org.koin.plugin.module.dsl.bind
import org.koin.plugin.module.dsl.create
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel
import org.koin.plugin.module.dsl.worker
import xyz.sevive.arcaeaoffline.core.api.ArcaeaResourcesApiClient
import xyz.sevive.arcaeaoffline.core.api.RemoteResourcesInfoStateHolder
import xyz.sevive.arcaeaoffline.core.database.repositories.DifficultyWithSongRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.PackLocalizedRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.PackRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.SongLocalizedRepository
import xyz.sevive.arcaeaoffline.core.database.repositories.SongRepository
import xyz.sevive.arcaeaoffline.core.di.coreModule
import xyz.sevive.arcaeaoffline.core.search.ArcaeaCatalogStateHolder
import xyz.sevive.arcaeaoffline.data.imports.ImportLogManager
import xyz.sevive.arcaeaoffline.database.AppDatabase
import xyz.sevive.arcaeaoffline.database.OcrQueueDatabase
import xyz.sevive.arcaeaoffline.database.daos.OcrHistoryDao
import xyz.sevive.arcaeaoffline.database.daos.OcrQueueStagingBatchDao
import xyz.sevive.arcaeaoffline.database.daos.OcrQueueStagingItemDao
import xyz.sevive.arcaeaoffline.database.daos.OcrQueueTaskDao
import xyz.sevive.arcaeaoffline.database.repositories.OcrHistoryRepository
import xyz.sevive.arcaeaoffline.database.repositories.OcrQueueStagingBatchRepository
import xyz.sevive.arcaeaoffline.database.repositories.OcrQueueStagingItemRepository
import xyz.sevive.arcaeaoffline.database.repositories.OcrQueueTaskRepository
import xyz.sevive.arcaeaoffline.database.repositories.OcrQueueTaskRepositoryImpl
import xyz.sevive.arcaeaoffline.datastore.AppPreferencesRepository
import xyz.sevive.arcaeaoffline.datastore.BestImagePreferencesRepository
import xyz.sevive.arcaeaoffline.datastore.EmergencyModePreferencesRepository
import xyz.sevive.arcaeaoffline.datastore.OcrQueuePreferencesRepository
import xyz.sevive.arcaeaoffline.datastore.UnstableFlavorPreferencesRepository
import xyz.sevive.arcaeaoffline.helpers.diagnostics.DiagnosticsCollector
import xyz.sevive.arcaeaoffline.jobs.ImageHashesDatabaseBuilderJob
import xyz.sevive.arcaeaoffline.jobs.OcrQueueProcessingJob
import xyz.sevive.arcaeaoffline.jobs.OcrQueueStagingJob
import xyz.sevive.arcaeaoffline.jobs.R30UpdateJob
import xyz.sevive.arcaeaoffline.ui.activities.EmergencyModeActivityViewModel
import xyz.sevive.arcaeaoffline.ui.activities.ocrfromshare.OcrFromShareViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.DatabaseNavEntryViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.addplayresult.DatabaseAddPlayResultViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.DatabaseBestImageViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.bestlist.DatabaseBestListViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.deduplicator.DatabaseDeduplicatorViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.playdata.DatabasePlayDataViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.playresultlist.DatabasePlayResultListViewModel
import xyz.sevive.arcaeaoffline.ui.screens.database.r30list.DatabaseR30ListViewModel
import xyz.sevive.arcaeaoffline.ui.screens.ocr.dependencies.OcrDependenciesScreenViewModel
import xyz.sevive.arcaeaoffline.ui.screens.ocr.performance.OcrPerformanceScreenViewModel
import xyz.sevive.arcaeaoffline.ui.screens.ocr.queue.OcrQueueScreenViewModel
import xyz.sevive.arcaeaoffline.ui.screens.ocr.queue.preferences.OcrQueuePreferencesViewModel
import xyz.sevive.arcaeaoffline.ui.screens.ocr.queue.staging.OcrQueueStagingViewModel
import xyz.sevive.arcaeaoffline.ui.screens.overview.OverviewViewModel
import xyz.sevive.arcaeaoffline.ui.screens.resources.ResourcesViewModel
import xyz.sevive.arcaeaoffline.ui.screens.settings.SettingsViewModel
import xyz.sevive.arcaeaoffline.ui.screens.settings.unstablealert.SettingsUnstableAlertScreenViewModel
import xyz.sevive.arcaeaoffline.ui.screens.utilities.UtilitiesChartRecommendScreenViewModel

internal fun createAppDatabase(context: Context): AppDatabase = AppDatabase.getDatabase(context)

internal fun createArcaeaResourcesApiClient(appPreferencesRepository: AppPreferencesRepository) =
    ArcaeaResourcesApiClient(appPreferencesRepository.resourcesApiBaseUrlFlow)

internal fun createRemoteResourcesInfoStateHolder(
    resourcesApiClient: ArcaeaResourcesApiClient,
    appPreferencesRepository: AppPreferencesRepository,
) = RemoteResourcesInfoStateHolder(
    resourcesApiClient = resourcesApiClient,
    // Skip the initial emission: the holder refreshes on construction anyway.
    baseUrlChanges = appPreferencesRepository.resourcesApiBaseUrlFlow.drop(1).distinctUntilChanged(),
)

internal fun ocrHistoryDao(db: AppDatabase) = db.ocrHistoryDao()

internal fun createOcrQueueDatabase(context: Context): OcrQueueDatabase = OcrQueueDatabase.getDatabase(context)

internal fun ocrQueueTaskDao(db: OcrQueueDatabase) = db.ocrQueueTaskDao()

internal fun ocrQueueStagingItemDao(db: OcrQueueDatabase) = db.ocrQueueStagingItemDao()

internal fun ocrQueueStagingBatchDao(db: OcrQueueDatabase) = db.ocrQueueStagingBatchDao()

internal fun createDiagnosticsCollector(
    context: Context,
    appPreferencesRepository: AppPreferencesRepository,
    ocrQueuePreferencesRepository: OcrQueuePreferencesRepository,
    unstableFlavorPreferencesRepository: UnstableFlavorPreferencesRepository,
    ocrQueueTaskDao: OcrQueueTaskDao,
): DiagnosticsCollector =
    DiagnosticsCollector(
        context = context,
        appPreferencesRepository = appPreferencesRepository,
        ocrQueuePreferencesRepository = ocrQueuePreferencesRepository,
        unstableFlavorPreferencesRepository = unstableFlavorPreferencesRepository,
        ocrQueueTaskDao = ocrQueueTaskDao,
    )

internal fun createArcaeaCatalogStateHolder(
    songRepo: SongRepository,
    packRepo: PackRepository,
    difficultyWithSongRepo: DifficultyWithSongRepository,
    songLocalizedRepo: SongLocalizedRepository,
    packLocalizedRepo: PackLocalizedRepository,
): ArcaeaCatalogStateHolder =
    ArcaeaCatalogStateHolder(
        songRepo = songRepo,
        packRepo = packRepo,
        difficultyWithSongRepo = difficultyWithSongRepo,
        songLocalizedRepo = songLocalizedRepo,
        packLocalizedRepo = packLocalizedRepo,
    )

val thirdPartyModule =
    module {
        single<Sketch> {
            Sketch
                .Builder(get())
                .apply {
                    logger(level = Logger.Level.Debug)
                    memoryCache {
                        MemoryCache.Builder(get()).apply { maxSizePercent(0.1) }.build()
                    }
                }.build()
        }
    }

val appModule =
    module {
        includes(coreModule)
        includes(thirdPartyModule)

        single<AppDatabase> { create(::createAppDatabase) }
        single<OcrHistoryDao> { create(::ocrHistoryDao) }
        single<OcrHistoryRepository>()

        single<OcrQueueDatabase> { create(::createOcrQueueDatabase) }
        single<OcrQueueTaskDao> { create(::ocrQueueTaskDao) }
        single<OcrQueueStagingItemDao> { create(::ocrQueueStagingItemDao) }
        single<OcrQueueStagingBatchDao> { create(::ocrQueueStagingBatchDao) }
        single<OcrQueueTaskRepositoryImpl>().bind(OcrQueueTaskRepository::class)
        single<OcrQueueStagingItemRepository>()
        single<OcrQueueStagingBatchRepository>()

        single<AppPreferencesRepository>()
        single<BestImagePreferencesRepository>()
        single<EmergencyModePreferencesRepository>()
        single<OcrQueuePreferencesRepository>()
        single<UnstableFlavorPreferencesRepository>()

        single<ArcaeaResourcesApiClient> { create(::createArcaeaResourcesApiClient) }
        single<RemoteResourcesInfoStateHolder> { create(::createRemoteResourcesInfoStateHolder) }

        single<ArcaeaCatalogStateHolder> { create(::createArcaeaCatalogStateHolder) }

        single<DiagnosticsCollector> { create(::createDiagnosticsCollector) }
        single<ImportLogManager>()

        viewModel<EmergencyModeActivityViewModel>()
        viewModel<OverviewViewModel>()
        viewModel<DatabaseNavEntryViewModel>()
        viewModel<ResourcesViewModel>()
        viewModel<DatabasePlayDataViewModel>()
        viewModel<DatabaseAddPlayResultViewModel>()
        viewModel<DatabasePlayResultListViewModel>()
        viewModel<DatabaseBestListViewModel>()
        viewModel<DatabaseBestImageViewModel>()
        viewModel<DatabaseR30ListViewModel>()
        viewModel<DatabaseDeduplicatorViewModel>()
        viewModel<OcrDependenciesScreenViewModel>()
        viewModel<OcrQueueScreenViewModel>()
        viewModel<OcrQueueStagingViewModel>()
        viewModel<OcrQueuePreferencesViewModel>()
        viewModel<OcrPerformanceScreenViewModel>()
        viewModel<OcrFromShareViewModel>()
        viewModel<SettingsViewModel>()
        viewModel<SettingsUnstableAlertScreenViewModel>()
        viewModel<UtilitiesChartRecommendScreenViewModel>()

        worker<R30UpdateJob>()
        worker<OcrQueueProcessingJob>()
        worker<ImageHashesDatabaseBuilderJob>()
        worker<OcrQueueStagingJob>()
    }
