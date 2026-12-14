package cl.duoc.vitariosm.viewmodel

import cl.duoc.vitariosm.model.Citas
import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.repository.RepoCitas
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
class CitasViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repo: RepoCitas

    private val cita1 = Citas(
        id = 1,
        professionalId = 10,
        professionalName = "Ps. Martín Rojas",
        specialty = "Psicología Clínica",
        dateTimeSlot = "Lunes 10:00",
        reason = "Estrés académico",
        authorizeContextGuide = true,
        contextSummary = "Síntesis autorizada",
        status = "Solicitada"
    )

    private val cita2 = cita1.copy(id = 2, status = "Confirmada")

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
    fun `cargarCitas carga lista y maneja IOException y HttpException`() = runTest {
        coEvery { repo.listar() } returns listOf(cita1)
        val vm = CitasViewModel(repo)
        advanceUntilIdle()
        assertEquals(1, vm.citas.value.size)
        assertNull(vm.error.value)

        coEvery { repo.listar() } throws IOException("Sin red")
        vm.cargarCitas()
        advanceUntilIdle()
        assertEquals("Sin conexion al servidor", vm.error.value)

        val httpEx = mockk<HttpException>(relaxed = true)
        every { httpEx.code() } returns 404
        coEvery { repo.listar() } throws httpEx
        vm.cargarCitas()
        advanceUntilIdle()
        assertEquals("Error HTTP: 404", vm.error.value)
    }

    @Test
    fun `agendarCitaFicticia genera sintesis autorizada, privada y maneja error`() = runTest {
        coEvery { repo.listar() } returns emptyList()
        coEvery { repo.guardar(any()) } answers { firstArg<Citas>().copy(id = 99) }

        val vm = CitasViewModel(repo)
        advanceUntilIdle()

        val checkIn = Recoradatorio(
            id = 5,
            timestamp = 1000L,
            updatedAt = null,
            moodLevel = "2 · Cansado",
            category = "Estudios",
            emotionTags = "Estrés",
            energyLevel = 2,
            note = "Muchas pruebas",
            syncStatus = "Sincronizado"
        )

        // Con guía autorizada
        vm.agendarCitaFicticia(10, "Ps. Martín", "Clínica", "Martes 11:00", "Apoyo", true, checkIn)
        advanceUntilIdle()
        assertTrue(vm.citas.value.first().contextSummary.contains("Muchas pruebas"))

        // Sin guía autorizada
        vm.agendarCitaFicticia(10, "Ps. Martín", "Clínica", "Miércoles 11:00", "Apoyo", false, null)
        advanceUntilIdle()
        assertTrue(vm.citas.value.first().contextSummary.contains("Privado"))

        // Con error
        coEvery { repo.guardar(any()) } throws RuntimeException("Error")
        vm.agendarCitaFicticia(10, "Ps. Martín", "Clínica", "Jueves 11:00", "Apoyo", true, null)
        advanceUntilIdle()
        assertEquals("Error al agendar cita", vm.error.value)
    }

    @Test
    fun `cambiarEstadoCita actualiza la cita correcta y maneja error`() = runTest {
        coEvery { repo.listar() } returns listOf(cita1, cita2)
        val modificada = cita1.copy(status = "Reprogramada", dateTimeSlot = "Viernes 15:00")
        coEvery { repo.actualizar(any()) } returns modificada

        val vm = CitasViewModel(repo)
        advanceUntilIdle()

        vm.cambiarEstadoCita(cita1, "Reprogramada", "Viernes 15:00")
        advanceUntilIdle()

        assertEquals("Reprogramada", vm.citas.value.first { it.id == 1 }.status)
        assertEquals("Confirmada", vm.citas.value.first { it.id == 2 }.status)

        coEvery { repo.actualizar(any()) } throws RuntimeException("Error")
        vm.cambiarEstadoCita(cita1, "Cancelada")
        advanceUntilIdle()
        assertEquals("Error al actualizar cita", vm.error.value)
    }

    @Test
    fun `eliminarCita quita la cita de la lista y maneja error`() = runTest {
        coEvery { repo.listar() } returns listOf(cita1)
        coEvery { repo.borrar(1) } returns Unit

        val vm = CitasViewModel(repo)
        advanceUntilIdle()

        vm.eliminarCita(cita1)
        advanceUntilIdle()

        assertTrue(vm.citas.value.isEmpty())
        coVerify(exactly = 1) { repo.borrar(1) }

        coEvery { repo.borrar(2) } throws RuntimeException("Error")
        vm.eliminarCita(cita2)
        advanceUntilIdle()
        assertEquals("Error al borrar cita", vm.error.value)
    }
}