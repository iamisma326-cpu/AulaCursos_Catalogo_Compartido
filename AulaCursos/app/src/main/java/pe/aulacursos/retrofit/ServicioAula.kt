package pe.aulacursos.retrofit

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class Promocion(val codigo: String, val mensaje: String)

data class Configuracion(val claveWeb: String?, val appIdAndroid: String?)

data class Aviso(
    val codigo: String?,
    val tema: String?,
    val fecha: String?,
    val modalidad: String?,
)

interface ServicioAula {
    @GET("https://aulacursos-30274-default-rtdb.firebaseio.com/configuracion.json")
    suspend fun configuracion(): Configuracion?

    @GET("api/promocion?lista=1") suspend fun selecciones(): List<Promocion>

    @POST("api/promocion")
    suspend fun registrar(
        @Header("Authorization") sesion: String,
        @Body ficha: Promocion,
    ): Promocion

    @GET("https://aulacursos-30274-default-rtdb.firebaseio.com/aviso.json")
    suspend fun agenda(): Aviso?
}

object ClienteRest {
    val api: ServicioAula by lazy {
        Retrofit.Builder()
            .baseUrl("https://aulacursos-api.vercel.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicioAula::class.java)
    }
}
