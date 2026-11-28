package cl.vitairos.ui.screen

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.vitairos.data.AgendaDatabaseHelper
import cl.vitairos.data.ResumenCita
import cl.vitairos.ui.components.BotonPrincipal
import cl.vitairos.ui.components.MarcaVitairos
import com.example.desarrollovitairos.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(correo: String, onRegistrar: () -> Unit, onAgendar: () -> Unit, onAvisos: () -> Unit) {
    val app = LocalContext.current.applicationContext
    var errorCita by remember(correo) { mutableStateOf(false) }
    var cargandoCita by remember(correo) { mutableStateOf(true) }
    val cita by produceState<ResumenCita?>(null, correo, app) {
        try {
            value = withContext(Dispatchers.IO) {
                AgendaDatabaseHelper(app).use { it.proximaCita(correo) }
            }
        } catch (_: SQLiteException) {
            errorCita = true
        } finally {
            cargandoCita = false
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        MarcaVitairos()
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text("¿Cómo te sientes hoy?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Text("🙂", style = MaterialTheme.typography.headlineMedium)
                    Text("😌", style = MaterialTheme.typography.headlineMedium)
                    Text("😔", style = MaterialTheme.typography.headlineMedium)
                }
                BotonPrincipal("Registrar emoción", onRegistrar)
            }
        }
        Text("Tu próxima cita", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(onClick = onAgendar,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Icon(painterResource(R.drawable.ic_vitairos_citas), contentDescription = null, modifier = Modifier.size(32.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    val proxima = cita
                    Text(if (proxima != null) "Consulta psicológica" else "Agenda de citas",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(when {
                        cargandoCita -> "Consultando tu agenda…"
                        errorCita -> "Abre Citas para ver tu agenda"
                        proxima != null -> "${proxima.fecha.split("-").reversed().joinToString("/")} · ${proxima.hora}"
                        else -> "Agendar una cita"
                    })
                }
            }
        }
        Card(onClick = onAvisos, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(painterResource(R.drawable.ic_vitairos_aviso), contentDescription = null)
                Text("Avisos", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text("›", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
fun PerfilPacienteScreen(correo: String, onApiExterna: () -> Unit, onSalir: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        MarcaVitairos()
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Cuenta de paciente", style = MaterialTheme.typography.titleMedium)
                Text(correo)
            }
        }
        OutlinedButton(onClick = onApiExterna, modifier = Modifier.fillMaxWidth()) { Text("API externa") }
        OutlinedButton(onClick = onSalir, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}
