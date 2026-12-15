package com.maxrave.simpmusic.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun createAppHttpClient(): HttpClient = HttpClient(OkHttp)
