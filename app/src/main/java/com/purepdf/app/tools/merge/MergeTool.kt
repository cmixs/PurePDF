package com.purepdf.app.tools.merge

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.purepdf.app.R
import com.purepdf.app.core.displayName
import com.purepdf.app.tools.PdfTool
import com.purepdf.app.ui.components.PureIcons
import com.purepdf.app.ui.components.ToolScreenScaffold
import kotlinx.coroutines.launch

private data class PickedPdf(val uri: Uri, val name: String)

object MergeTool : PdfTool {
    override val id = "merge"
    override val titleRes = R.string.tool_merge_title
    override val descriptionRes = R.string.tool_merge_desc
    override val icon: ImageVector get() = PureIcons.Merge

    @Composable
    override fun Screen(onBack: () -> Unit) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val snackbar = remember { SnackbarHostState() }
        var processing by remember { mutableStateOf(false) }
        val files = rememberSaveable(
            saver = listSaver<SnapshotStateList<PickedPdf>, String>(
                save = { list -> list.flatMap { listOf(it.uri.toString(), it.name) } },
                restore = { flat ->
                    flat.chunked(2).map { PickedPdf(Uri.parse(it[0]), it[1]) }.toMutableStateList()
                }
            )
        ) { mutableStateListOf<PickedPdf>() }

        val successMsg = stringResource(R.string.merge_success)
        val failedMsg = stringResource(R.string.merge_failed, "%s")
        val defaultName = stringResource(R.string.merge_default_name)

        val pickLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            uris.forEach { uri ->
                if (files.none { it.uri == uri }) files += PickedPdf(uri, context.displayName(uri))
            }
        }

        val saveLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { output ->
            if (output == null) return@rememberLauncherForActivityResult
            val inputs = files.map { it.uri }
            scope.launch {
                processing = true
                val message = try {
                    PdfMerger.merge(context, inputs, output)
                    successMsg
                } catch (e: Exception) {
                    failedMsg.replace("%s", e.message ?: e.javaClass.simpleName)
                } finally {
                    processing = false
                }
                snackbar.showSnackbar(message)
            }
        }

        ToolScreenScaffold(
            title = stringResource(titleRes),
            onBack = onBack,
            primaryActionLabel = stringResource(R.string.merge_action),
            onPrimaryAction = { saveLauncher.launch(defaultName) },
            primaryActionEnabled = files.size >= 2,
            isProcessing = processing,
            snackbarHostState = snackbar,
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilledTonalButton(
                        onClick = { pickLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.merge_add_files))
                    }
                }
                if (files.size < 2) {
                    item {
                        Text(
                            stringResource(R.string.merge_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }
                itemsIndexed(files, key = { _, f -> f.uri.toString() }) { index, file ->
                    FileRow(
                        index = index,
                        name = file.name,
                        canMoveUp = index > 0,
                        canMoveDown = index < files.lastIndex,
                        onMoveUp = { files.add(index - 1, files.removeAt(index)) },
                        onMoveDown = { files.add(index + 1, files.removeAt(index)) },
                        onRemove = { files.removeAt(index) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FileRow(
    index: Int,
    name: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${index + 1}.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.merge_move_up))
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.merge_move_down))
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Close, stringResource(R.string.merge_remove))
            }
        }
    }
}
