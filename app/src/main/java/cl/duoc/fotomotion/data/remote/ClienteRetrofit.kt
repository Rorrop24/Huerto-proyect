package cl.duoc.fotomotion.data.remote

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea los clientes Retrofit una sola vez para toda la app.
// GsonConverterFactory convierte el JSON en los DTO y los DTO en JSON.
object ClienteRetrofit {
    private val clienteHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(ConfiguracionApi.SEGUNDOS_ESPERA, TimeUnit.SECONDS)
            .readTimeout(ConfiguracionApi.SEGUNDOS_ESPERA * 2, TimeUnit.SECONDS)
            .build()
    }

    private fun crear(urlBase: String): Retrofit = Retrofit.Builder()
        .baseUrl(urlBase)
        .client(clienteHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val huerto: HuertoApi by lazy { crear(ConfiguracionApi.URL_HUERTO).create(HuertoApi::class.java) }
    val usuarios: UsuariosApi by lazy { crear(ConfiguracionApi.URL_USUARIOS).create(UsuariosApi::class.java) }
    val clima: ClimaApi by lazy { crear(ConfiguracionApi.URL_CLIMA).create(ClimaApi::class.java) }
}
