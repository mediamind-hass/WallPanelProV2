# 🔄 Vitro Engine Integration & Upstream Sync Guide

This document outlines the architecture of the **Vitro** native rendering engine integrated into `WallPanelProV2` (`xyz.wallpanel.pro.vitro`) and provides step-by-step instructions for pulling updates from the upstream [GlassworksHQ/glassworks](https://github.com/GlassworksHQ/glassworks) repository (`engines/engine-vitro`).

---

## 📂 Vitro Package Structure (`xyz.wallpanel.pro.vitro`)

All native rendering and Home Assistant WebSocket synchronization logic is fully isolated in `xyz.wallpanel.pro.vitro`:

1. **`HaWsTransport.kt`** - OkHttp WebSocket transport communicating with Home Assistant (`/api/websocket`).
2. **`HaDashboardClient.kt`** - Authentication, Lovelace config fetching (`lovelace/config`), and real-time state synchronization (`state_changed`).
3. **`VitroEngine.kt`** - Native Android View & Canvas renderer (Tier 1 core cards: `button`, `entity`, `tile`, `entities`, views, and dynamic state updates).

---

## 🔄 How to Update Vitro from Upstream (`GlassworksHQ/glassworks`)

When Glassworks releases updates or new card parsers in `engines/engine-vitro`:

1. **Review Upstream Changes**:
   Visit [GlassworksHQ/glassworks/tree/main/engines/engine-vitro](https://github.com/GlassworksHQ/glassworks/tree/main/engines/engine-vitro) to check for updates in `src/`.

2. **Sync Data Plane (`HaWsTransport` & `HaDashboardClient`)**:
   Compare upstream WebSocket connection and authentication changes with `HaWsTransport.kt` and `HaDashboardClient.kt`.

3. **Sync Native Renderers (`VitroEngine`)**:
   Incorporate new card renderers (Tier 1 core cards, Tier 2 HACS fast-paths like Mushroom cards, mini-graph-card, etc.) into `VitroEngine.kt` or split them into dedicated renderer classes inside `xyz.wallpanel.pro.vitro`.

4. **Verify Build & Run**:
   Run Gradle build to ensure compatibility with Android SDK Target 34 / Compile SDK 36:
   ```bash
   ./gradlew :WallPanelPro:assembleProdRelease
   ```
