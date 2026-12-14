package cl.duoc.vitariosm.viewmodel

import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.repository.RepoCheckIn
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repo: RepoCheckIn

    private val item1 = Recoradatorio(
        id = 1,
        timestamp = 1000L,
        updatedAt = null,
        moodLevel = "3 · Estable",
        category = "Estudios/Académico",
        emotionTags = "Calma",
        energyLevel = 3,
        note = "Todo bien",
        syncStatus = "Sincronizado"
    )

    private val item2 = item1.copy(id = 2, note = "Otro registro")

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repo = mockk()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cargarLista carga registros y limpia error`() = runTest {
        coEvery { repo.listar() } returns listOf(item1, item2)

        val vm = CheckInViewModel(repo)
        advanceUntilIdle()

        assertEquals(2, vm.checkIns.value.size)
        assertNull(vm.error.value)
    }

    @Test
    fun `cargarLista maneja IOException y HttpException`() = runTest {
        coEvery { repo.listar() } throws IOException("Sin red")
        val vm = CheckInViewModel(repo)
        advanceUntilIdle()
        assertEquals("Sin conexion al servidor", vm.error.value)

        val httpEx = mockk<HttpException>(relaxed = true)
        every { httpEx.code() } returns 500
        coEvery { repo.listar() } throws httpEx

        vm.cargarLista()
        advanceUntilIdle()
        assertEquals("Error HTTP: 500", vm.error.value)
    }

    @Test
    fun `guardarCheckIn agrega nuevo registro con valores por defecto y maneja error`() = runTest {
        coEvery { repo.listar() } returns emptyList()
        coEvery { repo.guardar(any()) } returns item1

        val vm = CheckInViewModel(repo)
        advanceUntilIdle()

        vm.guardarCheckIn(null, null, "Calma", 3, "Nota")
        advanceUntilIdle()

        assertEquals(1, vm.checkIns.value.size)
        assertNull(vm.error.value)

        coEvery { repo.guardar(any()) } throws RuntimeException("Fallo")
        vm.guardarCheckIn("4 · Bien", "Personal", "Alegre", 4, "Otra")
        advanceUntilIdle()

        assertEquals("Error al guardar", vm.error.value)
    }

    @Test
    fun `editarCheckIn actualiza elemento existente y maneja error`() = runTest {
        coEvery { repo.listar() } returns listOf(item1, item2)
        val editado = item1.copy(moodLevel = "5 · Excelente", note = "Editada")
        coEvery { repo.actualizar(any()) } returns editado

        val vm = CheckInViewModel(repo)
        advanceUntilIdle()

        vm.editarCheckIn(item1, "5 · Excelente", "Editada")
        advanceUntilIdle()

        assertEquals("Editada", vm.checkIns.value.first { it.id == 1 }.note)
        assertEquals("Otro registro", vm.checkIns.value.first { it.id == 2 }.note)

        coEvery { repo.actualizar(any()) } throws RuntimeException("Fallo")
        vm.editarCheckIn(item1, "2 · Bajo", "Error")
        advanceUntilIdle()

        assertEquals("Error al editar", vm.error.value)
    }

    @Test
    fun `eliminarCheckIn quita el elemento de la lista y maneja error`() = runTest {
        coEvery { repo.listar() } returns listOf(item1)
        coEvery { repo.borrar(1) } returns Unit

        val vm = CheckInViewModel(repo)
        advanceUntilIdle()

        vm.eliminarCheckIn(item1)
        advanceUntilIdle()

        assertTrue(vm.checkIns.value.isEmpty())
        coVerify(exactly = 1) { repo.borrar(1) }

        coEvery { repo.borrar(2) } throws RuntimeException("Fallo")
        vm.eliminarCheckIn(item2)
        advanceUntilIdle()

        assertEquals("Error al eliminar", vm.error.value)
    }
}