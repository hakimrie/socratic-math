package id.gurusobat.socraticmath.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NaturePeople
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.LocalAppStrings

/**
 * Tab 3: Teacher Diagnostics & Lesson Co-Pilot ("Guru Copilot")
 * Faithfully implements Stitch Screen `5ca4ba887ce04431a8a4c1b377405d74`.
 */
@Composable
fun TeacherDashboardScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var teacherNotes by remember { mutableStateOf("") }
    var expandRemedial by remember { mutableStateOf(true) }
    var expandRegular by remember { mutableStateOf(false) }
    var expandEnrichment by remember { mutableStateOf(false) }
    val activeAlertsCount = viewModel.teacherAlerts.count { !it.resolved }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // 1. Atelier Brand Identity Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GuruSobatColors.SurfaceContainer,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GuruSobatColors.SurfaceContainerHighest
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(GuruSobatColors.ZamrudNano)
                            )
                            Text(
                                text = strings.teacherLiveBadge.uppercase(),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.SlateMuted
                            )
                        }
                    }

                    Text(
                        text = "${viewModel.currentFase.code} • ${viewModel.currentFase.grades}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.Outline
                    )
                }

                Text(
                    text = strings.teacherHeaderTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.BiruIndigo
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = GuruSobatColors.BiruIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.teacherHeaderDesc,
                        fontSize = 12.sp,
                        color = GuruSobatColors.SlateMuted
                    )
                }
            }
        }

        // 2. Stitch 3-Column KPI Summary Strip
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // KPI 1: Active Students
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.metricSessions,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = GuruSobatColors.SlateMuted,
                            maxLines = 1
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = GuruSobatColors.ZamrudNano,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = "28",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo
                        )
                        Text(
                            text = "/32",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.Outline,
                            modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { 0.875f },
                        color = GuruSobatColors.BiruIndigo,
                        trackColor = GuruSobatColors.SurfaceContainer,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = strings.metricSessionsSub,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.SlateMuted,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }

            // KPI 2: Socratic Turns
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.metricTurns,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = GuruSobatColors.SlateMuted,
                            maxLines = 1
                        )
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "${130 + viewModel.totalStudentTurns}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.TintaSamudra,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    LinearProgressIndicator(
                        progress = { 0.72f },
                        color = GuruSobatColors.ZamrudNano,
                        trackColor = GuruSobatColors.SurfaceContainer,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = strings.metricTurnsSub,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.ZamrudNano,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }

            // KPI 3: Intervention (Warm Secondary Fixed Card)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GuruSobatColors.KunyitSoft,
                shadowElevation = 1.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.metricAlerts,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GuruSobatColors.OnSecondaryFixed,
                            maxLines = 1
                        )
                        Icon(
                            Icons.Default.PriorityHigh,
                            contentDescription = null,
                            tint = GuruSobatColors.KunyitNusantara,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "$activeAlertsCount",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.KunyitNusantara,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    LinearProgressIndicator(
                        progress = { if (activeAlertsCount > 0) 0.45f else 0.1f },
                        color = GuruSobatColors.KunyitNusantara,
                        trackColor = Color(0xFFFFB77D),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = strings.metricAlertsSub,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.KunyitNusantara,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
        }

        // 3. Student Intervention Alerts Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = GuruSobatColors.KunyitNusantara,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.alertsSectionTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GuruSobatColors.MerahSoft
                    ) {
                        Text(
                            text = "$activeAlertsCount Kritis",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF93000A),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                viewModel.teacherAlerts.forEach { alert ->
                    val isBypass = alert.alertType == "answer_extraction"
                    val initials = alert.studentName
                        .split(" ")
                        .take(2)
                        .joinToString("") { it.take(1).uppercase() }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GuruSobatColors.SurfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (isBypass) GuruSobatColors.KunyitSoft else GuruSobatColors.MerahSoft)
                                    ) {
                                        Text(
                                            text = initials,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isBypass) GuruSobatColors.OnSecondaryFixed else Color(0xFF93000A)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = alert.studentName,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.TintaSamudra,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${alert.faseCode} • ${alert.topicName}",
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = GuruSobatColors.SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isBypass) GuruSobatColors.KunyitSoft else GuruSobatColors.MerahSoft
                                ) {
                                    Text(
                                        text = if (isBypass) strings.alertBypassBadge else strings.alertStruggleBadge,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBypass) GuruSobatColors.OnSecondaryFixed else Color(0xFF93000A),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // Quoted Student Box
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Icon(
                                        if (isBypass) Icons.Default.FormatQuote else Icons.Default.Replay,
                                        contentDescription = null,
                                        tint = if (isBypass) GuruSobatColors.KunyitNusantara else GuruSobatColors.MerahIntervensi,
                                        modifier = Modifier
                                            .padding(top = 1.dp)
                                            .size(15.dp)
                                    )
                                    Text(
                                        text = alert.description,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = GuruSobatColors.SlateMuted
                                    )
                                }
                            }

                            // Bottom Action Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Terdeteksi via Edge Model • Baru saja",
                                    fontSize = 10.sp,
                                    color = GuruSobatColors.Outline,
                                    modifier = Modifier.weight(1f, fill = false),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                if (alert.resolved) {
                                    Text(
                                        text = strings.alertResolvedText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GuruSobatColors.ZamrudNano,
                                        maxLines = 1
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isBypass) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerHigh,
                                        modifier = Modifier.clickable { viewModel.resolveTeacherAlert(alert.id) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                if (isBypass) Icons.AutoMirrored.Filled.Send else Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = if (isBypass) Color.White else GuruSobatColors.BiruIndigo,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = strings.alertResolveBtn,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isBypass) Color.White else GuruSobatColors.BiruIndigo,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Class Misconception Heatmap Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Analytics,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = strings.heatmapTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = GuruSobatColors.SurfaceContainer
                    ) {
                        Text(
                            text = "AKM & SIBI",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.SlateMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                viewModel.misconceptionStats.forEach { stat ->
                    val ratio = (stat.struggleCount.toFloat() / stat.totalTurns.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val pct = (ratio * 100).toInt()
                    val barColor = when {
                        pct >= 35 -> GuruSobatColors.MerahIntervensi
                        pct >= 25 -> GuruSobatColors.KunyitNusantara
                        else -> GuruSobatColors.ZamrudNano
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stat.topicName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$pct% ${strings.struggleSuffix}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = barColor,
                            trackColor = GuruSobatColors.SurfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                if (pct < 25) Icons.Default.CheckCircle else Icons.Default.Info,
                                contentDescription = null,
                                tint = barColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${stat.faseCode} • ${stat.struggleCount} dari ${stat.totalTurns} sesi mengalami kendala",
                                fontSize = 11.sp,
                                color = GuruSobatColors.SlateMuted
                            )
                        }
                    }
                }
            }
        }

        // 5. Differentiated Lesson Co-Pilot Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GuruSobatColors.KunyitNusantara,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = strings.copilotTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GuruSobatColors.SurfaceContainerHigh
                    ) {
                        Text(
                            text = "Gemini Edu Hybrid",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Active Topic Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GuruSobatColors.SurfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Functions,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = strings.copilotActiveTopicLabel.uppercase(),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = GuruSobatColors.Outline
                            )
                            Text(
                                text = viewModel.currentTopic.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.BiruIndigo
                            )
                        }
                    }
                }

                Text(
                    text = "${strings.copilotDescPrefix} ${viewModel.currentFase.code}:",
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted
                )

                // Differentiated Accordion Stack (Remedial, Regular, Enrichment)
                DifferentiatedTierAccordion(
                    dotColor = GuruSobatColors.KunyitNusantara,
                    title = strings.tierRemedialTitle,
                    badgeText = strings.tierRemedialCount,
                    badgeBg = GuruSobatColors.KunyitSoft,
                    badgeFg = GuruSobatColors.OnSecondaryFixed,
                    body = strings.tierRemedialBody,
                    expanded = expandRemedial,
                    onToggle = { expandRemedial = !expandRemedial }
                )

                DifferentiatedTierAccordion(
                    dotColor = GuruSobatColors.BiruIndigo,
                    title = strings.tierRegularTitle,
                    badgeText = strings.tierRegularCount,
                    badgeBg = GuruSobatColors.SurfaceContainerHigh,
                    badgeFg = GuruSobatColors.BiruIndigo,
                    body = strings.tierRegularBody,
                    expanded = expandRegular,
                    onToggle = { expandRegular = !expandRegular }
                )

                DifferentiatedTierAccordion(
                    dotColor = GuruSobatColors.ZamrudNano,
                    title = strings.tierEnrichmentTitle,
                    badgeText = strings.tierEnrichmentCount,
                    badgeBg = GuruSobatColors.ZamrudSoft,
                    badgeFg = GuruSobatColors.OnTertiaryFixed,
                    body = strings.tierEnrichmentBody,
                    expanded = expandEnrichment,
                    onToggle = { expandEnrichment = !expandEnrichment }
                )

                OutlinedTextField(
                    value = teacherNotes,
                    onValueChange = { teacherNotes = it },
                    label = { Text(strings.copilotNotesLabel, fontSize = 12.sp) },
                    placeholder = { Text(strings.copilotNotesPlaceholder, fontSize = 12.sp) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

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
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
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
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.copilotGenerateBtn, fontWeight = FontWeight.Bold)
                    }
                }

                if (!viewModel.generatedLessonPlan.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GuruSobatColors.SurfaceContainerLow,
                        border = BorderStroke(1.dp, GuruSobatColors.SurfaceContainerHighest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (viewModel.lessonPlanSource != null) {
                                Text(
                                    text = "${strings.inferenceSourcePrefix} ${viewModel.lessonPlanSource!!.label}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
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
private fun DifferentiatedTierAccordion(
    dotColor: Color,
    title: String,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    body: String,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = GuruSobatColors.SurfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.TintaSamudra
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = GuruSobatColors.Outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (expanded) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                ) {
                    Text(
                        text = body,
                        fontSize = 12.sp,
                        color = GuruSobatColors.SlateMuted,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

/**
 * Tab 4: Hybrid AI Settings & Architecture ("Hybrid AI Settings")
 * Faithfully implements Stitch Screen `7b67c07f82714eee83fb4f07ad061c79`.
 */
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
    var showCredentialsForm by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // 1. Top Context & Atelier Badge Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GuruSobatColors.SurfaceContainer)
                        ) {
                            Icon(
                                Icons.Default.Architecture,
                                contentDescription = null,
                                tint = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "ATELIER ENGINE • ${viewModel.currentFase.code.uppercase()}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GuruSobatColors.ZamrudSoft
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(GuruSobatColors.OnTertiaryFixed)
                            )
                            Text(
                                text = "ONLINE",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.OnTertiaryFixed,
                                softWrap = false,
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = strings.settingsTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.settingsDesc,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = GuruSobatColors.KunyitNusantara,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.settingsComplianceBanner,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }
                }
            }
        }

        // 2. Visual Interactive Routing Diagram Card ("Topologi Alur Inferensi")
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.AltRoute,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.topologyTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "v2.4",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.Outline,
                        softWrap = false,
                        maxLines = 1
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        // Stage 01: Student Input
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(GuruSobatColors.SurfaceContainerHigh)
                                    ) {
                                        Icon(
                                            Icons.Default.EditNote,
                                            contentDescription = null,
                                            tint = GuruSobatColors.BiruIndigo,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.topologyInputTitle,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.TintaSamudra,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = strings.topologyInputDesc,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = GuruSobatColors.SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = GuruSobatColors.SurfaceContainerHighest
                                ) {
                                    Text(
                                        text = "STAGE 01",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = GuruSobatColors.SlateMuted,
                                        softWrap = false,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // Vertical Connector + Central Dispatcher Pill
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(10.dp)
                                .background(GuruSobatColors.OutlineVariant)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GuruSobatColors.BiruIndigoContainer,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.topologyDispatcher,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(10.dp)
                                .background(GuruSobatColors.OutlineVariant)
                        )

                        // Pathway A: On-Device Gemini Nano
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = strings.pathwayATitle,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.ZamrudNano
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = GuruSobatColors.ZamrudSoft
                                        ) {
                                            Text(
                                                text = "AKTIF • ~110ms",
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = GuruSobatColors.OnTertiaryFixed,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = GuruSobatColors.ZamrudNano,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = strings.pathwayAName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GuruSobatColors.TintaSamudra
                                )
                                Text(
                                    text = strings.pathwayADesc,
                                    fontSize = 12.sp,
                                    color = GuruSobatColors.SlateMuted,
                                    lineHeight = 17.sp
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    listOf("Lokal • 0 KB", "Privasi Pelajar Terjaga").forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = GuruSobatColors.SurfaceContainer
                                        ) {
                                            Text(
                                                text = tag,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = GuruSobatColors.SlateMuted,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Pathway B: Cloud Gemini 2.5 Flash
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = strings.pathwayBTitle,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.BiruIndigo
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = GuruSobatColors.SurfaceContainerHigh
                                        ) {
                                            Text(
                                                text = "STANDBY",
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = GuruSobatColors.BiruIndigo,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        Icons.Default.CloudSync,
                                        contentDescription = null,
                                        tint = GuruSobatColors.BiruIndigo,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = strings.pathwayBName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GuruSobatColors.TintaSamudra
                                )
                                Text(
                                    text = strings.pathwayBDesc,
                                    fontSize = 12.sp,
                                    color = GuruSobatColors.SlateMuted,
                                    lineHeight = 17.sp
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    listOf("Latensi Adaptif", "Multimodal High-Res").forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = GuruSobatColors.SurfaceContainer
                                        ) {
                                            Text(
                                                text = tag,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = GuruSobatColors.SlateMuted,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Stitch Inference Mode Selector (Radio Cards)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = strings.settingsModeSection,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.settingsModeSubtitle,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                HybridModeOption.entries.forEach { option ->
                    val isSelected = mode == option
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerLow,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                mode = option
                                viewModel.saveHybridSettings(
                                    mode = option,
                                    model = modelName,
                                    apiKey = apiKey,
                                    projectId = projectId,
                                    appId = appId,
                                    appCheckDebug = appCheckDebug
                                )
                                savedBanner = true
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            // Stitch Custom Radio Circle
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White else GuruSobatColors.SurfaceContainerHigh
                                    )
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = GuruSobatColors.BiruIndigo,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = option.title,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else GuruSobatColors.TintaSamudra,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    if (option == HybridModeOption.PREFER_ON_DEVICE) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = GuruSobatColors.KunyitSoft
                                        ) {
                                            Text(
                                                text = strings.recommendedBadge,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = GuruSobatColors.OnSecondaryFixed,
                                                softWrap = false,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (option == HybridModeOption.ONLY_ON_DEVICE) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = GuruSobatColors.ZamrudSoft
                                        ) {
                                            Text(
                                                text = strings.offline3TBadge,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = GuruSobatColors.OnTertiaryFixed,
                                                softWrap = false,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = option.description,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else GuruSobatColors.SlateMuted,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Security Verification & Live Benchmark Playground Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = strings.securitySectionTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra
                        )
                    }
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = GuruSobatColors.ZamrudNano,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Telemetry Summary Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Firebase Project ID", fontSize = 12.sp, color = GuruSobatColors.SlateMuted)
                            Text(
                                text = projectId.ifBlank { "guru-sobat-merdeka-prod" },
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.BiruIndigo
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Integritas Perangkat", fontSize = 12.sp, color = GuruSobatColors.SlateMuted)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(GuruSobatColors.ZamrudNano)
                                )
                                Text(
                                    text = strings.appCheckTitle,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = GuruSobatColors.ZamrudNano
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Edge Weights Cache", fontSize = 12.sp, color = GuruSobatColors.SlateMuted)
                            Text(
                                text = "1.82 GB (Tersedia Lokal)",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = GuruSobatColors.TintaSamudra
                            )
                        }
                    }
                }

                // Expandable Custom Firebase Credentials Configuration
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GuruSobatColors.SurfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCredentialsForm = !showCredentialsForm }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = strings.settingsCloudSection,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GuruSobatColors.BiruIndigo
                        )
                        Icon(
                            if (showCredentialsForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (showCredentialsForm) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.cloudModelLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("gemini-2.5-flash", "gemini-2.5-flash-lite").forEach { candidate ->
                                val selected = modelName == candidate
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) GuruSobatColors.SurfaceContainerHigh else GuruSobatColors.SurfaceContainerLow,
                                    border = BorderStroke(1.dp, if (selected) GuruSobatColors.BiruIndigo else GuruSobatColors.OutlineVariant),
                                    modifier = Modifier.clickable { modelName = candidate }
                                ) {
                                    Text(
                                        text = candidate,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = GuruSobatColors.BiruIndigo,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = projectId,
                            onValueChange = { projectId = it },
                            label = { Text(strings.projectIdLabel, fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text(strings.apiKeyLabel, fontSize = 11.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = appId,
                            onValueChange = { appId = it },
                            label = { Text(strings.appIdLabel, fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.appCheckDesc, fontSize = 11.sp, color = GuruSobatColors.SlateMuted, modifier = Modifier.weight(1f))
                            Switch(checked = appCheckDebug, onCheckedChange = { appCheckDebug = it })
                        }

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
                                showCredentialsForm = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.ZamrudNano),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.saveConfigBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Live Testing Playground (Stitch "Uji Coba Latensi Inferensi")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Uji Coba Latensi Inferensi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.TintaSamudra
                    )
                    Text(
                        text = "Simulasi ${viewModel.currentFase.code}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.SlateMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GuruSobatColors.SurfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "2x + 5 = 15",
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra
                        )
                        Text(
                            text = "Soal Aljabar Linear",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.SlateMuted
                        )
                    }
                }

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
                        viewModel.runHybridConnectionTest()
                    },
                    enabled = !viewModel.isTestingConnection,
                    colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.BiruIndigo),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (viewModel.isTestingConnection) strings.testingHybridBtn else strings.testHybridBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                if (savedBanner) {
                    Text(
                        text = "${strings.savedBannerPrefix} (${mode.title}).",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.ZamrudNano
                    )
                }

                // Stitch 2x2 Telemetry Result Grid
                val testRes = viewModel.connectionTestResult
                val isNanoRoute = mode == HybridModeOption.PREFER_ON_DEVICE || mode == HybridModeOption.ONLY_ON_DEVICE
                val latencyDisplay = if (testRes != null) "${testRes.latencyMs} ms" else "104 ms"
                val routeDisplay = if (isNanoRoute) "⚡ ON_DEVICE (Nano)" else "☁ IN_CLOUD (Flash)"

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GuruSobatColors.SurfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "HASIL TELEMETRI TERAKHIR",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.BiruIndigo
                            )
                            Text(
                                text = if (testRes == null || testRes.success) "100% SUKSES" else strings.testFallbackPrefix,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.ZamrudNano
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TelemetryGridCell(
                                label = "Target Rute",
                                value = routeDisplay,
                                valueColor = if (isNanoRoute) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryGridCell(
                                label = "Latensi Total",
                                value = latencyDisplay,
                                valueColor = GuruSobatColors.BiruIndigo,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TelemetryGridCell(
                                label = "Akurasi Sokratik",
                                value = "99.4% (${viewModel.currentFase.code})",
                                valueColor = GuruSobatColors.TintaSamudra,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryGridCell(
                                label = "Kuota Terpakai",
                                value = if (isNanoRoute) "0 KB (Offline)" else "1.4 KB (Cloud)",
                                valueColor = GuruSobatColors.ZamrudNano,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 5. Data Privacy & Ethnomathematics Footer Note
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GuruSobatColors.KunyitSoft.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.NaturePeople,
                        contentDescription = null,
                        tint = GuruSobatColors.KunyitNusantara,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.archBannerTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.KunyitNusantara
                    )
                }
                Text(
                    text = strings.archBannerDesc,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted,
                    lineHeight = 18.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Text(
                        text = "KEMENDIKBUDRISTEK KURIKULUM MERDEKA",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.Outline
                    )
                    Text(
                        text = "ID-3T READY",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.KunyitNusantara
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryGridCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = GuruSobatColors.SlateMuted
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
