package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import xyz.sevive.arcaeaoffline.R
import kotlin.time.Duration.Companion.seconds

private const val TRAILING_ICON_FADE_MILLIS = 300

@Composable
internal fun BestImagePlayerNameField(
    value: String,
    savedValue: String,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val isDirty = value != savedValue

    var awaitingSave by remember { mutableStateOf(false) }
    var showSavedCheck by remember { mutableStateOf(false) }
    LaunchedEffect(isDirty, awaitingSave) {
        when {
            awaitingSave && !isDirty -> {
                awaitingSave = false
                showSavedCheck = true
            }

            isDirty -> {
                showSavedCheck = false
            }
        }
    }
    LaunchedEffect(showSavedCheck) {
        if (showSavedCheck) {
            delay(1.seconds)
            showSavedCheck = false
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(stringResource(R.string.database_best_image_player_name_label)) },
        singleLine = true,
        enabled = enabled,
        trailingIcon = {
            AnimatedContent(
                targetState = showSavedCheck,
                transitionSpec = {
                    fadeIn(tween(TRAILING_ICON_FADE_MILLIS)) togetherWith fadeOut(tween(TRAILING_ICON_FADE_MILLIS))
                },
                label = "playerNameTrailingIcon",
            ) { saved ->
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    if (saved) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        IconButton(
                            onClick = {
                                awaitingSave = true
                                onSave()
                            },
                            enabled = enabled && isDirty && value.isNotBlank(),
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null)
                        }
                    }
                }
            }
        },
    )
}
