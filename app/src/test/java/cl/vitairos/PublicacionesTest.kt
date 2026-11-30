package cl.vitairos

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.vitairos.data.remote.ApiService
import cl.vitairos.model.Publicacion
import cl.vitairos.model.PublicacionEntrada
import cl.vitairos.repository.PublicacionRepository
import cl.vitairos.viewmodel.PublicacionesViewModel
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class PublicacionesTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val api = ApiFalsa()
    private lateinit var vm: PublicacionesViewModel

    @Before
    fun iniciar() {
        Dispatchers.setMain(dispatcher)
        val factory = viewModelFactory { initializer { PublicacionesViewModel(PublicacionRepository(api)) } }
        vm = ViewModelProvider.create(store, factory)[PublicacionesViewModel::class]
    }

    @After
    fun limpiar() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun cargaMuestraListaYConsultaDetalle() = runTest {
        advanceUntilIdle()
        api.barreraCarga = CompletableDeferred()
        vm.cargar()
        assertTrue(vm.estado.value.ocupado)
        api.barreraCarga!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(listOf(api.original), vm.estado.value.publicaciones)
        vm.cargarDetalle(1)
        advanceUntilIdle()
        assertEquals(api.original, vm.estado.value.detalle)
        vm.cerrarDetalle()
        assertNull(vm.estado.value.detalle)
    }

    @Test
    fun camposVaciosOLargosNoEnvíanDatos() = runTest {
        advanceUntilIdle()
        vm.guardar()
        assertNotNull(vm.estado.value.formulario.errorTitulo)
        assertNotNull(vm.estado.value.formulario.errorCuerpo)
        vm.cambiarTitulo("x".repeat(101))
        vm.cambiarCuerpo("x".repeat(1001))
        vm.guardar()
        assertTrue(vm.estado.value.formulario.errorTitulo.orEmpty().contains("100"))
        assertTrue(vm.estado.value.formulario.errorCuerpo.orEmpty().contains("1000"))
        assertEquals(0, api.creaciones)
    }

    @Test
    fun creaEditaYEliminaUsandoLaRespuestaDelServidor() = runTest {
        advanceUntilIdle()
        vm.cambiarTitulo("  Nuevo aviso  ")
        vm.cambiarCuerpo("  Contenido de prueba  ")
        vm.guardar()
        advanceUntilIdle()
        val nuevo = vm.estado.value.publicaciones!!.first()
        assertEquals(Publicacion(2, "Nuevo aviso", "Contenido de prueba"), nuevo)
        assertEquals("", vm.estado.value.formulario.titulo)
        vm.editar(nuevo)
        vm.cambiarTitulo("Título editado")
        vm.guardar()
        advanceUntilIdle()
        assertEquals("Título editado", vm.estado.value.publicaciones!!.first().titulo)
        vm.editar(vm.estado.value.publicaciones!!.first())
        vm.eliminar(2)
        advanceUntilIdle()
        assertEquals(listOf(api.original), vm.estado.value.publicaciones)
        assertNull(vm.estado.value.formulario.idEditado)
    }

    @Test
    fun errorDeRedPermiteReintentarYEliminarConErrorConservaLista() = runTest {
        advanceUntilIdle()
        api.fallo = IOException("sin red")
        vm.cargar()
        advanceUntilIdle()
        assertEquals(listOf(api.original), vm.estado.value.publicaciones)
        assertTrue(vm.estado.value.mensaje.orEmpty().contains("conectar"))
        api.fallo = null
        vm.cargar()
        advanceUntilIdle()
        api.codigoEliminar = 404
        vm.eliminar(1)
        advanceUntilIdle()
        assertEquals(listOf(api.original), vm.estado.value.publicaciones)
        assertTrue(vm.estado.value.mensaje.orEmpty().contains("404"))
    }

    @Test
    fun guardaUnaSolaVezSiHayUnaPeticionPendiente() = runTest {
        advanceUntilIdle()
        api.barrera = CompletableDeferred()
        vm.cambiarTitulo("Aviso de prueba")
        vm.cambiarCuerpo("Cuerpo")
        vm.guardar()
        vm.guardar()
        vm.cambiarTitulo("Otro título")
        advanceUntilIdle()
        assertTrue(vm.estado.value.ocupado)
        assertEquals("Aviso de prueba", vm.estado.value.formulario.titulo)
        assertEquals(1, api.creaciones)
        api.barrera!!.complete(Unit)
        advanceUntilIdle()
        assertFalse(vm.estado.value.ocupado)
    }

    @Test
    fun cancelarEdicionYErrorDeRespuestaConservaEstadoRecuperable() = runTest {
        advanceUntilIdle()
        vm.editar(api.original)
        vm.cancelar()
        assertNull(vm.estado.value.formulario.idEditado)
        api.fallo = IllegalStateException("respuesta inválida")
        vm.cargar()
        advanceUntilIdle()
        assertEquals(listOf(api.original), vm.estado.value.publicaciones)
        assertTrue(vm.estado.value.mensaje.orEmpty().contains("procesar"))
    }

    private class ApiFalsa : ApiService {
        val original = Publicacion(1, "Aviso inicial", "Contenido")
        private val filas = mutableMapOf(1 to original)
        var creaciones = 0
        var fallo: Exception? = null
        var codigoEliminar = 204
        var barreraCarga: CompletableDeferred<Unit>? = null
        var barrera: CompletableDeferred<Unit>? = null

        override suspend fun obtenerPublicaciones(limite: Int): List<Publicacion> {
            barreraCarga?.await()
            fallo?.let { throw it }
            return filas.values.toList()
        }

        override suspend fun obtenerPublicacion(id: Int) = filas[id]
            ?: throw HttpException(Response.error<Unit>(404, "".toResponseBody()))

        override suspend fun crearPublicacion(entrada: PublicacionEntrada): Publicacion {
            creaciones++
            barrera?.await()
            return Publicacion(1 + creaciones, entrada.titulo, entrada.cuerpo).also { filas[it.id] = it }
        }

        override suspend fun actualizarPublicacion(id: Int, entrada: PublicacionEntrada): Publicacion =
            Publicacion(id, entrada.titulo, entrada.cuerpo).also { filas[id] = it }

        override suspend fun eliminarPublicacion(id: Int): Response<Unit> {
            if (codigoEliminar != 204) return Response.error(codigoEliminar, "".toResponseBody())
            filas.remove(id)
            return Response.success<Unit>(204, null)
        }
    }
}
