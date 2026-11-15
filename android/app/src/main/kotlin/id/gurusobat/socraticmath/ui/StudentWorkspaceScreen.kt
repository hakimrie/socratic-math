package id.gurusobat.socraticmath.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.ChatMessage
import id.gurusobat.socraticmath.data.InferenceSourceType
import id.gurusobat.socraticmath.data.KurikulumRepository
import id.gurusobat.socraticmath.data.LocalAppStrings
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
    var inputText by remember { mutableStateOf("") }
    var showMathPalette by remember { mutableStateOf(false) }
    var showProblemBankSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showFaseMenu by remember { mutableStateOf(false) }
    var showTopicMenu by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Auto-scroll when new messages arrive (only if more than initial welcome message)
    LaunchedEffect(viewModel.messages.size, viewModel.messages.lastOrNull()?.text) {
        if (viewModel.messages.size > 1) {
            listState.animateScrollToItem(viewModel.messages.size - 1)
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
                prompt = inputText.ifBlank { "Bimbing saya memahami soal pada foto ini langkah demi langkah tanpa memberi jawaban akhir." }
            )
            inputText = ""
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
                            prompt = inputText.ifBlank { "Bimbing saya memahami langkah awal soal matematika pada gambar ini." }
                        )
                        inputText = ""
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
    ) {
        // 1. Stitch Connected 4-Step Inquiry Workflow Strip
        SocraticConnectedStepper(activeStage = viewModel.socraticStage)

        // 2. PINNED Topic & Curriculum Bar (Always visible at top, never scrolled away!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            StitchProblemContextCard(
                viewModel = viewModel,
                showFaseMenu = showFaseMenu,
                onShowFaseMenuChange = { showFaseMenu = it },
                showTopicMenu = showTopicMenu,
                onShowTopicMenuChange = { showTopicMenu = it },
                onOpenProblemBank = { showProblemBankSheet = true },
                onOpenHistory = { showHistorySheet = true }
            )
        }

        // 3. Scrollable Socratic Dialogue Stream
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(viewModel.messages, key = { it.id }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    onSpeak = { viewModel.speakMessage(msg.text) }
                )
            }
        }

        // 3. Stitch Sticky Bottom Composer Sheet
        Surface(
            color = GuruSobatColors.Surface.copy(alpha = 0.96f),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Row 1: Quick Inquiry Suggestions & Math Symbol Toggle
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    // Math Symbol Keyboard Toggle
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (showMathPalette) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerHigh,
                        modifier = Modifier.clickable { showMathPalette = !showMathPalette }
                    ) {
                        Text(
                            text = if (showMathPalette) "⌨ fx" else "∑ fx",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (showMathPalette) Color.White else GuruSobatColors.BiruIndigo,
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
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = pillBg,
                            modifier = Modifier.clickable(enabled = !viewModel.isStreaming) {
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

                // Row 2: Stitch Math Symbol Assistant Palette (Collapsible)
                if (showMathPalette) {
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
                                        .clickable { inputText += sym }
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

                // Row 3: Stitch Rounded-2xl Multimodal & Text Input Bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        // Scratchpad Tab Shortcut Button
                        IconButton(
                            onClick = { viewModel.activeTab = WorkspaceTab.SCRATCHPAD },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                Icons.Default.Draw,
                                contentDescription = strings.whiteboardDesc,
                                tint = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Camera Capture Button
                        IconButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = strings.cameraDesc,
                                tint = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Gallery Picker Button
                        IconButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                Icons.Default.Image,
                                contentDescription = strings.galleryDesc,
                                tint = GuruSobatColors.SlateMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Text Input
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    strings.inputPlaceholder,
                                    fontSize = 13.sp,
                                    color = GuruSobatColors.Outline
                                )
                            },
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        // Stitch Upward-Arrow Rounded-XL Send Button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (inputText.isNotBlank() && !viewModel.isStreaming)
                                        GuruSobatColors.BiruIndigo
                                    else
                                        GuruSobatColors.BiruIndigo.copy(alpha = 0.45f)
                                )
                                .clickable(enabled = inputText.isNotBlank() && !viewModel.isStreaming) {
                                    viewModel.sendStudentMessage(inputText)
                                    inputText = ""
                                }
                        ) {
                            Icon(
                                Icons.Default.ArrowUpward,
                                contentDescription = strings.sendDesc,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Problem Bank Bottom Sheet
    if (showProblemBankSheet) {
        ModalBottomSheet(
            onDismissRequest = { showProblemBankSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            ProblemBankSheetContent(
                viewModel = viewModel,
                onSelectProblem = { problem ->
                    showProblemBankSheet = false
                    viewModel.startNewSessionWithProblem(problem)
                }
            )
        }
    }

    // Session History Bottom Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            SessionHistorySheetContent(
                viewModel = viewModel,
                onStartNewSession = {
                    showHistorySheet = false
                    viewModel.startNewSession()
                },
                onSelectSession = { saved ->
                    showHistorySheet = false
                    viewModel.loadSavedSession(saved)
                }
            )
        }
    }
}

@Composable
private fun SocraticConnectedStepper(activeStage: Int) {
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

                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isCurrent -> GuruSobatColors.BiruIndigo
                        isCompleted -> GuruSobatColors.ZamrudSoft
                        else -> Color.Transparent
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
                            color = when {
                                isCurrent -> Color.White
                                isCompleted -> GuruSobatColors.OnTertiaryFixed
                                else -> GuruSobatColors.SlateMuted
                            }
                        )
                    }
                }

                if (idx < strings.stages.lastIndex) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (isCompleted) GuruSobatColors.BiruIndigo else GuruSobatColors.OutlineVariant,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StitchProblemContextCard(
    viewModel: GuruSobatViewModel,
    showFaseMenu: Boolean,
    onShowFaseMenuChange: (Boolean) -> Unit,
    showTopicMenu: Boolean,
    onShowTopicMenuChange: (Boolean) -> Unit,
    onOpenProblemBank: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                // Fase Selector Pill
                Box {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GuruSobatColors.KunyitSoft,
                        modifier = Modifier.clickable { onShowFaseMenuChange(true) }
                    ) {
                        Text(
                            text = "${viewModel.currentFase.code} ▾",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.OnSecondaryFixed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showFaseMenu,
                        onDismissRequest = { onShowFaseMenuChange(false) }
                    ) {
                        KurikulumRepository.fases.forEach { fase ->
                            DropdownMenuItem(
                                text = {
                                    Text("${fase.emoji} ${fase.code} (${fase.grades}) — ${fase.title}", fontSize = 13.sp)
                                },
                                onClick = {
                                    viewModel.selectFase(fase)
                                    onShowFaseMenuChange(false)
                                }
                            )
                        }
                    }
                }

                // Topic Selector Pill
                Box {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GuruSobatColors.SurfaceContainerHigh,
                        modifier = Modifier.clickable { onShowTopicMenuChange(true) }
                    ) {
                        Text(
                            text = "${viewModel.currentTopic.name} ▾",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GuruSobatColors.BiruIndigo,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showTopicMenu,
                        onDismissRequest = { onShowTopicMenuChange(false) }
                    ) {
                        viewModel.currentFase.topics.forEach { topic ->
                            DropdownMenuItem(
                                text = { Text(topic.name, fontSize = 13.sp) },
                                onClick = {
                                    viewModel.selectTopic(topic)
                                    onShowTopicMenuChange(false)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Bank Soal Button
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GuruSobatColors.LangitSoft,
                    modifier = Modifier.clickable { onOpenProblemBank() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = strings.bankSoalBtn,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.bankSoalBtn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo
                        )
                    }
                }

                // Session History Button
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.clickable { onOpenHistory() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = strings.historyBtn,
                            tint = GuruSobatColors.SlateMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        if (viewModel.sessionHistory.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${viewModel.sessionHistory.size}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.BiruIndigo
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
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
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(GuruSobatColors.BiruIndigoContainer)
            ) {
                Icon(
                    Icons.Default.Psychology,
                    contentDescription = null,
                    tint = Color(0xFF90A8FF),
                    modifier = Modifier.size(18.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 2.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp
                ),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Column {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Header Row: "Guru Sokratik" + Telemetry Pulse Badge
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

                            val src = message.sourceType ?: InferenceSourceType.ON_DEVICE
                            val isNano = src == InferenceSourceType.ON_DEVICE || src == InferenceSourceType.LOCAL_SIMULATION
                            val badgeText = buildString {
                                append(if (isNano) "Nano" else "Cloud")
                                if (message.latencyMs != null) {
                                    append(" • ${message.latencyMs}ms")
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isNano) GuruSobatColors.ZamrudSoft.copy(alpha = 0.65f) else GuruSobatColors.SurfaceContainerHigh
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (isNano) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = badgeText,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNano) GuruSobatColors.OnTertiaryFixed else GuruSobatColors.BiruIndigo
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (message.isStreaming && message.text.isEmpty()) strings.streamingPlaceholder else message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }

                    // Stitch Bottom Footer Strip (Pedagogical Direction + TTS Speaker)
                    if (!message.isStreaming) {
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
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = strings.speakDesc,
                                        tint = GuruSobatColors.BiruIndigo,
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
        // 1. Header & Active Problem Reference Chip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(GuruSobatColors.BiruIndigoContainer)
                ) {
                    Icon(
                        Icons.Default.Architecture,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = strings.whiteboardTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.BiruIndigo
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = GuruSobatColors.SurfaceContainerHigh
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(GuruSobatColors.ZamrudNano)
                    )
                    Text(
                        text = strings.whiteboardLiveBadge,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.BiruIndigo
                    )
                }
            }
        }

        // Active Problem Reference Bar (Dynamic from current topic)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = GuruSobatColors.SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = GuruSobatColors.SurfaceContainerHighest
                    ) {
                        Text(
                            text = viewModel.currentFase.code,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = viewModel.currentTopic.sampleProblem,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.TintaSamudra,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. Tool, Color, Undo/Redo & Clear Palette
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
                    text = "ATELIER • ${viewModel.currentFase.code.uppercase()}",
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

@Composable
private fun ProblemBankSheetContent(
    viewModel: GuruSobatViewModel,
    onSelectProblem: (id.gurusobat.socraticmath.data.MathProblem) -> Unit
) {
    val strings = LocalAppStrings.current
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
            text = "${viewModel.currentFase.code} (${viewModel.currentFase.grades}) • ${viewModel.currentTopic.name}",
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

        val problems = viewModel.currentTopic.problems.filter {
            viewModel.activeCategory == ProblemCategory.ALL || it.category == viewModel.activeCategory
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            modifier = Modifier.height(380.dp)
        ) {
            items(problems) { prob ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = GuruSobatColors.SurfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectProblem(prob) }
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

@Composable
private fun SessionHistorySheetContent(
    viewModel: GuruSobatViewModel,
    onStartNewSession: () -> Unit,
    onSelectSession: (SavedSession) -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = strings.historySheetTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = GuruSobatColors.TintaSamudra
            )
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
                modifier = Modifier.height(340.dp)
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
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
                                Text(
                                    text = session.timestampLabel,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = GuruSobatColors.SlateMuted
                                )
                            }
                            Text(
                                text = session.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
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
