package cl.vitairos

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.vitairos.model.BorradorEmocional
import cl.vitairos.model.Emocion
import cl.vitairos.model.EntradaEmocional
import cl.vitairos.model.RegistroEmocional
import cl.vitairos.repository.DiarioEmocional
import cl.vitairos.viewmodel.RegistroEmocionalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroEmocionalTest {
    private val store = ViewModelStore()
    private val diario = DiarioFalso()

    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun liberar() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun exigeEmocionIntensidadValidaYNotaDeHasta500Caracteres() {
        assertNull(BorradorEmocional(intensidad = 3).validar())
        assertNull(BorradorEmocional(emocion = Emocion.CALMA).validar())
        assertNull(BorradorEmocional(emocion = Emocion.CALMA, intensidad = 6).validar())
        val valido = BorradorEmocional(emocion = Emocion.CALMA, intensidad = 1, nota = "  Hola  ")
        assertEquals("Hola", valido.validar()?.nota)
        assertNotNull(valido.copy(nota = "a".repeat(500)).validar())
        assertNull(valido.copy(nota = "a".repeat(501)).validar())
    }

    @Test
    fun creaEditaSinCambiarLaFechaYElimina() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        val entrada = BorradorEmocional(emocion = Emocion.CALMA, intensidad = 3, nota = "Una pausa")
        var guardados = 0
        vm.guardar(entrada) { guardados++ }
        advanceUntilIdle()
        val creado = vm.estado.value.registros!!.single()
        assertEquals(Emocion.CALMA, creado.emocion)
        assertEquals(1, guardados)

        vm.guardar(entrada.copy(id = creado.id, emocion = Emocion.ALEGRIA, nota = "")) {}
        advanceUntilIdle()
        val editado = vm.estado.value.registros!!.single()
        assertEquals(creado.fecha, editado.fecha)
        assertEquals(Emocion.ALEGRIA, editado.emocion)
        assertEquals("", editado.nota)

        vm.eliminar(creado.id)
        advanceUntilIdle()
        assertTrue(vm.estado.value.registros!!.isEmpty())
    }

    @Test
    fun permiteReintentarYConservaLosRegistrosSiFallaUnaOperacion() = runTest {
        diario.falla = true
        val vm = crearViewModel()
        advanceUntilIdle()
        assertNotNull(vm.estado.value.error)

        diario.falla = false
        vm.cargar()
        advanceUntilIdle()
        assertEquals(emptyList<RegistroEmocional>(), vm.estado.value.registros)

        vm.guardar(BorradorEmocional(emocion = Emocion.CALMA, intensidad = 4)) {}
        advanceUntilIdle()
        val guardado = vm.estado.value.registros!!.single()
        diario.falla = true
        vm.eliminar(guardado.id)
        advanceUntilIdle()
        assertNotNull(vm.estado.value.error)
        assertEquals(listOf(guardado), vm.estado.value.registros)
    }

    private fun crearViewModel(): RegistroEmocionalViewModel {
        val factory = viewModelFactory { initializer { RegistroEmocionalViewModel(diario) } }
        return ViewModelProvider.create(store, factory)[RegistroEmocionalViewModel::class]
    }

    private class DiarioFalso : DiarioEmocional {
        private val registros = mutableListOf<RegistroEmocional>()
        var falla = false

        override suspend fun listar(): List<RegistroEmocional> {
            check(!falla)
            return registros.toList()
        }

        override suspend fun guardar(anterior: RegistroEmocional?, entrada: EntradaEmocional): RegistroEmocional {
            check(!falla)
            val guardado = RegistroEmocional(anterior?.id ?: 1L, entrada.emocion, entrada.intensidad,
                entrada.nota, anterior?.fecha ?: 123L)
            registros.removeAll { it.id == guardado.id }
            registros.add(guardado)
            return guardado
        }

        override suspend fun eliminar(id: Long): Boolean {
            check(!falla)
            return registros.removeAll { it.id == id }
        }
    }
}
