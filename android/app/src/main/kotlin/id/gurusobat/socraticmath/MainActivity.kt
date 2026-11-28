package id.gurusobat.socraticmath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.LocalAppStrings
import id.gurusobat.socraticmath.data.UserProfile
import id.gurusobat.socraticmath.data.UserRole
import id.gurusobat.socraticmath.data.stringsFor
import id.gurusobat.socraticmath.ui.AccountProfileSheetContent
import id.gurusobat.socraticmath.ui.AuthScreen
import id.gurusobat.socraticmath.ui.GuruSobatColors
import id.gurusobat.socraticmath.ui.GuruSobatTheme
import id.gurusobat.socraticmath.ui.GuruSobatViewModel
import id.gurusobat.socraticmath.ui.HybridAiSettingsScreen
import id.gurusobat.socraticmath.ui.InteractiveScratchpadScreen
import id.gurusobat.socraticmath.ui.SavedSession
import id.gurusobat.socraticmath.ui.StudentWorkspaceScreen
import id.gurusobat.socraticmath.ui.TeacherDashboardScreen
import id.gurusobat.socraticmath.ui.TutorAvatarState
import id.gurusobat.socraticmath.ui.TutorAvatarStateMachine
import id.gurusobat.socraticmath.ui.WorkspaceTab
import id.gurusobat.socraticmath.ui.rememberGuruSobatHaptics
import id.gurusobat.socraticmath.ui.springPressScale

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
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                BackHandler(enabled = drawerState.isOpen || vm.activeTab != WorkspaceTab.STUDENT) {
                    if (drawerState.isOpen) {
                        scope.launch { drawerState.close() }
                    } else {
                        vm.activeTab = WorkspaceTab.STUDENT
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = vm.activeTab != WorkspaceTab.SCRATCHPAD,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = GuruSobatColors.Surface
                        ) {
                            GuruSobatDrawerContent(
                                vm = vm,
                                profile = profile,
                                onCloseDrawer = { scope.launch { drawerState.close() } },
                                onOpenAccount = {
                                    scope.launch { drawerState.close() }
                                    showAccountSheet = true
                                }
                            )
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            if (vm.activeTab == WorkspaceTab.SCRATCHPAD) {
                                ScratchpadTopHeader(
                                    onBack = { vm.activeTab = WorkspaceTab.STUDENT }
                                )
                            } else {
                                GuruSobatTopHeader(
                                    tutorAvatarState = vm.tutorAvatarState,
                                    showNewSessionButton = vm.activeTab == WorkspaceTab.STUDENT,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onStartNewSession = { vm.startNewSession() }
                                )
                            }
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
                    AnimatedContent(
                        targetState = vm.activeTab,
                        transitionSpec = {
                            val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                            (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { (it * 0.08f * dir).toInt() })
                                .togetherWith(fadeOut(tween(160)) + slideOutHorizontally(tween(180)) { (-it * 0.06f * dir).toInt() })
                        },
                        label = "workspaceTabTransition"
                    ) { tab ->
                        when (tab) {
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
    val haptics = rememberGuruSobatHaptics()
    val tint by animateColorAsState(
        targetValue = if (selected) GuruSobatColors.BiruIndigo else GuruSobatColors.SlateMuted,
        animationSpec = tween(200),
        label = "navTint"
    )
    val pillWidth by animateDpAsState(
        targetValue = if (selected) 52.dp else 32.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "navPillWidth"
    )
    val pillBg by animateColorAsState(
        targetValue = if (selected) GuruSobatColors.SurfaceContainerHigh else Color.Transparent,
        animationSpec = tween(220),
        label = "navPillBg"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "navIconScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .springPressScale(pressedScale = 0.95f)
            .clickable {
                haptics.softTick()
                onClick()
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(pillWidth)
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(pillBg)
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
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier
                        .size(19.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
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
    tutorAvatarState: TutorAvatarState,
    showNewSessionButton: Boolean,
    onOpenDrawer: () -> Unit,
    onStartNewSession: () -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = rememberGuruSobatHaptics()
    Surface(
        color = GuruSobatColors.Surface.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                IconButton(
                    onClick = {
                        haptics.softTick()
                        onOpenDrawer()
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .springPressScale()
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = strings.drawerMenuDesc,
                        tint = GuruSobatColors.BiruIndigo
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                TutorAvatarStateMachine(
                    state = tutorAvatarState,
                    size = 34.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.appName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = GuruSobatColors.BiruIndigo,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (showNewSessionButton) {
                Surface(
                    shape = CircleShape,
                    color = GuruSobatColors.SurfaceContainerHigh,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(36.dp)
                        .springPressScale()
                        .clip(CircleShape)
                        .clickable {
                            haptics.confirmTap()
                            onStartNewSession()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = strings.newSessionDesc,
                            tint = GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScratchpadTopHeader(
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        color = GuruSobatColors.Surface.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.tabStudent,
                        tint = GuruSobatColors.BiruIndigo
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.whiteboardTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = GuruSobatColors.BiruIndigo,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GuruSobatColors.SurfaceContainerHigh,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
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
    }
}

@Composable
private fun GuruSobatDrawerContent(
    vm: GuruSobatViewModel,
    profile: UserProfile,
    onCloseDrawer: () -> Unit,
    onOpenAccount: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isTeacher = profile.role == UserRole.TEACHER
    val isNanoFirst = vm.selectedHybridMode == HybridModeOption.PREFER_ON_DEVICE ||
        vm.selectedHybridMode == HybridModeOption.ONLY_ON_DEVICE
    val recentSessions = vm.sessionHistory.take(5)
    var sessionPendingDelete by remember { mutableStateOf<SavedSession?>(null) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 16.dp)
    ) {
        // Drawer Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(GuruSobatColors.BiruIndigo)
                ) {
                    Icon(
                        Icons.Default.Architecture,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = strings.appName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = GuruSobatColors.BiruIndigo
                    )
                    Text(
                        text = profile.displayName,
                        fontSize = 11.sp,
                        color = GuruSobatColors.SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isTeacher) GuruSobatColors.KunyitSoft else GuruSobatColors.SurfaceContainerHigh,
                modifier = Modifier.clickable { onOpenAccount() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (isTeacher) Icons.Default.School else Icons.Default.Person,
                        contentDescription = strings.accountSheetTitle,
                        tint = if (isTeacher) GuruSobatColors.KunyitNusantara else GuruSobatColors.BiruIndigo,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isTeacher) strings.roleBadgeTeacher else strings.roleBadgeStudent,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (isTeacher) GuruSobatColors.KunyitNusantara else GuruSobatColors.BiruIndigo
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = GuruSobatColors.OutlineVariant.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(10.dp))

        // Primary Actions: New Session & Problem Bank
        NavigationDrawerItem(
            label = { Text(strings.newSessionBtn, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            selected = false,
            onClick = {
                vm.activeTab = WorkspaceTab.STUDENT
                vm.startNewSession()
                onCloseDrawer()
            },
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = GuruSobatColors.LangitSoft.copy(alpha = 0.45f),
                unselectedIconColor = GuruSobatColors.BiruIndigo,
                unselectedTextColor = GuruSobatColors.BiruIndigo
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        NavigationDrawerItem(
            label = { Text(strings.bankSoalBtn, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) },
            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
            selected = false,
            onClick = {
                vm.activeTab = WorkspaceTab.STUDENT
                vm.showProblemBankSheet = true
                onCloseDrawer()
            },
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
                unselectedIconColor = GuruSobatColors.BiruIndigo,
                unselectedTextColor = GuruSobatColors.TintaSamudra
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = GuruSobatColors.OutlineVariant.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(12.dp))

        // Recent Chat History (Last 5)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = strings.recentHistoryTitle.uppercase(),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = GuruSobatColors.Outline
            )
            if (vm.sessionHistory.isNotEmpty()) {
                Text(
                    text = strings.deleteAllHistoryBtn,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GuruSobatColors.MerahIntervensi,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { showDeleteAllDialog = true }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        if (recentSessions.isEmpty()) {
            Text(
                text = strings.historyEmptyText,
                fontSize = 12.sp,
                color = GuruSobatColors.SlateMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        } else {
            recentSessions.forEach { saved ->
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = saved.title,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    badge = {
                        IconButton(
                            onClick = { sessionPendingDelete = saved },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = strings.deleteSessionDesc,
                                tint = GuruSobatColors.SlateMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    },
                    selected = false,
                    onClick = {
                        vm.activeTab = WorkspaceTab.STUDENT
                        vm.loadSavedSession(saved)
                        onCloseDrawer()
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = GuruSobatColors.SlateMuted,
                        unselectedTextColor = GuruSobatColors.TintaSamudra
                    )
                )
            }

            // Open complete list in a full-screen view
            NavigationDrawerItem(
                label = {
                    Text(
                        text = "${strings.seeAllHistory} (${vm.sessionHistory.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                icon = {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                selected = false,
                onClick = {
                    vm.activeTab = WorkspaceTab.STUDENT
                    vm.showFullHistorySheet = true
                    onCloseDrawer()
                },
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = GuruSobatColors.BiruIndigo,
                    unselectedTextColor = GuruSobatColors.BiruIndigo
                )
            )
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
                            vm.deleteSavedSession(target)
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
                            vm.deleteAllChatHistory()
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

        Spacer(modifier = Modifier.weight(1f, fill = true))
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = GuruSobatColors.OutlineVariant.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(10.dp))

        // Model Mode Row (Teacher opens Hybrid AI settings; Student sees active mode)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isNanoFirst) GuruSobatColors.ZamrudSoft.copy(alpha = 0.55f) else GuruSobatColors.SurfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (vm.canAccessTab(WorkspaceTab.SETTINGS)) {
                        vm.activeTab = WorkspaceTab.SETTINGS
                        onCloseDrawer()
                    } else {
                        onOpenAccount()
                    }
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Memory,
                        contentDescription = null,
                        tint = if (isNanoFirst) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.aiEngineLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.TintaSamudra
                    )
                }
                Text(
                    text = if (isNanoFirst) "• Nano" else "• Cloud",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (isNanoFirst) GuruSobatColors.ZamrudNano else GuruSobatColors.BiruIndigo
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Language Switcher Row (ID | EN)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = GuruSobatColors.SurfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { vm.toggleLanguage() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Language,
                        contentDescription = null,
                        tint = GuruSobatColors.BiruIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.languageLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.TintaSamudra
                    )
                }
                Text(
                    text = if (vm.appLanguage == AppLanguage.ID) "ID | en" else "id | EN",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GuruSobatColors.BiruIndigo
                )
            }
        }
    }
}
