package com.maxrave.simpmusic.network

import io.ktor.client.HttpClient

/** Creates the platform HTTP client used by app-owned UI requests. */
expect fun createAppHttpClient(): HttpClient
