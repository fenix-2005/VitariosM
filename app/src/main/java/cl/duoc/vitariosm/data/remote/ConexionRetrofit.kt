package cl.duoc.vitariosm.data.remote

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ConexionRetrofit {

    private const val URL_SPRING = "http://127.0.0.1:8080/api/v1/"
    private const val URL_EXTERNA = "https://api.adviceslip.com/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val backend: ApiBackend by lazy {
        Retrofit.Builder()
            .baseUrl(URL_SPRING)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
            .create(ApiBackend::class.java)
    }

    val consejoApi: ApiConsejo by lazy {
        Retrofit.Builder()
            .baseUrl(URL_EXTERNA)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
            .create(ApiConsejo::class.java)
    }
}