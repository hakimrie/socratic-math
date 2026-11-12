package id.gurusobat.socraticmath.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.LocalAppStrings

@Composable
fun TeacherDashboardScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var teacherNotes by remember { mutableStateOf("") }
    val activeAlertsCount = viewModel.teacherAlerts.count { !it.resolved }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.KertasBuku)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.teacherHeaderTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.teacherHeaderDesc,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3 KPI Metric Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MetricBox(
                        title = strings.metricSessions,
                        value = "${viewModel.totalSessions}",
                        bg = GuruSobatColors.LangitSoft,
                        fg = GuruSobatColors.BiruIndigo,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = strings.metricTurns,
                        value = "${viewModel.totalStudentTurns}",
                        bg = GuruSobatColors.ZamrudSoft,
                        fg = Color(0xFF065F46),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = strings.metricAlerts,
                        value = "$activeAlertsCount",
                        bg = GuruSobatColors.MerahSoft,
                        fg = GuruSobatColors.MerahIntervensi,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Section 1: Real-Time Intervention Alerts
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = GuruSobatColors.KunyitNusantara,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.alertsSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = GuruSobatColors.TintaSamudra
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                viewModel.teacherAlerts.forEach { alert ->
                    val isBypass = alert.alertType == "answer_extraction"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            alert.resolved -> Color(0xFFF8FAFC)
                            isBypass -> GuruSobatColors.KunyitSoft.copy(alpha = 0.55f)
                            else -> GuruSobatColors.MerahSoft.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                alert.resolved -> Color(0xFFE2E8F0)
                                isBypass -> Color(0xFFFCD34D)
                                else -> Color(0xFFFECDD3)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${alert.studentName} • ${alert.faseCode}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = GuruSobatColors.TintaSamudra
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isBypass) GuruSobatColors.KunyitSoft else GuruSobatColors.MerahSoft
                                ) {
                                    Text(
                                        text = if (isBypass) strings.alertBypassBadge else strings.alertStruggleBadge,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBypass) Color(0xFF92400E) else GuruSobatColors.MerahIntervensi,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Text(
                                text = alert.topicName,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = GuruSobatColors.SlateMuted,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = alert.description,
                                fontSize = 12.sp,
                                color = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                            )

                            if (alert.resolved) {
                                Text(
                                    text = strings.alertResolvedText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GuruSobatColors.ZamrudNano
                                )
                            } else {
                                OutlinedButton(
                                    onClick = { viewModel.resolveTeacherAlert(alert.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(strings.alertResolveBtn, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Misconception Heatmap
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.heatmapTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = GuruSobatColors.TintaSamudra
                )
                Spacer(modifier = Modifier.height(10.dp))

                viewModel.misconceptionStats.forEach { stat ->
                    val ratio = (stat.struggleCount.toFloat() / stat.totalTurns.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val pct = (ratio * 100).toInt()
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${stat.faseCode} • ${stat.topicName}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$pct% ${strings.struggleSuffix} (${stat.struggleCount}/${stat.totalTurns})",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = GuruSobatColors.SlateMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = if (pct >= 35) GuruSobatColors.MerahIntervensi else GuruSobatColors.KunyitNusantara,
                            trackColor = Color(0xFFE2E8F0),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        // Section 3: Kurikulum Merdeka Differentiated Lesson Co-Pilot
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.copilotTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = "${strings.copilotDescPrefix} ${viewModel.currentFase.code} (${viewModel.currentTopic.name}).",
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted,
                    modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                )

                OutlinedTextField(
                    value = teacherNotes,
                    onValueChange = { teacherNotes = it },
                    label = { Text(strings.copilotNotesLabel, fontSize = 12.sp) },
                    placeholder = { Text(strings.copilotNotesPlaceholder, fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        viewModel.generateLessonPlan(
                            fase = viewModel.currentFase,
                            topicName = viewModel.currentTopic.name,
                            teacherNotes = teacherNotes
                        )
                    },
                    enabled = !viewModel.isGeneratingLessonPlan,
                    colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.BiruIndigo),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (viewModel.isGeneratingLessonPlan) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.copilotGenerating)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.copilotGenerateBtn, fontWeight = FontWeight.Bold)
                    }
                }

                if (!viewModel.generatedLessonPlan.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GuruSobatColors.KertasBuku,
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (viewModel.lessonPlanSource != null) {
                                Text(
                                    text = "${strings.inferenceSourcePrefix} ${viewModel.lessonPlanSource!!.label}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GuruSobatColors.ZamrudNano,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Text(
                                text = viewModel.generatedLessonPlan!!,
                                fontSize = 13.sp,
                                color = GuruSobatColors.TintaSamudra
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = fg
            )
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg
            )
        }
    }
}

@Composable
fun HybridAiSettingsScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var mode by remember(viewModel.selectedHybridMode) { mutableStateOf(viewModel.selectedHybridMode) }
    var modelName by remember(viewModel.cloudModelName) { mutableStateOf(viewModel.cloudModelName) }
    var apiKey by remember(viewModel.firebaseApiKey) { mutableStateOf(viewModel.firebaseApiKey) }
    var projectId by remember(viewModel.firebaseProjectId) { mutableStateOf(viewModel.firebaseProjectId) }
    var appId by remember(viewModel.firebaseAppId) { mutableStateOf(viewModel.firebaseAppId) }
    var appCheckDebug by remember(viewModel.enableAppCheckDebug) { mutableStateOf(viewModel.enableAppCheckDebug) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.KertasBuku)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Memory,
                        contentDescription = null,
                        tint = GuruSobatColors.ZamrudNano,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = GuruSobatColors.TintaSamudra
                    )
                }
                Text(
                    text = strings.settingsDesc,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // 1. InferenceMode Selection Cards
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.settingsModeSection,
                    style = MaterialTheme.typography.titleMedium,
                    color = GuruSobatColors.TintaSamudra
                )
                Spacer(modifier = Modifier.height(10.dp))

                HybridModeOption.entries.forEach { option ->
                    val isSelected = mode == option
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) GuruSobatColors.ZamrudSoft.copy(alpha = 0.45f) else GuruSobatColors.KertasBuku,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) GuruSobatColors.ZamrudNano else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { mode = option }
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { mode = option }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = GuruSobatColors.TintaSamudra
                                    )
                                }
                                Text(
                                    text = option.badge,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GuruSobatColors.ZamrudNano,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    text = option.description,
                                    fontSize = 11.sp,
                                    color = GuruSobatColors.SlateMuted,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Cloud Fallback Model & Firebase Credentials
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.settingsCloudSection,
                    style = MaterialTheme.typography.titleMedium,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.settingsCloudNote,
                    fontSize = 11.sp,
                    color = GuruSobatColors.SlateMuted,
                    modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                )

                // Cloud Model Selector Chips
                Text(strings.cloudModelLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    listOf("gemini-2.5-flash", "gemini-2.5-flash-lite").forEach { candidate ->
                        val selected = modelName == candidate
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) GuruSobatColors.LangitSoft else GuruSobatColors.KertasBuku,
                            border = BorderStroke(1.dp, if (selected) GuruSobatColors.LangitFrontier else Color(0xFFCBD5E1)),
                            modifier = Modifier.clickable { modelName = candidate }
                        ) {
                            Text(
                                text = candidate,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = projectId,
                    onValueChange = { projectId = it },
                    label = { Text(strings.projectIdLabel, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text(strings.apiKeyLabel, fontSize = 12.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = appId,
                    onValueChange = { appId = it },
                    label = { Text(strings.appIdLabel, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Firebase App Check Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.appCheckTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.appCheckDesc,
                                fontSize = 11.sp,
                                color = GuruSobatColors.SlateMuted
                            )
                        }
                    }
                    Switch(
                        checked = appCheckDebug,
                        onCheckedChange = { appCheckDebug = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            viewModel.saveHybridSettings(
                                mode = mode,
                                model = modelName,
                                apiKey = apiKey,
                                projectId = projectId,
                                appId = appId,
                                appCheckDebug = appCheckDebug
                            )
                            savedBanner = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.ZamrudNano),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.saveConfigBtn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.saveHybridSettings(
                                mode = mode,
                                model = modelName,
                                apiKey = apiKey,
                                projectId = projectId,
                                appId = appId,
                                appCheckDebug = appCheckDebug
                            )
                            viewModel.runHybridConnectionTest()
                        },
                        enabled = !viewModel.isTestingConnection,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (viewModel.isTestingConnection) strings.testingHybridBtn else strings.testHybridBtn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                if (savedBanner) {
                    Text(
                        text = "${strings.savedBannerPrefix} (${mode.title}).",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.ZamrudNano,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                val testRes = viewModel.connectionTestResult
                if (testRes != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (testRes.success) GuruSobatColors.ZamrudSoft else GuruSobatColors.KunyitSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (testRes.success)
                                    "${strings.testSuccessPrefix} ${testRes.source.label} (${testRes.latencyMs} ms)"
                                else
                                    "${strings.testFallbackPrefix} (${testRes.latencyMs} ms)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = GuruSobatColors.TintaSamudra
                            )
                            Text(
                                text = if (testRes.success) testRes.sampleReply else (testRes.errorDetail ?: ""),
                                fontSize = 11.sp,
                                color = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Nusantara Edu-Edge Architecture Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = GuruSobatColors.TintaSamudra),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.archBannerTitle,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    text = strings.archBannerDesc,
                    fontSize = 12.sp,
                    color = Color(0xFFCBD5E1),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
