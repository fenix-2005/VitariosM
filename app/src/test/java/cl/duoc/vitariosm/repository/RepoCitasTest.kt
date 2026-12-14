package cl.duoc.vitariosm.repository

import cl.duoc.vitariosm.data.remote.ApiBackend
import cl.duoc.vitariosm.model.Citas
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.Response

class RepoCitasTest {

    private lateinit var api: ApiBackend
    private lateinit var repo: RepoCitas

    private val citaDemo = Citas(
        id = 1,
        professionalId = 10,
        professionalName = "Ps. Martín Rojas",
        specialty = "Psicología Clínica",
        dateTimeSlot = "Lunes 10:00",
        reason = "Ansiedad por exámenes",
        authorizeContextGuide = true,
        contextSummary = "Síntesis demo",
        status = "Solicitada"
    )

    @BeforeEach
    fun setup() {
        api = mockk()
        repo = RepoCitas(api)
    }

    @Test
    fun `listar devuelve lista de citas desde ApiBackend`() = runTest {
        coEvery { api.getCitas() } returns listOf(citaDemo)

        val resultado = repo.listar()

        assertEquals(1, resultado.size)
        assertEquals("Ps. Martín Rojas", resultado.first().professionalName)
        coVerify(exactly = 1) { api.getCitas() }
    }

    @Test
    fun `guardar envia cita via POST y retorna cita creada`() = runTest {
        coEvery { api.postCita(citaDemo) } returns citaDemo

        val resultado = repo.guardar(citaDemo)

        assertEquals(citaDemo, resultado)
        coVerify(exactly = 1) { api.postCita(citaDemo) }
    }

    @Test
    fun `actualizar envia PUT con el id de la cita`() = runTest {
        val actualizada = citaDemo.copy(status = "Confirmada")
        coEvery { api.putCita(1, actualizada) } returns actualizada

        val resultado = repo.actualizar(actualizada)

        assertEquals("Confirmada", resultado.status)
        coVerify(exactly = 1) { api.putCita(1, actualizada) }
    }

    @Test
    fun `borrar llama a deleteCita con el id indicado`() = runTest {
        coEvery { api.deleteCita(1) } returns Response.success(Unit)

        repo.borrar(1)

        coVerify(exactly = 1) { api.deleteCita(1) }
    }
}