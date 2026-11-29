package id.gurusobat.socraticmath.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.LocalAppStrings

/**
 * Tab 3: Teacher Diagnostics & Lesson Co-Pilot ("Guru Copilot")
 * Streamlined, responsive, and aligned cleanly across narrow phones and tablets.
 */
@Composable
fun TeacherDashboardScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val haptics = rememberGuruSobatHaptics()
    val isEn = viewModel.appLanguage == AppLanguage.EN
    val profile = viewModel.currentUserProfile
    var teacherNotes by remember { mutableStateOf("") }
    var expandRemedial by remember { mutableStateOf(true) }
    var expandRegular by remember { mutableStateOf(false) }
    var expandEnrichment by remember { mutableStateOf(false) }
    val activeAlertsCount = viewModel.teacherAlerts.count { !it.resolved }

    val classSummary = remember(profile, isEn) {
        val school = profile?.schoolName?.takeIf { it.isNotBlank() } ?: "SMP Negeri 1"
        val classId = profile?.classId?.takeIf { it.isNotBlank() } ?: "SMP1-7B"
        if (isEn) "$school • Class $classId" else "$school • Kelas $classId"
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        // 1. Streamlined Class Identity Banner (no colliding Fase subtitle)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuruSobatColors.SurfaceContainer,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GuruSobatColors.SurfaceContainerHighest
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                            color = GuruSobatColors.SlateMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Text(
                    text = strings.teacherHeaderTitle,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.BiruIndigo
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = GuruSobatColors.BiruIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = classSummary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = GuruSobatColors.SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. Equal-Height 3-Column KPI Summary Strip (IntrinsicSize.Max guarantees uniform alignment)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            // KPI 1: Active Students
            TeacherKpiCard(
                title = if (isEn) "Active" else "Aktif",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconTint = GuruSobatColors.ZamrudNano,
                value = "28",
                valueSuffix = "/32",
                valueColor = GuruSobatColors.BiruIndigo,
                progress = 0.875f,
                progressColor = GuruSobatColors.BiruIndigo,
                trackColor = GuruSobatColors.SurfaceContainer,
                caption = if (isEn) "87.5% online" else "87,5% aktif",
                captionColor = GuruSobatColors.SlateMuted,
                containerColor = Color.White,
                titleColor = GuruSobatColors.SlateMuted,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // KPI 2: Socratic Turns
            TeacherKpiCard(
                title = if (isEn) "Socratic" else "Sokratik",
                icon = Icons.Default.Psychology,
                iconTint = GuruSobatColors.BiruIndigo,
                value = "${130 + viewModel.totalStudentTurns}",
                valueSuffix = null,
                valueColor = GuruSobatColors.TintaSamudra,
                progress = 0.72f,
                progressColor = GuruSobatColors.ZamrudNano,
                trackColor = GuruSobatColors.SurfaceContainer,
                caption = if (isEn) "Guided" else "Mandiri",
                captionColor = GuruSobatColors.ZamrudNano,
                containerColor = Color.White,
                titleColor = GuruSobatColors.SlateMuted,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            // KPI 3: Intervention Alerts
            TeacherKpiCard(
                title = if (isEn) "Alerts" else "Intervensi",
                icon = Icons.Default.PriorityHigh,
                iconTint = if (activeAlertsCount > 0) GuruSobatColors.KunyitNusantara else GuruSobatColors.ZamrudNano,
                value = "$activeAlertsCount",
                valueSuffix = null,
                valueColor = if (activeAlertsCount > 0) GuruSobatColors.KunyitNusantara else GuruSobatColors.ZamrudNano,
                progress = if (activeAlertsCount > 0) 0.45f else 1f,
                progressColor = if (activeAlertsCount > 0) GuruSobatColors.KunyitNusantara else GuruSobatColors.ZamrudNano,
                trackColor = if (activeAlertsCount > 0) Color(0xFFFFB77D) else GuruSobatColors.ZamrudSoft,
                caption = when {
                    activeAlertsCount == 0 && isEn -> "All clear"
                    activeAlertsCount == 0 -> "Terkendali"
                    isEn -> "Action needed"
                    else -> "Perlu aksi"
                },
                captionColor = if (activeAlertsCount > 0) GuruSobatColors.KunyitNusantara else GuruSobatColors.ZamrudNano,
                containerColor = if (activeAlertsCount > 0) GuruSobatColors.KunyitSoft else Color.White,
                titleColor = if (activeAlertsCount > 0) GuruSobatColors.OnSecondaryFixed else GuruSobatColors.SlateMuted,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // 3. Student Intervention Alerts Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(14.dp)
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
                            color = GuruSobatColors.TintaSamudra,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (activeAlertsCount > 0) GuruSobatColors.MerahSoft else GuruSobatColors.ZamrudSoft
                    ) {
                        Text(
                            text = when {
                                activeAlertsCount == 0 && isEn -> "All Clear"
                                activeAlertsCount == 0 -> "Aman"
                                isEn -> "$activeAlertsCount Urgent"
                                else -> "$activeAlertsCount Kritis"
                            },
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (activeAlertsCount > 0) Color(0xFF93000A) else GuruSobatColors.OnTertiaryFixed,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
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
                        shape = RoundedCornerShape(12.dp),
                        color = GuruSobatColors.SurfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            // Header Row: Avatar + Name + Compact Status Badge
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
                                            .size(30.dp)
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
                                    Text(
                                        text = alert.studentName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GuruSobatColors.TintaSamudra,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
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
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            // Full-width Topic Line (never awkwardly truncated beside the badge)
                            Text(
                                text = alert.topicName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = GuruSobatColors.SlateMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Quoted Student Evidence Box
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Icon(
                                        if (isBypass) Icons.Default.FormatQuote else Icons.Default.Replay,
                                        contentDescription = null,
                                        tint = if (isBypass) GuruSobatColors.KunyitNusantara else GuruSobatColors.MerahIntervensi,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(15.dp)
                                    )
                                    Text(
                                        text = alert.description,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = GuruSobatColors.TintaSamudra
                                    )
                                }
                            }

                            // Clean Footer Action Row
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isEn) "Detected on-device" else "Terdeteksi di perangkat",
                                    fontSize = 11.sp,
                                    color = GuruSobatColors.Outline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                if (alert.resolved) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = GuruSobatColors.ZamrudNano,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = strings.alertResolvedText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GuruSobatColors.ZamrudNano,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isBypass) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerHigh,
                                        modifier = Modifier
                                            .springPressScale()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                haptics.confirmTap()
                                                viewModel.resolveTeacherAlert(alert.id)
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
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
                                                maxLines = 1,
                                                softWrap = false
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
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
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

                viewModel.misconceptionStats.forEachIndexed { idx, stat ->
                    val ratio = (stat.struggleCount.toFloat() / stat.totalTurns.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val pct = (ratio * 100).toInt()
                    val barColor = when {
                        pct >= 35 -> GuruSobatColors.MerahIntervensi
                        pct >= 25 -> GuruSobatColors.KunyitNusantara
                        else -> GuruSobatColors.ZamrudNano
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "$pct%",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = barColor,
                                softWrap = false
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = barColor,
                            trackColor = GuruSobatColors.SurfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                if (pct < 25) Icons.Default.CheckCircle else Icons.Default.Info,
                                contentDescription = null,
                                tint = barColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    "${stat.struggleCount} of ${stat.totalTurns} sessions needed hints"
                                } else {
                                    "${stat.struggleCount} dari ${stat.totalTurns} sesi butuh bantuan"
                                },
                                fontSize = 11.sp,
                                color = GuruSobatColors.SlateMuted
                            )
                        }
                    }
                    if (idx < viewModel.misconceptionStats.lastIndex) {
                        HorizontalDivider(color = GuruSobatColors.SurfaceContainer)
                    }
                }
            }
        }

        // 5. Differentiated Lesson Co-Pilot Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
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

                // Active Topic Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GuruSobatColors.SurfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Functions,
                            contentDescription = null,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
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

                // Differentiated Accordion Stack (Remedial, Regular, Enrichment)
                DifferentiatedTierAccordion(
                    dotColor = GuruSobatColors.KunyitNusantara,
                    title = strings.tierRemedialTitle,
                    badgeText = strings.tierRemedialCount,
                    badgeBg = GuruSobatColors.KunyitSoft,
                    badgeFg = GuruSobatColors.OnSecondaryFixed,
                    body = strings.tierRemedialBody,
                    expanded = expandRemedial,
                    onToggle = {
                        haptics.softTick()
                        expandRemedial = !expandRemedial
                    }
                )

                DifferentiatedTierAccordion(
                    dotColor = GuruSobatColors.BiruIndigo,
                    title = strings.tierRegularTitle,
                    badgeText = strings.tierRegularCount,
                    badgeBg = GuruSobatColors.SurfaceContainerHigh,
                    badgeFg = GuruSobatColors.BiruIndigo,
                    body = strings.tierRegularBody,
                    expanded = expandRegular,
                    onToggle = {
                        haptics.softTick()
                        expandRegular = !expandRegular
                    }
                )

                DifferentiatedTierAccordion(
                    dotColor = GuruSobatColors.ZamrudNano,
                    title = strings.tierEnrichmentTitle,
                    badgeText = strings.tierEnrichmentCount,
                    badgeBg = GuruSobatColors.ZamrudSoft,
                    badgeFg = GuruSobatColors.OnTertiaryFixed,
                    body = strings.tierEnrichmentBody,
                    expanded = expandEnrichment,
                    onToggle = {
                        haptics.softTick()
                        expandEnrichment = !expandEnrichment
                    }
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
                        haptics.confirmTap()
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
                        .springPressScale(enabled = !viewModel.isGeneratingLessonPlan)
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
                                lineHeight = 20.sp,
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
private fun TeacherKpiCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    valueSuffix: String?,
    valueColor: Color,
    progress: Float,
    progressColor: Color,
    trackColor: Color,
    caption: String,
    captionColor: Color,
    containerColor: Color,
    titleColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Text(
                    text = value,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                    maxLines = 1,
                    softWrap = false
                )
                if (!valueSuffix.isNullOrBlank()) {
                    Text(
                        text = valueSuffix,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.Outline,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(top = 6.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = progressColor,
                    trackColor = trackColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = caption,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = captionColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 5.dp)
                )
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
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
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
                        color = GuruSobatColors.TintaSamudra,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.85f)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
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
 * Tab 4: Hybrid AI Settings & Architecture ("Hybrid AI")
 * Simplified for teachers: automatic Firebase `google-services.json` status (no manual API key entry),
 * crisp single-line cloud model selector, responsive routing topology, and live latency benchmark.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HybridAiSettingsScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val haptics = rememberGuruSobatHaptics()
    val isEn = viewModel.appLanguage == AppLanguage.EN

    var mode by remember(viewModel.selectedHybridMode) { mutableStateOf(viewModel.selectedHybridMode) }
    var modelName by remember(viewModel.cloudModelName) { mutableStateOf(viewModel.cloudModelName) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshHybridRuntimeStatus()
    }

    val activeFirebaseProjectId = remember(context, viewModel.firebaseProjectId) {
        val fromApp = runCatching {
            FirebaseApp.getApps(context).firstOrNull()?.options?.projectId
        }.getOrNull()
        fromApp?.takeIf { it.isNotBlank() }
            ?: viewModel.firebaseProjectId.takeIf { it.isNotBlank() }
            ?: (if (isEn) "Offline / Local Only" else "Offline / Lokal")
    }
    val isFirebaseConnected = remember(context) {
        viewModel.hybridRepo.hasFirebaseConfiguration()
    }

    val isNanoPrimary = mode == HybridModeOption.PREFER_ON_DEVICE || mode == HybridModeOption.ONLY_ON_DEVICE
    val isCloudPrimary = mode == HybridModeOption.PREFER_IN_CLOUD || mode == HybridModeOption.ONLY_IN_CLOUD

    fun persistSelection(newMode: HybridModeOption, newModel: String) {
        viewModel.saveHybridSettings(
            mode = newMode,
            model = newModel,
            apiKey = viewModel.firebaseApiKey,
            projectId = viewModel.firebaseProjectId,
            appId = viewModel.firebaseAppId,
            appCheckDebug = viewModel.enableAppCheckDebug
        )
        savedBanner = true
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        // 1. Clean Top Header Card (no redundant Fase badge)
        Card(
            shape = RoundedCornerShape(16.dp),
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            text = "HYBRID EDGE + CLOUD",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.BiruIndigo,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isFirebaseConnected) GuruSobatColors.ZamrudSoft else GuruSobatColors.KunyitSoft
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
                                    .background(if (isFirebaseConnected) GuruSobatColors.OnTertiaryFixed else GuruSobatColors.KunyitNusantara)
                            )
                            Text(
                                text = if (isFirebaseConnected) "ONLINE" else "3T LOCAL",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isFirebaseConnected) GuruSobatColors.OnTertiaryFixed else GuruSobatColors.OnSecondaryFixed,
                                softWrap = false,
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = strings.settingsTitle,
                    fontSize = 19.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.settingsDesc,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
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
                            modifier = Modifier.size(16.dp)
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

        // 2. Inference Routing Topology Card (aligned, single icons, dynamic status, FlowRow tags)
        Card(
            shape = RoundedCornerShape(16.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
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
                        color = GuruSobatColors.TintaSamudra
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        // Stage 01: Student Input
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GuruSobatColors.SurfaceContainerHigh)
                                ) {
                                    Icon(
                                        Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = GuruSobatColors.BiruIndigo,
                                        modifier = Modifier.size(17.dp)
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
                                        fontSize = 11.sp,
                                        color = GuruSobatColors.SlateMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Vertical Connector + Single-Line Dispatcher Pill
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
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Firebase AI Logic Router",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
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
                        TopologyPathwayCard(
                            icon = Icons.Default.Bolt,
                            accentColor = GuruSobatColors.ZamrudNano,
                            roleLabel = if (isEn) "Pathway A • Edge" else "Jalur A • Lokal",
                            statusText = if (isNanoPrimary) (if (isEn) "PRIMARY" else "UTAMA") else "STANDBY",
                            statusBg = if (isNanoPrimary) GuruSobatColors.ZamrudSoft else GuruSobatColors.SurfaceContainerHigh,
                            statusFg = if (isNanoPrimary) GuruSobatColors.OnTertiaryFixed else GuruSobatColors.SlateMuted,
                            modelTitle = strings.pathwayAName,
                            description = strings.pathwayADesc,
                            tags = if (isEn) listOf("0 KB Quota", "On-Device Privacy") else listOf("Kuota 0 KB", "Privasi Lokal")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Pathway B: Cloud Gemini 3.8 Flash
                        TopologyPathwayCard(
                            icon = Icons.Default.CloudSync,
                            accentColor = GuruSobatColors.BiruIndigo,
                            roleLabel = if (isEn) "Pathway B • Cloud" else "Jalur B • Cloud",
                            statusText = if (isCloudPrimary) (if (isEn) "PRIMARY" else "UTAMA") else "FALLBACK",
                            statusBg = if (isCloudPrimary) GuruSobatColors.LangitSoft else GuruSobatColors.SurfaceContainerHigh,
                            statusFg = GuruSobatColors.BiruIndigo,
                            modelTitle = "Cloud $modelName",
                            description = strings.pathwayBDesc,
                            tags = if (isEn) listOf("Adaptive Latency", "Multimodal Vision") else listOf("Latensi Adaptif", "Visi Multimodal")
                        )
                    }
                }
            }
        }

        // 3. Inference Strategy & Cloud Model Selector Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = strings.settingsModeSection,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
                Text(
                    text = strings.settingsModeSubtitle,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted
                )

                HybridModeOption.entries.forEach { option ->
                    val isSelected = mode == option
                    val cardBg by animateColorAsState(
                        targetValue = if (isSelected) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerLow,
                        animationSpec = tween(220),
                        label = "modeBg_${option.id}"
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cardBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .springPressScale(pressedScale = 0.98f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                haptics.confirmTap()
                                mode = option
                                persistSelection(option, modelName)
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else GuruSobatColors.SurfaceContainerHigh)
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
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (option == HybridModeOption.PREFER_ON_DEVICE || option == HybridModeOption.ONLY_ON_DEVICE) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        val isRec = option == HybridModeOption.PREFER_ON_DEVICE
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (isRec) GuruSobatColors.KunyitSoft else GuruSobatColors.ZamrudSoft
                                        ) {
                                            Text(
                                                text = if (isRec) strings.recommendedBadge else strings.offline3TBadge,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isRec) GuruSobatColors.OnSecondaryFixed else GuruSobatColors.OnTertiaryFixed,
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
                                    color = if (isSelected) Color.White.copy(alpha = 0.90f) else GuruSobatColors.SlateMuted,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = GuruSobatColors.SurfaceContainer,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                // Cloud Model Selector (Equal-width, single-line pills — never wraps mid-word!)
                Text(
                    text = strings.cloudModelLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.TintaSamudra
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("gemini-3.8-flash", "gemini-3.5-flash-lite").forEach { candidate ->
                        val selected = modelName == candidate
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) GuruSobatColors.BiruIndigo else GuruSobatColors.SurfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (selected) GuruSobatColors.BiruIndigo else GuruSobatColors.OutlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .springPressScale()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    haptics.confirmTap()
                                    modelName = candidate
                                    persistSelection(mode, candidate)
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = candidate,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else GuruSobatColors.BiruIndigo,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (savedBanner) {
                    Text(
                        text = "${strings.savedBannerPrefix} (${mode.title} • $modelName).",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.ZamrudNano
                    )
                }
            }
        }

        // 4. Environment Verification & Live Latency Test Card (zero manual API key clutter!)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(14.dp)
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
                            color = GuruSobatColors.TintaSamudra,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isFirebaseConnected) GuruSobatColors.ZamrudNano else GuruSobatColors.KunyitNusantara,
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Cleanly Aligned Read-Only Environment Status Box (auto-populated from google-services.json)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        EnvironmentStatusRow(
                            label = "Firebase Project",
                            value = activeFirebaseProjectId,
                            valueColor = GuruSobatColors.BiruIndigo
                        )
                        HorizontalDivider(color = GuruSobatColors.SurfaceContainer)
                        EnvironmentStatusRow(
                            label = if (isEn) "App Integrity" else "Integritas Aplikasi",
                            value = if (isFirebaseConnected) "App Check Active" else "Offline Mode",
                            valueColor = if (isFirebaseConnected) GuruSobatColors.ZamrudNano else GuruSobatColors.KunyitNusantara,
                            dotColor = if (isFirebaseConnected) GuruSobatColors.ZamrudNano else GuruSobatColors.KunyitNusantara
                        )
                        HorizontalDivider(color = GuruSobatColors.SurfaceContainer)
                        EnvironmentStatusRow(
                            label = if (isEn) "Cloud Model" else "Model Cloud",
                            value = modelName,
                            valueColor = GuruSobatColors.TintaSamudra
                        )
                        HorizontalDivider(color = GuruSobatColors.SurfaceContainer)
                        val isNanoAvailable = viewModel.onDeviceNanoStatus.startsWith("AVAILABLE")
                        val isNanoDownloadable = viewModel.onDeviceNanoStatus.startsWith("DOWNLOADABLE")
                        EnvironmentStatusRow(
                            label = "AICore Gemini Nano",
                            value = viewModel.onDeviceNanoStatus,
                            valueColor = if (isNanoAvailable) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo,
                            dotColor = if (isNanoAvailable) GuruSobatColors.ZamrudNano else GuruSobatColors.KunyitNusantara
                        )
                        if (isNanoDownloadable || viewModel.isDownloadingNano) {
                            Button(
                                onClick = {
                                    haptics.confirmTap()
                                    viewModel.triggerOnDeviceNanoDownload()
                                },
                                enabled = !viewModel.isDownloadingNano,
                                colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.ZamrudNano),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                            ) {
                                if (viewModel.isDownloadingNano) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (viewModel.isDownloadingNano) {
                                        if (isEn) "Preparing On-Device Gemini Nano…" else "Menyiapkan Gemini Nano di Perangkat…"
                                    } else {
                                        if (isEn) "Activate / Download Gemini Nano" else "Aktifkan / Unduh Gemini Nano"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        HorizontalDivider(color = GuruSobatColors.SurfaceContainer)
                        EnvironmentStatusRow(
                            label = "Firebase Remote Config",
                            value = if (viewModel.isRemoteConfigSynced) {
                                if (isEn) "Synced Live" else "Tersinkronisasi"
                            } else {
                                if (isEn) "In-App Defaults" else "Default Lokal"
                            },
                            valueColor = if (viewModel.isRemoteConfigSynced) GuruSobatColors.ZamrudNano else GuruSobatColors.SlateMuted
                        )
                    }
                }

                // Live Latency Benchmark Action
                Button(
                    onClick = {
                        haptics.confirmTap()
                        persistSelection(mode, modelName)
                        viewModel.runHybridConnectionTest()
                    },
                    enabled = !viewModel.isTestingConnection,
                    colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.BiruIndigo),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .springPressScale(enabled = !viewModel.isTestingConnection)
                ) {
                    if (viewModel.isTestingConnection) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (viewModel.isTestingConnection) strings.testingHybridBtn else strings.testHybridBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                // Equal-Height 2x2 Telemetry Result Grid (bound to genuine SDK InferenceSource)
                val testRes = viewModel.connectionTestResult
                val latencyDisplay = when {
                    testRes != null -> "${testRes.latencyMs} ms"
                    isEn -> "— (Tap Test)"
                    else -> "— (Klik Uji)"
                }
                val routeDisplay = when {
                    testRes != null -> testRes.source.shortBadge
                    isNanoPrimary -> "PREFER: ON_DEVICE"
                    else -> "PREFER: IN_CLOUD"
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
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
                                text = if (isEn) "LATEST TELEMETRY" else "TELEMETRI TERAKHIR",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GuruSobatColors.BiruIndigo
                            )
                            Text(
                                text = when {
                                    testRes == null -> if (isEn) "READY" else "SIAP"
                                    testRes.success -> "VERIFIED (${testRes.source.name})"
                                    else -> strings.testFallbackPrefix
                                },
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (testRes == null || testRes.success) GuruSobatColors.ZamrudNano else GuruSobatColors.KunyitNusantara
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max)
                        ) {
                            TelemetryGridCell(
                                label = if (isEn) "SDK InferenceSource" else "Sumber Inferensi SDK",
                                value = routeDisplay,
                                valueColor = if (testRes?.source == id.gurusobat.socraticmath.data.InferenceSourceType.ON_DEVICE || (testRes == null && isNanoPrimary)) {
                                    GuruSobatColors.ZamrudNano
                                } else {
                                    GuruSobatColors.BiruIndigo
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            TelemetryGridCell(
                                label = if (isEn) "Measured Latency" else "Latensi Terukur",
                                value = latencyDisplay,
                                valueColor = GuruSobatColors.BiruIndigo,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max)
                        ) {
                            TelemetryGridCell(
                                label = if (isEn) "Data Usage" else "Kuota Data",
                                value = if (testRes?.source == id.gurusobat.socraticmath.data.InferenceSourceType.ON_DEVICE || (testRes == null && isNanoPrimary)) {
                                    "0 KB (On-Device)"
                                } else {
                                    "~1.4 KB (Cloud)"
                                },
                                valueColor = GuruSobatColors.ZamrudNano,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            TelemetryGridCell(
                                label = if (isEn) "Guardrail" else "Guardrail",
                                value = if (isEn) "Socratic Active" else "Sokratik Aktif",
                                valueColor = GuruSobatColors.TintaSamudra,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        if (testRes != null && (testRes.sampleReply.isNotBlank() || !testRes.errorDetail.isNullOrBlank())) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (testRes.success) "\"${testRes.sampleReply}\"" else (testRes.errorDetail ?: ""),
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    color = if (testRes.success) GuruSobatColors.TintaSamudra else GuruSobatColors.KunyitNusantara,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Data Privacy & UU PDP Footer Note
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.NaturePeople,
                        contentDescription = null,
                        tint = GuruSobatColors.KunyitNusantara,
                        modifier = Modifier.size(19.dp)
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
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopologyPathwayCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    roleLabel: String,
    statusText: String,
    statusBg: Color,
    statusFg: Color,
    modelTitle: String,
    description: String,
    tags: List<String>
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(12.dp)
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
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = roleLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = statusBg
                ) {
                    Text(
                        text = statusText,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = modelTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GuruSobatColors.TintaSamudra
            )

            Text(
                text = description,
                fontSize = 12.sp,
                color = GuruSobatColors.SlateMuted,
                lineHeight = 17.sp
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GuruSobatColors.SurfaceContainer
                    ) {
                        Text(
                            text = tag,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.SlateMuted,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnvironmentStatusRow(
    label: String,
    value: String,
    valueColor: Color,
    dotColor: Color? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = GuruSobatColors.SlateMuted,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.width(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = value,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = GuruSobatColors.SlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
