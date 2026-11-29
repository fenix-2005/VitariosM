package cl.duoc.vitariosm.repository

import cl.duoc.vitariosm.data.remote.ApiConsejo
import cl.duoc.vitariosm.data.remote.ConexionRetrofit

class RepoConsejo(
    private val api: ApiConsejo = ConexionRetrofit.consejoApi
) {
    suspend fun traerConsejo(): String {
        return api.getConsejo().slip.consejo
    }
}