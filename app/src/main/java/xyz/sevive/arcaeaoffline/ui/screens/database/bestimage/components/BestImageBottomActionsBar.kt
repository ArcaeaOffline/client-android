package xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import xyz.sevive.arcaeaoffline.R
import xyz.sevive.arcaeaoffline.ui.components.IconRow
import xyz.sevive.arcaeaoffline.ui.components.arcaea.bestimage.BestImageEstimatedWidth
import xyz.sevive.arcaeaoffline.ui.screens.database.bestimage.DatabaseBestImageViewModel
import xyz.sevive.arcaeaoffline.ui.theme.spacing
import kotlin.math.roundToInt

@Composable
internal fun BestImageBottomActionsBar(
    saveEnabled: Boolean,
    busy: Boolean,
    scale: Float,
    onScaleChange: (Float) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier
            .windowInsetsPadding(BottomAppBarDefaults.windowInsets)
            .imePadding(),
        color = BottomAppBarDefaults.containerColor,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.lg, vertical = MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
        ) {
            ExportScaleMenu(
                selectedScale = scale,
                enabled = !busy,
                onScaleChange = onScaleChange,
                modifier = Modifier.weight(1f),
            )

            Button(onClick = onSave, enabled = saveEnabled) {
                IconRow {
                    Icon(Icons.Default.Save, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                    Text(stringResource(R.string.database_best_image_save))
                }
            }
        }
    }
}

@Composable
private fun ExportScaleMenu(
    selectedScale: Float,
    enabled: Boolean,
    onScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.PhotoSizeSelectLarge, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))

            Text(
                stringResource(selectedScale.labelRes()),
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Icon(Icons.Default.ArrowDropDown, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            Card(
                Modifier
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 8.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm),
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null)

                    Text(
                        stringResource(R.string.database_best_image_resolution_hint),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            DatabaseBestImageViewModel.exportScales.forEach { scale ->
                DropdownMenuItem(
                    text = {
                        Text("${stringResource(scale.labelRes())} (~${exportWidthPx(scale)}px)")
                    },
                    onClick = {
                        onScaleChange(scale)
                        expanded = false
                    },
                    trailingIcon = {
                        if (selectedScale == scale) {
                            Icon(Icons.Default.Check, contentDescription = null)
                        }
                    },
                )
            }
        }
    }
}

private fun exportWidthPx(scale: Float): Int = (BestImageEstimatedWidth.value * scale).roundToInt()

private fun Float.labelRes(): Int =
    when (this) {
        1f -> R.string.database_best_image_resolution_standard
        2f -> R.string.database_best_image_resolution_high
        else -> R.string.database_best_image_resolution_ultra
    }
