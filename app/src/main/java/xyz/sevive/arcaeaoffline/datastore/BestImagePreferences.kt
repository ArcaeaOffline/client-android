package xyz.sevive.arcaeaoffline.datastore

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import com.akuleshov7.ktoml.Toml
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.Variant
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import okio.BufferedSink
import okio.BufferedSource
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageThemeConfig

/** Opaque ARGB in `0..0xFFFFFFFF`, the range Compose's Long [Color] constructor accepts. */
private fun Color.toStoredArgb(): Long = toArgb().toLong() and 0xFFFFFFFFL

private fun ColorSpec.SpecVersion.toPreferenceString() =
    when (this) {
        ColorSpec.SpecVersion.SPEC_2025 -> "2025"
        ColorSpec.SpecVersion.SPEC_2021 -> "2021"
        ColorSpec.SpecVersion.SPEC_2026 -> "2026"
    }

@Serializable
data class BestImagePreferences(
    val metadata: PreferencesMetadata = PreferencesMetadata(),
    @SerialName("player_name")
    val playerName: String = "",
    @SerialName("theme_is_dark")
    val themeIsDark: Boolean = BestImageThemeConfig.DEFAULT.isDark,
    @SerialName("theme_seed_argb")
    val themeSeedArgb: Long = BestImageThemeConfig.DEFAULT_SEED_ARGB,
    @SerialName("theme_variant")
    val themeVariant: String = BestImageThemeConfig.DEFAULT.variant.name,
    @SerialName("theme_spec")
    val themeSpec: String = BestImageThemeConfig.DEFAULT.specVersion.toPreferenceString(),
    @SerialName("export_scale")
    val exportScale: Float = DEFAULT_EXPORT_SCALE,
) {
    companion object {
        const val DEFAULT_EXPORT_SCALE = 2f
    }
}

object BestImagePreferencesSerializer : OkioSerializer<BestImagePreferences> {
    override val defaultValue: BestImagePreferences = BestImagePreferences()

    override suspend fun readFrom(source: BufferedSource): BestImagePreferences =
        try {
            Toml.decodeFromString<BestImagePreferences>(source.readUtf8())
        } catch (e: CancellationException) {
            throw e
        } catch (exception: Exception) {
            throw CorruptionException("Cannot read BestImagePreferences from TOML file", exception)
        }

    override suspend fun writeTo(
        t: BestImagePreferences,
        sink: BufferedSink,
    ) {
        sink.writeUtf8(Toml.encodeToString<BestImagePreferences>(t))
        sink.flush()
    }
}

class BestImagePreferencesRepository(
    context: Context,
) {
    private val dataStore = AppDataStoreProvider.bestImagePreferences(context)
    val preferencesFlow = dataStore.data

    suspend fun setPlayerName(value: String) {
        dataStore.updateData { preferences ->
            preferences.copy(playerName = value)
        }
    }

    suspend fun setThemeConfig(value: BestImageThemeConfig) {
        dataStore.updateData { preferences ->
            preferences.copy(
                themeIsDark = value.isDark,
                themeSeedArgb = value.seed.toStoredArgb(),
                themeVariant = value.variant.name,
                themeSpec = value.specVersion.toPreferenceString(),
            )
        }
    }

    suspend fun setExportScale(value: Float) {
        dataStore.updateData { preferences ->
            preferences.copy(exportScale = value)
        }
    }
}

fun BestImagePreferences.toThemeConfig(): BestImageThemeConfig =
    BestImageThemeConfig(
        isDark = themeIsDark,
        seed = Color(themeSeedArgb),
        variant =
            runCatching { Variant.valueOf(themeVariant) }
                .getOrDefault(BestImageThemeConfig.DEFAULT.variant),
        specVersion =
            when (themeSpec) {
                "2025" -> ColorSpec.SpecVersion.SPEC_2025
                "2026" -> ColorSpec.SpecVersion.SPEC_2026
                else -> ColorSpec.SpecVersion.SPEC_2021
            },
    )
