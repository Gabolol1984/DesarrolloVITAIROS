package cl.vitairos.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.vitairos.data.remote.RetrofitInstance
import cl.vitairos.model.Publicacion
import cl.vitairos.repository.PublicacionRepository
import cl.vitairos.viewmodel.PublicacionesViewModel

@Composable
fun PublicacionesRestScreen(externa: Boolean, onVolver: () -> Unit) {
    val api = remember(externa) { if (externa) RetrofitInstance.externa else RetrofitInstance.propia }
    if (api == null) {
        Scaffold { padding ->
            Column(Modifier.padding(padding).padding(16.dp)) {
                TextButton(onClick = onVolver) { Text("Volver") }
                Text("Configura la URL del microservicio de VITAIROS y vuelve a compilar.")
            }
        }
        return
    }
    val vm: PublicacionesViewModel = viewModel(factory = viewModelFactory {
        initializer { PublicacionesViewModel(PublicacionRepository(api)) }
    })
    val estado by vm.estado.collectAsStateWithLifecycle()
    val form = estado.formulario
    val habilitado = !estado.ocupado
    var pendiente by remember { mutableStateOf<Publicacion?>(null) }

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onVolver) { Text("Volver") }
                    TextButton(enabled = habilitado, onClick = vm::cargar) {
                        Text(if (estado.publicaciones == null && estado.mensaje != null) "Reintentar" else "Actualizar")
                    }
                }
                Text(if (externa) "API externa" else "Tablón de avisos",
                    style = MaterialTheme.typography.headlineSmall)
                Text(if (externa) "Publicaciones de ejemplo de JSONPlaceholder."
                else "Avisos de demostración. Usa datos ficticios.")
            }
            if (estado.ocupado) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            estado.mensaje?.let { mensaje -> item { Text(mensaje) } }
            if (!externa) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (form.idEditado == null) "Nuevo aviso" else "Editar aviso #${form.idEditado}")
                        OutlinedTextField(
                            value = form.titulo, onValueChange = vm::cambiarTitulo,
                            label = { Text("Título") }, modifier = Modifier.fillMaxWidth(),
                            singleLine = true, enabled = habilitado, isError = form.errorTitulo != null,
                            supportingText = { form.errorTitulo?.let { Text(it) } }
                        )
                        OutlinedTextField(
                            value = form.cuerpo, onValueChange = vm::cambiarCuerpo,
                            label = { Text("Contenido") }, modifier = Modifier.fillMaxWidth(),
                            enabled = habilitado, isError = form.errorCuerpo != null,
                            supportingText = { form.errorCuerpo?.let { Text(it) } }
                        )
                        Row {
                            Button(onClick = vm::guardar, enabled = habilitado && estado.publicaciones != null) {
                                Text(if (form.idEditado == null) "Crear aviso" else "Guardar cambios")
                            }
                            if (form.idEditado != null) {
                                TextButton(onClick = vm::cancelar, enabled = habilitado) { Text("Cancelar") }
                            }
                        }
                    }
                }
            }
            if (estado.publicaciones?.isEmpty() == true) item { Text("Todavía no hay publicaciones.") }
            items(estado.publicaciones.orEmpty(), key = { it.id }) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(item.titulo, style = MaterialTheme.typography.titleMedium)
                        Text(item.cuerpo, maxLines = 3)
                        Row {
                            TextButton(onClick = { vm.cargarDetalle(item.id) }, enabled = habilitado) { Text("Detalle") }
                            if (!externa) {
                                TextButton(onClick = { vm.editar(item) }, enabled = habilitado) { Text("Editar") }
                                TextButton(onClick = { pendiente = item }, enabled = habilitado) { Text("Eliminar") }
                            }
                        }
                    }
                }
            }
        }
    }
    estado.detalle?.let { item ->
        AlertDialog(onDismissRequest = vm::cerrarDetalle, title = { Text(item.titulo) },
            text = { Text(item.cuerpo) }, confirmButton = {
                TextButton(onClick = vm::cerrarDetalle) { Text("Cerrar") }
            })
    }
    pendiente?.let { item ->
        AlertDialog(
            onDismissRequest = { pendiente = null },
            title = { Text("¿Eliminar este aviso?") },
            text = { Text(item.titulo) },
            confirmButton = {
                TextButton(onClick = {
                    pendiente = null
                    vm.eliminar(item.id)
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { pendiente = null }) { Text("Cancelar") } }
        )
    }
}
