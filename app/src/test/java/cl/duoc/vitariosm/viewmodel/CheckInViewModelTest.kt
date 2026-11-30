package cl.duoc.vitariosm.viewmodel

import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.repository.RepoCheckIn
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    val listaInicial = listOf(
        Recoradatorio(id = 1, timestamp = 1000L, moodLevel = "4 · Bien", category = "Estudios", note = "Bien"),
        Recoradatorio(id = 2, timestamp = 2000L, moodLevel = "2 · Bajo", category = "Sueño", note = "Poco sueño")
    )

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    "al iniciar carga los check-ins desde el repositorio" {
        val repo = mockk<RepoCheckIn>()
        coEvery { repo.listar() } returns listaInicial

        val vm = CheckInViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.checkIns.value shouldHaveSize 2
        vm.error.value shouldBe null
    }

    "si no hay conexion guarda mensaje de error" {
        val repo = mockk<RepoCheckIn>()
        coEvery { repo.listar() } throws IOException("sin red")

        val vm = CheckInViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.error.value shouldBe "Sin conexion al servidor"
    }

    "guardarCheckIn agrega el nuevo registro al inicio de la lista" {
        val repo = mockk<RepoCheckIn>()
        coEvery { repo.listar() } returns listaInicial
        coEvery { repo.guardar(any()) } returns Recoradatorio(id = 9, timestamp = 3000L, moodLevel = "5 · Positivo", category = "Estudios", note = "Nuevo")

        val vm = CheckInViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.guardarCheckIn("5 · Positivo", "Estudios", "", 5, "Nuevo")
        dispatcher.scheduler.advanceUntilIdle()

        vm.checkIns.value shouldHaveSize 3
        vm.checkIns.value.first().id shouldBe 9
    }

    "eliminarCheckIn quita el elemento de la lista y llama a borrar" {
        val repo = mockk<RepoCheckIn>()
        coEvery { repo.listar() } returns listaInicial
        coEvery { repo.borrar(1) } returns Unit

        val vm = CheckInViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.eliminarCheckIn(listaInicial[0])
        dispatcher.scheduler.advanceUntilIdle()

        vm.checkIns.value shouldHaveSize 1
        vm.checkIns.value.first().id shouldBe 2
        coVerify(exactly = 1) { repo.borrar(1) }
    }
})