package com.ucanscan.app.data.remote

import com.ucanscan.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    val inventario: InventarioApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.INVENTARIO_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InventarioApi::class.java)
    }
}
