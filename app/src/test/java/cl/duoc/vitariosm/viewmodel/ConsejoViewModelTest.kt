package cl.duoc.vitariosm.viewmodel

import cl.duoc.vitariosm.repository.RepoConsejo
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConsejoViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repo: RepoConsejo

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
    fun `init carga consejo desde el repositorio correctamente`() = runTest {
        coEvery { repo.traerConsejo() } returns "Respira profundo antes de responder."

        val vm = ConsejoViewModel(repo)
        advanceUntilIdle()

        assertEquals("Respira profundo antes de responder.", vm.consejo.value)
        coVerify(exactly = 1) { repo.traerConsejo() }
    }

    @Test
    fun `pedirConsejo actualiza mensaje de error cuando falla la conexion`() = runTest {
        coEvery { repo.traerConsejo() } throws RuntimeException("Sin internet")

        val vm = ConsejoViewModel(repo)
        advanceUntilIdle()

        assertEquals("No se pudo cargar el consejo. Revisa tu conexion.", vm.consejo.value)
    }
}