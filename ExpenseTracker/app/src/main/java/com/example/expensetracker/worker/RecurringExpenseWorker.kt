package com.example.expensetracker.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.expensetracker.data.repository.AuthRepository
import com.example.expensetracker.data.repository.RecurringRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Runs ~daily via WorkManager (scheduled in ExpenseTrackerApp). Checks all
 * active autopay templates for the signed-in user and materializes any that
 * are due into real expenses. A no-op if nobody's logged in.
 */
@HiltWorker
class RecurringExpenseWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val authRepository: AuthRepository,
    private val recurringRepository: RecurringRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val uid = authRepository.currentUserId ?: return Result.success()
        return try {
            recurringRepository.generateDueExpenses(uid)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
