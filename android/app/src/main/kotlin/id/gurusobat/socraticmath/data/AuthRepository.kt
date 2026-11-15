package id.gurusobat.socraticmath.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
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
                TeacherAlert(
                    id = doc.id,
                    studentName = doc.getString("studentName") ?: return@mapNotNull null,
                    faseCode = doc.getString("faseCode") ?: "Fase D",
                    topicName = doc.getString("topicName") ?: "Matematika",
                    alertType = doc.getString("alertType") ?: "cognitive_loop",
                    description = doc.getString("description") ?: "",
                    resolved = doc.getBoolean("resolved") ?: false
                )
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
