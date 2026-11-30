package cl.vitairos.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.vitairos.model.BorradorEmocional
import cl.vitairos.model.Emocion
import cl.vitairos.model.RegistroEmocional
import cl.vitairos.ui.components.BotonPrincipal
import cl.vitairos.viewmodel.EstadoDiario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idioma = Locale.forLanguageTag("es-CL")

@Composable
fun HistorialEmocionalScreen(
    estado: EstadoDiario,
    onNuevo: () -> Unit,
    onEditar: (Long) -> Unit,
    onEliminar: (Long) -> Unit,
    onReintentar: () -> Unit
) {
    var borrar by remember { mutableStateOf<RegistroEmocional?>(null) }
    val grupos = remember(estado.registros) {
        val formato = SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", idioma)
        estado.registros.orEmpty().groupBy { formato.format(Date(it.fecha)) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Mi historial",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Tus registros se guardan en este dispositivo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BotonPrincipal(
                    "Registrar emoción",
                    onNuevo,
                    enabled = estado.registros != null && !estado.ocupado
                )
            }
        }

        if (estado.ocupado) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        }

        estado.error?.let { mensaje ->
            item {
                Text(mensaje, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onReintentar) { Text("Actualizar historial") }
            }
        }

        if (estado.registros?.isEmpty() == true) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        "Aún no hay registros. Agrega tu primera emoción.",
                        Modifier.fillMaxWidth().padding(18.dp)
                    )
                }
            }
        }

        grupos.forEach { (dia, registros) ->
            item(key = dia) {
                Text(
                    dia.replaceFirstChar { it.titlecase(idioma) },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            items(registros, key = { it.id }) { registro ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                registro.emocion.simbolo,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Column {
                                Text(
                                    registro.emocion.etiqueta,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text("Intensidad ${registro.intensidad} de 5")
                            }
                        }

                        if (registro.nota.isNotBlank()) Text(registro.nota)

                        Row {
                            TextButton(
                                onClick = { onEditar(registro.id) },
                                enabled = !estado.ocupado
                            ) { Text("Editar") }

                            TextButton(
                                onClick = { borrar = registro },
                                enabled = !estado.ocupado
                            ) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }

    borrar?.let { registro ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Eliminar este registro?") },
            text = { Text("Se eliminará la emoción y su nota del historial.") },
            confirmButton = {
                TextButton(onClick = {
                    borrar = null
                    onEliminar(registro.id)
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { borrar = null }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormularioEmocionalScreen(
    anterior: RegistroEmocional?,
    estado: EstadoDiario,
    onGuardar: (BorradorEmocional) -> Unit,
    onVolver: () -> Unit
) {
    var borrador by remember(anterior?.id) {
        mutableStateOf(
            BorradorEmocional(
                anterior?.id,
                anterior?.emocion,
                anterior?.intensidad,
                anterior?.nota.orEmpty()
            )
        )
    }

    val habilitado = !estado.ocupado && estado.registros != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onVolver, enabled = !estado.ocupado) {
            Text("Volver")
        }

        Text(
            if (anterior == null) "Registro emocional" else "Editar registro",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text("Elige una emoción", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Emocion.entries.forEach { opcion ->
                FilterChip(
                    selected = borrador.emocion == opcion,
                    onClick = { borrador = borrador.copy(emocion = opcion) },
                    enabled = habilitado,
                    label = { Text(opcion.etiqueta) }
                )
            }
        }

        Text("Intensidad", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { nivel ->
                FilterChip(
                    selected = borrador.intensidad == nivel,
                    onClick = { borrador = borrador.copy(intensidad = nivel) },
                    enabled = habilitado,
                    label = { Text(nivel.toString()) },
                    modifier = Modifier.widthIn(min = 44.dp)
                )
            }
        }

        OutlinedTextField(
            value = borrador.nota,
            onValueChange = { nota ->
                if (nota.length <= BorradorEmocional.MAX_NOTA) {
                    borrador = borrador.copy(nota = nota)
                }
            },
            label = { Text("Nota opcional") },
            minLines = 3,
            enabled = habilitado,
            supportingText = {
                Text("${borrador.nota.length}/${BorradorEmocional.MAX_NOTA}")
            },
            modifier = Modifier.fillMaxWidth()
        )

        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())

        val boton = if (anterior == null) "Guardar registro" else "Guardar cambios"
        BotonPrincipal(
            boton,
            { onGuardar(borrador) },
            enabled = habilitado && borrador.validar() != null
        )
    }
}