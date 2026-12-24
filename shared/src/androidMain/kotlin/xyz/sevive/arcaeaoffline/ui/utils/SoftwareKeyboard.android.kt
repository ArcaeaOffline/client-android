package xyz.sevive.arcaeaoffline.ui.utils

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable

@Composable
internal actual fun isSoftwareKeyboardVisible(): Boolean = WindowInsets.isImeVisible
