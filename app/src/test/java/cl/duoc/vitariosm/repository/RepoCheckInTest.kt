package cl.duoc.vitariosm.repository

import cl.duoc.vitariosm.data.remote.ApiBackend
import cl.duoc.vitariosm.model.Recoradatorio
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.Response
import java.io.IOException

class RepoCheckInTest : StringSpec({

    val listaEjemplo = listOf(
        Recoradatorio(id = 1, timestamp = 1000L, moodLevel = "4 · Bien", category = "Estudios", note = "Todo bien"),
        Recoradatorio(id = 2, timestamp = 2000L, moodLevel = "3 · Estable", category = "Sueño", note = "Cansado")
    )

    "listar devuelve los check-ins que entrega la API" {
        val api = mockk<ApiBackend>()
        coEvery { api.getCheckIns() } returns listaEjemplo

        val repo = RepoCheckIn(api)
        repo.listar() shouldContainExactly listaEjemplo
        coVerify(exactly = 1) { api.getCheckIns() }
    }

    "guardar envia el check-in a la API y devuelve el creado" {
        val nuevo = Recoradatorio(timestamp = 3000L, moodLevel = "5 · Positivo", category = "Trabajo", note = "Excelente")
        val respuesta = nuevo.copy(id = 10)
        val api = mockk<ApiBackend>()
        coEvery { api.postCheckIn(nuevo) } returns respuesta

        RepoCheckIn(api).guardar(nuevo) shouldBe respuesta
    }

    "actualizar usa el id del check-in en la peticion" {
        val editado = listaEjemplo[0].copy(note = "Nota editada")
        val api = mockk<ApiBackend>()
        coEvery { api.putCheckIn(1, editado) } returns editado

        RepoCheckIn(api).actualizar(editado) shouldBe editado
        coVerify(exactly = 1) { api.putCheckIn(1, editado) }
    }

    "borrar llama a deleteCheckIn con el id correcto" {
        val api = mockk<ApiBackend>()
        coEvery { api.deleteCheckIn(2) } returns Response.success(Unit)

        RepoCheckIn(api).borrar(2)
        coVerify(exactly = 1) { api.deleteCheckIn(2) }
    }

    "si falla la red el repositorio lanza IOException" {
        val api = mockk<ApiBackend>()
        coEvery { api.getCheckIns() } throws IOException("sin red")

        shouldThrow<IOException> {
            RepoCheckIn(api).listar()
        }
    }
})