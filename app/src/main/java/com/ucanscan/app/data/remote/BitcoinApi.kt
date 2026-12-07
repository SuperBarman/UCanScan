package com.ucanscan.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Estructura simple del JSON de CoinGecko: {"bitcoin":{"usd":...}}
data class BitcoinRespuesta(val bitcoin: BitcoinPrecio?)
data class BitcoinPrecio(val usd: Double?)

interface BitcoinApi {
    @GET("simple/price?ids=bitcoin&vs_currencies=usd")
    suspend fun consultarPrecio(): BitcoinRespuesta
}

// CoinGecko es una API publica externa, independiente de nuestros microservicios.
object BitcoinClient {
    val api: BitcoinApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.coingecko.com/api/v3/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BitcoinApi::class.java)
    }
}
