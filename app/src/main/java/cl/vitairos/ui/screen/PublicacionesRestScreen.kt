package cl.vitairos.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.vitairos.model.Publicacion
import cl.vitairos.model.PublicacionesUiState
import cl.vitairos.viewmodel.PublicacionesViewModel

@Composable
fun PublicacionesRestScreen(onVolver: () -> Unit, vm: PublicacionesViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    val form by vm.formulario.collectAsState()
    val detalle by vm.detalle.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            TextButton(onClick = vm::cargar) { Text("Actualizar") }
        }
        Text("Laboratorio REST · Publicaciones", style = MaterialTheme.typography.headlineSmall)
        Text("Datos de demostración de JSONPlaceholder; no son citas ni datos reales de pacientes.")
        OutlinedTextField(value = form.titulo, onValueChange = vm::cambiarTitulo, label = { Text("Título (obligatorio)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = form.cuerpo, onValueChange = vm::cambiarCuerpo, label = { Text("Contenido") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = vm::guardar, enabled = !form.enviando) { Text(if (form.editando == null) "Crear (POST)" else "Guardar (PUT)") }
            if (form.editando != null) OutlinedButton(onClick = vm::cancelar) { Text("Cancelar") }
        }
        form.mensaje?.let { Text(it) }
        Spacer(Modifier.height(2.dp))
        when (val e = estado) {
            is PublicacionesUiState.Cargando -> CircularProgressIndicator()
            is PublicacionesUiState.Error -> Column { Text(e.mensaje); Button(onClick = vm::cargar) { Text("Reintentar") } }
            is PublicacionesUiState.Exito -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(e.publicaciones, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("#${item.id} · ${item.titulo}", style = MaterialTheme.typography.titleMedium)
                            Text(item.cuerpo, maxLines = 3)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { vm.cargarDetalle(item.id) }) { Text("Detalle (GET)") }
                                TextButton(onClick = { vm.editar(item) }) { Text("Editar") }
                                TextButton(onClick = { vm.eliminar(item) }) { Text("Eliminar (DELETE)") }
                            }
                        }
                    }
                }
            }
        }
    }
    detalle?.let { item -> AlertDialog(onDismissRequest = vm::cerrarDetalle, title = { Text(item.titulo) }, text = { Text(item.cuerpo) }, confirmButton = { TextButton(onClick = vm::cerrarDetalle) { Text("Cerrar") } }) }
}
