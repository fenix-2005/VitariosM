package cl.duoc.vitariosm.viewmodel

import cl.duoc.vitariosm.model.Citas
import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.repository.RepoCitas
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CitasViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    "agendar cita con autorizacion incluye la sintesis del ultimo check-in" {
        val repo = mockk<RepoCitas>()
        coEvery { repo.listar() } returns emptyList()
        coEvery { repo.guardar(any()) } answers { firstArg<Citas>().copy(id = 1) }

        val ultimo = Recoradatorio(id = 1, timestamp = 1000L, moodLevel = "2 · Bajo", category = "Estudios", note = "Estrés")
        val vm = CitasViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.agendarCitaFicticia(101, "Ps. Camila", "Ansiedad", "Martes 16:00", "Apoyo", true, ultimo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.citas.value shouldHaveSize 1
        vm.citas.value.first().contextSummary shouldContain "Síntesis autorizada"
    }

    "agendar cita sin autorizacion bloquea la guia de contexto" {
        val repo = mockk<RepoCitas>()
        coEvery { repo.listar() } returns emptyList()
        coEvery { repo.guardar(any()) } answers { firstArg<Citas>().copy(id = 2) }

        val vm = CitasViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        vm.agendarCitaFicticia(101, "Ps. Camila", "Ansiedad", "Martes 16:00", "Apoyo", false, null)
        dispatcher.scheduler.advanceUntilIdle()

        vm.citas.value.first().contextSummary shouldContain "no autorizó"
    }
})