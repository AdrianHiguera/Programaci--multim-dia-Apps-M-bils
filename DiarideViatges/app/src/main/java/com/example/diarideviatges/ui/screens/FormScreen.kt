package com.example.diarideviatges.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diarideviatges.model.Difficulty
import com.example.diarideviatges.viewmodel.TravelDiaryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Pantalla 1: Formulari de Nova Ruta (FormScreen)
 * Inclou tots els components sol·licitats amb validació en temps real.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    viewModel: TravelDiaryViewModel,
    onNavigateToPostal: (String) -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Estat per controlar el DatePickerDialog de Material 3
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    // Mostrar missatges Toast temporals si n'hi ha cap
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CompassCalibration,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Nou Diari de Viatges",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        BadgeBox(count = uiState.routes.size) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Històric de Rutes desades"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Capçalera introductoria
            Text(
                text = "Registra la teva crònica de ruta",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            // 1. Nom de la ruta (OutlinedTextField)
            OutlinedTextField(
                value = uiState.routeName,
                onValueChange = { viewModel.onRouteNameChanged(it) },
                label = { Text("Nom de la Ruta *") },
                placeholder = { Text("Ex: Ruta dels Set Llacs") },
                leadingIcon = { Icon(Icons.Default.Map, contentDescription = null) },
                isError = uiState.routeNameError != null,
                supportingText = {
                    uiState.routeNameError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Destí (OutlinedTextField)
            OutlinedTextField(
                value = uiState.destination,
                onValueChange = { viewModel.onDestinationChanged(it) },
                label = { Text("Destí *") },
                placeholder = { Text("Ex: Pirineus, Girona...") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                isError = uiState.destinationError != null,
                supportingText = {
                    uiState.destinationError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Nivell de dificultat (FilterChips: Fàcil, Moderada, Exigent)
            Column {
                Text(
                    text = "Nivell de Dificultat *",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = uiState.difficulty == diff
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.onDifficultyChanged(diff) },
                            label = { Text(diff.displayName) },
                            leadingIcon = if (selected) {
                                { Text("✓", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                            } else null
                        )
                    }
                }
            }

            // 4. Pressupost estimat (OutlinedTextField amb KeyboardType.Decimal)
            OutlinedTextField(
                value = uiState.estimatedBudget,
                onValueChange = { viewModel.onBudgetChanged(it) },
                label = { Text("Pressupost Estimat (€) *") },
                placeholder = { Text("Ex: 150.0") },
                leadingIcon = { Icon(Icons.Default.Euro, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = uiState.budgetError != null,
                supportingText = {
                    uiState.budgetError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 5. Data de la ruta (DatePickerDialog M3)
            OutlinedTextField(
                value = uiState.date,
                onValueChange = {}, // Lectura mitjançant el diàleg
                readOnly = true,
                label = { Text("Data de la Ruta *") },
                placeholder = { Text("Selecciona la data") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                isError = uiState.dateError != null,
                supportingText = {
                    uiState.dateError?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                },
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            )

            // 6. Viatge en solitari (Switch)
            Surface(
                tonalElevation = 1.dp,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column {
                            Text(
                                text = "Ruta feta en solitari",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (uiState.isSolo) "Viatge individual" else "Viatge acompanyat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = uiState.isSolo,
                        onCheckedChange = { viewModel.onIsSoloChanged(it) }
                    )
                }
            }

            // 7. Notes de l'experiència (OutlinedTextField multilínia)
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onNotesChanged(it) },
                label = { Text("Notes de l'experiència / Relat") },
                placeholder = { Text("Descriu punts d'interès, racons especials, consells...") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Acció Principal: Botó "Generar Postal / Crònica"
            Button(
                onClick = {
                    val savedRoute = viewModel.saveCurrentRoute(context)
                    if (savedRoute != null) {
                        onNavigateToPostal(savedRoute.id)
                    }
                },
                enabled = uiState.isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Generar Postal / Crònica",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Acció Secundària: Veure Històric
            OutlinedButton(
                onClick = onNavigateToHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(text = "Consultar Històric de Rutes Desades")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Modal DatePickerDialog de Material 3
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            // Corregim la zona horària UTC per mostrar la data exacta triada
                            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            sdf.timeZone = TimeZone.getTimeZone("UTC")
                            val formattedDate = sdf.format(Date(millis))
                            viewModel.onDateChanged(formattedDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("D'acord")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel·lar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * Component auxiliar per mostrar un comptador al costat de la icona de l'històric.
 */
@Composable
private fun BadgeBox(
    count: Int,
    content: @Composable () -> Unit
) {
    BadgedBox(
        badge = {
            if (count > 0) {
                Badge { Text(count.toString()) }
            }
        }
    ) {
        content()
    }
}
