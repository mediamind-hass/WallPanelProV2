/*
 * Copyright (c) 2026 WallPanel Pro
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed
 * under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package xyz.wallpanel.pro.vitro

import android.os.Handler
import android.os.Looper
import okhttp3.*
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * WebSocket transport layer for communicating with Home Assistant API (Vitro Data Plane).
 */
class HaWsTransport(
    private val serverUrl: String,
    private val accessToken: String,
    private val listener: HaWsListener
) {
    interface HaWsListener {
        fun onConnected()
        fun onMessage(text: String)
        fun onDisconnected(reason: String)
        fun onError(throwable: Throwable)
    }

    private var webSocket: WebSocket? = null
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(30, TimeUnit.SECONDS)
        .build()

    private val handler = Handler(Looper.getMainLooper())

    fun connect() {
        val wsUrl = convertToWsUrl(serverUrl)
        val request = Request.Builder().url(wsUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Timber.i("Vitro HaWsTransport connected to Home Assistant")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handler.post { listener.onMessage(text) }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Timber.w("Vitro HaWsTransport closed: $reason")
                handler.post { listener.onDisconnected(reason) }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Timber.e(t, "Vitro HaWsTransport failure")
                handler.post { listener.onError(t) }
            }
        })
    }

    fun send(json: String) {
        webSocket?.send(json)
    }

    fun disconnect() {
        webSocket?.close(1000, "Client disconnecting")
        webSocket = null
    }

    private fun convertToWsUrl(httpUrl: String): String {
        var url = httpUrl.trim()
        if (url.startsWith("https://")) {
            url = url.replace("https://", "wss://")
        } else if (url.startsWith("http://")) {
            url = url.replace("http://", "ws://")
        }
        if (!url.endsWith("/")) {
            url += "/"
        }
        return "${url}api/websocket"
    }
}
