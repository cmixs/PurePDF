package com.purepdf.app.tools.split

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.purepdf.app.R
import com.purepdf.app.core.displayName
import com.purepdf.app.tools.PdfTool
import com.purepdf.app.ui.components.PureIcons
import com.purepdf.app.ui.components.ToolScreenScaffold
import kotlinx.coroutines.launch

object SplitTool : PdfTool {
    override val id = "split"
    override val titleRes = R.string.tool_split_title
    override val descriptionRes = R.string.tool_split_desc
    override val icon: ImageVector get() = PureIcons.Split

    @Composable
    override fun Screen(onBack: () -> Unit) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val snackbar = remember { SnackbarHostState() }
        var processing by remember { mutableStateOf(false) }
        var sourceUri by rememberSaveable { mutableStateOf<String?>(null) }
        var sourceName by rememberSaveable { mutableStateOf("") }
        var pageCount by rememberSaveable { mutableIntStateOf(0) }
        var rangeText by rememberSaveable { mutableStateOf("") }

        val successMsg = stringResource(R.string.split_success)
        val failedMsg = stringResource(R.string.split_failed, "%s")
        val defaultName = stringResource(R.string.split_default_name)

        val indices = if (pageCount > 0) PageRanges.parse(rangeText, pageCount) else null
        val showError = rangeText.isNotBlank() && pageCount > 0 && indices == null

        val pickLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                processing = true
                try {
                    pageCount = PdfSplitter.pageCount(context, uri)
                    sourceUri = uri.toString()
                    sourceName = context.displayName(uri)
                    rangeText = ""
                } catch (e: Exception) {
                    snackbar.showSnackbar(failedMsg.replace("%s", e.message ?: e.javaClass.simpleName))
                } finally {
                    processing = false
                }
            }
        }

        val saveLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { output ->
            val source = sourceUri?.let(Uri::parse)
            val pages = indices
            if (output == null || source == null || pages == null) return@rememberLauncherForActivityResult
            scope.launch {
                processing = true
                val message = try {
                    PdfSplitter.extract(context, source, pages, output)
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
            primaryActionLabel = stringResource(R.string.split_action),
            onPrimaryAction = { saveLauncher.launch(defaultName) },
            primaryActionEnabled = sourceUri != null && indices != null,
            isProcessing = processing,
            snackbarHostState = snackbar,
        ) { innerPadding ->
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = innerPadding.calculateTopPadding() + 8.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FilledTonalButton(
                    onClick = { pickLauncher.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.split_pick_file))
                }
                if (sourceUri == null) {
                    Text(
                        stringResource(R.string.split_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        stringResource(R.string.split_file_info, sourceName, pageCount),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    OutlinedTextField(
                        value = rangeText,
                        onValueChange = { rangeText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.split_range_label)) },
                        placeholder = { Text("1-3, 5") },
                        singleLine = true,
                        isError = showError,
                        supportingText = {
                            Text(
                                if (showError) stringResource(R.string.split_range_error, pageCount)
                                else stringResource(R.string.split_range_hint)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    )
                }
            }
        }
    }
}
