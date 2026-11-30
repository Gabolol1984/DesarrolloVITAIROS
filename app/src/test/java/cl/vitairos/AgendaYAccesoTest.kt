package cl.vitairos

import cl.vitairos.model.AgendaReglas
import cl.vitairos.model.HorasDisponibles
import cl.vitairos.model.PerfilEspecialista
import cl.vitairos.viewmodel.LoginViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class AgendaYAccesoTest {
    private val lunes = HorasDisponibles(0, "09:00", "12:00")

    @Test
    fun detectaFormatoDiaDuracionOrdenYSuperposicion() {
        val existentes = listOf(lunes)
        assertNotNull(AgendaReglas.validarHorario(-1, "12:00", "13:00", existentes))
        assertNotNull(AgendaReglas.validarHorario(0, "", "13:00", existentes))
        assertNotNull(AgendaReglas.validarHorario(0, "12:00", "25:00", existentes))
        assertNotNull(AgendaReglas.validarHorario(0, "13:00", "12:00", existentes))
        assertNotNull(AgendaReglas.validarHorario(0, "12:00", "12:45", existentes))
        assertNotNull(AgendaReglas.validarHorario(0, "11:30", "13:00", existentes))
        assertNull(AgendaReglas.validarHorario(0, "12:00", "13:00", existentes))
        assertNull(AgendaReglas.validarHorario(1, "09:00", "12:00", existentes))
    }

    @Test
    fun reservaExigeFechaFuturaBloqueCompletoYDisponibilidad() {
        val fecha = "2026-11-30" // Lunes.
        val ahora = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            .parse("2026-11-30 08:00")!!.time
        assertTrue(AgendaReglas.permiteReserva(fecha, "11:00", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva(fecha, "09:30", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva(fecha, "12:00", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva(fecha, "08:00", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva("2026-12-01", "09:00", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva("2026-11-31", "09:00", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva("ayer", "09:00", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva(fecha, "9", listOf(lunes), ahora))
        assertFalse(AgendaReglas.permiteReserva(fecha, "09:00", listOf(lunes.copy(disponible = false)), ahora))
        assertFalse(AgendaReglas.permiteReserva(fecha, "09:00", listOf(lunes.copy(inicio = "")), ahora))
    }

    @Test
    fun validaCredencialesDePacienteYReiniciaEstado() {
        val vm = LoginViewModel()
        assertFalse(vm.iniciarSesion())
        assertNotNull(vm.estado.value.errores.correo)
        assertNotNull(vm.estado.value.errores.contrasena)
        vm.cambiarCorreo("admin")
        vm.cambiarContrasena("incorrecta")
        assertFalse(vm.iniciarSesion())
        assertNotNull(vm.estado.value.errores.correo)
        vm.cambiarCorreo(" ADMIN@vitairos.cl ")
        assertFalse(vm.iniciarSesion())
        assertNotNull(vm.estado.value.errores.general)
        vm.cambiarContrasena("123456")
        assertTrue(vm.iniciarSesion())
        assertNull(vm.estado.value.errores.general)
        vm.cerrarSesion()
        assertEquals("", vm.estado.value.correo)
        vm.limpiarFormulario()
        assertEquals("", vm.estado.value.contrasena)
    }

    @Test
    fun accesoEspecialistaAceptaSoloCredencialesDeDemostracion() {
        val perfil = PerfilEspecialista()
        assertTrue(perfil.validar(" ESPECIALISTA@VITAIROS.CL ", "Especialista123"))
        assertFalse(perfil.validar("especialista@vitairos.cl", "incorrecta"))
        assertFalse(perfil.validar("otro@vitairos.cl", "Especialista123"))
    }
}
