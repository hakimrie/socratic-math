package id.gurusobat.socraticmath.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import id.gurusobat.socraticmath.R
import kotlinx.coroutines.tasks.await
import java.util.UUID

enum class UserRole(val id: String) {
    STUDENT("student"),
    TEACHER("teacher");

    companion object {
        fun fromId(id: String?): UserRole =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: STUDENT
    }
}

data class UserProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val role: UserRole,
    val classId: String = "SMP1-7B",
    val schoolName: String = "SMP Negeri 1",
    val faseCode: String = "Fase D",
    val isOfflineGuest: Boolean = false,
    val isFirebaseBacked: Boolean = false
)

/**
 * Intermediate state after a first-time Google Sign-In before the user completes
 * their Kurikulum Merdeka RBAC profile (role, classId, faseCode, schoolName).
 */
data class PendingGoogleProfile(
    val uid: String,
    val email: String,
    val suggestedName: String,
    val suggestedRole: UserRole,
    val isBelajarIdAccount: Boolean,
    val isFirebaseBacked: Boolean
)

sealed interface GoogleSignInOutcome {
    data class SignedIn(val profile: UserProfile) : GoogleSignInOutcome
    data class NeedsProfileCompletion(val pending: PendingGoogleProfile) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
}

/**
 * Production Role-Based Authentication & Firestore Classroom Sync Repository.
 *
 * - When Firebase (`google-services.json` or manual Firebase config) is present,
 *   authenticates via Firebase Auth (`FirebaseAuth`) and persists strict RBAC
 *   user profiles & classroom telemetry in Cloud Firestore (`FirebaseFirestore`).
 * - Supports **Offline 3T Student Mode** (anonymous/local edge session) so
 *   Indonesian students in low-connectivity regions can learn immediately with
 *   on-device Gemini Nano without needing an email address or data plan.
 */
class AuthRepository(
    private val context: Context,
    private val hybridRepo: FirebaseHybridRepository
) {
    private val prefs = context.getSharedPreferences("guru_sobat_auth_prefs", Context.MODE_PRIVATE)

    private fun getAuth(app: FirebaseApp): FirebaseAuth = Firebase.auth(app)
    private fun getDb(app: FirebaseApp): FirebaseFirestore = Firebase.firestore(app)

    private fun resolveConfiguredApp(): FirebaseApp? {
        if (!hybridRepo.hasFirebaseConfiguration()) return null
        val apps = FirebaseApp.getApps(context)
        return apps.firstOrNull()
    }

    private fun resolveGoogleWebClientId(): String? {
        val defaultResId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (defaultResId != 0) {
            val value = runCatching { context.getString(defaultResId).trim() }.getOrNull()
            if (!value.isNullOrBlank()) return value
        }
        val fallback = runCatching {
            context.getString(R.string.google_web_client_id).trim()
        }.getOrNull()
        return fallback?.takeIf { it.isNotBlank() }
    }

    fun isBelajarIdEmail(email: String): Boolean {
        return email.trim().lowercase().endsWith(".belajar.id") ||
            email.trim().lowercase().endsWith("@belajar.id")
    }

    fun inferSuggestedRoleFromEmail(email: String): UserRole {
        val lower = email.trim().lowercase()
        return if (
            lower.contains("@guru.") ||
            lower.contains(".guru.") ||
            lower.contains("@admin.belajar.id") ||
            lower.startsWith("guru.") ||
            lower.startsWith("teacher.")
        ) {
            UserRole.TEACHER
        } else {
            UserRole.STUDENT
        }
    }

    /**
     * Checks if an existing Firebase Auth session exists whose Firestore `/users/{uid}`
     * profile hasn't been completed yet (e.g. app was closed during first-time Google onboarding).
     */
    suspend fun checkPendingGoogleProfile(): PendingGoogleProfile? {
        val app = resolveConfiguredApp() ?: return null
        val fbUser = getAuth(app).currentUser ?: return null
        if (fbUser.isAnonymous) return null
        return try {
            val doc = getDb(app).collection("users").document(fbUser.uid).get().await()
            if (!doc.exists() && loadCachedProfile() == null) {
                val email = fbUser.email ?: ""
                PendingGoogleProfile(
                    uid = fbUser.uid,
                    email = email,
                    suggestedName = fbUser.displayName?.takeIf { it.isNotBlank() }
                        ?: email.substringBefore("@").ifBlank { "Pengguna" },
                    suggestedRole = inferSuggestedRoleFromEmail(email),
                    isBelajarIdAccount = isBelajarIdEmail(email),
                    isFirebaseBacked = true
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Signs in with Google via AndroidX Credential Manager and exchanges the ID token
     * with Firebase Auth. Returns [GoogleSignInOutcome.NeedsProfileCompletion] when the
     * user's Firestore RBAC profile does not exist yet.
     */
    suspend fun signInWithGoogle(activityContext: Context): Result<GoogleSignInOutcome> {
        val webClientId = resolveGoogleWebClientId()
            ?: return Result.failure(
                IllegalStateException(
                    "Google Sign-In membutuhkan Web Client ID (default_web_client_id dari google-services.json atau google_web_client_id di strings.xml)."
                )
            )

        val app = resolveConfiguredApp()
            ?: return Result.failure(
                IllegalStateException(
                    "Tambahkan google-services.json atau konfigurasi Firebase terlebih dahulu untuk menggunakan Google Sign-In."
                )
            )

        return try {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                context = activityContext,
                request = request
            )

            val credential = response.credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                return Result.failure(IllegalStateException("Tipe kredensial Google tidak dikenali."))
            }

            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = getAuth(app).signInWithCredential(firebaseCred).await()
            val fbUser = authResult.user
                ?: return Result.failure(IllegalStateException("Autentikasi Google dengan Firebase gagal."))

            val doc = getDb(app).collection("users").document(fbUser.uid).get().await()
            if (doc.exists()) {
                val profile = UserProfile(
                    uid = fbUser.uid,
                    displayName = doc.getString("displayName")
                        ?: fbUser.displayName
                        ?: googleIdTokenCredential.displayName
                        ?: fbUser.email?.substringBefore("@")
                        ?: "Pengguna",
                    email = doc.getString("email") ?: fbUser.email ?: googleIdTokenCredential.id,
                    role = UserRole.fromId(doc.getString("role")),
                    classId = doc.getString("classId") ?: "SMP1-7B",
                    schoolName = doc.getString("schoolName") ?: "Sekolah Indonesia",
                    faseCode = doc.getString("faseCode") ?: "Fase D",
                    isOfflineGuest = false,
                    isFirebaseBacked = true
                )
                cacheProfileLocally(profile)
                Result.success(GoogleSignInOutcome.SignedIn(profile))
            } else {
                val email = fbUser.email ?: googleIdTokenCredential.id
                val suggestedName = fbUser.displayName?.takeIf { it.isNotBlank() }
                    ?: googleIdTokenCredential.displayName?.takeIf { it.isNotBlank() }
                    ?: email.substringBefore("@")
                Result.success(
                    GoogleSignInOutcome.NeedsProfileCompletion(
                        PendingGoogleProfile(
                            uid = fbUser.uid,
                            email = email,
                            suggestedName = suggestedName,
                            suggestedRole = inferSuggestedRoleFromEmail(email),
                            isBelajarIdAccount = isBelajarIdEmail(email),
                            isFirebaseBacked = true
                        )
                    )
                )
            }
        } catch (_: GetCredentialCancellationException) {
            Result.success(GoogleSignInOutcome.Cancelled)
        } catch (_: NoCredentialException) {
            Result.failure(
                IllegalStateException(
                    "Tidak ada akun Google yang tersedia di perangkat ini. Masuk dengan Email/Kata Sandi atau Mode Offline 3T."
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Completes first-time Google Sign-In by writing the immutable RBAC user document
     * (`/users/{uid}` and `/classrooms/{classId}` for teachers) to Firestore.
     */
    suspend fun completeGoogleProfile(
        pending: PendingGoogleProfile,
        displayName: String,
        role: UserRole,
        classId: String,
        schoolName: String,
        faseCode: String
    ): Result<UserProfile> {
        val cleanName = displayName.trim()
        val cleanClass = classId.trim().uppercase().ifBlank { "SMP1-7B" }
        val cleanSchool = schoolName.trim().ifBlank { "Sekolah Nusantara" }

        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama lengkap wajib diisi."))
        }

        val app = resolveConfiguredApp()
        if (app != null && pending.isFirebaseBacked) {
            return try {
                val fbUser = getAuth(app).currentUser
                if (fbUser != null && fbUser.displayName != cleanName) {
                    runCatching {
                        fbUser.updateProfile(
                            UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                        ).await()
                    }
                }

                val db = getDb(app)
                val userMap = hashMapOf(
                    "uid" to pending.uid,
                    "displayName" to cleanName,
                    "email" to pending.email,
                    "role" to role.id,
                    "classId" to cleanClass,
                    "schoolName" to cleanSchool,
                    "faseCode" to faseCode,
                    "createdAt" to System.currentTimeMillis()
                )
                db.collection("users").document(pending.uid).set(userMap).await()

                if (role == UserRole.TEACHER) {
                    val classMap = hashMapOf(
                        "classId" to cleanClass,
                        "name" to "Kelas $cleanClass",
                        "schoolName" to cleanSchool,
                        "faseCode" to faseCode,
                        "teacherId" to pending.uid,
                        "createdAt" to System.currentTimeMillis()
                    )
                    db.collection("classrooms").document(cleanClass).set(classMap).await()
                }

                val profile = UserProfile(
                    uid = pending.uid,
                    displayName = cleanName,
                    email = pending.email,
                    role = role,
                    classId = cleanClass,
                    schoolName = cleanSchool,
                    faseCode = faseCode,
                    isOfflineGuest = false,
                    isFirebaseBacked = true
                )
                cacheProfileLocally(profile)
                Result.success(profile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        val profile = UserProfile(
            uid = pending.uid,
            displayName = cleanName,
            email = pending.email,
            role = role,
            classId = cleanClass,
            schoolName = cleanSchool,
            faseCode = faseCode,
            isOfflineGuest = false,
            isFirebaseBacked = false
        )
        cacheProfileLocally(profile)
        return Result.success(profile)
    }

    suspend fun clearGoogleCredentialState() {
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    suspend fun restoreSession(): UserProfile? {
        val app = resolveConfiguredApp()
        if (app != null) {
            val fbUser = getAuth(app).currentUser
            if (fbUser != null) {
                return try {
                    val doc = getDb(app).collection("users").document(fbUser.uid).get().await()
                    if (doc.exists()) {
                        val profile = UserProfile(
                            uid = fbUser.uid,
                            displayName = doc.getString("displayName") ?: fbUser.displayName ?: "Pengguna",
                            email = doc.getString("email") ?: fbUser.email ?: "",
                            role = UserRole.fromId(doc.getString("role")),
                            classId = doc.getString("classId") ?: "SMP1-7B",
                            schoolName = doc.getString("schoolName") ?: "Sekolah Indonesia",
                            faseCode = doc.getString("faseCode") ?: "Fase D",
                            isOfflineGuest = fbUser.isAnonymous,
                            isFirebaseBacked = true
                        )
                        cacheProfileLocally(profile)
                        profile
                    } else {
                        loadCachedProfile()?.copy(isFirebaseBacked = true)
                    }
                } catch (_: Exception) {
                    // Firestore offline cache fallback
                    loadCachedProfile()?.copy(isFirebaseBacked = true)
                }
            }
        }
        return loadCachedProfile()
    }

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<UserProfile> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Email tidak valid atau kata sandi minimal 6 karakter."))
        }

        val app = resolveConfiguredApp()
        if (app != null) {
            return try {
                val authResult = getAuth(app).signInWithEmailAndPassword(cleanEmail, password).await()
                val fbUser = authResult.user
                    ?: return Result.failure(IllegalStateException("Autentikasi gagal."))
                val doc = getDb(app).collection("users").document(fbUser.uid).get().await()
                val profile = UserProfile(
                    uid = fbUser.uid,
                    displayName = doc.getString("displayName") ?: fbUser.displayName ?: cleanEmail.substringBefore("@"),
                    email = fbUser.email ?: cleanEmail,
                    role = UserRole.fromId(doc.getString("role")),
                    classId = doc.getString("classId") ?: "SMP1-7B",
                    schoolName = doc.getString("schoolName") ?: "Sekolah Indonesia",
                    faseCode = doc.getString("faseCode") ?: "Fase D",
                    isOfflineGuest = false,
                    isFirebaseBacked = true
                )
                cacheProfileLocally(profile)
                Result.success(profile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // Local fallback when google-services.json is not yet provisioned
        val storedEmail = prefs.getString("local_reg_email_${cleanEmail.lowercase()}", null)
        val storedPass = prefs.getString("local_reg_pass_${cleanEmail.lowercase()}", null)
        if (storedEmail != null && storedPass == password) {
            val profile = UserProfile(
                uid = prefs.getString("local_reg_uid_${cleanEmail.lowercase()}", UUID.randomUUID().toString())!!,
                displayName = prefs.getString("local_reg_name_${cleanEmail.lowercase()}", cleanEmail.substringBefore("@"))!!,
                email = cleanEmail,
                role = UserRole.fromId(prefs.getString("local_reg_role_${cleanEmail.lowercase()}", "student")),
                classId = prefs.getString("local_reg_class_${cleanEmail.lowercase()}", "SMP1-7B")!!,
                schoolName = prefs.getString("local_reg_school_${cleanEmail.lowercase()}", "Sekolah Indonesia")!!,
                faseCode = prefs.getString("local_reg_fase_${cleanEmail.lowercase()}", "Fase D")!!,
                isOfflineGuest = false,
                isFirebaseBacked = false
            )
            cacheProfileLocally(profile)
            return Result.success(profile)
        }

        return Result.failure(
            IllegalStateException("Akun tidak ditemukan secara lokal. Daftar terlebih dahulu atau tambahkan google-services.json untuk Firebase Auth.")
        )
    }

    suspend fun registerWithEmail(
        displayName: String,
        email: String,
        password: String,
        role: UserRole,
        classId: String,
        schoolName: String,
        faseCode: String
    ): Result<UserProfile> {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim()
        val cleanClass = classId.trim().uppercase().ifBlank { "SMP1-7B" }
        val cleanSchool = schoolName.trim().ifBlank { "Sekolah Nusantara" }

        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama lengkap wajib diisi."))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Masukkan alamat email yang valid."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Kata sandi minimal 6 karakter."))
        }

        val app = resolveConfiguredApp()
        if (app != null) {
            return try {
                val authResult = getAuth(app).createUserWithEmailAndPassword(cleanEmail, password).await()
                val fbUser = authResult.user
                    ?: return Result.failure(IllegalStateException("Pendaftaran akun gagal."))

                fbUser.updateProfile(
                    UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                ).await()

                val db = getDb(app)
                val userMap = hashMapOf(
                    "uid" to fbUser.uid,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "role" to role.id,
                    "classId" to cleanClass,
                    "schoolName" to cleanSchool,
                    "faseCode" to faseCode,
                    "createdAt" to System.currentTimeMillis()
                )
                db.collection("users").document(fbUser.uid).set(userMap).await()

                if (role == UserRole.TEACHER) {
                    val classMap = hashMapOf(
                        "classId" to cleanClass,
                        "name" to "Kelas $cleanClass",
                        "schoolName" to cleanSchool,
                        "faseCode" to faseCode,
                        "teacherId" to fbUser.uid,
                        "createdAt" to System.currentTimeMillis()
                    )
                    db.collection("classrooms").document(cleanClass).set(classMap).await()
                }

                val profile = UserProfile(
                    uid = fbUser.uid,
                    displayName = cleanName,
                    email = cleanEmail,
                    role = role,
                    classId = cleanClass,
                    schoolName = cleanSchool,
                    faseCode = faseCode,
                    isOfflineGuest = false,
                    isFirebaseBacked = true
                )
                cacheProfileLocally(profile)
                Result.success(profile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // Local account persistence fallback when google-services.json is not yet added
        val uid = "local_${UUID.randomUUID().toString().take(8)}"
        val key = cleanEmail.lowercase()
        prefs.edit()
            .putString("local_reg_email_$key", cleanEmail)
            .putString("local_reg_pass_$key", password)
            .putString("local_reg_uid_$key", uid)
            .putString("local_reg_name_$key", cleanName)
            .putString("local_reg_role_$key", role.id)
            .putString("local_reg_class_$key", cleanClass)
            .putString("local_reg_school_$key", cleanSchool)
            .putString("local_reg_fase_$key", faseCode)
            .apply()

        val profile = UserProfile(
            uid = uid,
            displayName = cleanName,
            email = cleanEmail,
            role = role,
            classId = cleanClass,
            schoolName = cleanSchool,
            faseCode = faseCode,
            isOfflineGuest = false,
            isFirebaseBacked = false
        )
        cacheProfileLocally(profile)
        return Result.success(profile)
    }

    suspend fun continueOfflineStudent3T(
        studentName: String,
        faseCode: String,
        classId: String
    ): UserProfile {
        val cleanName = studentName.trim().ifBlank { "Siswa Nusantara" }
        val cleanClass = classId.trim().uppercase().ifBlank { "3T-OFFLINE" }
        val app = resolveConfiguredApp()
        var uid = "offline_${UUID.randomUUID().toString().take(8)}"
        var isFb = false

        if (app != null) {
            try {
                val res = getAuth(app).signInAnonymously().await()
                val fbUser = res.user
                if (fbUser != null) {
                    uid = fbUser.uid
                    isFb = true
                    val userMap = hashMapOf(
                        "uid" to uid,
                        "displayName" to cleanName,
                        "email" to "",
                        "role" to UserRole.STUDENT.id,
                        "classId" to cleanClass,
                        "schoolName" to "Sekolah 3T",
                        "faseCode" to faseCode,
                        "createdAt" to System.currentTimeMillis()
                    )
                    getDb(app).collection("users").document(uid).set(userMap).await()
                }
            } catch (_: Exception) {
                // Offline 3T: stay purely local when no internet
            }
        }

        val profile = UserProfile(
            uid = uid,
            displayName = cleanName,
            email = "",
            role = UserRole.STUDENT,
            classId = cleanClass,
            schoolName = "Mode Belajar 3T",
            faseCode = faseCode,
            isOfflineGuest = true,
            isFirebaseBacked = isFb
        )
        cacheProfileLocally(profile)
        return profile
    }

    suspend fun pushAlertToFirestore(profile: UserProfile, alert: TeacherAlert) {
        val app = resolveConfiguredApp() ?: return
        try {
            val payload = hashMapOf(
                "studentId" to profile.uid,
                "studentName" to profile.displayName,
                "faseCode" to alert.faseCode,
                "topicName" to alert.topicName,
                "alertType" to alert.alertType,
                "description" to alert.description,
                "resolved" to alert.resolved,
                "createdAt" to System.currentTimeMillis()
            )
            getDb(app)
                .collection("classrooms")
                .document(profile.classId.ifBlank { "SMP1-7B" })
                .collection("alerts")
                .document(alert.id)
                .set(payload)
                .await()
        } catch (_: Exception) {
            // Silently queued / ignored when offline
        }
    }

    suspend fun fetchClassroomAlerts(classId: String): List<TeacherAlert>? {
        val app = resolveConfiguredApp() ?: return null
        return try {
            val snap = getDb(app)
                .collection("classrooms")
                .document(classId.ifBlank { "SMP1-7B" })
                .collection("alerts")
                .get()
                .await()
            if (snap.isEmpty) return null
            snap.documents.mapNotNull { doc ->
                val created = (doc.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis()
                TeacherAlert(
                    id = doc.id,
                    studentName = doc.getString("studentName") ?: return@mapNotNull null,
                    faseCode = doc.getString("faseCode") ?: "Fase D",
                    topicName = doc.getString("topicName") ?: "Matematika",
                    alertType = doc.getString("alertType") ?: "cognitive_loop",
                    description = doc.getString("description") ?: "",
                    timestamp = created,
                    resolved = doc.getBoolean("resolved") ?: false
                )
            }.sortedByDescending { it.timestamp }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Subscribes to live Student -> Teacher intervention alerts in Cloud Firestore so
     * anti-cheat guardrail triggers appear instantaneously on the Teacher Dashboard.
     */
    fun observeClassroomAlerts(
        classId: String,
        onUpdate: (List<TeacherAlert>) -> Unit
    ): ListenerRegistration? {
        val app = resolveConfiguredApp() ?: return null
        return try {
            getDb(app)
                .collection("classrooms")
                .document(classId.ifBlank { "SMP1-7B" })
                .collection("alerts")
                .addSnapshotListener { snap, err ->
                    if (err != null || snap == null || snap.isEmpty) return@addSnapshotListener
                    val liveAlerts = snap.documents.mapNotNull { doc ->
                        val created = (doc.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis()
                        TeacherAlert(
                            id = doc.id,
                            studentName = doc.getString("studentName") ?: return@mapNotNull null,
                            faseCode = doc.getString("faseCode") ?: "Fase D",
                            topicName = doc.getString("topicName") ?: "Matematika",
                            alertType = doc.getString("alertType") ?: "cognitive_loop",
                            description = doc.getString("description") ?: "",
                            timestamp = created,
                            resolved = doc.getBoolean("resolved") ?: false
                        )
                    }.sortedByDescending { it.timestamp }
                    if (liveAlerts.isNotEmpty()) {
                        onUpdate(liveAlerts)
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun resolveAlertInFirestore(classId: String, alertId: String) {
        val app = resolveConfiguredApp() ?: return
        try {
            getDb(app)
                .collection("classrooms")
                .document(classId.ifBlank { "SMP1-7B" })
                .collection("alerts")
                .document(alertId)
                .update("resolved", true)
                .await()
        } catch (_: Exception) {
        }
    }

    fun signOut() {
        val app = resolveConfiguredApp()
        if (app != null) {
            try {
                getAuth(app).signOut()
            } catch (_: Exception) {
            }
        }
        prefs.edit()
            .remove("active_uid")
            .remove("active_name")
            .remove("active_email")
            .remove("active_role")
            .remove("active_class")
            .remove("active_school")
            .remove("active_fase")
            .remove("active_offline")
            .apply()
    }

    private fun cacheProfileLocally(profile: UserProfile) {
        prefs.edit()
            .putString("active_uid", profile.uid)
            .putString("active_name", profile.displayName)
            .putString("active_email", profile.email)
            .putString("active_role", profile.role.id)
            .putString("active_class", profile.classId)
            .putString("active_school", profile.schoolName)
            .putString("active_fase", profile.faseCode)
            .putBoolean("active_offline", profile.isOfflineGuest)
            .apply()
    }

    private fun loadCachedProfile(): UserProfile? {
        val uid = prefs.getString("active_uid", null) ?: return null
        val name = prefs.getString("active_name", null) ?: return null
        return UserProfile(
            uid = uid,
            displayName = name,
            email = prefs.getString("active_email", "") ?: "",
            role = UserRole.fromId(prefs.getString("active_role", "student")),
            classId = prefs.getString("active_class", "SMP1-7B") ?: "SMP1-7B",
            schoolName = prefs.getString("active_school", "Sekolah Nusantara") ?: "Sekolah Nusantara",
            faseCode = prefs.getString("active_fase", "Fase D") ?: "Fase D",
            isOfflineGuest = prefs.getBoolean("active_offline", false),
            isFirebaseBacked = resolveConfiguredApp() != null
        )
    }
}
