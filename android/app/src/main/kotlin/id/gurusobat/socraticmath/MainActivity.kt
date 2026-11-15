package id.gurusobat.socraticmath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.LocalAppStrings
import id.gurusobat.socraticmath.data.UserRole
import id.gurusobat.socraticmath.data.stringsFor
import id.gurusobat.socraticmath.ui.AccountProfileSheetContent
import id.gurusobat.socraticmath.ui.AuthScreen
import id.gurusobat.socraticmath.ui.GuruSobatColors
import id.gurusobat.socraticmath.ui.GuruSobatTheme
import id.gurusobat.socraticmath.ui.GuruSobatViewModel
import id.gurusobat.socraticmath.ui.HybridAiSettingsScreen
import id.gurusobat.socraticmath.ui.InteractiveScratchpadScreen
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuruSobatRootApp(
    vm: GuruSobatViewModel = viewModel()
) {
    val unresolvedAlerts = vm.teacherAlerts.count { !it.resolved }
    val strings = stringsFor(vm.appLanguage)
    val profile = vm.currentUserProfile
    var showAccountSheet by remember { mutableStateOf(false) }

    val subtitleForTab = when (vm.activeTab) {
        WorkspaceTab.STUDENT -> strings.subtitleStudent
        WorkspaceTab.SCRATCHPAD -> strings.subtitleScratchpad
        WorkspaceTab.TEACHER -> strings.subtitleTeacher
        WorkspaceTab.SETTINGS -> strings.subtitleHybridAi
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        when {
            vm.isRestoringSession -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(GuruSobatColors.Surface)
                ) {
                    CircularProgressIndicator(color = GuruSobatColors.BiruIndigo)
                }
            }
            profile == null -> {
                AuthScreen(viewModel = vm)
            }
            else -> {
                BackHandler(enabled = vm.activeTab != WorkspaceTab.STUDENT) {
                    vm.activeTab = WorkspaceTab.STUDENT
                }
                Scaffold(
                    topBar = {
                        GuruSobatTopHeader(
                            faseBadge = vm.currentFase.code.uppercase(),
                            userRole = profile.role,
                            screenSubtitle = subtitleForTab,
                            selectedMode = vm.selectedHybridMode,
                            appLanguage = vm.appLanguage,
                            showNewSessionButton = vm.activeTab == WorkspaceTab.STUDENT || vm.activeTab == WorkspaceTab.SCRATCHPAD,
                            onStartNewSession = { vm.startNewSession() },
                            onToggleLanguage = { vm.toggleLanguage() },
                            onOpenAccount = { showAccountSheet = true },
                            onClickModelBadge = {
                                if (vm.canAccessTab(WorkspaceTab.SETTINGS)) {
                                    vm.activeTab = WorkspaceTab.SETTINGS
                                } else {
                                    showAccountSheet = true
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (vm.canAccessTab(WorkspaceTab.TEACHER)) {
                            GuruSobatBottomBar(
                                activeTab = vm.activeTab,
                                canAccessTeacher = true,
                                canAccessSettings = vm.canAccessTab(WorkspaceTab.SETTINGS),
                                unresolvedAlerts = unresolvedAlerts,
                                onSelectTab = { vm.activeTab = it }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    val contentModifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                    when (vm.activeTab) {
                        WorkspaceTab.STUDENT -> StudentWorkspaceScreen(
                            viewModel = vm,
                            modifier = contentModifier
                        )
                        WorkspaceTab.SCRATCHPAD -> InteractiveScratchpadScreen(
                            viewModel = vm,
                            modifier = contentModifier
                        )
                        WorkspaceTab.TEACHER -> {
                            if (vm.canAccessTab(WorkspaceTab.TEACHER)) {
                                TeacherDashboardScreen(
                                    viewModel = vm,
                                    modifier = contentModifier
                                )
                            } else {
                                StudentWorkspaceScreen(
                                    viewModel = vm,
                                    modifier = contentModifier
                                )
                            }
                        }
                        WorkspaceTab.SETTINGS -> {
                            if (vm.canAccessTab(WorkspaceTab.SETTINGS)) {
                                HybridAiSettingsScreen(
                                    viewModel = vm,
                                    modifier = contentModifier
                                )
                            } else {
                                StudentWorkspaceScreen(
                                    viewModel = vm,
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }

                if (showAccountSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showAccountSheet = false },
                        containerColor = GuruSobatColors.Surface
                    ) {
                        AccountProfileSheetContent(
                            profile = profile,
                            onSignOut = {
                                showAccountSheet = false
                                vm.signOut()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuruSobatBottomBar(
    activeTab: WorkspaceTab,
    canAccessTeacher: Boolean,
    canAccessSettings: Boolean,
    unresolvedAlerts: Int,
    onSelectTab: (WorkspaceTab) -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        color = GuruSobatColors.Surface.copy(alpha = 0.96f),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(
                thickness = 1.dp,
                color = GuruSobatColors.OutlineVariant.copy(alpha = 0.25f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(54.dp)
                    .padding(horizontal = 8.dp)
            ) {
                CompactNavItem(
                    selected = activeTab == WorkspaceTab.STUDENT,
                    icon = Icons.Default.Psychology,
                    label = strings.tabStudent,
                    onClick = { onSelectTab(WorkspaceTab.STUDENT) },
                    modifier = Modifier.weight(1f)
                )
                CompactNavItem(
                    selected = activeTab == WorkspaceTab.SCRATCHPAD,
                    icon = Icons.Default.Draw,
                    label = strings.tabScratchpad,
                    onClick = { onSelectTab(WorkspaceTab.SCRATCHPAD) },
                    modifier = Modifier.weight(1f)
                )
                if (canAccessTeacher) {
                    CompactNavItem(
                        selected = activeTab == WorkspaceTab.TEACHER,
                        icon = Icons.Default.SupportAgent,
                        label = strings.tabTeacher,
                        badgeCount = unresolvedAlerts,
                        onClick = { onSelectTab(WorkspaceTab.TEACHER) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (canAccessSettings) {
                    CompactNavItem(
                        selected = activeTab == WorkspaceTab.SETTINGS,
                        icon = Icons.Default.Memory,
                        label = strings.tabHybridAi,
                        onClick = { onSelectTab(WorkspaceTab.SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactNavItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) GuruSobatColors.BiruIndigo else GuruSobatColors.SlateMuted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(48.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (selected) GuruSobatColors.SurfaceContainerHigh else Color.Transparent)
        ) {
            if (badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(containerColor = GuruSobatColors.MerahIntervensi) {
                            Text("$badgeCount", color = Color.White, fontSize = 9.sp)
                        }
                    }
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun GuruSobatTopHeader(
    faseBadge: String,
    userRole: UserRole,
    screenSubtitle: String,
    selectedMode: HybridModeOption,
    appLanguage: AppLanguage,
    showNewSessionButton: Boolean,
    onStartNewSession: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenAccount: () -> Unit,
    onClickModelBadge: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isTeacher = userRole == UserRole.TEACHER
    Surface(
        color = GuruSobatColors.Surface.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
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
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // Stitch Atelier Brand Mark
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GuruSobatColors.BiruIndigo)
                ) {
                    Icon(
                        Icons.Default.Architecture,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = strings.appName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = GuruSobatColors.BiruIndigo,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isTeacher) GuruSobatColors.KunyitSoft else GuruSobatColors.SurfaceContainerHigh,
                        modifier = Modifier.clickable { onOpenAccount() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = if (isTeacher) Icons.Default.School else Icons.Default.Person,
                                contentDescription = strings.accountSheetTitle,
                                tint = if (isTeacher) GuruSobatColors.KunyitNusantara else GuruSobatColors.BiruIndigo,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isTeacher) strings.roleBadgeTeacher else strings.roleBadgeStudent,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isTeacher) GuruSobatColors.KunyitNusantara else GuruSobatColors.BiruIndigo,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // High-Contrast New Session Icon Button
                if (showNewSessionButton) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GuruSobatColors.BiruIndigo,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { onStartNewSession() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = strings.newSessionDesc,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Stitch Segmented Language Switcher (ID | EN)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.clickable { onToggleLanguage() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "ID",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (appLanguage == AppLanguage.ID) FontWeight.Bold else FontWeight.Medium,
                            color = if (appLanguage == AppLanguage.ID) GuruSobatColors.BiruIndigo else GuruSobatColors.Outline
                        )
                        Text(
                            text = "|",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.OutlineVariant,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Text(
                            text = "EN",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (appLanguage == AppLanguage.EN) FontWeight.Bold else FontWeight.Medium,
                            color = if (appLanguage == AppLanguage.EN) GuruSobatColors.BiruIndigo else GuruSobatColors.Outline
                        )
                    }
                }

                // Stitch Hybrid AI / Avatar Pill
                val isNanoFirst = selectedMode == HybridModeOption.PREFER_ON_DEVICE || selectedMode == HybridModeOption.ONLY_ON_DEVICE
                Surface(
                    shape = CircleShape,
                    color = if (isNanoFirst) GuruSobatColors.ZamrudSoft else GuruSobatColors.SurfaceContainerHigh,
                    border = BorderStroke(
                        1.5.dp,
                        if (isNanoFirst) GuruSobatColors.ZamrudNano.copy(alpha = 0.4f) else GuruSobatColors.BiruIndigo.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.clickable { onClickModelBadge() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isNanoFirst) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isNanoFirst) "Nano" else "Cloud",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (isNanoFirst) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo
                        )
                    }
                }
            }
        }
    }
}
