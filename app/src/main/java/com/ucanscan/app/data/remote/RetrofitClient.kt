package com.ucanscan.app.data.remote

import com.ucanscan.app.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Render Free puede tardar al despertar. Damos un poco mas de tiempo.
    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    val inventario: InventarioApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.INVENTARIO_BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InventarioApi::class.java)
    }


    // El segundo microservicio esta publicado por separado en Render.
    val usuarios: UsuariosApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://ucanscan-usuarios.onrender.com/")
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuariosApi::class.java)
    }
}
