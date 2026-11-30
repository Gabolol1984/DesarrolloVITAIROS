package cl.vitairos.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.vitairos.ui.components.BotonPrincipal
import cl.vitairos.ui.components.PortadaAcceso
import cl.vitairos.viewmodel.LoginViewModel

@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoginExitoso: () -> Unit, onEspecialista: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PortadaAcceso("Bienvenido a VITAIROS")
        OutlinedTextField(
            value = estado.correo, onValueChange = viewModel::cambiarCorreo,
            label = { Text("Correo electrónico") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = estado.errores.correo != null,
            supportingText = estado.errores.correo?.let { mensaje -> { Text(mensaje) } },
            modifier = Modifier.fillMaxWidth()
        )
        CampoClave(estado.contrasena, viewModel::cambiarContrasena, estado.errores.contrasena)
        estado.errores.general?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        BotonPrincipal("Iniciar sesión", { if (viewModel.iniciarSesion()) onLoginExitoso() })
        OutlinedButton(onClick = onEspecialista, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
            Text("Ingresar como especialista")
        }
    }
}

@Composable
internal fun CampoClave(clave: String, onCambio: (String) -> Unit, error: String? = null) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = clave, onValueChange = onCambio, label = { Text("Contraseña") }, singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = { TextButton(onClick = { visible = !visible }) { Text(if (visible) "Ocultar" else "Ver") } },
        isError = error != null,
        supportingText = error?.let { mensaje -> { Text(mensaje) } },
        modifier = Modifier.fillMaxWidth()
    )
}
