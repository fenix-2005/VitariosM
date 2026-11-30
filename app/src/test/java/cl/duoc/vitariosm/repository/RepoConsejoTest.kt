package cl.duoc.vitariosm.repository

import cl.duoc.vitariosm.data.remote.ApiConsejo
import cl.duoc.vitariosm.model.ConsejoData
import cl.duoc.vitariosm.model.ConsejoResponse
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk

class RepoConsejoTest : StringSpec({

    "traerConsejo devuelve el texto del consejo desde la API externa" {
        val api = mockk<ApiConsejo>()
        coEvery { api.getConsejo() } returns ConsejoResponse(ConsejoData(1, "Keep it simple."))

        val repo = RepoConsejo(api)
        repo.traerConsejo() shouldBe "Keep it simple."
    }
})