package com.example.data

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.json.JSONObject

class SyncLearningDataWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val TAG = "SyncLearningDataWorker"

    override suspend fun doWork(): Result {
        Log.d(TAG, "⏰ WorkManager worker has been awakened to synchronize cached learning data.")

        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.rafiqDao()
        val remoteDataSource: RemoteDataSource = RemoteDataSourceImpl(applicationContext)

        try {
            // Find records with syncStatus = PENDING or FAILED
            val unsyncedItems = dao.getUnsyncedQueueItems()
            Log.d(TAG, "📂 Found ${unsyncedItems.size} unsynced items in Room queue.")

            for (item in unsyncedItems) {
                Log.d(TAG, "⏳ Processing item ${item.itemId} (Entity: ${item.entityName}, Action: ${item.actionType})")
                
                // Switch status to SYNCING in DB
                dao.updateSyncStatusByItemId(item.itemId, SyncStatus.SYNCING.name)

                val syncResult = try {
                    executeSyncAction(item, remoteDataSource)
                } catch (e: Exception) {
                    Log.e(TAG, "⚠️ Exception occurred while syncing item ${item.itemId}: ${e.message}")
                    SyncStatus.FAILED
                }

                if (syncResult == SyncStatus.SYNCED) {
                    Log.d(TAG, "✅ Cleaned and successfully synced item: ${item.itemId}")
                    dao.updateSyncStatusByItemId(item.itemId, SyncStatus.SYNCED.name)
                    // Optional: remove after success, but let's keep it in room with status SYNCED as requested
                    // "mark records as SYNCED only after successful server response" -> so we update syncStatus to SYNCED!
                } else {
                    Log.w(TAG, "❌ Sync failed for item: ${item.itemId}. Marked back as FAILED.")
                    dao.updateSyncStatusByItemId(item.itemId, SyncStatus.FAILED.name)
                }
            }
            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "🚨 Fatal error in SyncLearningDataWorker: ${e.message}")
            return Result.retry()
        }
    }

    private suspend fun executeSyncAction(item: SyncQueueItem, remote: RemoteDataSource): SyncStatus {
        val payload = JSONObject(item.payloadJson)
        return when (item.entityName) {
            "StudentAnswer" -> {
                val answer = StudentAnswer(
                    studentId = payload.optString("studentId", "std_default"),
                    exerciseId = payload.optString("exerciseId", ""),
                    lessonId = payload.optString("lessonId", null),
                    selectedChoice = payload.optString("selectedChoice", "A"),
                    isCorrect = payload.optBoolean("isCorrect", false),
                    durationSeconds = payload.optInt("durationSeconds", 10),
                    tenantId = item.tenantId
                )
                remote.syncStudentAnswer(answer)
            }
            "LearningTask_Predictive" -> {
                val taskId = payload.optInt("taskId", 0)
                val predictiveAnswer = payload.optString("predictiveAnswer", "")
                remote.syncPredictiveAnswer(taskId, predictiveAnswer)
            }
            "AiFeedbackLog" -> {
                val log = AiFeedbackLog(
                    logId = item.itemId,
                    studentId = payload.optString("studentId", "std_default"),
                    exerciseId = payload.optString("exerciseId", ""),
                    promptSent = payload.optString("promptSent", ""),
                    responseReceived = payload.optString("responseReceived", ""),
                    wasSuccessful = payload.optBoolean("wasSuccessful", true),
                    tenantId = item.tenantId
                )
                remote.syncAiFeedbackLog(log)
            }
            "LearningDNA" -> {
                val dna = LearningDNA(
                    studentId = payload.optString("studentId", "std_default"),
                    memoryIndex = payload.optDouble("memoryIndex", 0.5).toFloat(),
                    logicIndex = payload.optDouble("logicIndex", 0.5).toFloat(),
                    readingIndex = payload.optDouble("readingIndex", 0.5).toFloat(),
                    attentionIndex = payload.optDouble("attentionIndex", 0.5).toFloat(),
                    applicationIndex = payload.optDouble("applicationIndex", 0.5).toFloat(),
                    strengthsArabic = payload.optString("strengthsArabic", ""),
                    weaknessesArabic = payload.optString("weaknessesArabic", "")
                )
                remote.syncLearningDNA(dna)
            }
            "LearningReport_ViewTransaction" -> {
                val reportId = payload.optString("reportId", "")
                val timestamp = payload.optLong("timestamp", System.currentTimeMillis())
                remote.syncParentReportOpening(reportId, timestamp)
            }
            "Subscription" -> {
                val tenantId = payload.optString("tenantId", "tenant_sandbox")
                val isPremium = payload.optBoolean("isPremium", false)
                remote.syncSubscriptionStatus(tenantId, isPremium)
            }
            else -> {
                Log.w(TAG, "❓ Unknown entityName type: ${item.entityName}")
                SyncStatus.FAILED
            }
        }
    }
}
