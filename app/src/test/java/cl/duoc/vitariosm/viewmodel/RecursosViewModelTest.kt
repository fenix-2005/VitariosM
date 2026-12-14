package cl.duoc.vitariosm.viewmodel

import android.app.Application
import cl.duoc.vitariosm.data.VitariosDao
import cl.duoc.vitariosm.data.VitariosDatabase
import cl.duoc.vitariosm.model.RecursosPublicos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecursosViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var app: Application
    private lateinit var db: VitariosDatabase
    private lateinit var dao: VitariosDao

    private val recursoDemo = RecursosPublicos(
        id = 1,
        title = "Respiración guiada 4-7-8",
        category = "Respiración y relajación",
        format = "TEMPORIZADOR",
        readingTimeMinutes = 2,
        content = "Inhala 4, mantén 7, exhala 8.",
        officialSource = "MINSAL",
        isFavorite = false
    )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        app = mockk(relaxed = true)
        db = mockk()
        dao = mockk(relaxed = true)

        mockkObject(VitariosDatabase)
        every { VitariosDatabase.getDatabase(app) } returns db
        every { db.vitariosDao() } returns dao
        every { dao.obtenerRecursos() } returns flowOf(listOf(recursoDemo))
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `init precarga los 4 recursos demo cuando la tabla esta vacia`() = runTest {
        coEvery { dao.contarRecursos() } returns 0

        val vm = RecursosViewModel(app)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.recursos.collect {}
        }
        advanceUntilIdle()

        coVerify(exactly = 1) { dao.insertarRecursos(match { it.size == 4 }) }
        assertEquals(1, vm.recursos.value.size)
    }

    @Test
    fun `init no duplica recursos cuando ya existen registros en BD`() = runTest {
        coEvery { dao.contarRecursos() } returns 4

        RecursosViewModel(app)
        advanceUntilIdle()

        coVerify(exactly = 0) { dao.insertarRecursos(any()) }
    }

    @Test
    fun `alternarFavorito invierte el estado isFavorite y actualiza en DAO`() = runTest {
        coEvery { dao.contarRecursos() } returns 4

        val vm = RecursosViewModel(app)
        advanceUntilIdle()

        vm.alternarFavorito(recursoDemo)
        advanceUntilIdle()

        coVerify(exactly = 1) { dao.actualizarRecurso(recursoDemo.copy(isFavorite = true)) }
    }
}