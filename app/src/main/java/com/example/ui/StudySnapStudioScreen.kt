package com.example.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.GeneratedContent
import com.example.model.GenerationState
import com.example.model.StudySnapUiState
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.InputPanelCard
import com.example.ui.components.InteractiveQuizView
import com.example.ui.components.PrintableTestPaperView
import com.example.ui.components.StudyNotesView
import com.example.ui.components.StudySnapPersistentFooter
import com.example.ui.components.StudySnapTopHeader
import com.example.ui.theme.LocalStudySnapColors
import com.example.util.StudyExportHelper
import com.example.viewmodel.StudySnapViewModel
import kotlinx.coroutines.launch

@Composable
fun StudySnapStudioScreen(
    viewModel: StudySnapViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val creditLine = stringResource(R.string.pdf_page_credit)
    val copiedMessage = stringResource(R.string.snackbar_copied)
    val clearedMessage = stringResource(R.string.snackbar_cleared)
    val inputRequiredMessage = stringResource(R.string.snackbar_input_required)
    val cameraDeniedMessage = stringResource(R.string.snackbar_camera_permission_denied)
    val cameraUnavailableMessage = stringResource(R.string.snackbar_camera_unavailable)
    val printStartedMessage = stringResource(R.string.snackbar_print_started)
    val pdfErrorMessage = stringResource(R.string.snackbar_pdf_error)
    val sharePdfTitle = stringResource(R.string.snackbar_share_pdf_chooser)

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val label = resolveDisplayName(context, uri) ?: "Gallery textbook page"
            viewModel.onImageSelected(uri, label)
        }
    }

    // Camera capture via FileProvider
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val captured = pendingCameraUri
        if (success && captured != null) {
            viewModel.onImageSelected(captured, "Captured textbook photo")
        }
        pendingCameraUri = null
    }

    fun launchCameraCapture() {
        val tempUri = StudyExportHelper.createTempCameraImageUri(context)
        if (tempUri == null) {
            showMessage(cameraUnavailableMessage)
            return
        }
        pendingCameraUri = tempUri
        runCatching {
            takePictureLauncher.launch(tempUri)
        }.onFailure {
            pendingCameraUri = null
            showMessage(cameraUnavailableMessage)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            showMessage(cameraDeniedMessage)
        }
    }

    fun requestCameraSnap() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            launchCameraCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun handleCopyText(content: GeneratedContent) {
        val plainText = StudyExportHelper.formatAsPlainText(
            content = content,
            showAnswerKey = uiState.showAnswerKey,
            creditLine = creditLine
        )
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("StudySnap Studio Output", plainText))
        showMessage(copiedMessage)
    }

    fun handlePrintPdf(paper: GeneratedContent.PrintableTestPaper) {
        val started = StudyExportHelper.printTestPaper(
            context = context,
            paper = paper,
            showAnswerKey = uiState.showAnswerKey,
            creditLine = creditLine
        )
        showMessage(if (started) printStartedMessage else pdfErrorMessage)
    }

    fun handleSharePdf(paper: GeneratedContent.PrintableTestPaper) {
        val shared = StudyExportHelper.shareTestPaperPdf(
            context = context,
            paper = paper,
            showAnswerKey = uiState.showAnswerKey,
            creditLine = creditLine,
            chooserTitle = sharePdfTitle
        )
        if (!shared) {
            showMessage(pdfErrorMessage)
        }
    }

    fun handleClearAll() {
        viewModel.onClearAll()
        showMessage(clearedMessage)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { StudySnapTopHeader() },
        bottomBar = { StudySnapPersistentFooter() },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            val isExpandedLayout = maxWidth >= 840.dp

            if (isExpandedLayout) {
                // Tablet / Foldable Two-Pane Canonical Studio Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(min = 340.dp, max = 420.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        InputPanelCard(
                            topicText = uiState.topicText,
                            selectedImageUri = uiState.selectedImageUri,
                            selectedImageLabel = uiState.selectedImageLabel,
                            selectedGrade = uiState.selectedGrade,
                            selectedMode = uiState.selectedMode,
                            isLoading = uiState.generationState is GenerationState.Loading,
                            hasValidInput = uiState.hasValidInput,
                            onTopicChanged = viewModel::onTopicChanged,
                            onQuickTopicSelected = viewModel::onQuickTopicSelected,
                            onPickFromGallery = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onSnapWithCamera = ::requestCameraSnap,
                            onRemoveImage = viewModel::onRemoveImage,
                            onGradeSelected = viewModel::onGradeSelected,
                            onModeSelected = viewModel::onOutputModeSelected,
                            onGenerate = {
                                if (uiState.hasValidInput) viewModel.onGenerate()
                                else showMessage(inputRequiredMessage)
                            },
                            onClearAll = ::handleClearAll
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        OutputDeskArea(
                            uiState = uiState,
                            onRetryGeneration = viewModel::onGenerate,
                            onCopyText = ::handleCopyText,
                            onClearAll = ::handleClearAll,
                            onSelectQuizOption = viewModel::onSelectQuizOption,
                            onNextQuizQuestion = viewModel::onNextQuizQuestion,
                            onPreviousQuizQuestion = viewModel::onPreviousQuizQuestion,
                            onRetryQuiz = viewModel::onRetryQuiz,
                            onToggleAnswerKey = viewModel::onToggleAnswerKey,
                            onPrintPdf = ::handlePrintPdf,
                            onSharePdf = ::handleSharePdf
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            } else {
                // Phone / Compact Vertical Academic Flow
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        InputPanelCard(
                            topicText = uiState.topicText,
                            selectedImageUri = uiState.selectedImageUri,
                            selectedImageLabel = uiState.selectedImageLabel,
                            selectedGrade = uiState.selectedGrade,
                            selectedMode = uiState.selectedMode,
                            isLoading = uiState.generationState is GenerationState.Loading,
                            hasValidInput = uiState.hasValidInput,
                            onTopicChanged = viewModel::onTopicChanged,
                            onQuickTopicSelected = viewModel::onQuickTopicSelected,
                            onPickFromGallery = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onSnapWithCamera = ::requestCameraSnap,
                            onRemoveImage = viewModel::onRemoveImage,
                            onGradeSelected = viewModel::onGradeSelected,
                            onModeSelected = viewModel::onOutputModeSelected,
                            onGenerate = {
                                if (uiState.hasValidInput) viewModel.onGenerate()
                                else showMessage(inputRequiredMessage)
                            },
                            onClearAll = ::handleClearAll
                        )

                        OutputDeskArea(
                            uiState = uiState,
                            onRetryGeneration = viewModel::onGenerate,
                            onCopyText = ::handleCopyText,
                            onClearAll = ::handleClearAll,
                            onSelectQuizOption = viewModel::onSelectQuizOption,
                            onNextQuizQuestion = viewModel::onNextQuizQuestion,
                            onPreviousQuizQuestion = viewModel::onPreviousQuizQuestion,
                            onRetryQuiz = viewModel::onRetryQuiz,
                            onToggleAnswerKey = viewModel::onToggleAnswerKey,
                            onPrintPdf = ::handlePrintPdf,
                            onSharePdf = ::handleSharePdf
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutputDeskArea(
    uiState: StudySnapUiState,
    onRetryGeneration: () -> Unit,
    onCopyText: (GeneratedContent) -> Unit,
    onClearAll: () -> Unit,
    onSelectQuizOption: (Int, Int) -> Unit,
    onNextQuizQuestion: () -> Unit,
    onPreviousQuizQuestion: () -> Unit,
    onRetryQuiz: () -> Unit,
    onToggleAnswerKey: (Boolean) -> Unit,
    onPrintPdf: (GeneratedContent.PrintableTestPaper) -> Unit,
    onSharePdf: (GeneratedContent.PrintableTestPaper) -> Unit
) {
    val extendedColors = LocalStudySnapColors.current

    when (val state = uiState.generationState) {
        is GenerationState.Idle -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_state_card"),
                shape = MaterialTheme.shapes.large,
                color = extendedColors.paperSheet,
                border = BorderStroke(1.dp, extendedColors.hairline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_study_desk_empty_1795713696413),
                        contentDescription = stringResource(R.string.empty_state_illustration_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(176.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text(
                        text = stringResource(R.string.empty_state_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.empty_state_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        is GenerationState.Loading -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("loading_state_card"),
                shape = MaterialTheme.shapes.large,
                color = extendedColors.paperSheet,
                border = BorderStroke(1.dp, extendedColors.hairline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = stringResource(R.string.loading_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.loading_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        is GenerationState.Error -> {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("error_state_card"),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Button(
                        onClick = onRetryGeneration,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("retry_generation_button")
                    ) {
                        Text(stringResource(R.string.action_try_again))
                    }
                }
            }
        }

        is GenerationState.Success -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.isPlaceholderSample) {
                    FirebaseAiNoticeBanner()
                }

                // Output Utility Toolbar: Copy Text + Clear / Start Over
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onCopyText(state.content) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("copy_text_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_copy_text))
                    }

                    OutlinedButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clear_output_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_clear_start_over))
                    }
                }

                when (val content = state.content) {
                    is GeneratedContent.StudyNotes -> {
                        StudyNotesView(notes = content)
                    }

                    is GeneratedContent.McqQuiz -> {
                        InteractiveQuizView(
                            quiz = content,
                            quizState = uiState.quizState,
                            onSelectOption = onSelectQuizOption,
                            onNextQuestion = onNextQuizQuestion,
                            onPreviousQuestion = onPreviousQuizQuestion,
                            onRetryQuiz = onRetryQuiz
                        )
                    }

                    is GeneratedContent.PrintableTestPaper -> {
                        PrintableTestPaperView(
                            paper = content,
                            showAnswerKey = uiState.showAnswerKey,
                            onToggleAnswerKey = onToggleAnswerKey,
                            onPrintOrSavePdf = { onPrintPdf(content) },
                            onSharePdf = { onSharePdf(content) }
                        )
                    }
                }
            }
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
    }.getOrNull()
}
