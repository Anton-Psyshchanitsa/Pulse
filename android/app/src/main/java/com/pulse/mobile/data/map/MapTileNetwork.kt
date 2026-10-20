package com.pulse.mobile.data.map

import android.content.Context
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.maplibre.android.module.http.HttpRequestUtil
import java.io.File

internal object MapTileNetwork {
    private const val CACHE_SIZE_BYTES = 50L * 1024L * 1024L

    fun configure(context: Context) {
        val cache = Cache(
            File(context.cacheDir, "map-tiles"),
            CACHE_SIZE_BYTES
        )
        val client = OkHttpClient.Builder()
            .cache(cache)
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()
                    .header("User-Agent", "Pulse/${com.pulse.mobile.BuildConfig.VERSION_NAME} (Android)")
                    .build()
                chain.proceed(request)
            }
            .build()
        HttpRequestUtil.setOkHttpClient(client)
    }
}
