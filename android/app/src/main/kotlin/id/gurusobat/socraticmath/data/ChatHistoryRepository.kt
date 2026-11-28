package id.gurusobat.socraticmath.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import id.gurusobat.socraticmath.ui.SavedSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Offline-first Chat History Repository backed by local SQLite and Cloud Firestore
 * (`users/{uid}/sessions/{sessionId}`).
 *
 * - Always reads and writes locally in SQLite (scoped by `uid`), ensuring instant
 *   startup and full offline support for 3T Guest Mode.
 * - Automatically syncs sessions to Cloud Firestore for Firebase-authenticated users,
 *   adhering strictly to the schema validated in `firestore.rules`.
 */
class ChatHistoryRepository(
    private val context: Context,
    private val hybridRepo: FirebaseHybridRepository
) {
    private val dbHelper = ChatHistoryDbHelper(context.applicationContext)

    private fun resolveConfiguredApp(): FirebaseApp? {
        if (!hybridRepo.hasFirebaseConfiguration()) return null
        return FirebaseApp.getApps(context).firstOrNull()
    }

    private fun getDb(app: FirebaseApp): FirebaseFirestore = Firebase.firestore(app)

    private fun canSyncToFirestore(profile: UserProfile): Boolean {
        if (!profile.isFirebaseBacked || profile.isOfflineGuest) return false
        val app = resolveConfiguredApp() ?: return false
        val authUid = runCatching { Firebase.auth(app).currentUser?.uid }.getOrNull()
        return authUid != null && authUid == profile.uid
    }

    suspend fun loadLocalSessions(uid: String): List<SavedSession> = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext emptyList()
        val db = dbHelper.readableDatabase
        val results = mutableListOf<SavedSession>()
        db.query(
            TABLE_SESSIONS,
            null,
            "$COL_UID = ?",
            arrayOf(uid),
            null,
            null,
            "$COL_UPDATED_AT DESC",
            MAX_CACHED_SESSIONS.toString()
        ).use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(COL_SESSION_ID)
            val idxTitle = cursor.getColumnIndexOrThrow(COL_TITLE)
            val idxFase = cursor.getColumnIndexOrThrow(COL_FASE_CODE)
            val idxTopic = cursor.getColumnIndexOrThrow(COL_TOPIC_NAME)
            val idxStage = cursor.getColumnIndexOrThrow(COL_SOCRATIC_STAGE)
            val idxCreated = cursor.getColumnIndexOrThrow(COL_CREATED_AT)
            val idxUpdated = cursor.getColumnIndexOrThrow(COL_UPDATED_AT)
            val idxMessages = cursor.getColumnIndexOrThrow(COL_MESSAGES_JSON)

            while (cursor.moveToNext()) {
                val createdAt = cursor.getLong(idxCreated)
                val updatedAt = cursor.getLong(idxUpdated)
                val messages = deserializeMessages(cursor.getString(idxMessages))
                if (messages.isEmpty()) continue
                results.add(
                    SavedSession(
                        id = cursor.getString(idxId),
                        title = cursor.getString(idxTitle),
                        faseCode = cursor.getString(idxFase),
                        topicName = cursor.getString(idxTopic),
                        timestampLabel = formatTimestampLabel(updatedAt),
                        messages = messages,
                        socraticStage = cursor.getInt(idxStage).coerceIn(1, 4),
                        createdAt = createdAt,
                        updatedAt = updatedAt
                    )
                )
            }
        }
        results
    }

    suspend fun upsertSession(profile: UserProfile, session: SavedSession) {
        if (profile.uid.isBlank() || session.messages.none { it.isUser }) return

        // 1. Always persist locally to SQLite first
        withContext(Dispatchers.IO) {
            upsertLocalSession(profile.uid, session)
        }

        // 2. Sync to Firestore when Firebase-authenticated
        if (canSyncToFirestore(profile)) {
            pushSessionToFirestore(profile.uid, session)
        }
    }

    /**
     * Merges remote Firestore sessions with local SQLite sessions for the signed-in user.
     * Returns the merged, descending-sorted session list.
     */
    suspend fun syncWithFirestore(profile: UserProfile): List<SavedSession> {
        val localSessions = loadLocalSessions(profile.uid)
        if (!canSyncToFirestore(profile)) return localSessions

        val app = resolveConfiguredApp() ?: return localSessions
        val remoteSessions = try {
            val snap = getDb(app)
                .collection("users")
                .document(profile.uid)
                .collection("sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(MAX_CACHED_SESSIONS.toLong())
                .get()
                .await()

            snap.documents.mapNotNull { doc ->
                parseFirestoreSession(doc.id, doc.data ?: return@mapNotNull null)
            }
        } catch (_: Exception) {
            return localSessions
        }

        val localById = localSessions.associateBy { it.id }
        val remoteById = remoteSessions.associateBy { it.id }
        val allIds = (localById.keys + remoteById.keys).distinct()

        val merged = mutableListOf<SavedSession>()
        val toPushRemote = mutableListOf<SavedSession>()
        val toSaveLocal = mutableListOf<SavedSession>()

        for (id in allIds) {
            val local = localById[id]
            val remote = remoteById[id]
            when {
                local != null && remote == null -> {
                    merged.add(local)
                    toPushRemote.add(local)
                }
                local == null && remote != null -> {
                    merged.add(remote)
                    toSaveLocal.add(remote)
                }
                local != null && remote != null -> {
                    if (remote.updatedAt > local.updatedAt ||
                        (remote.updatedAt == local.updatedAt && remote.messages.size > local.messages.size)
                    ) {
                        merged.add(remote)
                        toSaveLocal.add(remote)
                    } else {
                        merged.add(local)
                        if (local.updatedAt > remote.updatedAt || local.messages.size > remote.messages.size) {
                            toPushRemote.add(local)
                        }
                    }
                }
            }
        }

        if (toSaveLocal.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                toSaveLocal.forEach { upsertLocalSession(profile.uid, it) }
            }
        }

        toPushRemote.forEach { session ->
            pushSessionToFirestore(profile.uid, session)
        }

        return merged
            .sortedByDescending { it.updatedAt }
            .take(MAX_CACHED_SESSIONS)
    }

    suspend fun deleteSession(profile: UserProfile, sessionId: String) {
        withContext(Dispatchers.IO) {
            dbHelper.writableDatabase.delete(
                TABLE_SESSIONS,
                "$COL_UID = ? AND $COL_SESSION_ID = ?",
                arrayOf(profile.uid, sessionId)
            )
        }
        if (canSyncToFirestore(profile)) {
            val app = resolveConfiguredApp() ?: return
            try {
                getDb(app)
                    .collection("users")
                    .document(profile.uid)
                    .collection("sessions")
                    .document(sessionId)
                    .delete()
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun deleteAllSessions(profile: UserProfile) {
        if (profile.uid.isBlank()) return
        withContext(Dispatchers.IO) {
            dbHelper.writableDatabase.delete(
                TABLE_SESSIONS,
                "$COL_UID = ?",
                arrayOf(profile.uid)
            )
        }
        if (canSyncToFirestore(profile)) {
            val app = resolveConfiguredApp() ?: return
            try {
                val db = getDb(app)
                val snap = db
                    .collection("users")
                    .document(profile.uid)
                    .collection("sessions")
                    .get()
                    .await()
                val docs = snap.documents
                for (chunk in docs.chunked(400)) {
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun upsertLocalSession(uid: String, session: SavedSession) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(COL_SESSION_ID, session.id)
            put(COL_UID, uid)
            put(COL_TITLE, session.title)
            put(COL_FASE_CODE, session.faseCode)
            put(COL_TOPIC_NAME, session.topicName)
            put(COL_SOCRATIC_STAGE, session.socraticStage.coerceIn(1, 4))
            put(COL_CREATED_AT, session.createdAt)
            put(COL_UPDATED_AT, session.updatedAt)
            put(COL_MESSAGES_JSON, serializeMessages(session.messages))
        }
        db.insertWithOnConflict(TABLE_SESSIONS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private suspend fun pushSessionToFirestore(uid: String, session: SavedSession) {
        val app = resolveConfiguredApp() ?: return
        try {
            val cappedMessages = session.messages.takeLast(MAX_FIRESTORE_MESSAGES).map { msg ->
                hashMapOf<String, Any?>(
                    "id" to msg.id,
                    "isUser" to msg.isUser,
                    "text" to msg.text.take(4000),
                    "timestamp" to msg.timestamp,
                    "sourceType" to msg.sourceType?.name,
                    "attachmentLabel" to msg.attachmentLabel?.take(200),
                    "latencyMs" to msg.latencyMs
                )
            }

            // Schema strictly conforms to firestore.rules isValidSession(data, uid)
            val payload = hashMapOf<String, Any>(
                "sessionId" to session.id.take(128),
                "uid" to uid,
                "topicName" to session.topicName.take(200),
                "faseCode" to session.faseCode.take(20),
                "problemText" to session.title.take(5000),
                "status" to "saved",
                "socraticStage" to session.socraticStage.coerceIn(1, 4),
                "messages" to cappedMessages,
                "createdAt" to session.createdAt,
                "updatedAt" to session.updatedAt
            )

            getDb(app)
                .collection("users")
                .document(uid)
                .collection("sessions")
                .document(session.id.take(128))
                .set(payload)
                .await()
        } catch (_: Exception) {
            // Offline or permission error; local SQLite copy remains intact
        }
    }

    private fun parseFirestoreSession(docId: String, data: Map<String, Any>): SavedSession? {
        val rawMessages = data["messages"] as? List<*> ?: return null
        val messages = rawMessages.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val text = map["text"] as? String ?: return@mapNotNull null
            val isUser = map["isUser"] as? Boolean ?: false
            val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: "${docId}_${map.hashCode()}"
            val timestamp = extractEpochMillis(map["timestamp"]) ?: System.currentTimeMillis()
            val sourceTypeName = map["sourceType"] as? String
            val sourceType = sourceTypeName?.let { name ->
                runCatching { InferenceSourceType.valueOf(name) }.getOrNull()
            }
            val attachmentLabel = map["attachmentLabel"] as? String
            val latencyMs = (map["latencyMs"] as? Number)?.toLong()

            ChatMessage(
                id = id,
                isUser = isUser,
                text = text,
                timestamp = timestamp,
                sourceType = sourceType,
                attachmentLabel = attachmentLabel,
                isStreaming = false,
                latencyMs = latencyMs
            )
        }
        if (messages.none { it.isUser }) return null

        val createdAt = extractEpochMillis(data["createdAt"])
            ?: messages.firstOrNull()?.timestamp
            ?: System.currentTimeMillis()
        val updatedAt = extractEpochMillis(data["updatedAt"])
            ?: messages.lastOrNull()?.timestamp
            ?: createdAt
        val topicName = (data["topicName"] as? String).orEmpty().ifBlank { "Matematika" }
        val faseCode = (data["faseCode"] as? String).orEmpty().ifBlank { "Fase D" }
        val title = (data["problemText"] as? String)?.takeIf { it.isNotBlank() }
            ?: messages.firstOrNull { it.isUser }?.text?.lines()?.firstOrNull { it.isNotBlank() }
            ?: topicName
        val cleanTitle = if (title.length > 52) title.take(52) + "…" else title
        val stage = ((data["socraticStage"] as? Number)?.toInt() ?: 1).coerceIn(1, 4)

        return SavedSession(
            id = (data["sessionId"] as? String)?.takeIf { it.isNotBlank() } ?: docId,
            title = cleanTitle,
            faseCode = faseCode,
            topicName = topicName,
            timestampLabel = formatTimestampLabel(updatedAt),
            messages = messages,
            socraticStage = stage,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun extractEpochMillis(value: Any?): Long? = when (value) {
        is Number -> value.toLong()
        is com.google.firebase.Timestamp -> value.toDate().time
        else -> null
    }

    private fun serializeMessages(messages: List<ChatMessage>): String {
        val arr = JSONArray()
        messages.takeLast(MAX_FIRESTORE_MESSAGES).forEach { msg ->
            val obj = JSONObject().apply {
                put("id", msg.id)
                put("isUser", msg.isUser)
                put("text", msg.text)
                put("timestamp", msg.timestamp)
                if (msg.sourceType != null) put("sourceType", msg.sourceType.name)
                if (msg.attachmentLabel != null) put("attachmentLabel", msg.attachmentLabel)
                if (msg.latencyMs != null) put("latencyMs", msg.latencyMs)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeMessages(json: String): List<ChatMessage> {
        return try {
            val arr = JSONArray(json)
            val list = ArrayList<ChatMessage>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val sourceName = obj.optString("sourceType", "").takeIf { it.isNotBlank() }
                val sourceType = sourceName?.let { name ->
                    runCatching { InferenceSourceType.valueOf(name) }.getOrNull()
                }
                val attachmentLabel = obj.optString("attachmentLabel", "").takeIf { it.isNotBlank() }
                val latencyMs = if (obj.has("latencyMs") && !obj.isNull("latencyMs")) obj.optLong("latencyMs") else null
                list.add(
                    ChatMessage(
                        id = obj.optString("id"),
                        isUser = obj.optBoolean("isUser", false),
                        text = obj.optString("text", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        sourceType = sourceType,
                        attachmentLabel = attachmentLabel,
                        isStreaming = false,
                        latencyMs = latencyMs
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val DB_NAME = "guru_sobat_chat_history.db"
        private const val DB_VERSION = 1
        private const val TABLE_SESSIONS = "chat_sessions"

        private const val COL_SESSION_ID = "session_id"
        private const val COL_UID = "uid"
        private const val COL_TITLE = "title"
        private const val COL_FASE_CODE = "fase_code"
        private const val COL_TOPIC_NAME = "topic_name"
        private const val COL_SOCRATIC_STAGE = "socratic_stage"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_UPDATED_AT = "updated_at"
        private const val COL_MESSAGES_JSON = "messages_json"

        private const val MAX_CACHED_SESSIONS = 50
        private const val MAX_FIRESTORE_MESSAGES = 200

        fun formatTimestampLabel(epochMillis: Long): String {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply { timeInMillis = epochMillis }
            val isSameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
            val pattern = if (isSameDay) "HH:mm" else "dd MMM, HH:mm"
            return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMillis))
        }
    }

    private class ChatHistoryDbHelper(context: Context) :
        SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE $TABLE_SESSIONS (
                    $COL_SESSION_ID TEXT PRIMARY KEY,
                    $COL_UID TEXT NOT NULL,
                    $COL_TITLE TEXT NOT NULL,
                    $COL_FASE_CODE TEXT NOT NULL,
                    $COL_TOPIC_NAME TEXT NOT NULL,
                    $COL_SOCRATIC_STAGE INTEGER NOT NULL,
                    $COL_CREATED_AT INTEGER NOT NULL,
                    $COL_UPDATED_AT INTEGER NOT NULL,
                    $COL_MESSAGES_JSON TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX idx_sessions_uid_updated ON $TABLE_SESSIONS ($COL_UID, $COL_UPDATED_AT DESC)"
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_SESSIONS")
            onCreate(db)
        }
    }
}
