package com.example.ollamachat.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ollamachat.Intercanvi
import com.example.ollamachat.OllamaViewModel
import com.example.ollamachat.UiState
import com.example.ollamachat.ui.theme.OllamaChatTheme

/**
 * Pantalla única de l'app.
 * Només llegeix l'estat del ViewModel amb collectAsState() i li notifica els esdeveniments.
 */
@Composable
fun PantallaPregunta(viewModel: OllamaViewModel) {
    val estat by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Android 17 (API 37+) exigeix el permís d'execució ACCESS_LOCAL_NETWORK per
    // connectar a adreces de la xarxa local com 10.0.2.2. En versions anteriors
    // el permís no existeix i no cal demanar-lo.
    val llançadorPermis = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { concedit ->
        if (concedit) viewModel.preguntar() else viewModel.informarPermisDenegat()
    }

    val enPreguntar: () -> Unit = {
        if (tePermisXarxaLocal(context)) {
            viewModel.preguntar()
        } else {
            llançadorPermis.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    ContingutPantalla(
        estat = estat,
        enCanviarPregunta = viewModel::canviarPregunta,
        enPreguntar = enPreguntar,
    )
}

private fun tePermisXarxaLocal(context: Context): Boolean =
    Build.VERSION.SDK_INT < 37 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_LOCAL_NETWORK) ==
        PackageManager.PERMISSION_GRANTED

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContingutPantalla(
    estat: UiState,
    enCanviarPregunta: (String) -> Unit,
    enPreguntar: () -> Unit,
) {
    val potPreguntar = estat.pregunta.isNotBlank() && !estat.carregant

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OllamaChat") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Camp de text per escriure la pregunta
            OutlinedTextField(
                value = estat.pregunta,
                onValueChange = enCanviarPregunta,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("La teva pregunta") },
                placeholder = { Text("Ex.: Què és una abella reina?") },
                enabled = !estat.carregant,
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (potPreguntar) enPreguntar() }),
            )

            // 2. Botó «Pregunta» (es deshabilita mentre espera i mostra «Pensant...»)
            Button(
                onClick = enPreguntar,
                enabled = potPreguntar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (estat.carregant) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Pensant...")
                } else {
                    Text("Pregunta")
                }
            }

            // 3. Zona de text per mostrar la resposta (o l'estat de càrrega / error)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when {
                        estat.carregant -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(
                                    text = "Pensant...",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = "El model està generant la resposta. Això pot trigar uns segons.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        estat.error != null -> {
                            Text(
                                text = "No s'ha pogut obtenir la resposta",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = estat.error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }

                        estat.resposta.isNotBlank() -> {
                            Text(
                                text = "Resposta",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            SelectionContainer {
                                Text(
                                    text = estat.resposta,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }

                        else -> {
                            Text(
                                text = "La resposta apareixerà aquí.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Extras: historial de preguntes i respostes
            if (estat.historial.isNotEmpty()) {
                Text(
                    text = "Historial",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(estat.historial) { intercanvi ->
                        TargetaHistorial(intercanvi)
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetaHistorial(intercanvi: Intercanvi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Pregunta",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = intercanvi.pregunta,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Resposta",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = intercanvi.resposta,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewPantalla() {
    OllamaChatTheme {
        ContingutPantalla(
            estat = UiState(
                pregunta = "Què és una abella reina?",
                resposta = "Una abella reina és la femella fèrtil de la colònia, l'única que pon ous.",
            ),
            enCanviarPregunta = {},
            enPreguntar = {},
        )
    }
}
