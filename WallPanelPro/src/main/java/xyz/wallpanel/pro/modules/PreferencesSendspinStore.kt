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
import android.util.Base64
import androidx.preference.PreferenceManager
import dev.glassworks.sendspin.SsIdentity
import dev.glassworks.sendspin.SsPairingRecord
import dev.glassworks.sendspin.SsStore
import java.security.SecureRandom

/**
 * Persistent [SsStore] storing the Sendspin player identity and pairing key in SharedPreferences
 * so that the player retains its identity across app restarts, preventing duplicate player
 * instances from accumulating in Music Assistant.
 */
class PreferencesSendspinStore(context: Context) : SsStore {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    private val identity: SsIdentity by lazy {
        val privKeyBase64 = prefs.getString(PREF_SENDSPIN_PRIV_KEY, null)
        if (privKeyBase64 != null) {
            try {
                val bytes = Base64.decode(privKeyBase64, Base64.DEFAULT)
                if (bytes.size == 32) {
                    return@lazy SsIdentity(bytes)
                }
            } catch (_: Exception) {}
        }
        val newId = SsIdentity.generate()
        prefs.edit().putString(PREF_SENDSPIN_PRIV_KEY, Base64.encodeToString(newId.privateKey, Base64.NO_WRAP)).apply()
        newId
    }

    private val pairingPsk: ByteArray by lazy {
        val pskBase64 = prefs.getString(PREF_SENDSPIN_PAIRING_PSK, null)
        if (pskBase64 != null) {
            try {
                val bytes = Base64.decode(pskBase64, Base64.DEFAULT)
                if (bytes.size == 32) {
                    return@lazy bytes
                }
            } catch (_: Exception) {}
        }
        val newPsk = ByteArray(32).apply { SecureRandom().nextBytes(this) }
        prefs.edit().putString(PREF_SENDSPIN_PAIRING_PSK, Base64.encodeToString(newPsk, Base64.NO_WRAP)).apply()
        newPsk
    }

    private var recs = listOf<SsPairingRecord>()

    override fun identity(): SsIdentity = identity
    override fun pairingPsk(): ByteArray = pairingPsk.copyOf()

    @Synchronized
    override fun records(): List<SsPairingRecord> = recs

    @Synchronized
    override fun putRecord(r: SsPairingRecord, protectedServerIds: Set<String>) {
        recs = SsStore.merge(recs, r, protectedServerIds)
    }

    @Synchronized
    override fun removeRecord(serverId: String) {
        recs = recs.filter { it.serverId != serverId }
    }

    @Synchronized
    override fun touchRecord(serverId: String, nowMs: Long) {
        recs = recs.map { if (it.serverId == serverId) it.copy(lastUsedMs = nowMs) else it }
    }

    @Volatile
    override var outputDelayMs: Int = 0

    @Volatile
    override var volume: Int = 50

    @Volatile
    override var muted: Boolean = false

    @Volatile
    override var lastPlaybackServerId: String? = null

    companion object {
        private const val PREF_SENDSPIN_PRIV_KEY = "pref_sendspin_priv_key_v1"
        private const val PREF_SENDSPIN_PAIRING_PSK = "pref_sendspin_pairing_psk_v1"
    }
}
