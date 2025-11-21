package com.example.hilos
// MainActivity.kt (VERSIÓN CORREGIDA - SCROLL MEJORADO)
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    LaunchedEffect(Unit) {
        Log.d("ThreadDemo", "LaunchedEffect - Thread: ${Thread.currentThread().name}")
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Demo de Hilos y Coroutines") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Indicador de carga
                AnimatedVisibility(visible = state.isLoading) {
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
                SectionHeader("2. Operación Multi-Thread")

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

                AnimatedVisibility(visible = state.cpuIntensiveResult.isNotEmpty()) {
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
                SectionHeader("3. WorkManager")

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

                AnimatedVisibility(visible = state.workManagerStatus.isNotEmpty()) {
                    ResultCard(
                        title = "Estado WorkManager:",
                        results = listOf(state.workManagerStatus)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Sección 4: Scope del Composable
                SectionHeader("4. Composable Scope")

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

                // Sección 5: Información
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                InfoCard()
            }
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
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
            }
        }

        // Tarjeta de resultado FUERA del Card principal
        AnimatedVisibility(visible = result.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(
                        text = "📊 Resultado:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = result,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            results.forEach { result ->
                if (result.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = "• ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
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
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "📋 Información sobre Hilos",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            InfoItem(
                emoji = "🎨",
                title = "Main Thread:",
                description = "Único thread para UI. NUNCA bloquear."
            )

            InfoItem(
                emoji = "⚙️",
                title = "Worker Threads:",
                description = "Threads en background para operaciones pesadas."
            )

            InfoItem(
                emoji = "🔄",
                title = "viewModelScope:",
                description = "Se cancela al destruir el ViewModel."
            )

            InfoItem(
                emoji = "♻️",
                title = "lifecycleScope:",
                description = "Se cancela según ciclo de vida del componente."
            )

            InfoItem(
                emoji = "📦",
                title = "WorkManager:",
                description = "Para tareas que deben ejecutarse incluso si se cierra la app."
            )

            Spacer(modifier = Modifier.height(8.dp))

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Row {
                Text(
                    text = "💡 ",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Revisa Logcat para ver los threads en acción",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun InfoItem(
    emoji: String,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(end = 8.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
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
}