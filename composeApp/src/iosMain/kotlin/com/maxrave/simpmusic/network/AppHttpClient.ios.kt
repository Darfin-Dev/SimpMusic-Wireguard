package com.maxrave.simpmusic.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

actual fun createAppHttpClient(): HttpClient = HttpClient(Darwin)
