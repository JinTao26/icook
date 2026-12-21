package com.jintao.icook

import android.app.Application
import coil.Coil
import coil.ImageLoader
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/** 全局配置 Coil：缩短连接超时，某个图源卡住时能更快切到下一个源 */
class ICookApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .okHttpClient(client)
                .crossfade(true)
                .build()
        )
    }
}
