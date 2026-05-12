package com.curio.app.ui.kids

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.curio.app.util.CameraFileProvider
import java.io.File
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.curio.app.R
import com.curio.app.domain.model.ChatMode
import com.curio.app.domain.model.MessageRole
import com.curio.app.domain.model.QuizState
import com.curio.app.domain.model.Subject
import com.curio.app.ui.common.MascotState
import com.curio.app.ui.common.MascotView
import com.curio.app.ui.theme.BubbleChild
import com.curio.app.ui.theme.BubbleChildText
import com.curio.app.ui.theme.BubbleCurio
import com.curio.app.ui.theme.BubbleCurioText
import com.curio.app.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var textInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    // ── Photo picker state ─────────────────────────────────────────────────
    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraLaunch by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) pendingPhotoUri?.let { viewModel.processPhoto(it) }
        pendingPhotoUri = null
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.processPhoto(it) }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingCameraLaunch) {
            pendingCameraLaunch = false
            val uri = createPhotoUri(context)
            pendingPhotoUri = uri
            takePictureLauncher.launch(uri)
        }
    }

    // ── OCR pre-fill ───────────────────────────────────────────────────────
    LaunchedEffect(uiState.pendingOcrText) {
        if (uiState.pendingOcrText != null) {
            textInput = uiState.pendingOcrText!!
            viewModel.consumeOcrText()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.toggleListening() else viewModel.onMicPermissionDenied()
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.chat_back)
                )
            }
            Text(
                text = stringResource(R.string.chat_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            // Subject chip — only shown when a specific subject was selected
            if (uiState.subject != Subject.OTHER) {
                SuggestionChip(
                    onClick = {},
                    label = {
                        Text(
                            text = subjectEmoji(uiState.subject) + " " + uiState.subject.displayName,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.padding(end = 4.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = subjectColor(uiState.subject).copy(alpha = 0.18f)
                    )
                )
            }
            // Live star count for this session
            if (uiState.starsThisSession > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    repeat(uiState.starsThisSession) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            MascotView(
                state = when {
                    uiState.isListening -> MascotState.LISTENING
                    uiState.isThinking -> MascotState.THINKING
                    uiState.isSpeaking -> MascotState.SPEAKING
                    else -> MascotState.IDLE
                },
                modifier = Modifier.size(48.dp)
            )
        }

        // Mode toggle — Homework Help (Socratic) vs Ask Anything (Direct)
        ChatModeToggle(
            mode = uiState.chatMode,
            onToggle = { viewModel.toggleMode() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 4.dp)
        )

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            items(uiState.messages) { message ->
                val isUser = message.role == MessageRole.USER
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (isUser) BubbleChild else BubbleCurio,
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (isUser) 20.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 20.dp
                        ),
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .semantics {
                                contentDescription = if (isUser)
                                    "Your message: ${message.content}"
                                else
                                    "Curio says: ${message.content}"
                            }
                    ) {
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isUser) BubbleChildText else BubbleCurioText,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
            if (uiState.isThinking) {
                item {
                    Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(32.dp)
                                .padding(start = 8.dp),
                            strokeWidth = 3.dp
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Error messages
        uiState.errorMessage?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        uiState.imageError?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // Quiz offer banner — slides up above input when 5+ AI replies reached
        QuizOfferBanner(
            quizState = uiState.quizState,
            onAccept = { viewModel.acceptQuiz() },
            onDismiss = { viewModel.dismissQuiz() }
        )

        // Input area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Photo button
            IconButton(
                onClick = { showPhotoSheet = true },
                enabled = !uiState.isProcessingImage && !uiState.isThinking,
                modifier = Modifier.size(56.dp)
            ) {
                if (uiState.isProcessingImage) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = stringResource(R.string.photo_button_description),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            VoiceButton(
                onTap = {
                    if (uiState.isListening) {
                        viewModel.toggleListening()
                    } else {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                            == PackageManager.PERMISSION_GRANTED
                        ) {
                            viewModel.toggleListening()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                isListening = uiState.isListening,
                size = 56.dp,
                modifier = Modifier.size(56.dp)
            )
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.text_input_hint)) },
                shape = RoundedCornerShape(24.dp),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (textInput.isNotBlank()) {
                        viewModel.sendMessage(textInput)
                        textInput = ""
                    }
                })
            )
            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        viewModel.sendMessage(textInput)
                        textInput = ""
                    }
                },
                enabled = textInput.isNotBlank() && !uiState.isThinking
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = stringResource(R.string.send_button_description),
                    tint = if (textInput.isNotBlank()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline
                )
            }
        }
    }

    // Photo source picker sheet
    if (showPhotoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Text(
                text = stringResource(R.string.photo_sheet_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(stringResource(R.string.photo_take)) },
                leadingContent = {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    showPhotoSheet = false
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED
                    ) {
                        val uri = createPhotoUri(context)
                        pendingPhotoUri = uri
                        takePictureLauncher.launch(uri)
                    } else {
                        pendingCameraLaunch = true
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.photo_gallery)) },
                leadingContent = {
                    Icon(Icons.Default.Image, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    showPhotoSheet = false
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Quiz overlay — covers entire screen for Generating / InProgress / Results states
    QuizOverlay(
        quizState = uiState.quizState,
        onAnswer = { viewModel.answerQuestion(it) },
        onNext = { viewModel.nextQuestion() },
        onFinish = { viewModel.finishQuiz() },
        onDismiss = { viewModel.dismissQuiz() }
    )

    if (uiState.isTimeLimitReached) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Text(
                    text = "⏰",
                    style = MaterialTheme.typography.displayLarge
                )
                Text(
                    text = "Time's up for today!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Great learning session! Come back tomorrow for more.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
                Button(onClick = onBack) {
                    Text("Go Home")
                }
            }
        }
    }
    } // end Box
}

private fun createPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "curio_photos").also { it.mkdirs() }
    val file = File.createTempFile("photo_", ".jpg", dir)
    return CameraFileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun subjectEmoji(subject: Subject): String = when (subject) {
    Subject.MATH -> "🔢"
    Subject.ENGLISH -> "📖"
    Subject.SCIENCE -> "🔬"
    Subject.GK -> "🌍"
    Subject.STORIES -> "📚"
    Subject.SOCIAL_STUDIES -> "🏛️"
    Subject.STATISTICS -> "📊"
    Subject.OTHER -> "🌐"
}

private fun subjectColor(subject: Subject): Color = when (subject) {
    Subject.MATH -> Color(0xFF1565C0)
    Subject.ENGLISH -> Color(0xFF2E7D32)
    Subject.SCIENCE -> Color(0xFF6A1B9A)
    Subject.GK -> Color(0xFFE65100)
    Subject.STORIES -> Color(0xFFAD1457)
    Subject.SOCIAL_STUDIES -> Color(0xFF4E342E)
    Subject.STATISTICS -> Color(0xFF00695C)
    Subject.OTHER -> Color(0xFF455A64)
}

@Composable
private fun ChatModeToggle(
    mode: ChatMode,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSocratic = mode == ChatMode.SOCRATIC
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = isSocratic,
            onClick = { if (!isSocratic) onToggle() },
            label = { Text(stringResource(R.string.mode_homework)) },
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = "Homework Help mode — Curio guides you to the answer" },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        FilterChip(
            selected = !isSocratic,
            onClick = { if (isSocratic) onToggle() },
            label = { Text(stringResource(R.string.mode_ask)) },
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = "Ask Anything mode — Curio gives you direct answers" },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        )
    }
}
