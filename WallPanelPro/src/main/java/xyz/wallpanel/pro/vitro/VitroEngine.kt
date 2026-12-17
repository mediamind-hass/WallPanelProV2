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

import android.content.Context
import android.graphics.Color
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.google.gson.JsonObject
import timber.log.Timber

/**
 * Native rendering engine (Vitro Tier 1 / Tier 2) parsing Lovelace JSON config
 * and generating lightweight native Android views.
 */
class VitroEngine(private val context: Context) {

    private val rootLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(32, 32, 32, 32)
        setBackgroundColor(Color.parseColor("#111111"))
    }

    private val scrollView = ScrollView(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        )
        addView(rootLayout)
    }

    private val entityStateViews = mutableMapOf<String, TextView>()

    fun getView(): View = scrollView

    fun renderDashboard(config: JsonObject) {
        rootLayout.removeAllViews()
        entityStateViews.clear()

        try {
            val title = config.get("title")?.asString ?: "Home Assistant (Vitro)"
            val titleView = TextView(context).apply {
                text = title
                textSize = 24f
                setTextColor(Color.WHITE)
                setPadding(0, 0, 0, 24)
            }
            rootLayout.addView(titleView)

            val views = config.getAsJsonArray("views") ?: return
            for (viewElement in views) {
                val viewObj = viewElement.asJsonObject
                renderView(viewObj)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error rendering Vitro dashboard")
            val errorView = TextView(context).apply {
                text = "Vitro Error"
                setTextColor(Color.RED)
            }
            rootLayout.addView(errorView)
        }
    }

    private fun renderView(viewObj: JsonObject) {
        val viewTitle = viewObj.get("title")?.asString ?: "View"
        val sectionTitle = TextView(context).apply {
            text = "--- $viewTitle ---"
            textSize = 18f
            setTextColor(Color.parseColor("#888888"))
            setPadding(0, 16, 0, 16)
        }
        rootLayout.addView(sectionTitle)

        val cards = viewObj.getAsJsonArray("cards") ?: return
        for (cardElement in cards) {
            val cardObj = cardElement.asJsonObject
            renderCard(cardObj)
        }
    }

    private fun renderCard(cardObj: JsonObject) {
        val type = cardObj.get("type")?.asString ?: "unknown"
        val cardLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.parseColor("#222222"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 16)
            }
        }

        when (type) {
            "button", "entity", "tile" -> {
                val name = cardObj.get("name")?.asString ?: cardObj.get("entity")?.asString ?: "Card"
                val entityId = cardObj.get("entity")?.asString

                val nameView = TextView(context).apply {
                    text = name
                    textSize = 16f
                    setTextColor(Color.WHITE)
                }
                cardLayout.addView(nameView)

                val stateView = TextView(context).apply {
                    text = "Loading..."
                    textSize = 14f
                    setTextColor(Color.parseColor("#00E676"))
                }
                cardLayout.addView(stateView)

                if (entityId != null) {
                    entityStateViews[entityId] = stateView
                }
            }
            "entities" -> {
                val title = cardObj.get("title")?.asString ?: "Entities"
                val titleView = TextView(context).apply {
                    text = title
                    textSize = 16f
                    setTextColor(Color.WHITE)
                    setPadding(0, 0, 0, 12)
                }
                cardLayout.addView(titleView)

                val entities = cardObj.getAsJsonArray("entities")
                if (entities != null) {
                    for (entElement in entities) {
                        val entId = if (entElement.isJsonObject) {
                            entElement.asJsonObject.get("entity")?.asString
                        } else {
                            entElement.asString
                        }
                        if (entId != null) {
                            val rowLayout = LinearLayout(context).apply {
                                orientation = LinearLayout.HORIZONTAL
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { setMargins(0, 4, 0, 4) }
                            }
                            val idView = TextView(context).apply {
                                text = entId
                                textSize = 14f
                                setTextColor(Color.parseColor("#CCCCCC"))
                                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                            }
                            rowLayout.addView(idView)

                            val valView = TextView(context).apply {
                                text = "--"
                                textSize = 14f
                                setTextColor(Color.parseColor("#00E676"))
                            }
                            rowLayout.addView(valView)

                            cardLayout.addView(rowLayout)
                            entityStateViews[entId] = valView
                        }
                    }
                }
            }
            else -> {
                val infoView = TextView(context).apply {
                    text = "[$type card]"
                    textSize = 14f
                    setTextColor(Color.parseColor("#AAAAAA"))
                }
                cardLayout.addView(infoView)
            }
        }

        rootLayout.addView(cardLayout)
    }

    fun updateEntityState(entityId: String, state: String) {
        entityStateViews[entityId]?.text = state
    }
}
