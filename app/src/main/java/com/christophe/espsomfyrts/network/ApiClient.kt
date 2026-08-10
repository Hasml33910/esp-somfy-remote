package com.christophe.espsomfyrts.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /**
     * Builds a fresh client each time the user changes the server address.
     * host: local IP, e.g. "192.168.1.50". port: e.g. "8081".
     */
    fun create(host: String, port: String): ESPSomfyApi {
        val baseUrl = "http://$host:$port/"

        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(ESPSomfyApi::class.java)
    }
}
