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

import com.google.gson.Gson
import com.google.gson.JsonObject
import timber.log.Timber
import java.util.concurrent.atomic.AtomicInteger

/**
 * Client handling Home Assistant WebSocket authentication and Lovelace dashboard queries (Vitro Data Plane).
 */
class HaDashboardClient(
    serverUrl: String,
    private val accessToken: String,
    private val callback: DashboardCallback
) : HaWsTransport.HaWsListener {

    interface DashboardCallback {
        fun onAuthenticated()
        fun onDashboardLoaded(config: JsonObject)
        fun onStateChanged(entityId: String, state: String, attributes: JsonObject)
        fun onError(error: String)
    }

    private val transport = HaWsTransport(serverUrl, accessToken, this)
    private val msgId = AtomicInteger(1)
    private val gson = Gson()
    private var dashId = -1
    private var statesId = -1

    fun start() {
        transport.connect()
    }

    fun stop() {
        transport.disconnect()
    }

    override fun onConnected() {
        // Wait for auth_required message from HA
    }

    override fun onMessage(text: String) {
        try {
            val json = gson.fromJson(text, JsonObject::class.java)
            val type = json.get("type")?.asString ?: return

            when (type) {
                "auth_required" -> {
                    authenticate()
                }
                "auth_ok" -> {
                    Timber.i("Vitro authenticated successfully with Home Assistant")
                    callback.onAuthenticated()
                    subscribeStates()
                    fetchDashboard()
                }
                "auth_invalid" -> {
                    Timber.e("Vitro authentication failed: %s", json.get("message")?.asString)
                    callback.onError("Authentication failed")
                }
                "result" -> {
                    val id = json.get("id")?.asInt
                    if (id == dashId && json.get("success")?.asBoolean == true) {
                        val result = json.getAsJsonObject("result")
                        callback.onDashboardLoaded(result)
                    }
                }
                "event" -> {
                    val event = json.getAsJsonObject("event")
                    if (event?.get("event_type")?.asString == "state_changed") {
                        val data = event.getAsJsonObject("data")
                        val entityId = data?.get("entity_id")?.asString
                        val newState = data?.getAsJsonObject("new_state")
                        val state = newState?.get("state")?.asString ?: "unknown"
                        val attrs = newState?.getAsJsonObject("attributes") ?: JsonObject()
                        if (entityId != null) {
                            callback.onStateChanged(entityId, state, attrs)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error parsing HA WebSocket message")
        }
    }

    override fun onDisconnected(reason: String) {
        callback.onError("Disconnected: $reason")
    }

    override fun onError(throwable: Throwable) {
        callback.onError(throwable.message ?: "Unknown error")
    }

    private fun authenticate() {
        val authMsg = JsonObject().apply {
            addProperty("type", "auth")
            addProperty("access_token", accessToken)
        }
        transport.send(gson.toJson(authMsg))
    }

    private fun fetchDashboard() {
        dashId = msgId.incrementAndGet()
        val msg = JsonObject().apply {
            addProperty("id", dashId)
            addProperty("type", "lovelace/config")
        }
        transport.send(gson.toJson(msg))
    }

    private fun subscribeStates() {
        statesId = msgId.incrementAndGet()
        val msg = JsonObject().apply {
            addProperty("id", statesId)
            addProperty("type", "subscribe_events")
            addProperty("event_type", "state_changed")
        }
        transport.send(gson.toJson(msg))
    }
}
