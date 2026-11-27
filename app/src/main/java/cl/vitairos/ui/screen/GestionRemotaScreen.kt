package cl.vitairos.ui.screen
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.vitairos.data.remote.*
import cl.vitairos.viewmodel.GestionRemotaViewModel

@Composable
fun GestionRemotaScreen(onVolver: () -> Unit, vm: GestionRemotaViewModel = viewModel()) {
    val e by vm.estado.collectAsState()
    var citas by rememberSaveable { mutableStateOf(false) }
    var id by rememberSaveable { mutableStateOf<Long?>(null) }
    var correo by rememberSaveable { mutableStateOf("") }
    var texto by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }
    var acepta by rememberSaveable { mutableStateOf(false) }
    fun limpiar() { id=null; correo=""; texto=""; fecha=""; acepta=false }
    LaunchedEffect(Unit) { vm.cargar() }
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            TextButton(onClick=onVolver) { Text("Volver") }
            Text("Gestión remota", style=MaterialTheme.typography.headlineSmall)
            Text("Datos ficticios. Módulo remoto independiente de la agenda local.")
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Button(onClick={ citas=false; limpiar() }, enabled=!e.ocupado) { Text("Pacientes") }
                Button(onClick={ citas=true; limpiar() }, enabled=!e.ocupado) { Text("Citas") }
            }
            OutlinedTextField(correo,{correo=it},label={Text("Correo")},modifier=Modifier.fillMaxWidth(),enabled=!e.ocupado)
            OutlinedTextField(texto,{texto=it},label={Text(if(citas) "Motivo" else "Nombre")},modifier=Modifier.fillMaxWidth(),enabled=!e.ocupado)
            if(citas) OutlinedTextField(fecha,{fecha=it},label={Text("Fecha AAAA-MM-DD")},modifier=Modifier.fillMaxWidth(),enabled=!e.ocupado)
            else Row { Checkbox(acepta,{acepta=it},enabled=!e.ocupado); Text("Acepta términos de demostración") }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Button(onClick={ if(citas) vm.guardar(CitaRemota(id,correo.trim(),texto.trim(),fecha.trim())) else vm.guardar(PacienteRemoto(id,texto.trim(),correo.trim(),acepta)) },enabled=!e.ocupado) { Text(if(id==null) "Crear" else "Actualizar") }
                TextButton(onClick={limpiar()},enabled=!e.ocupado) { Text("Limpiar") }
                TextButton(onClick=vm::cargar,enabled=!e.ocupado) { Text("Recargar") }
            }
            if(e.ocupado) CircularProgressIndicator()
            Text(e.mensaje)
            if(citas) e.citas.forEach { c ->
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                    Text("${c.correo} · ${c.fecha}"); Text(c.motivo)
                    Row { TextButton(onClick={id=c.id;correo=c.correo;texto=c.motivo;fecha=c.fecha},enabled=!e.ocupado) {Text("Editar")}; TextButton(onClick={c.id?.let {vm.borrarCita(it)}},enabled=!e.ocupado) {Text("Eliminar")} }
                } }
            } else e.pacientes.forEach { p ->
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                    Text(p.nombre); Text(p.correo)
                    Row { TextButton(onClick={id=p.id;correo=p.correo;texto=p.nombre;acepta=p.aceptaTerminos},enabled=!e.ocupado) {Text("Editar")}; TextButton(onClick={p.id?.let {vm.borrarPaciente(it)}},enabled=!e.ocupado) {Text("Eliminar")} }
                } }
            }
        }
    }
}
