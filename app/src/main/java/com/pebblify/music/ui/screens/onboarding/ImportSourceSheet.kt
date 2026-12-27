package com.pebblify.music.ui.screens.onboarding

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pebblify.music.R
import com.pebblify.music.data.backup.ImportKind
import com.pebblify.music.data.backup.ImportSource
import com.pebblify.music.ui.components.shared.PebbleMusicNavRow
import com.pebblify.music.ui.components.shared.PebbleRowGroup
import com.pebblify.music.ui.components.shared.PebbleMusicSheetHeader
import com.pebblify.music.ui.components.shared.flowRowGroupShape
import com.pebblify.music.ui.components.shared.rememberFlowSheetState

private val SheetBottomPadding = 16.dp

/** Everything [source] can import, the same list Settings shows under that app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ImportSourceSheet(
    source: ImportSource,
    importProfileName: String?,
    onImport: (ImportKind) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberFlowSheetState(),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        PebbleMusicSheetHeader(
            title = stringResource(source.titleRes),
            onClose = onDismiss,
            showDragHandle = false,
        )
        PebbleRowGroup(Modifier.verticalScroll(rememberScrollState()).padding(bottom = SheetBottomPadding)) {
            source.kinds.forEachIndexed { index, kind ->
                PebbleMusicNavRow(
                    title = stringResource(kind.titleRes),
                    // Outside Default, say that a master backup reaches every profile it holds, not just this one.
                    supportingText =
                        if (kind == ImportKind.MASTER && importProfileName != null) {
                            stringResource(R.string.onboarding_import_master_profile)
                        } else {
                            stringResource(kind.descriptionRes)
                        },
                    leadingIcon = Icons.Filled.FileOpen,
                    showChevron = false,
                    shape = flowRowGroupShape(index, source.kinds.size),
                    onClick = { onImport(kind) },
                )
            }
        }
    }
}
