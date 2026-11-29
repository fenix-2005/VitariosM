package cl.duoc.vitariosm.repository

import cl.duoc.vitariosm.data.remote.ApiBackend
import cl.duoc.vitariosm.data.remote.ConexionRetrofit
import cl.duoc.vitariosm.model.Citas

class RepoCitas(
    private val api: ApiBackend = ConexionRetrofit.backend
) {
    suspend fun listar(): List<Citas> = api.getCitas()

    suspend fun guardar(cita: Citas): Citas = api.postCita(cita)

    suspend fun actualizar(cita: Citas): Citas = api.putCita(cita.id, cita)

    suspend fun borrar(id: Int) {
        api.deleteCita(id)
    }
}