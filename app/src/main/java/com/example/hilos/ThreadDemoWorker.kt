package com.example.hilos


import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

class ThreadDemoWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("ThreadDemo", "WorkManager - Thread: ${Thread.currentThread().name}")

        // Simular tarea pesada en background
        for (i in 1..5) {
            delay(1000)
            Log.d("ThreadDemo", "WorkManager progreso: $i/5")
        }

        return Result.success()
    }
}