package com.example.hilos

// ThreadDemoViewModel.kt
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class ThreadDemoState(
    val mainThreadResult: String = "",
    val ioThreadResult: String = "",
    val defaultThreadResult: String = "",
    val unconfinedThreadResult: String = "",
    val cpuIntensiveResult: String = "",
    val networkResult: String = "",
    val databaseResult: String = "",
    val workManagerStatus: String = "",
    val isLoading: Boolean = false
)

class ThreadDemoViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(ThreadDemoState())
    val state: StateFlow<ThreadDemoState> = _state.asStateFlow()

    private val workManager = WorkManager.getInstance(application)

    // Ejemplo 1: Main Dispatcher (UI Thread)
    fun executeOnMainThread() {
        viewModelScope.launch(Dispatchers.Main) {
            val threadName = Thread.currentThread().name
            Log.d("ThreadDemo", "Main Dispatcher - Thread: $threadName")

            _state.value = _state.value.copy(
                mainThreadResult = "Ejecutado en: $threadName\n(UI Thread - Solo para UI)"
            )
        }
    }

    // Ejemplo 2: IO Dispatcher (para operaciones de I/O)
    fun executeOnIOThread() {
        viewModelScope.launch(Dispatchers.IO) {
            val threadName = Thread.currentThread().name
            Log.d("ThreadDemo", "IO Dispatcher - Thread: $threadName")

            // Simular lectura de archivo
            delay(1000)

            // Actualizar UI - cambio automático a Main
            withContext(Dispatchers.Main) {
                _state.value = _state.value.copy(
                    ioThreadResult = "Ejecutado en: $threadName\n(Worker Thread - Optimizado para I/O)"
                )
            }
        }
    }

    // Ejemplo 3: Default Dispatcher (para operaciones CPU intensivas)
    fun executeOnDefaultThread() {
        viewModelScope.launch(Dispatchers.Default) {
            val threadName = Thread.currentThread().name
            Log.d("ThreadDemo", "Default Dispatcher - Thread: $threadName")

            // Simular operación CPU intensiva
            val result = performCPUIntensiveTask()

            withContext(Dispatchers.Main) {
                _state.value = _state.value.copy(
                    defaultThreadResult = "Ejecutado en: $threadName\n(Worker Thread - CPU intensivo)\nResultado: $result"
                )
            }
        }
    }

    // Ejemplo 4: Unconfined Dispatcher
    fun executeOnUnconfinedThread() {
        viewModelScope.launch(Dispatchers.Unconfined) {
            val threadName1 = Thread.currentThread().name
            Log.d("ThreadDemo", "Unconfined Dispatcher (antes delay) - Thread: $threadName1")

            delay(100)

            val threadName2 = Thread.currentThread().name
            Log.d("ThreadDemo", "Unconfined Dispatcher (después delay) - Thread: $threadName2")

            withContext(Dispatchers.Main) {
                _state.value = _state.value.copy(
                    unconfinedThreadResult = "Antes delay: $threadName1\nDespués delay: $threadName2\n(Cambia de thread)"
                )
            }
        }
    }

    // Ejemplo 5: Múltiples Dispatchers con withContext()
    fun executeComplexOperation() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            try {
                // 1. Operación CPU intensiva
                val cpuResult = withContext(Dispatchers.Default) {
                    Log.d("ThreadDemo", "CPU Task - Thread: ${Thread.currentThread().name}")
                    performCPUIntensiveTask()
                }

                // 2. Operación de red (simulada)
                val networkData = withContext(Dispatchers.IO) {
                    Log.d("ThreadDemo", "Network Task - Thread: ${Thread.currentThread().name}")
                    simulateNetworkCall()
                }

                // 3. Operación de base de datos (simulada)
                val dbResult = withContext(Dispatchers.IO) {
                    Log.d("ThreadDemo", "Database Task - Thread: ${Thread.currentThread().name}")
                    simulateDatabaseQuery()
                }

                // 4. Actualizar UI (automáticamente en Main)
                _state.value = _state.value.copy(
                    cpuIntensiveResult = "CPU: $cpuResult",
                    networkResult = "Network: $networkData",
                    databaseResult = "DB: $dbResult",
                    isLoading = false
                )

            } catch (e: Exception) {
                Log.e("ThreadDemo", "Error en operación compleja", e)
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    // Ejemplo 6: WorkManager para tareas en background
    fun scheduleBackgroundWork() {
        val workRequest = OneTimeWorkRequestBuilder<ThreadDemoWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        workManager.enqueue(workRequest)

        // Observar el estado del trabajo
        viewModelScope.launch {
            workManager.getWorkInfoByIdFlow(workRequest.id).collect { workInfo ->
                val status = when (workInfo?.state) {
                    WorkInfo.State.ENQUEUED -> "En cola"
                    WorkInfo.State.RUNNING -> "Ejecutándose en background"
                    WorkInfo.State.SUCCEEDED -> "Completado exitosamente"
                    WorkInfo.State.FAILED -> "Falló"
                    WorkInfo.State.CANCELLED -> "Cancelado"
                    else -> "Estado desconocido"
                }

                _state.value = _state.value.copy(
                    workManagerStatus = "WorkManager: $status"
                )
            }
        }
    }

    // Funciones auxiliares para simular operaciones
    private suspend fun performCPUIntensiveTask(): Int {
        delay(1500) // Simular procesamiento
        return (1..1000000).sum() % 10000
    }

    private suspend fun simulateNetworkCall(): String {
        delay(2000) // Simular latencia de red
        return "Datos recibidos de API"
    }

    private suspend fun simulateDatabaseQuery(): String {
        delay(1000) // Simular consulta DB
        return "10 registros obtenidos"
    }

    // Cancelar todas las coroutines al destruir el ViewModel
    override fun onCleared() {
        super.onCleared()
        Log.d("ThreadDemo", "ViewModel cleared - Coroutines canceladas")
    }
}