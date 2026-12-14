package cl.duoc.vitariosm.data.remote

import cl.duoc.vitariosm.model.Citas
import cl.duoc.vitariosm.model.Recoradatorio
import cl.duoc.vitariosm.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiBackend {

    @GET("usuarios")
    suspend fun getUsuarios(): List<Usuario>

    @POST("usuarios")
    suspend fun postUsuario(@Body usuario: Usuario): Usuario

    @PUT("usuarios/{id}")
    suspend fun putUsuario(@Path("id") id: Int, @Body usuario: Usuario): Usuario

    @GET("checkins")
    suspend fun getCheckIns(): List<Recoradatorio>

    @POST("checkins")
    suspend fun postCheckIn(@Body checkIn: Recoradatorio): Recoradatorio

    @PUT("checkins/{id}")
    suspend fun putCheckIn(@Path("id") id: Int, @Body checkIn: Recoradatorio): Recoradatorio

    @DELETE("checkins/{id}")
    suspend fun deleteCheckIn(@Path("id") id: Int): Response<Unit>

    @GET("citas")
    suspend fun getCitas(): List<Citas>

    @POST("citas")
    suspend fun postCita(@Body cita: Citas): Citas

    @PUT("citas/{id}")
    suspend fun putCita(@Path("id") id: Int, @Body cita: Citas): Citas

    @DELETE("citas/{id}")
    suspend fun deleteCita(@Path("id") id: Int): Response<Unit>
}