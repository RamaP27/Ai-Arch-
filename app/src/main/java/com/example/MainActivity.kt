package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppDestination
import com.example.model.ResumePreset
import com.example.model.ResumeTemplate
import com.example.pdf.ResumePdfExporter
import com.example.ui.screens.EditScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.JdMatchScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.theme.ResumeStudioTheme
import com.example.viewmodel.ResumeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResumeStudioTheme {
                ResumeStudioApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumeStudioApp(
    viewModel: ResumeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val savedMsg = stringResource(R.string.msg_pdf_saved)
    val errorMsg = stringResource(R.string.msg_pdf_error)
    val copiedTextMsg = stringResource(R.string.msg_copied_text)
    val copiedMdMsg = stringResource(R.string.msg_copied_markdown)
    val copiedPitchMsg = stringResource(R.string.msg_copied_pitch)

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun suggestedPdfFileName(): String {
        val mode = if (state.preset == ResumePreset.TAILORED) "AI_Tailored" else "Original"
        val layout = if (state.template == ResumeTemplate.CLASSIC_SIDEBAR) "Sidebar" else "ATS"
        return "Rama_P_Resume_${mode}_${layout}.pdf"
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.setExporting(true)
                val result = withContext(Dispatchers.IO) {
                    ResumePdfExporter.writeToUri(context, uri, state.resume, state.template)
                }
                viewModel.setExporting(false)
                showMessage(if (result.isSuccess) savedMsg else errorMsg)
            }
        }
    }

    fun sharePdf() {
        scope.launch {
            viewModel.setExporting(true)
            val result = withContext(Dispatchers.IO) {
                ResumePdfExporter.writeToShareCache(
                    context = context,
                    resume = state.resume,
                    template = state.template,
                    fileName = suggestedPdfFileName()
                )
            }
            viewModel.setExporting(false)
            result.onSuccess { contentUri ->
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, "${state.resume.fullName} — Resume")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Resume PDF"))
            }.onFailure {
                showMessage(errorMsg)
            }
        }
    }

    fun copyToClipboard(label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        showMessage(toastMessage)
    }

    // Back gesture returns from secondary tabs to Preview before exiting
    BackHandler(enabled = state.currentDestination != AppDestination.PREVIEW) {
        viewModel.selectDestination(AppDestination.PREVIEW)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(Modifier.height(16.dp))
                    AppDestination.entries.forEach { dest ->
                        val selected = state.currentDestination == dest
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectDestination(dest) },
                            icon = {
                                Icon(
                                    imageVector = dest.icon(selected),
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label) },
                            modifier = Modifier.testTag("nav_rail_${dest.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (state.currentDestination) {
                                    AppDestination.PREVIEW -> "Resume Studio"
                                    AppDestination.MATCH -> "JD Match & Gaps"
                                    AppDestination.EDIT -> "Edit Resume"
                                    AppDestination.EXPORT -> "Export & Share"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { sharePdf() },
                                enabled = !state.isExporting,
                                modifier = Modifier.testTag("top_share_pdf_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = stringResource(R.string.cd_share_pdf)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = state.currentDestination == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectDestination(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = dest.icon(selected),
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_bar_${dest.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (state.currentDestination == AppDestination.PREVIEW) {
                        ExtendedFloatingActionButton(
                            onClick = { savePdfLauncher.launch(suggestedPdfFileName()) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.PictureAsPdf,
                                    contentDescription = stringResource(R.string.cd_export_pdf),
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            text = { Text(stringResource(R.string.action_export_pdf)) },
                            modifier = Modifier.testTag("fab_export_pdf")
                        )
                    }
                }
            ) { innerPadding ->
                when (state.currentDestination) {
                    AppDestination.PREVIEW -> PreviewScreen(
                        state = state,
                        onSelectTemplate = viewModel::selectTemplate,
                        onSwitchPreset = { preset ->
                            viewModel.switchPreset(preset)
                            showMessage(
                                if (preset == ResumePreset.TAILORED) {
                                    "Showing JD-tailored resume"
                                } else {
                                    "Showing original attached PDF verbatim"
                                }
                            )
                        },
                        onToggleHighlight = viewModel::toggleHighlightKeywords,
                        onZoomIn = { viewModel.adjustPreviewScale(0.15f) },
                        onZoomOut = { viewModel.adjustPreviewScale(-0.15f) },
                        onResetZoom = viewModel::resetPreviewScale,
                        onOpenJdMatch = { viewModel.selectDestination(AppDestination.MATCH) },
                        contentPadding = innerPadding
                    )

                    AppDestination.MATCH -> JdMatchScreen(
                        state = state,
                        onSelectCategory = viewModel::selectJdCategory,
                        onToggleOptIn = { req ->
                            val wasOpted = state.optedInRequirementIds.contains(req.id)
                            viewModel.toggleRequirementOptIn(req)
                            showMessage(
                                if (wasOpted) "Removed ${req.suggestedSkillToken}"
                                else "Added ${req.suggestedSkillToken} to Skills & PDF"
                            )
                        },
                        contentPadding = innerPadding
                    )

                    AppDestination.EDIT -> EditScreen(
                        state = state,
                        viewModel = viewModel,
                        onShowMessage = ::showMessage,
                        contentPadding = innerPadding
                    )

                    AppDestination.EXPORT -> ExportScreen(
                        state = state,
                        onSelectTemplate = viewModel::selectTemplate,
                        onSavePdf = { savePdfLauncher.launch(suggestedPdfFileName()) },
                        onSharePdf = ::sharePdf,
                        onCopyPlainText = { txt -> copyToClipboard("Resume ATS Text", txt, copiedTextMsg) },
                        onCopyMarkdown = { md -> copyToClipboard("Resume Markdown", md, copiedMdMsg) },
                        onCopyPitch = { note -> copyToClipboard("Recruiter Pitch", note, copiedPitchMsg) },
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }
}

private fun AppDestination.icon(selected: Boolean): ImageVector = when (this) {
    AppDestination.PREVIEW -> if (selected) Icons.Filled.Description else Icons.Outlined.Description
    AppDestination.MATCH -> if (selected) Icons.Filled.Analytics else Icons.Outlined.Analytics
    AppDestination.EDIT -> if (selected) Icons.Filled.Edit else Icons.Outlined.Edit
    AppDestination.EXPORT -> if (selected) Icons.Filled.IosShare else Icons.Outlined.IosShare
}
