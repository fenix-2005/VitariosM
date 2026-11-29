package cl.duoc.vitariosm.repository

import cl.duoc.vitariosm.data.remote.ApiBackend
import cl.duoc.vitariosm.data.remote.ConexionRetrofit
import cl.duoc.vitariosm.model.Recoradatorio

class RepoCheckIn(
    private val api: ApiBackend = ConexionRetrofit.backend
) {
    suspend fun listar(): List<Recoradatorio> = api.getCheckIns()

    suspend fun guardar(item: Recoradatorio): Recoradatorio = api.postCheckIn(item)

    suspend fun actualizar(item: Recoradatorio): Recoradatorio = api.putCheckIn(item.id, item)

    suspend fun borrar(id: Int) {
        api.deleteCheckIn(id)
    }
}