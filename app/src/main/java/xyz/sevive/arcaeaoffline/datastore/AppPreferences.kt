package xyz.sevive.arcaeaoffline.datastore

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import com.akuleshov7.ktoml.Toml
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import okio.BufferedSink
import okio.BufferedSource
import xyz.sevive.arcaeaoffline.core.api.ArcaeaResourcesApiClient

@Serializable
data class AppPreferences(
    val metadata: PreferencesMetadata = PreferencesMetadata(),
    @SerialName("auto_send_crash_reports")
    val autoSendCrashReports: Boolean = false,
    @SerialName("resources_api_base_url")
    val resourcesApiBaseUrl: String = ArcaeaResourcesApiClient.DEFAULT_BASE_URL,
)

object AppPreferencesSerializer : OkioSerializer<AppPreferences> {
    override val defaultValue: AppPreferences = AppPreferences()

    override suspend fun readFrom(source: BufferedSource): AppPreferences =
        try {
            Toml.decodeFromString<AppPreferences>(source.readUtf8())
        } catch (e: CancellationException) {
            throw e
        } catch (exception: Exception) {
            throw CorruptionException("Cannot read AppPreferences from TOML file", exception)
        }

    override suspend fun writeTo(
        t: AppPreferences,
        sink: BufferedSink,
    ) {
        sink.writeUtf8(Toml.encodeToString<AppPreferences>(t))
        // DataStore 1.3.0 fsyncs before closing the sink. A payload under 8 KiB stays in Okio's buffer and
        // can be left zero-filled by a power loss (b/346197747). Fixed in 1.4.0-alpha01.
        // https://issuetracker.google.com/issues/346197747
        // TODO: Remove here and in the other *PreferencesSerializer objects once DataStore includes the fix.
        sink.flush()
    }
}

class AppPreferencesRepository(
    context: Context,
) {
    private val dataStore = AppDataStoreProvider.appPreferences(context)
    val preferencesFlow = dataStore.data

    val resourcesApiBaseUrlFlow =
        preferencesFlow.map { it.resourcesApiBaseUrl }

    suspend fun setAutoSendCrashReports(value: Boolean) {
        dataStore.updateData { preferences ->
            preferences.copy(autoSendCrashReports = value)
        }
    }

    suspend fun setResourcesApiBaseUrl(value: String) {
        dataStore.updateData { preferences ->
            preferences.copy(resourcesApiBaseUrl = value)
        }
    }
}
