package com.example.sync

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.configureAppCheck
import com.example.isAppCheckConfigured
import com.example.data.CurriculumRepository
import com.example.data.OnlineKnowledgeService
import com.example.data.StudyProgressRepository
import com.example.data.local.StudyDatabase
import com.example.model.ExerciseDifficulty
import com.example.model.Subject
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

class CurriculumSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!isAppCheckConfigured) {
            configureAppCheck(applicationContext, null)
        }
        val dao = StudyDatabase.getInstance(applicationContext).studyDao()
        val progressRepo = StudyProgressRepository(dao)
        val curriculumRepo = CurriculumRepository()
        val profile = progressRepo.getProfileEntityOnce()

        if (profile != null && !profile.autoSyncEnabled) {
            Log.d(TAG, "Auto-sync disabled by user; skipping background run.")
            return Result.success()
        }

        val grade = (profile?.gradeLevel ?: 6).coerceIn(1, 12)
        val subjectIndex = (profile?.lastSyncedSubjectIndex ?: 0).mod(Subject.entries.size)
        val subject = Subject.entries[subjectIndex]
        val difficulty = if (subjectIndex % 2 == 1) ExerciseDifficulty.ADVANCED else ExerciseDifficulty.STANDARD
        val today = CurriculumRepository.todayDateKey()

        return try {
            val recentQuestions = progressRepo.getRecentQuestionsForGrade(grade)
            val recentTopics = progressRepo.getRecentTopicTitlesForGrade(grade)
            val bundle = OnlineKnowledgeService().fetchFreshCurriculumUpdate(
                grade = grade,
                subject = subject,
                customQuery = "",
                dateKey = today,
                difficulty = difficulty,
                sourceClusterIndex = subjectIndex,
                existingQuestionSnippets = recentQuestions,
                existingTopicTitles = recentTopics,
            )
            if (bundle.topics.isNotEmpty() || bundle.flashcards.isNotEmpty() || bundle.exercises.isNotEmpty()) {
                progressRepo.saveOnlineBundle(
                    bundle = bundle,
                    bundledTopicFingerprints = curriculumRepo.bundledTopicFingerprints,
                    bundledExerciseFingerprints = curriculumRepo.bundledExerciseFingerprints,
                )
                progressRepo.markOnlineSynced(
                    dateKey = today,
                    grade = grade,
                    timestampMillis = System.currentTimeMillis(),
                    nextSubjectIndex = (subjectIndex + 1) % Subject.entries.size,
                )
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Background curriculum sync failed; scheduling retry", e)
            if (runAttemptCount < 2) Result.retry() else Result.failure()
        }
    }

    private companion object {
        const val TAG = "CurriculumSyncWorker"
    }
}

object SyncScheduler {
    private const val PERIODIC_WORK_NAME = "hoc_tot_continuous_curriculum_sync"

    fun scheduleContinuousSync(
        context: Context,
        enabled: Boolean,
        intervalHours: Int,
    ) {
        val workManager = runCatching { WorkManager.getInstance(context.applicationContext) }
            .getOrNull() ?: return
        if (!enabled) {
            workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
            return
        }
        val safeHours = intervalHours.coerceIn(1, 24).toLong()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<CurriculumSyncWorker>(
            repeatInterval = safeHours,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        )
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }
}
