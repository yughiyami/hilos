package com.example.hilos
// MainActivity.kt (VERSIÓN MEJORADA CON SCROLL)
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ejemplo de lifecycleScope - se ejecuta cuando se crea la Activity
        lifecycleScope.launch {
            Log.d("ThreadDemo", "lifecycleScope - Thread: ${Thread.currentThread().name}")
            delay(1000)
            Log.d("ThreadDemo", "lifecycleScope completado")
        }

        setContent {
            MaterialTheme {
                ThreadDemoScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadDemoScreen(
    viewModel: ThreadDemoViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Ejemplo de LaunchedEffect
    LaunchedEffect(Unit) {
        Log.d("ThreadDemo", "LaunchedEffect - Thread: ${Thread.currentThread().name}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Demo de Hilos y Coroutines") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Indicador de carga
            if (state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            // Sección 1: Dispatchers básicos
            SectionHeader("1. Dispatchers Básicos")

            DemoButton(
                text = "Main Thread (UI)",
                onClick = { viewModel.executeOnMainThread() },
                result = state.mainThreadResult,
                description = "Dispatcher.Main - Solo para operaciones de UI"
            )

            DemoButton(
                text = "IO Thread",
                onClick = { viewModel.executeOnIOThread() },
                result = state.ioThreadResult,
                description = "Dispatcher.IO - Para operaciones de entrada/salida"
            )

            DemoButton(
                text = "Default Thread (CPU)",
                onClick = { viewModel.executeOnDefaultThread() },
                result = state.defaultThreadResult,
                description = "Dispatcher.Default - Para operaciones CPU intensivas"
            )

            DemoButton(
                text = "Unconfined",
                onClick = { viewModel.executeOnUnconfinedThread() },
                result = state.unconfinedThreadResult,
                description = "Dispatcher.Unconfined - No confinado a un thread"
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Sección 2: Operación compleja
            SectionHeader("2. Operación Multi-Thread con withContext()")

            Text(
                text = "Combina múltiples dispatchers en una sola operación",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = { viewModel.executeComplexOperation() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading
            ) {
                Text("Ejecutar Operación Compleja")
            }

            if (state.cpuIntensiveResult.isNotEmpty()) {
                ResultCard(
                    title = "Resultados Multi-Thread:",
                    results = listOf(
                        state.cpuIntensiveResult,
                        state.networkResult,
                        state.databaseResult
                    )
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Sección 3: WorkManager
            SectionHeader("3. WorkManager (Background Persistente)")

            Text(
                text = "Para tareas que sobreviven al proceso de la app",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = { viewModel.scheduleBackgroundWork() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar Trabajo en Background")
            }

            if (state.workManagerStatus.isNotEmpty()) {
                ResultCard(
                    title = "Estado WorkManager:",
                    results = listOf(state.workManagerStatus)
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Sección 4: Scope del Composable
            SectionHeader("4. rememberCoroutineScope (Composable Scope)")

            Text(
                text = "Scope ligado al ciclo de vida del Composable",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = {
                    scope.launch {
                        Log.d("ThreadDemo", "rememberCoroutineScope - Thread: ${Thread.currentThread().name}")

                        withContext(Dispatchers.IO) {
                            Log.d("ThreadDemo", "rememberCoroutineScope IO - Thread: ${Thread.currentThread().name}")
                            delay(1000)
                        }

                        Log.d("ThreadDemo", "rememberCoroutineScope volvió a Main")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ejecutar con rememberCoroutineScope")
            }

            // Sección 5: Información adicional
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            InfoCard()

            // Espaciado inferior para mejor scroll
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun DemoButton(
    text: String,
    onClick: () -> Unit,
    result: String,
    description: String = ""
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text)
            }

            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (result.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = result,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun ResultCard(
    title: String,
    results: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            results.forEach { result ->
                Text(
                    text = "• $result",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun InfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📋 Información",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            InfoItem(
                title = "Main Thread:",
                description = "Único thread para UI. NUNCA bloquear."
            )

            InfoItem(
                title = "Worker Threads:",
                description = "Threads en background para operaciones pesadas."
            )

            InfoItem(
                title = "viewModelScope:",
                description = "Se cancela al destruir el ViewModel."
            )

            InfoItem(
                title = "lifecycleScope:",
                description = "Se cancela según ciclo de vida del componente."
            )

            InfoItem(
                title = "WorkManager:",
                description = "Para tareas que deben ejecutarse incluso si se cierra la app."
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "💡 Revisa Logcat para ver los threads en acción",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun InfoItem(
    title: String,
    description: String
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}