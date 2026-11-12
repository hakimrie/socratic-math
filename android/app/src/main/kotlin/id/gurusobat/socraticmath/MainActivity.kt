package id.gurusobat.socraticmath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.LocalAppStrings
import id.gurusobat.socraticmath.data.stringsFor
import id.gurusobat.socraticmath.ui.GuruSobatColors
import id.gurusobat.socraticmath.ui.GuruSobatTheme
import id.gurusobat.socraticmath.ui.GuruSobatViewModel
import id.gurusobat.socraticmath.ui.HybridAiSettingsScreen
import id.gurusobat.socraticmath.ui.StudentWorkspaceScreen
import id.gurusobat.socraticmath.ui.TeacherDashboardScreen
import id.gurusobat.socraticmath.ui.WorkspaceTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuruSobatTheme {
                GuruSobatRootApp()
            }
        }
    }
}

@Composable
fun GuruSobatRootApp(
    vm: GuruSobatViewModel = viewModel()
) {
    val unresolvedAlerts = vm.teacherAlerts.count { !it.resolved }
    val strings = stringsFor(vm.appLanguage)

    CompositionLocalProvider(LocalAppStrings provides strings) {
        Scaffold(
            topBar = {
                GuruSobatTopHeader(
                    selectedMode = vm.selectedHybridMode,
                    cloudModel = vm.cloudModelName,
                    appLanguage = vm.appLanguage,
                    onToggleLanguage = { vm.toggleLanguage() },
                    onClickModelBadge = { vm.activeTab = WorkspaceTab.SETTINGS }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = vm.activeTab == WorkspaceTab.STUDENT,
                        onClick = { vm.activeTab = WorkspaceTab.STUDENT },
                        icon = { Icon(Icons.Default.School, contentDescription = strings.tabStudent) },
                        label = { Text(strings.tabStudent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GuruSobatColors.BiruIndigo,
                            selectedTextColor = GuruSobatColors.BiruIndigo,
                            indicatorColor = GuruSobatColors.LangitSoft
                        )
                    )
                    NavigationBarItem(
                        selected = vm.activeTab == WorkspaceTab.TEACHER,
                        onClick = { vm.activeTab = WorkspaceTab.TEACHER },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (unresolvedAlerts > 0) {
                                        Badge(containerColor = GuruSobatColors.MerahIntervensi) {
                                            Text("$unresolvedAlerts", color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Analytics, contentDescription = strings.tabTeacher)
                            }
                        },
                        label = { Text(strings.tabTeacher, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GuruSobatColors.BiruIndigo,
                            selectedTextColor = GuruSobatColors.BiruIndigo,
                            indicatorColor = GuruSobatColors.LangitSoft
                        )
                    )
                    NavigationBarItem(
                        selected = vm.activeTab == WorkspaceTab.SETTINGS,
                        onClick = { vm.activeTab = WorkspaceTab.SETTINGS },
                        icon = { Icon(Icons.Default.SettingsSuggest, contentDescription = strings.tabHybridAi) },
                        label = { Text(strings.tabHybridAi, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GuruSobatColors.ZamrudNano,
                            selectedTextColor = GuruSobatColors.ZamrudNano,
                            indicatorColor = GuruSobatColors.ZamrudSoft
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            when (vm.activeTab) {
                WorkspaceTab.STUDENT -> StudentWorkspaceScreen(
                    viewModel = vm,
                    modifier = Modifier.padding(innerPadding)
                )
                WorkspaceTab.TEACHER -> TeacherDashboardScreen(
                    viewModel = vm,
                    modifier = Modifier.padding(innerPadding)
                )
                WorkspaceTab.SETTINGS -> HybridAiSettingsScreen(
                    viewModel = vm,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun GuruSobatTopHeader(
    selectedMode: HybridModeOption,
    cloudModel: String,
    appLanguage: AppLanguage,
    onToggleLanguage: () -> Unit,
    onClickModelBadge: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        color = Color.White,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(GuruSobatColors.BiruIndigo)
                ) {
                    Text("📐", fontSize = 17.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.appName,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = GuruSobatColors.TintaSamudra
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GuruSobatColors.ZamrudSoft,
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                        ) {
                            Text(
                                text = strings.curriculumBadge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.appSubtitle,
                        fontSize = 10.sp,
                        color = GuruSobatColors.SlateMuted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Language Switcher Pill (ID / EN)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier.clickable { onToggleLanguage() }
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.ID) "🇮🇩 ID" else "🌐 EN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.TintaSamudra,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                // Live Hybrid AI Indicator Pill
                val isNanoFirst = selectedMode == HybridModeOption.PREFER_ON_DEVICE || selectedMode == HybridModeOption.ONLY_ON_DEVICE
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isNanoFirst) GuruSobatColors.ZamrudSoft else GuruSobatColors.LangitSoft,
                    border = BorderStroke(
                        1.dp,
                        if (isNanoFirst) Color(0xFF6EE7B7) else Color(0xFF93C5FD)
                    ),
                    modifier = Modifier.clickable { onClickModelBadge() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isNanoFirst) GuruSobatColors.ZamrudNano else GuruSobatColors.LangitFrontier)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isNanoFirst) strings.nanoToCloud else cloudModel,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (isNanoFirst) Color(0xFF065F46) else GuruSobatColors.BiruIndigo
                        )
                    }
                }
            }
        }
    }
}
