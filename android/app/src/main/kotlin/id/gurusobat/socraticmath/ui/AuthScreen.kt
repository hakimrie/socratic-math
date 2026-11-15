package id.gurusobat.socraticmath.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.LocalAppStrings
import id.gurusobat.socraticmath.data.UserProfile
import id.gurusobat.socraticmath.data.UserRole

@Composable
fun AuthScreen(
    viewModel: GuruSobatViewModel,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var isRegisterMode by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var classCode by remember { mutableStateOf("SMP1-7B") }
    var schoolName by remember { mutableStateOf("SMP Negeri 1") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuruSobatColors.Surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Brand + Language Switcher Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GuruSobatColors.BiruIndigo)
                ) {
                    Icon(
                        Icons.Default.Architecture,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = strings.appName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.BiruIndigo
                    )
                    Text(
                        text = strings.curriculumBadge,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.SlateMuted
                    )
                }
            }

            // ID | EN Switcher
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GuruSobatColors.SurfaceContainerLow,
                modifier = Modifier.clickable { viewModel.toggleLanguage() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "ID",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (viewModel.appLanguage == AppLanguage.ID) FontWeight.Bold else FontWeight.Medium,
                        color = if (viewModel.appLanguage == AppLanguage.ID) GuruSobatColors.BiruIndigo else GuruSobatColors.Outline
                    )
                    Text(
                        text = " | ",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GuruSobatColors.OutlineVariant
                    )
                    Text(
                        text = "EN",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (viewModel.appLanguage == AppLanguage.EN) FontWeight.Bold else FontWeight.Medium,
                        color = if (viewModel.appLanguage == AppLanguage.EN) GuruSobatColors.BiruIndigo else GuruSobatColors.Outline
                    )
                }
            }
        }

        // Welcome Copy
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = strings.authWelcomeTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GuruSobatColors.TintaSamudra
            )
            Text(
                text = strings.authWelcomeSubtitle,
                fontSize = 13.sp,
                color = GuruSobatColors.SlateMuted,
                lineHeight = 19.sp
            )
        }

        // Main Auth Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                // Sign In vs Register Segmented Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GuruSobatColors.SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(false to strings.authSignInTab, true to strings.authRegisterTab).forEach { (reg, label) ->
                            val active = isRegisterMode == reg
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) Color.White else Color.Transparent,
                                shadowElevation = if (active) 1.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        isRegisterMode = reg
                                        viewModel.clearAuthError()
                                    }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) GuruSobatColors.BiruIndigo else GuruSobatColors.SlateMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // Role Selector (visible on Register)
                if (isRegisterMode) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            UserRole.STUDENT to Pair(strings.roleStudent, Icons.Default.Person),
                            UserRole.TEACHER to Pair(strings.roleTeacher, Icons.Default.School)
                        ).forEach { (role, meta) ->
                            val isChosen = selectedRole == role
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isChosen) GuruSobatColors.LangitSoft else GuruSobatColors.SurfaceContainerLow,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isChosen) GuruSobatColors.BiruIndigo else Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedRole = role }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                ) {
                                    Icon(
                                        meta.second,
                                        contentDescription = null,
                                        tint = if (isChosen) GuruSobatColors.BiruIndigo else GuruSobatColors.SlateMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = meta.first,
                                        fontSize = 13.sp,
                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isChosen) GuruSobatColors.BiruIndigo else GuruSobatColors.SlateMuted
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(strings.authFullNameLabel, fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(strings.authEmailLabel, fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(strings.authPasswordLabel, fontSize = 12.sp) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isRegisterMode) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = classCode,
                            onValueChange = { classCode = it },
                            label = { Text(strings.authClassCodeLabel, fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedRole == UserRole.TEACHER) {
                            OutlinedTextField(
                                value = schoolName,
                                onValueChange = { schoolName = it },
                                label = { Text(strings.authSchoolLabel, fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (!viewModel.authErrorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GuruSobatColors.MerahSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = viewModel.authErrorMessage!!,
                            fontSize = 12.sp,
                            color = Color(0xFF93000A),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isRegisterMode) {
                            viewModel.registerWithEmail(
                                displayName = fullName,
                                email = email,
                                password = password,
                                role = selectedRole,
                                classId = classCode,
                                schoolName = schoolName
                            )
                        } else {
                            viewModel.signInWithEmail(email = email, password = password)
                        }
                    },
                    enabled = !viewModel.isAuthLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuruSobatColors.BiruIndigo,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (viewModel.isAuthLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = if (isRegisterMode) strings.authRegisterBtn else strings.authSignInBtn,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Offline 3T Student Mode Card (Essential for Indonesian Frontier Regions)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GuruSobatColors.SurfaceContainerLow,
            border = BorderStroke(1.dp, GuruSobatColors.ZamrudNano.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = GuruSobatColors.ZamrudNano,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.authOffline3TBtn,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuruSobatColors.ZamrudNano
                    )
                }
                Text(
                    text = strings.authOffline3TDesc,
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted,
                    lineHeight = 17.sp
                )
                OutlinedButton(
                    onClick = {
                        viewModel.continueOffline3T(
                            studentName = fullName.ifBlank { "Siswa Nusantara" },
                            classId = classCode
                        )
                    },
                    enabled = !viewModel.isAuthLoading,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GuruSobatColors.ZamrudNano),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GuruSobatColors.ZamrudNano),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.WifiOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.authOffline3TBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // UU PDP Compliance Footer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(
                Icons.Default.VerifiedUser,
                contentDescription = null,
                tint = GuruSobatColors.KunyitNusantara,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = strings.settingsComplianceBanner,
                fontSize = 11.sp,
                color = GuruSobatColors.SlateMuted
            )
        }
    }
}

@Composable
fun AccountProfileSheetContent(
    profile: UserProfile,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isTeacher = profile.role == UserRole.TEACHER

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = strings.accountSheetTitle,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = GuruSobatColors.TintaSamudra
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GuruSobatColors.SurfaceContainerLow,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isTeacher) GuruSobatColors.KunyitSoft else GuruSobatColors.LangitSoft)
                    ) {
                        Icon(
                            if (isTeacher) Icons.Default.School else Icons.Default.Person,
                            contentDescription = null,
                            tint = if (isTeacher) GuruSobatColors.OnSecondaryFixed else GuruSobatColors.BiruIndigo,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = profile.displayName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GuruSobatColors.TintaSamudra
                        )
                        Text(
                            text = if (profile.email.isNotBlank()) profile.email else profile.schoolName,
                            fontSize = 12.sp,
                            color = GuruSobatColors.SlateMuted
                        )
                        Text(
                            text = "${profile.classId} • ${profile.faseCode}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.BiruIndigo
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isTeacher) GuruSobatColors.KunyitSoft else GuruSobatColors.ZamrudSoft
                ) {
                    Text(
                        text = if (isTeacher) strings.roleBadgeTeacher else strings.roleBadgeStudent,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (isTeacher) GuruSobatColors.OnSecondaryFixed else GuruSobatColors.OnTertiaryFixed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                if (profile.isFirebaseBacked) Icons.Default.CloudDone else Icons.Default.WifiOff,
                contentDescription = null,
                tint = if (profile.isFirebaseBacked) GuruSobatColors.ZamrudNano else GuruSobatColors.SlateMuted,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (profile.isFirebaseBacked) {
                    "Firebase Auth & Firestore RBAC Active"
                } else {
                    "Local Edge Profile (3T Offline Mode)"
                },
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = GuruSobatColors.SlateMuted
            )
        }

        Button(
            onClick = onSignOut,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GuruSobatColors.MerahSoft,
                contentColor = Color(0xFF93000A)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = strings.signOutBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
