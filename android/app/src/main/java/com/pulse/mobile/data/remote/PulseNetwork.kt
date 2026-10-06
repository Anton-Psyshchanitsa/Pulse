package com.pulse.mobile.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.time.Instant
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object PulseNetwork {
    fun createApi(baseUrl: String): EventApi {
        val gson: Gson = GsonBuilder()
            .registerTypeAdapter(Instant::class.java, InstantTypeAdapter())
            .create()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(EventApi::class.java)
    }
}
