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

package xyz.wallpanel.pro.modules

import android.content.Context
import android.os.Build
import dev.glassworks.sendspin.MemoryStore
import dev.glassworks.sendspin.SendspinPlayer
import timber.log.Timber
import xyz.wallpanel.pro.persistence.Configuration

/**
 * Manager class for integrating Glassworks Sendspin synced-audio player in WallPanel.
 */
class SendspinManager(private val context: Context, private val configuration: Configuration) {
    private var sendspinPlayer: SendspinPlayer? = null

    fun start() {
        if (!configuration.sendspinEnabled) {
            stop()
            return
        }
        if (sendspinPlayer != null) return
        try {
            val customName = configuration.sendspinName
            val speakerName = if (customName.isNotBlank()) customName else (Build.MODEL ?: "WallPanel Device")

            sendspinPlayer = SendspinPlayer(
                context,
                MemoryStore(),
                SendspinPlayer.Identity(
                    name = speakerName,
                    productName = "WallPanel Pro V2",
                    manufacturer = Build.MANUFACTURER ?: "WallPanel",
                    softwareVersion = "1.1.22",
                ),
                object : SendspinPlayer.Settings {
                    override val server = SendspinPlayer.AUTO
                    override val flac = configuration.sendspinFlac
                    override val unpairedAccess = false
                },
                homeAssistantUrl = { configuration.appLaunchUrl }
            )
            sendspinPlayer?.start()
            Timber.i("Sendspin audio player started successfully as '%s'", speakerName)
        } catch (e: Exception) {
            Timber.e(e, "Error starting Sendspin audio player")
        }
    }

    fun stop() {
        try {
            sendspinPlayer?.stop()
            sendspinPlayer = null
            Timber.i("Sendspin audio player stopped")
        } catch (e: Exception) {
            Timber.e(e, "Error stopping Sendspin audio player")
        }
    }

    fun setDucked(ducked: Boolean) {
        try {
            sendspinPlayer?.setDucked(ducked)
        } catch (e: Exception) {
            Timber.e(e, "Error setting Sendspin ducked state")
        }
    }
}
