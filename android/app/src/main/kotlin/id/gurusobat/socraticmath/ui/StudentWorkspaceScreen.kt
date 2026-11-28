package id.gurusobat.socraticmath.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.ChatMessage
import id.gurusobat.socraticmath.data.InferenceSourceType
import id.gurusobat.socraticmath.data.KurikulumFase
import id.gurusobat.socraticmath.data.KurikulumRepository
import id.gurusobat.socraticmath.data.LocalAppStrings
import id.gurusobat.socraticmath.data.MathProblem
import id.gurusobat.socraticmath.data.MathTopic
import id.gurusobat.socraticmath.data.ProblemCategory
import id.gurusobat.socraticmath.data.WhiteboardStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentWorkspaceScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val haptics = rememberGuruSobatHaptics()
    var inputFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var showMathPalette by remember { mutableStateOf(false) }
    val inputInteractionSource = remember { MutableInteractionSource() }
    val isComposerFocused by inputInteractionSource.collectIsFocusedAsState()

    // Tactile haptics paired with AI streaming start, mastery unlock, and guardrail nudge
    LaunchedEffect(viewModel.isStreaming) {
        if (viewModel.isStreaming) {
            haptics.softTick()
        }
    }
    LaunchedEffect(viewModel.celebrationEventId) {
        if (viewModel.celebrationEventId > 0) {
            haptics.doublePulse()
        }
    }
    LaunchedEffect(viewModel.guardrailEventId) {
        if (viewModel.guardrailEventId > 0) {
            haptics.guardrailBuzz()
        }
    }

    // Append finalized ASR transcript to inputFieldValue
    LaunchedEffect(viewModel.asrFinalText) {
        val finalText = viewModel.consumeAsrFinalText()
        if (!finalText.isNullOrBlank()) {
            val currentText = inputFieldValue.text
            val updated = if (currentText.isBlank()) finalText else "$currentText $finalText"
            inputFieldValue = TextFieldValue(
                text = updated,
                selection = TextRange(updated.length)
            )
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceDictation()
        }
    }

    // Camera capture launcher (Multimodal math problem photo)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.sendBitmapToTutor(
                bitmap = bitmap,
                label = "Foto Kamera Soal Matematika",
                prompt = inputFieldValue.text.ifBlank { "Bimbing saya memahami soal pada foto ini langkah demi langkah tanpa memberi jawaban akhir." }
            )
            inputFieldValue = TextFieldValue("")
        }
    }

    // Photo picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) {
                        viewModel.sendBitmapToTutor(
                            bitmap = bitmap,
                            label = "Gambar Galeri Soal",
                            prompt = inputFieldValue.text.ifBlank { "Bimbing saya memahami langkah awal soal matematika pada gambar ini." }
                        )
                        inputFieldValue = TextFieldValue("")
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Stitch Connected 4-Step Inquiry Workflow Strip with animated transitions
            SocraticConnectedStepper(
                activeStage = viewModel.socraticStage,
                masteryCount = viewModel.masteryCount,
                streakCount = viewModel.streakCount
            )

            // 2. Scrollable Socratic Dialogue Stream keyed per session so switching history chats
            //    completely disposes previous LazyColumn item layers without overlap/ghosting
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
            ) {
                key(viewModel.activeSessionId) {
                    val listState = rememberLazyListState(
                        initialFirstVisibleItemIndex = viewModel.messages.lastIndex.coerceAtLeast(0)
                    )
                    var previousMessageCount by remember { mutableIntStateOf(viewModel.messages.size) }

                    LaunchedEffect(viewModel.messages.size) {
                        if (viewModel.messages.size > previousMessageCount && viewModel.messages.size > 1) {
                            listState.animateScrollToItem(viewModel.messages.lastIndex)
                        }
                        previousMessageCount = viewModel.messages.size
                    }
                    LaunchedEffect(viewModel.messages.lastOrNull()?.text) {
                        if (viewModel.messages.size > 1 && viewModel.isStreaming) {
                            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            if (lastVisible >= viewModel.messages.lastIndex - 1) {
                                listState.scrollToItem(viewModel.messages.lastIndex)
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(viewModel.messages, key = { it.id }) { msg ->
                            val isLatestAi = !msg.isUser && msg.id == viewModel.messages.lastOrNull { !it.isUser }?.id
                            val bubbleAvatarState = when {
                                msg.isStreaming -> viewModel.tutorAvatarState
                                isLatestAi && viewModel.isCelebratingMastery -> TutorAvatarState.CELEBRATING
                                isLatestAi && viewModel.isListening -> TutorAvatarState.LISTENING
                                else -> TutorAvatarState.IDLE
                            }
                            SpringChatBubbleEntrance(
                                isUser = msg.isUser,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = null,
                                    fadeOutSpec = null,
                                    placementSpec = spring(
                                        dampingRatio = 0.8f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            ) {
                                ChatBubbleItem(
                                    message = msg,
                                    avatarState = bubbleAvatarState,
                                    isExpectedLocal = viewModel.isExpectedLocalInference,
                                    isSpeaking = viewModel.isSpeaking && viewModel.speakingMessageId == msg.id,
                                    onSpeak = {
                                        haptics.softTick()
                                        viewModel.speakMessage(msg.id, msg.text)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Morphing Sticky Bottom Composer Sheet
            Surface(
                color = GuruSobatColors.Surface,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Live Voice Listening Ribbon (animated)
                    AnimatedVisibility(
                        visible = viewModel.isListening,
                        enter = expandVertically(spring(dampingRatio = 0.8f)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFDC2626).copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                TutorAvatarStateMachine(
                                    state = TutorAvatarState.LISTENING,
                                    size = 20.dp
                                )
                                Text(
                                    text = viewModel.asrPartialText.ifBlank { strings.listeningLiveBanner },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF991B1B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Row 1: Quick Inquiry Suggestions & Math Symbol Toggle
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        // Math Symbol Keyboard Toggle with animated color + spring press
                        val mathToggleBg by animateColorAsState(
                            targetValue = if (showMathPalette) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerHigh,
                            animationSpec = tween(200),
                            label = "mathToggleBg"
                        )
                        val mathToggleFg by animateColorAsState(
                            targetValue = if (showMathPalette) Color.White else GuruSobatColors.BiruIndigo,
                            animationSpec = tween(200),
                            label = "mathToggleFg"
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = mathToggleBg,
                            modifier = Modifier
                                .springPressScale()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptics.softTick()
                                    showMathPalette = !showMathPalette
                                }
                        ) {
                            Text(
                                text = if (showMathPalette) "⌨ fx" else "∑ fx",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = mathToggleFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        strings.quickPrompts.forEachIndexed { idx, (label, prompt) ->
                            val isFirst = idx == 0
                            val isLast = idx == strings.quickPrompts.lastIndex
                            val pillBg = when {
                                isFirst -> GuruSobatColors.KunyitSoft
                                isLast -> GuruSobatColors.MerahSoft
                                else -> GuruSobatColors.SurfaceContainerHigh
                            }
                            val pillFg = when {
                                isFirst -> GuruSobatColors.OnSecondaryFixed
                                isLast -> Color(0xFF93000A)
                                else -> GuruSobatColors.TintaSamudra
                            }
                            val chipAlpha by animateFloatAsState(
                                targetValue = if (viewModel.isStreaming) 0.55f else 1f,
                                animationSpec = tween(200),
                                label = "chipAlpha"
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = pillBg,
                                modifier = Modifier
                                    .graphicsLayer { alpha = chipAlpha }
                                    .springPressScale(enabled = !viewModel.isStreaming)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !viewModel.isStreaming) {
                                        haptics.confirmTap()
                                        viewModel.sendStudentMessage(prompt)
                                    }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = pillFg,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Row 2: Stitch Math Symbol Assistant Palette (Smoothly Collapsible)
                    AnimatedVisibility(
                        visible = showMathPalette,
                        enter = expandVertically(
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
                        ) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GuruSobatColors.SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(6.dp)
                            ) {
                                val mathSymbols = listOf("+", "−", "×", "÷", "=", "x", "y", "²", "³", "√(", "π", "(", ")")
                                mathSymbols.forEach { sym ->
                                    val isVar = sym == "x" || sym == "y"
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.White,
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .springPressScale(pressedScale = 0.88f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                haptics.softTick()
                                                val currentText = inputFieldValue.text
                                                val selStart = inputFieldValue.selection.min.coerceIn(0, currentText.length)
                                                val selEnd = inputFieldValue.selection.max.coerceIn(0, currentText.length)
                                                val newText = buildString {
                                                    append(currentText, 0, selStart)
                                                    append(sym)
                                                    append(currentText, selEnd, currentText.length)
                                                }
                                                val newCursor = selStart + sym.length
                                                inputFieldValue = TextFieldValue(
                                                    text = newText,
                                                    selection = TextRange(newCursor)
                                                )
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = sym,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isVar) GuruSobatColors.KunyitNusantara else GuruSobatColors.BiruIndigo
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Row 3: Two-Tier Morphing Multimodal & Full-Width Text Input Bar
                    val isExpandedComposer = isComposerFocused || inputFieldValue.text.contains('\n') || inputFieldValue.text.length > 36 || viewModel.isListening
                    val composerCorner by animateDpAsState(
                        targetValue = if (isExpandedComposer) 18.dp else 22.dp,
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                        label = "composerCorner"
                    )
                    val composerElevation by animateDpAsState(
                        targetValue = if (isExpandedComposer) 4.dp else 1.5.dp,
                        animationSpec = tween(220),
                        label = "composerElevation"
                    )
                    val composerBorderColor by animateColorAsState(
                        targetValue = when {
                            viewModel.isListening -> Color(0xFFDC2626).copy(alpha = 0.55f)
                            isComposerFocused -> GuruSobatColors.BiruIndigo.copy(alpha = 0.55f)
                            else -> GuruSobatColors.OutlineVariant.copy(alpha = 0.45f)
                        },
                        animationSpec = tween(220),
                        label = "composerBorderColor"
                    )

                    Surface(
                        shape = RoundedCornerShape(composerCorner),
                        color = Color.White,
                        border = BorderStroke(if (isExpandedComposer) 1.4.dp else 1.dp, composerBorderColor),
                        shadowElevation = composerElevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = 0.8f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Full-width Text Input
                            val displayedFieldValue = if (viewModel.isListening && viewModel.asrPartialText.isNotBlank()) {
                                val combined = if (inputFieldValue.text.isBlank()) viewModel.asrPartialText
                                else "${inputFieldValue.text} ${viewModel.asrPartialText}"
                                TextFieldValue(text = combined, selection = TextRange(combined.length))
                            } else {
                                inputFieldValue
                            }

                            BasicTextField(
                                value = displayedFieldValue,
                                onValueChange = {
                                    if (!viewModel.isListening) {
                                        inputFieldValue = it
                                    }
                                },
                                interactionSource = inputInteractionSource,
                                textStyle = TextStyle(
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp,
                                    color = GuruSobatColors.TintaSamudra
                                ),
                                cursorBrush = SolidColor(GuruSobatColors.BiruIndigo),
                                maxLines = 5,
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 28.dp)
                                    ) {
                                        if (displayedFieldValue.text.isEmpty()) {
                                            Text(
                                                text = if (viewModel.isListening) strings.listeningPlaceholder else strings.inputPlaceholder,
                                                fontSize = 14.sp,
                                                color = if (viewModel.isListening) GuruSobatColors.BiruIndigo else GuruSobatColors.Outline,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)
                            )

                            // Bottom Action Toolbar: Compact Multimodal Tools (Left) + Voice & Send (Right)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp, top = 2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Scratchpad Tab Shortcut Button
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .springPressScale()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GuruSobatColors.SurfaceContainerLow.copy(alpha = 0.7f))
                                            .clickable {
                                                haptics.softTick()
                                                viewModel.activeTab = WorkspaceTab.SCRATCHPAD
                                            }
                                    ) {
                                        Icon(
                                            Icons.Default.Draw,
                                            contentDescription = strings.whiteboardDesc,
                                            tint = GuruSobatColors.BiruIndigo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Camera Capture Button
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .springPressScale()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GuruSobatColors.SurfaceContainerLow.copy(alpha = 0.7f))
                                            .clickable {
                                                haptics.softTick()
                                                cameraLauncher.launch(null)
                                            }
                                    ) {
                                        Icon(
                                            Icons.Default.CameraAlt,
                                            contentDescription = strings.cameraDesc,
                                            tint = GuruSobatColors.BiruIndigo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Gallery Picker Button
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .springPressScale()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GuruSobatColors.SurfaceContainerLow.copy(alpha = 0.7f))
                                            .clickable {
                                                haptics.softTick()
                                                galleryLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                    ) {
                                        Icon(
                                            Icons.Default.Image,
                                            contentDescription = strings.galleryDesc,
                                            tint = GuruSobatColors.SlateMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Morph-to-Waveform On-Device ASR Microphone Button
                                    MorphingVoiceButton(
                                        isListening = viewModel.isListening,
                                        enabled = !viewModel.isStreaming,
                                        contentDescription = if (viewModel.isListening) strings.micStopDesc else strings.micDesc,
                                        onClick = {
                                            haptics.confirmTap()
                                            if (viewModel.isListening) {
                                                viewModel.stopVoiceDictation()
                                            } else {
                                                val hasMicPerm = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (hasMicPerm) {
                                                    viewModel.startVoiceDictation()
                                                } else {
                                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        }
                                    )

                                    // Spring-Animated Upward-Arrow Send Button
                                    val canSend = inputFieldValue.text.isNotBlank() && !viewModel.isStreaming
                                    val sendBg by animateColorAsState(
                                        targetValue = if (canSend) GuruSobatColors.BiruIndigo else GuruSobatColors.BiruIndigo.copy(alpha = 0.40f),
                                        animationSpec = tween(200),
                                        label = "sendBg"
                                    )
                                    val sendScale by animateFloatAsState(
                                        targetValue = if (canSend) 1.0f else 0.92f,
                                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                                        label = "sendScale"
                                    )
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .graphicsLayer {
                                                scaleX = sendScale
                                                scaleY = sendScale
                                            }
                                            .springPressScale(enabled = canSend)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(sendBg)
                                            .clickable(enabled = canSend) {
                                                haptics.confirmTap()
                                                viewModel.sendStudentMessage(inputFieldValue.text)
                                                inputFieldValue = TextFieldValue("")
                                            }
                                    ) {
                                        Icon(
                                            Icons.Default.ArrowUpward,
                                            contentDescription = strings.sendDesc,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Earned Mastery Confetti & Numeric Roll-Up Toast Overlay
        MasteryCelebrationOverlay(
            celebrationEventId = viewModel.celebrationEventId,
            masteryCount = viewModel.masteryCount,
            streakCount = viewModel.streakCount
        )
    }

    // Problem Bank Bottom Sheet
    if (viewModel.showProblemBankSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.showProblemBankSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            ProblemBankSheetContent(
                viewModel = viewModel,
                onSelectProblem = { problem, fase, topic ->
                    viewModel.showProblemBankSheet = false
                    viewModel.startNewSessionWithProblem(problem, fase, topic)
                }
            )
        }
    }

    // Complete Session History Full-Screen Modal
    if (viewModel.showFullHistorySheet) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { viewModel.showFullHistorySheet = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = GuruSobatColors.Surface,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GuruSobatColors.SurfaceContainerHigh,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { viewModel.showFullHistorySheet = false }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = GuruSobatColors.BiruIndigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.allHistoryTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo
                        )
                    }
                    androidx.compose.material3.HorizontalDivider(
                        color = GuruSobatColors.OutlineVariant.copy(alpha = 0.3f)
                    )
                    SessionHistorySheetContent(
                        viewModel = viewModel,
                        onStartNewSession = {
                            viewModel.showFullHistorySheet = false
                            viewModel.startNewSession()
                        },
                        onSelectSession = { saved ->
                            viewModel.showFullHistorySheet = false
                            viewModel.loadSavedSession(saved)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SocraticConnectedStepper(
    activeStage: Int,
    masteryCount: Int = 0,
    streakCount: Int = 0
) {
    val strings = LocalAppStrings.current
    Surface(
        color = GuruSobatColors.SurfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            strings.stages.forEachIndexed { idx, label ->
                val num = idx + 1
                val isCompleted = num < activeStage
                val isCurrent = num == activeStage

                val pillBg by animateColorAsState(
                    targetValue = when {
                        isCurrent -> GuruSobatColors.BiruIndigo
                        isCompleted -> GuruSobatColors.ZamrudSoft
                        else -> Color.Transparent
                    },
                    animationSpec = tween(260),
                    label = "stageBg_$idx"
                )
                val pillTextColor by animateColorAsState(
                    targetValue = when {
                        isCurrent -> Color.White
                        isCompleted -> GuruSobatColors.OnTertiaryFixed
                        else -> GuruSobatColors.SlateMuted
                    },
                    animationSpec = tween(260),
                    label = "stageFg_$idx"
                )
                val pillScale by animateFloatAsState(
                    targetValue = if (isCurrent) 1.04f else 1f,
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                    label = "stageScale_$idx"
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = pillBg,
                    modifier = Modifier.graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "✓ $label" else label,
                            fontSize = 11.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = pillTextColor
                        )
                    }
                }

                if (idx < strings.stages.lastIndex) {
                    val arrowTint by animateColorAsState(
                        targetValue = if (isCompleted) GuruSobatColors.BiruIndigo else GuruSobatColors.OutlineVariant,
                        animationSpec = tween(260),
                        label = "stageArrow_$idx"
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(11.dp)
                    )
                }
            }

            if (masteryCount > 0 || streakCount >= 2) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GuruSobatColors.KunyitSoft
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = GuruSobatColors.KunyitNusantara,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (masteryCount > 0) "$masteryCount★" else "${streakCount}x",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.OnSecondaryFixed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    avatarState: TutorAvatarState,
    isExpectedLocal: Boolean,
    isSpeaking: Boolean,
    onSpeak: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isUser = message.isUser

    if (!isUser) {
        // Stitch AI Socratic Guide Bubble (Left-Aligned)
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TutorAvatarStateMachine(
                state = avatarState,
                size = 34.dp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Card(
                shape = RoundedCornerShape(
                    topStart = 2.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
            ) {
                Column {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Header Row: "Guru Sokratik" + Live Animated Telemetry Pulse Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = strings.socraticTutorLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.BiruIndigo
                            )

                            val src = message.sourceType ?: if (isExpectedLocal) {
                                InferenceSourceType.ON_DEVICE
                            } else {
                                InferenceSourceType.IN_CLOUD
                            }
                            AnimatedTelemetryBadge(
                                sourceType = src,
                                latencyMs = message.latencyMs,
                                isStreaming = message.isStreaming
                            )
                        }

                        val isLocalSource = when (message.sourceType) {
                            InferenceSourceType.ON_DEVICE,
                            InferenceSourceType.LOCAL_SIMULATION,
                            InferenceSourceType.GUARDRAIL -> true
                            InferenceSourceType.IN_CLOUD,
                            InferenceSourceType.CLOUD_VISION -> false
                            null -> isExpectedLocal
                        }

                        SmoothStreamingText(
                            text = message.text,
                            isStreaming = message.isStreaming,
                            isLocalInference = isLocalSource,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }

                    // Stitch Bottom Footer Strip (Pedagogical Direction + TTS Speaker)
                    AnimatedVisibility(
                        visible = !message.isStreaming,
                        enter = expandVertically(spring(dampingRatio = 0.85f)) + fadeIn(tween(220)),
                        exit = shrinkVertically() + fadeOut(tween(120))
                    ) {
                        Surface(
                            color = GuruSobatColors.SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = GuruSobatColors.KunyitNusantara,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.socraticHintFooter,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = GuruSobatColors.SlateMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = onSpeak,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .springPressScale()
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = if (isSpeaking) strings.stopSpeakDesc else strings.speakDesc,
                                        tint = if (isSpeaking) Color(0xFFDC2626) else GuruSobatColors.BiruIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Stitch Student Response Bubble (Right-Aligned)
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 2.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = GuruSobatColors.BiruIndigo),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )

                    // Stitch Embedded Scratchpad / Image Preview Card inside Student Bubble
                    if (message.attachedBitmap != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Draw,
                                            contentDescription = null,
                                            tint = GuruSobatColors.BiruIndigo,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = message.attachmentLabel ?: strings.attachedScratchpadTitle,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.SlateMuted
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = GuruSobatColors.ZamrudSoft
                                    ) {
                                        Text(
                                            text = strings.attachedScratchpadBadge,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.OnTertiaryFixed,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }

                                Image(
                                    bitmap = message.attachedBitmap.asImageBitmap(),
                                    contentDescription = message.attachmentLabel,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GuruSobatColors.SurfaceContainerLow)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(top = 3.dp, end = 4.dp)
            ) {
                Text(
                    text = "Baru saja",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = GuruSobatColors.Outline
                )
                Icon(
                    Icons.Default.DoneAll,
                    contentDescription = null,
                    tint = GuruSobatColors.BiruIndigo,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

/**
 * Tab 2: Interactive Math Scratchpad ("Atelier Coretan")
 * Starts as a clean, full-height empty millimeter scratchpad where the student can write,
 * highlight, erase, undo/redo, clear the page, and send their work to Guru-Sobat Vision.
 */
@Composable
fun InteractiveScratchpadScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val activePoints = remember { mutableStateListOf<Offset>() }
    var activeTool by remember { mutableIntStateOf(0) } // 0: Pen, 1: Highlighter, 2: Eraser
    var selectedBaseColor by remember { mutableStateOf(Color(0xFF131B2E)) }

    val palette = listOf(
        Color(0xFF131B2E) to "Tinta Slate",
        Color(0xFF1E3A8A) to "Cobalt Indigo",
        Color(0xFFBA1A1A) to "Merah Kurikulum",
        Color(0xFF004A32) to "Zamrud Solusi"
    )

    val effectiveColor = when (activeTool) {
        1 -> selectedBaseColor.copy(alpha = 0.30f) // Highlighter
        2 -> Color.White                           // Eraser
        else -> selectedBaseColor                  // Pen
    }
    val effectiveStrokeWidth = when (activeTool) {
        1 -> 24f // Highlighter
        2 -> 34f // Eraser
        else -> 8f // Pen
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Tool, Color, Undo/Redo & Clear Palette
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
            ) {
                // Tool Selector: Pen (0), Highlighter (1), Eraser (2)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GuruSobatColors.SurfaceContainerLow
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(3.dp)
                    ) {
                        val tools = listOf(
                            Icons.Default.Edit to "Pena",
                            Icons.Default.Brush to "Stabilo",
                            Icons.Default.Clear to "Hapus"
                        )
                        tools.forEachIndexed { index, (icon, desc) ->
                            val selected = activeTool == index
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) GuruSobatColors.BiruIndigo else Color.Transparent)
                                    .clickable { activeTool = index }
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = desc,
                                    tint = if (selected) Color.White else GuruSobatColors.SlateMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // 4 Ink Color Swatches
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    palette.forEach { (col, _) ->
                        val selected = selectedBaseColor == col && activeTool != 2
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) GuruSobatColors.KunyitNusantara else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (activeTool == 2) activeTool = 0
                                    selectedBaseColor = col
                                }
                        )
                    }
                }

                // Undo, Redo, Grid Toggle & Clear All
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GuruSobatColors.SurfaceContainerLow
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(3.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = viewModel.whiteboardStrokes.isNotEmpty()) {
                                    viewModel.undoWhiteboardStroke()
                                }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                tint = if (viewModel.whiteboardStrokes.isNotEmpty()) GuruSobatColors.TintaSamudra else GuruSobatColors.OutlineVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = viewModel.redoStrokes.isNotEmpty()) {
                                    viewModel.redoWhiteboardStroke()
                                }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Redo",
                                tint = if (viewModel.redoStrokes.isNotEmpty()) GuruSobatColors.TintaSamudra else GuruSobatColors.OutlineVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (viewModel.showMillimeterGrid) GuruSobatColors.SurfaceContainerHigh else Color.Transparent
                                )
                                .clickable { viewModel.showMillimeterGrid = !viewModel.showMillimeterGrid }
                        ) {
                            Icon(
                                Icons.Default.Grid4x4,
                                contentDescription = "Grid Millimeter",
                                tint = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Full-Height Empty Millimeter Scratchpad Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.dp, GuruSobatColors.SurfaceContainerHighest, RoundedCornerShape(14.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeTool, effectiveColor, effectiveStrokeWidth) {
                        val eraseRadiusPx = 28.dp.toPx()
                        detectDragGestures(
                            onDragStart = { offset ->
                                if (activeTool == 2) {
                                    // Erase any stroke near touch point
                                    viewModel.whiteboardStrokes.removeAll { stroke ->
                                        stroke.points.any { pt -> (pt - offset).getDistance() <= eraseRadiusPx }
                                    }
                                } else {
                                    activePoints.clear()
                                    activePoints.add(offset)
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                if (activeTool == 2) {
                                    viewModel.whiteboardStrokes.removeAll { stroke ->
                                        stroke.points.any { pt -> (pt - pos).getDistance() <= eraseRadiusPx }
                                    }
                                } else {
                                    activePoints.add(pos)
                                }
                            },
                            onDragEnd = {
                                if (activeTool != 2 && activePoints.isNotEmpty()) {
                                    viewModel.addWhiteboardStroke(
                                        WhiteboardStroke(
                                            points = activePoints.toList(),
                                            color = effectiveColor,
                                            strokeWidth = effectiveStrokeWidth
                                        )
                                    )
                                    activePoints.clear()
                                }
                            }
                        )
                    }
            ) {
                if (viewModel.showMillimeterGrid) {
                    val subStep = 8.dp.toPx()
                    var sx = 0f
                    while (sx <= size.width) {
                        drawLine(
                            color = GuruSobatColors.GridSubLine,
                            start = Offset(sx, 0f),
                            end = Offset(sx, size.height),
                            strokeWidth = 0.7f
                        )
                        sx += subStep
                    }
                    var sy = 0f
                    while (sy <= size.height) {
                        drawLine(
                            color = GuruSobatColors.GridSubLine,
                            start = Offset(0f, sy),
                            end = Offset(size.width, sy),
                            strokeWidth = 0.7f
                        )
                        sy += subStep
                    }

                    val majorStep = 40.dp.toPx()
                    var mx = 0f
                    while (mx <= size.width) {
                        drawLine(
                            color = GuruSobatColors.GridLine,
                            start = Offset(mx, 0f),
                            end = Offset(mx, size.height),
                            strokeWidth = 1.4f
                        )
                        mx += majorStep
                    }
                    var my = 0f
                    while (my <= size.height) {
                        drawLine(
                            color = GuruSobatColors.GridLine,
                            start = Offset(0f, my),
                            end = Offset(size.width, my),
                            strokeWidth = 1.4f
                        )
                        my += majorStep
                    }
                }

                fun drawPointsPath(pts: List<Offset>, color: Color, width: Float) {
                    if (pts.isEmpty()) return
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (pt in pts.drop(1)) {
                            lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                viewModel.whiteboardStrokes.forEach { stroke ->
                    drawPointsPath(stroke.points, stroke.color, stroke.strokeWidth)
                }
                if (activeTool != 2) {
                    drawPointsPath(activePoints, effectiveColor, effectiveStrokeWidth)
                }
            }

            // Subtle Empty-State Hint (Disappears immediately when user draws)
            if (viewModel.whiteboardStrokes.isEmpty() && activePoints.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.Draw,
                        contentDescription = null,
                        tint = GuruSobatColors.BiruIndigo.copy(alpha = 0.25f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = strings.whiteboardSubtitle,
                        fontSize = 12.sp,
                        color = GuruSobatColors.SlateMuted.copy(alpha = 0.65f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Corner Watermark
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Icon(
                    Icons.Default.Explore,
                    contentDescription = null,
                    tint = GuruSobatColors.BiruIndigo.copy(alpha = 0.20f),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "ATELIER CORETAN",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.BiruIndigo.copy(alpha = 0.22f)
                )
            }

            // Stroke Count Indicator (only shown when user has drawn on the page)
            if (viewModel.whiteboardStrokes.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GuruSobatColors.SurfaceContainerHigh.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${viewModel.whiteboardStrokes.size} ${strings.whiteboardStepsDetected}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo
                        )
                    }
                }
            }
        }

        // 4. Bottom Action Row: Clear Canvas & Send to Guru-Sobat
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (viewModel.whiteboardStrokes.isNotEmpty()) GuruSobatColors.MerahSoft else GuruSobatColors.SurfaceContainer,
                modifier = Modifier
                    .height(46.dp)
                    .clickable(enabled = viewModel.whiteboardStrokes.isNotEmpty()) {
                        viewModel.clearWhiteboard()
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = if (viewModel.whiteboardStrokes.isNotEmpty()) Color(0xFF93000A) else GuruSobatColors.Outline,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.whiteboardClearBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (viewModel.whiteboardStrokes.isNotEmpty()) Color(0xFF93000A) else GuruSobatColors.Outline
                    )
                }
            }

            Button(
                onClick = { viewModel.renderWhiteboardAndSend() },
                enabled = viewModel.whiteboardStrokes.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.BiruIndigo),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Text(
                    text = strings.whiteboardSendBtn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
            }
        }
    }
}

private data class ProblemBankEntry(
    val fase: KurikulumFase,
    val topic: MathTopic,
    val problem: MathProblem
)

private data class GradeProblemSection(
    val fase: KurikulumFase,
    val entries: List<ProblemBankEntry>
)

@Composable
private fun ProblemBankSheetContent(
    viewModel: GuruSobatViewModel,
    onSelectProblem: (MathProblem, KurikulumFase, MathTopic) -> Unit
) {
    val strings = LocalAppStrings.current
    val groupedSections = remember(viewModel.activeCategory) {
        KurikulumRepository.fases.mapNotNull { fase ->
            val matchingEntries = fase.topics.flatMap { topic ->
                topic.problems
                    .filter { viewModel.activeCategory == ProblemCategory.ALL || it.category == viewModel.activeCategory }
                    .map { prob -> ProblemBankEntry(fase = fase, topic = topic, problem = prob) }
            }
            if (matchingEntries.isNotEmpty()) GradeProblemSection(fase = fase, entries = matchingEntries) else null
        }
    }
    val totalProblems = groupedSections.sumOf { it.entries.size }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = strings.bankSoalTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = GuruSobatColors.TintaSamudra
        )
        Text(
            text = "$totalProblems ${strings.bankSoalCountSuffix} • ${strings.bankSoalGradeSpan}",
            fontSize = 12.sp,
            color = GuruSobatColors.SlateMuted,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            ProblemCategory.entries.forEach { cat ->
                FilterChip(
                    selected = viewModel.activeCategory == cat,
                    onClick = { viewModel.activeCategory = cat },
                    label = { Text(strings.categories[cat] ?: cat.label, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            modifier = Modifier.height(460.dp)
        ) {
            groupedSections.forEachIndexed { sectionIndex, section ->
                item(key = "grade_header_${section.fase.id}") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (sectionIndex == 0) 2.dp else 10.dp, bottom = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${section.fase.emoji} ${section.fase.grades}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GuruSobatColors.TintaSamudra
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GuruSobatColors.SurfaceContainerHigh
                            ) {
                                Text(
                                    text = section.fase.code,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GuruSobatColors.SlateMuted,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${section.entries.size} ${strings.bankSoalCountSuffix}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = GuruSobatColors.SlateMuted
                        )
                    }
                }

                items(
                    items = section.entries,
                    key = { entry -> "${entry.fase.id}_${entry.topic.id}_${entry.problem.title}" }
                ) { entry ->
                    val prob = entry.problem
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GuruSobatColors.SurfaceContainerLow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectProblem(prob, entry.fase, entry.topic) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = prob.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = GuruSobatColors.TintaSamudra,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when (prob.category) {
                                        ProblemCategory.NUSANTARA -> GuruSobatColors.KunyitSoft
                                        ProblemCategory.AKM -> GuruSobatColors.ZamrudSoft
                                        else -> GuruSobatColors.SurfaceContainerHigh
                                    }
                                ) {
                                    Text(
                                        text = prob.level,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GuruSobatColors.TintaSamudra,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = entry.topic.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = GuruSobatColors.SlateMuted,
                                modifier = Modifier.padding(top = 2.dp)
                            )

                            if (!prob.culturalContext.isNullOrBlank()) {
                                Text(
                                    text = "🏛️ ${prob.culturalContext}",
                                    fontSize = 11.sp,
                                    color = GuruSobatColors.KunyitNusantara,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            if (!prob.akmStimulus.isNullOrBlank()) {
                                Text(
                                    text = prob.akmStimulus,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = GuruSobatColors.ZamrudNano,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }

                            Text(
                                text = prob.question,
                                fontSize = 13.sp,
                                color = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionHistorySheetContent(
    viewModel: GuruSobatViewModel,
    onStartNewSession: () -> Unit,
    onSelectSession: (SavedSession) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var sessionPendingDelete by remember { mutableStateOf<SavedSession?>(null) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = strings.historySheetTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = GuruSobatColors.TintaSamudra,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (viewModel.sessionHistory.isNotEmpty()) {
                TextButton(
                    onClick = { showDeleteAllDialog = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = GuruSobatColors.MerahIntervensi,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = strings.deleteAllHistoryBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.MerahIntervensi
                    )
                }
            }
            Button(
                onClick = onStartNewSession,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GuruSobatColors.BiruIndigo,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.newSessionBtn,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (viewModel.sessionHistory.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GuruSobatColors.SurfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = strings.historyEmptyText,
                    fontSize = 13.sp,
                    color = GuruSobatColors.SlateMuted,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(viewModel.sessionHistory, key = { it.id }) { session ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GuruSobatColors.SurfaceContainerLow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSession(session) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GuruSobatColors.KunyitSoft
                                    ) {
                                        Text(
                                            text = "${session.faseCode} • ${session.topicName}",
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.OnSecondaryFixed,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = session.timestampLabel,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = GuruSobatColors.SlateMuted,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                IconButton(
                                    onClick = { sessionPendingDelete = session },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = strings.deleteSessionDesc,
                                        tint = GuruSobatColors.SlateMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = session.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GuruSobatColors.TintaSamudra,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    sessionPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { sessionPendingDelete = null },
            containerColor = GuruSobatColors.Surface,
            title = {
                Text(
                    text = strings.deleteSessionDialogTitle,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
            },
            text = {
                Text(
                    text = strings.deleteSessionDialogBody,
                    color = GuruSobatColors.SlateMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSavedSession(target)
                        sessionPendingDelete = null
                    }
                ) {
                    Text(
                        text = strings.confirmDeleteBtn,
                        color = GuruSobatColors.MerahIntervensi,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionPendingDelete = null }) {
                    Text(text = strings.cancelBtn, color = GuruSobatColors.SlateMuted)
                }
            }
        )
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            containerColor = GuruSobatColors.Surface,
            title = {
                Text(
                    text = strings.deleteAllHistoryDialogTitle,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
            },
            text = {
                Text(
                    text = strings.deleteAllHistoryDialogBody,
                    color = GuruSobatColors.SlateMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllChatHistory()
                        showDeleteAllDialog = false
                    }
                ) {
                    Text(
                        text = strings.confirmDeleteBtn,
                        color = GuruSobatColors.MerahIntervensi,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text(text = strings.cancelBtn, color = GuruSobatColors.SlateMuted)
                }
            }
        )
    }
}
