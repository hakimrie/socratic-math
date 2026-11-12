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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import id.gurusobat.socraticmath.data.ScaffoldingLevel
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
    var showProblemBankSheet by remember { mutableStateOf(false) }
    var showWhiteboardSheet by remember { mutableStateOf(false) }
    var showFaseMenu by remember { mutableStateOf(false) }
    var showTopicMenu by remember { mutableStateOf(false) }
    var showScaffoldMenu by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Auto-scroll when new messages or streaming chunks arrive
    LaunchedEffect(viewModel.messages.size, viewModel.messages.lastOrNull()?.text) {
        if (viewModel.messages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.messages.lastIndex)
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
            .background(GuruSobatColors.KertasBuku)
    ) {
        // 1. Curriculum & Socratic Control Ribbon
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    // Fase Dropdown Chip
                    Box {
                        AssistChip(
                            onClick = { showFaseMenu = true },
                            label = {
                                Text(
                                    "${viewModel.currentFase.emoji} ${viewModel.currentFase.code} (${viewModel.currentFase.grades})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = GuruSobatColors.LangitSoft,
                                labelColor = GuruSobatColors.BiruIndigo
                            ),
                            border = null
                        )
                        DropdownMenu(
                            expanded = showFaseMenu,
                            onDismissRequest = { showFaseMenu = false }
                        ) {
                            KurikulumRepository.fases.forEach { fase ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${fase.emoji} ${fase.code} (${fase.grades}) — ${fase.title}", fontSize = 13.sp)
                                    },
                                    onClick = {
                                        viewModel.selectFase(fase)
                                        showFaseMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Topic Dropdown Chip
                    Box {
                        AssistChip(
                            onClick = { showTopicMenu = true },
                            label = {
                                Text(
                                    viewModel.currentTopic.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp
                                )
                            }
                        )
                        DropdownMenu(
                            expanded = showTopicMenu,
                            onDismissRequest = { showTopicMenu = false }
                        ) {
                            viewModel.currentFase.topics.forEach { topic ->
                                DropdownMenuItem(
                                    text = { Text(topic.name, fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.selectTopic(topic)
                                        showTopicMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Scaffolding Level Chip
                    Box {
                        AssistChip(
                            onClick = { showScaffoldMenu = true },
                            label = { Text(viewModel.activeScaffolding.label, fontSize = 11.sp) }
                        )
                        DropdownMenu(
                            expanded = showScaffoldMenu,
                            onDismissRequest = { showScaffoldMenu = false }
                        ) {
                            ScaffoldingLevel.entries.forEach { level ->
                                DropdownMenuItem(
                                    text = { Text(level.label, fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.activeScaffolding = level
                                        showScaffoldMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Bank Soal Button
                    AssistChip(
                        onClick = { showProblemBankSheet = true },
                        leadingIcon = {
                            Icon(
                                Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Bank Soal",
                                modifier = Modifier.size(15.dp),
                                tint = GuruSobatColors.KunyitNusantara
                            )
                        },
                        label = {
                            Text(strings.bankSoalBtn, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = GuruSobatColors.KunyitSoft,
                            labelColor = Color(0xFF92400E)
                        ),
                        border = null
                    )

                    IconButton(
                        onClick = { viewModel.resetWithWelcomeMessage() },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = strings.newSessionDesc,
                            tint = GuruSobatColors.SlateMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2. Socratic 4-Stage Learning Stepper
                SocraticProgressStepper(activeStage = viewModel.socraticStage)
            }
        }

        // 3. Chat Stream Area
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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

        // 4. Socratic Quick Prompts & Math Symbol Dock + Composer
        Surface(
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                // One-Click Socratic Scaffolding Prompts
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    strings.quickPrompts.forEach { (label, prompt) ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier.clickable(enabled = !viewModel.isStreaming) {
                                viewModel.sendStudentMessage(prompt)
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quick Math Symbol Dock
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    val mathSymbols = listOf("+", "−", "×", "÷", "=", "x", "y", "²", "³", "√(", "π", "(", ")")
                    mathSymbols.forEach { sym ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GuruSobatColors.KertasBuku,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.clickable {
                                inputText += sym
                            }
                        ) {
                            Text(
                                text = sym,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Multimodal Action Row + Input Field
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Camera Button
                    IconButton(
                        onClick = { cameraLauncher.launch(null) },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background( Color(0xFFF1F5F9))
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "Foto Soal Matematika",
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(19.dp)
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
                            .background(Color(0xFFF1F5F9))
                    ) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = "Pilih Gambar Soal",
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Whiteboard Scratchpad Button
                    IconButton(
                        onClick = { showWhiteboardSheet = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GuruSobatColors.LangitSoft)
                    ) {
                        Icon(
                            Icons.Default.Draw,
                            contentDescription = "Papan Coretan Matematika",
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(19.dp)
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
                                color = GuruSobatColors.SlateMuted
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GuruSobatColors.BiruIndigo,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedContainerColor = GuruSobatColors.KertasBuku,
                            unfocusedContainerColor = GuruSobatColors.KertasBuku
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    // Send Button
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendStudentMessage(inputText)
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank() && !viewModel.isStreaming,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && !viewModel.isStreaming)
                                    GuruSobatColors.BiruIndigo
                                else
                                    Color(0xFFCBD5E1)
                            )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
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

    // Interactive Math Whiteboard Bottom Sheet
    if (showWhiteboardSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWhiteboardSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            WhiteboardScratchpadSheet(
                viewModel = viewModel,
                onSendToTutor = {
                    showWhiteboardSheet = false
                    viewModel.renderWhiteboardAndSend()
                }
            )
        }
    }
}

@Composable
private fun SocraticProgressStepper(activeStage: Int) {
    val strings = LocalAppStrings.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        strings.stages.forEachIndexed { idx, label ->
            val num = idx + 1
            val isActive = num <= activeStage
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isActive) GuruSobatColors.ZamrudSoft else Color(0xFFF1F5F9),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = if (num == activeStage) FontWeight.Bold else FontWeight.Medium,
                    color = if (isActive) Color(0xFF065F46) else GuruSobatColors.SlateMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onSpeak: () -> Unit
) {
    val isUser = message.isUser
    Row(
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!isUser) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(GuruSobatColors.BiruIndigo)
            ) {
                Text("📐", fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = if (isUser) 18.dp else 4.dp,
                topEnd = if (isUser) 4.dp else 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) GuruSobatColors.BiruIndigo else Color.White
            ),
            border = if (isUser) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 0.dp else 1.dp),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Live Hybrid Inference Source Badge on Assistant Messages
                if (!isUser && message.sourceType != null) {
                    val (bg, fg, icon) = when (message.sourceType) {
                        InferenceSourceType.ON_DEVICE -> Triple(GuruSobatColors.ZamrudSoft, Color(0xFF065F46), "🟢")
                        InferenceSourceType.IN_CLOUD -> Triple(GuruSobatColors.LangitSoft, GuruSobatColors.BiruIndigo, "☁️")
                        InferenceSourceType.CLOUD_VISION -> Triple(GuruSobatColors.LangitSoft, GuruSobatColors.BiruIndigo, "📷")
                        InferenceSourceType.GUARDRAIL -> Triple(GuruSobatColors.KunyitSoft, Color(0xFF92400E), "🛡️")
                        InferenceSourceType.LOCAL_SIMULATION -> Triple(Color(0xFFF1F5F9), Color(0xFF334155), "⚡")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = bg
                        ) {
                            Text(
                                text = "$icon ${message.sourceType.label}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        if (!message.isStreaming) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (message.latencyMs != null) {
                                    Text(
                                        text = "${message.latencyMs}ms",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = GuruSobatColors.SlateMuted,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onSpeak,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Bacakan Suara",
                                        tint = GuruSobatColors.SlateMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Attached Bitmap (if user uploaded photo or whiteboard)
                if (message.attachedBitmap != null) {
                    if (!message.attachmentLabel.isNullOrBlank()) {
                        Text(
                            text = "📎 ${message.attachmentLabel}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUser) Color(0xFFDBEAFE) else GuruSobatColors.BiruIndigo,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Image(
                        bitmap = message.attachedBitmap.asImageBitmap(),
                        contentDescription = message.attachmentLabel ?: "Lampiran Matematika",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .padding(bottom = 6.dp)
                    )
                }

                Text(
                    text = if (message.isStreaming && message.text.isEmpty()) LocalAppStrings.current.streamingPlaceholder else message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else GuruSobatColors.TintaSamudra
                )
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GuruSobatColors.KertasBuku),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
                                    else -> GuruSobatColors.LangitSoft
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
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        if (!prob.akmStimulus.isNullOrBlank()) {
                            Text(
                                text = prob.akmStimulus,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF065F46),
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
private fun WhiteboardScratchpadSheet(
    viewModel: GuruSobatViewModel,
    onSendToTutor: () -> Unit
) {
    val activePoints = remember { mutableStateListOf<Offset>() }
    val palette = listOf(
        Color(0xFF1E3A8A) to "Biru",
        Color(0xFF0F172A) to "Hitam",
        Color(0xFFDC2626) to "Merah",
        Color(0xFF059669) to "Hijau"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val strings = LocalAppStrings.current
            Column {
                Text(
                    text = strings.whiteboardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.whiteboardSubtitle,
                    fontSize = 11.sp,
                    color = GuruSobatColors.SlateMuted
                )
            }
            Row {
                IconButton(
                    onClick = {
                        if (viewModel.whiteboardStrokes.isNotEmpty()) {
                            viewModel.whiteboardStrokes.removeAt(viewModel.whiteboardStrokes.lastIndex)
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                }
                IconButton(
                    onClick = { viewModel.whiteboardStrokes.clear() }
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "Bersihkan")
                }
            }
        }

        // Color selector row
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            palette.forEach { (col, name) ->
                val selected = viewModel.penColor == col
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(col)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) GuruSobatColors.KunyitNusantara else Color.LightGray,
                            shape = CircleShape
                        )
                        .clickable { viewModel.penColor = col }
                )
            }
        }

        // Drawing Canvas with Notebook Grid
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.5.dp, Color(0xFFCBD5E1), RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(viewModel.penColor, viewModel.penStrokeWidth) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                activePoints.clear()
                                activePoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints.add(change.position)
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    viewModel.whiteboardStrokes.add(
                                        WhiteboardStroke(
                                            points = activePoints.toList(),
                                            color = viewModel.penColor,
                                            strokeWidth = viewModel.penStrokeWidth
                                        )
                                    )
                                    activePoints.clear()
                                }
                            }
                        )
                    }
            ) {
                val step = 28.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(
                        color = GuruSobatColors.GridLine,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(
                        color = GuruSobatColors.GridLine,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += step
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
                drawPointsPath(activePoints, viewModel.penColor, viewModel.penStrokeWidth)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSendToTutor,
            enabled = viewModel.whiteboardStrokes.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.BiruIndigo),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(LocalAppStrings.current.whiteboardSendBtn, fontWeight = FontWeight.Bold)
        }
    }
}
