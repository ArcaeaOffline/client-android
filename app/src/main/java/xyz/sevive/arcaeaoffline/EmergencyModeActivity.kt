package xyz.sevive.arcaeaoffline

import android.content.Intent
import android.content.pm.ShortcutManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import org.koin.androidx.viewmodel.ext.android.viewModel
import xyz.sevive.arcaeaoffline.ui.activities.EmergencyModeActivityUi
import xyz.sevive.arcaeaoffline.ui.activities.EmergencyModeActivityViewModel
import xyz.sevive.arcaeaoffline.ui.theme.ArcaeaOfflineTheme

class EmergencyModeActivity : ComponentActivity() {
    companion object {
        internal const val SHORTCUT_ID = "emergency_mode_activity"
    }

    private val viewModel by viewModel<EmergencyModeActivityViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) reportShortcutUsage()
        setTitle(R.string.app_name)

        FileKit.init(this)

        setContent {
            ArcaeaOfflineTheme {
                EmergencyModeActivityUi(
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        reportShortcutUsage()
    }

    private fun reportShortcutUsage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            getSystemService(ShortcutManager::class.java)?.reportShortcutUsed(SHORTCUT_ID)
        }
    }
}
