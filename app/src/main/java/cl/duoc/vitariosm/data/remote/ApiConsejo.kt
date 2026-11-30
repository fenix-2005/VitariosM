package cl.duoc.vitariosm.data.remote

import cl.duoc.vitariosm.model.ConsejoResponse
import retrofit2.http.GET

interface ApiConsejo {
    @GET("advice")
    suspend fun getConsejo(): ConsejoResponse
}