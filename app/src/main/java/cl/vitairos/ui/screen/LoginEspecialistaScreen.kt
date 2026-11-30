package cl.vitairos.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.vitairos.model.PerfilEspecialista
import cl.vitairos.ui.components.BotonPrincipal
import cl.vitairos.ui.components.PortadaAcceso

@Composable
fun LoginEspecialistaScreen(onIngresar: () -> Unit, onVolver: () -> Unit) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onVolver) { Text("Volver") }
        PortadaAcceso("Acceso de especialistas")
        OutlinedTextField(correo, { correo = it; error = "" }, label = { Text("Correo del especialista") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true,
            modifier = Modifier.fillMaxWidth())
        CampoClave(clave, { clave = it; error = "" })
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        BotonPrincipal("Ingresar como especialista", {
            if (PerfilEspecialista().validar(correo, clave)) onIngresar()
            else error = "Correo o contraseña incorrectos"
        })
    }
}
