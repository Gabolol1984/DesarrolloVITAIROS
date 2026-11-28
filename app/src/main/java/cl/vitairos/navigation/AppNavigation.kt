package cl.vitairos.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import cl.vitairos.repository.RegistroEmocionalRepository
import cl.vitairos.ui.screen.*
import cl.vitairos.viewmodel.EspecialistaViewModel
import cl.vitairos.viewmodel.LoginViewModel
import cl.vitairos.viewmodel.RegistroEmocionalViewModel
import com.example.desarrollovitairos.R

private object Rutas {
    const val LOGIN = "login"
    const val LOGIN_ESPECIALISTA = "login_especialista"
    const val ESPECIALISTA = "perfil_especialista"
    const val PACIENTE = "paciente"
    const val HOME = "home"
    const val HISTORIAL = "historial"
    const val FORMULARIO = "registro/{id}"
    const val CITA = "cita"
    const val PERFIL = "perfil"
    const val AVISOS = "publicaciones_rest"
    const val EXTERNA = "api_externa"

    fun formulario(id: Long = 0) = "registro/$id"
}

private enum class Pestaña(val ruta: String, val titulo: String, val icono: Int) {
    INICIO(Rutas.HOME, "Inicio", R.drawable.ic_vitairos_inicio),
    REGISTRO(Rutas.HISTORIAL, "Registro", R.drawable.ic_vitairos_registro),
    CITAS(Rutas.CITA, "Citas", R.drawable.ic_vitairos_citas),
    PERFIL(Rutas.PERFIL, "Perfil", R.drawable.ic_vitairos_perfil)
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val acceso: LoginViewModel = viewModel()
    val especialista: EspecialistaViewModel = viewModel()
    val correo by acceso.correoActivo.collectAsStateWithLifecycle()
    val horarios by especialista.horarios.collectAsStateWithLifecycle()
    val entrada by nav.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val enPaciente = entrada?.destination?.parent?.route == Rutas.PACIENTE

    LaunchedEffect(enPaciente, correo) {
        if (enPaciente && correo == null) nav.volverAlAcceso()
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            val seleccion = when (ruta) {
                Rutas.FORMULARIO -> Pestaña.REGISTRO
                Rutas.AVISOS -> Pestaña.INICIO
                Rutas.EXTERNA -> Pestaña.PERFIL
                else -> Pestaña.entries.firstOrNull { it.ruta == ruta }
            }
            if (enPaciente && correo != null) NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Pestaña.entries.forEach { pestaña ->
                    NavigationBarItem(
                        selected = seleccion == pestaña,
                        onClick = { nav.abrirPestaña(pestaña.ruta) },
                        icon = { Icon(painterResource(pestaña.icono), contentDescription = null) },
                        label = { Text(pestaña.titulo, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Rutas.LOGIN,
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
        ) {
            composable(Rutas.LOGIN) {
                LoginScreen(acceso, onLoginExitoso = { nav.navigate(Rutas.PACIENTE) {
                    popUpTo(Rutas.LOGIN) { inclusive = true }
                } }, onEspecialista = { nav.navigate(Rutas.LOGIN_ESPECIALISTA) })
            }
            composable(Rutas.LOGIN_ESPECIALISTA) {
                LoginEspecialistaScreen(
                    onIngresar = { nav.navigate(Rutas.ESPECIALISTA) {
                        popUpTo(Rutas.LOGIN_ESPECIALISTA) { inclusive = true }
                    } },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.ESPECIALISTA) {
                PerfilEspecialistaScreen(
                    horarios = horarios,
                    onAgregarHorario = especialista::agregarHorario,
                    onCambiarDisponibilidad = { especialista.cambiarDisponibilidad(horarios.indexOf(it)) },
                    onEliminarHorario = { especialista.eliminar(horarios.indexOf(it)) },
                    onSalir = { nav.volverAlAcceso() }
                )
            }
            navigation(startDestination = Rutas.HOME, route = Rutas.PACIENTE) {
                composable(Rutas.HOME) {
                    correo?.let { cuenta ->
                        HomeScreen(cuenta, onRegistrar = { nav.navigate(Rutas.formulario()) },
                            onAgendar = { nav.abrirPestaña(Rutas.CITA) },
                            onAvisos = { nav.navigate(Rutas.AVISOS) })
                    }
                }
                composable(Rutas.HISTORIAL) { entradaHistorial ->
                    correo?.let { cuenta ->
                        val diario = diarioPaciente(nav, entradaHistorial, cuenta)
                        val estado by diario.estado.collectAsStateWithLifecycle()
                        HistorialEmocionalScreen(
                            estado, onNuevo = { nav.navigate(Rutas.formulario()) },
                            onEditar = { nav.navigate(Rutas.formulario(it)) },
                            onEliminar = diario::eliminar, onReintentar = diario::cargar
                        )
                    }
                }
                composable(Rutas.FORMULARIO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entradaFormulario ->
                    correo?.let { cuenta ->
                        val diario = diarioPaciente(nav, entradaFormulario, cuenta)
                        val estado by diario.estado.collectAsStateWithLifecycle()
                        val id = entradaFormulario.arguments?.getLong("id") ?: 0L
                        val anterior = estado.registros?.find { it.id == id }
                        if (id != 0L && anterior == null) {
                            Column(Modifier.padding(top = androidx.compose.ui.unit.Dp(12f))) {
                                TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                                if (estado.ocupado) LinearProgressIndicator()
                                else Text(estado.error ?: "Este registro ya no está disponible.")
                            }
                        } else if (estado.registros == null && estado.error != null) {
                            Column {
                                TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                                Text(estado.error.orEmpty())
                                TextButton(onClick = diario::cargar) { Text("Reintentar") }
                            }
                        } else {
                            FormularioEmocionalScreen(anterior, estado, onGuardar = { borrador ->
                                diario.guardar(borrador) {
                                    if (nav.currentBackStackEntry == entradaFormulario) nav.abrirPestaña(Rutas.HISTORIAL)
                                }
                            }, onVolver = { nav.popBackStack() })
                        }
                    }
                }
                composable(Rutas.CITA) {
                    correo?.let { cuenta ->
                        CitaScreen(horarios, cuenta, onVolver = { nav.abrirPestaña(Rutas.HOME) })
                    }
                }
                composable(Rutas.PERFIL) {
                    correo?.let { cuenta ->
                        PerfilPacienteScreen(cuenta,
                            onApiExterna = { nav.navigate(Rutas.EXTERNA) },
                            onSalir = { acceso.cerrarSesion(); nav.volverAlAcceso() })
                    }
                }
                composable(Rutas.AVISOS) {
                    if (correo != null) PublicacionesRestScreen(externa = false, onVolver = { nav.popBackStack() })
                }
                composable(Rutas.EXTERNA) {
                    if (correo != null) PublicacionesRestScreen(externa = true, onVolver = { nav.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun diarioPaciente(nav: NavHostController, entrada: NavBackStackEntry, cuenta: String): RegistroEmocionalViewModel {
    val app = LocalContext.current.applicationContext
    val graph = remember(entrada) { nav.getBackStackEntry(Rutas.PACIENTE) }
    return viewModel(viewModelStoreOwner = graph, key = cuenta, factory = viewModelFactory {
        initializer { RegistroEmocionalViewModel(RegistroEmocionalRepository(app, cuenta)) }
    })
}

private fun NavHostController.abrirPestaña(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.HOME)
        launchSingleTop = true
    }
}

private fun NavHostController.volverAlAcceso() {
    navigate(Rutas.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
