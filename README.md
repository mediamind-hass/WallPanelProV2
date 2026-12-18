# WallPanelProV2 v2.0.1

> **⚠️ Fork & Active Continuation Notice:**  
> `WallPanelProV2` is an active fork and continuation of the archived project [TheTimeWalker/wallpanel-android](https://github.com/TheTimeWalker/wallpanel-android) (originally created by **quadportnick**, and previously maintained by **ThanksMister** and **TheTimeWalker**). 
> 
> This repository introduces modern architectural improvements, enhanced performance, native rendering, synchronized audio, automated memory maintenance, and robust support for legacy and modern hardware (such as Fanvill i507w intercoms and low-end tablets).

---

## 🚀 Key Improvements & Features in v2.0.1
- **Automated Memory Maintenance** - Proactive RAM optimization that automatically purges Glide bitmap memory caches and triggers Garbage Collection (`System.gc()`) whenever the device enters screensaver mode (`BROADCAST_SCREENSAVER_STARTED`), preventing memory bloat during 24/7 kiosk operation on low-RAM devices (Fanvill i507w and wall tablets).
- **Sendspin Audio Player Integration** - Glassworks Sendspin synchronized audio player (`SendspinManager`) for Music Assistant / Home Assistant with lossless FLAC audio streaming and seamless unpaired access (`unpairedAccess = true`).
- **Vitro Native Rendering Engine (Labs)** - Ultra-lightweight native Android View & Canvas renderer (`xyz.wallpanel.pro.vitro`) parsing Lovelace dashboard JSON configs into native Android views (`button`, `entity`, `tile`, `entities`) with real-time WebSocket state synchronization (`HaWsTransport` & `HaDashboardClient`), eliminating web rendering overhead on resource-constrained hardware.
- **Universal APK Architecture** - Single robust Universal APK supporting all ARM architectures (`armeabi-v7a`, `arm64-v8a`), ensuring 100% reliable installation on intercoms (Fanvill i507w) and tablets.
- **GeckoView 144 Integration** - Embedded Mozilla Firefox rendering engine as fallback/full browser engine, ensuring full support for modern web standards (ES2023, WebSockets, WebGL, CSS Grid).
- **Fanvill i507w & Legacy Device Support** - Full compatibility with Android 6.0+ (API 23+) indoor stations and touch panels with outdated system WebViews.
- **Camera CPU Optimisation** - Reduced motion detection CPU usage by 85–92% through frame skipping (default: process every 5th frame) and optional low-resolution camera mode (320x240).
- **Debug Logging Cleanup** - Removed 55+ high-frequency debug logs saving ~7.5 MB/day, reducing GC pressure and CPU overhead on low-power devices.
- **Kotlin Coroutines Migration** - Migrated from RxJava to Kotlin Coroutines (-2.4 MB binary footprint).
- **Build System Optimizations** - PROD RELEASE R8 minification, resource shrinking, and legacy JNI compression yielding ultra-lightweight APKs.
- **Android SDK Target 34 / Compile SDK 36** - Built for modern Android environments while maintaining backward compatibility down to Android 6.0 (API 23).

---

## 📥 Download

Pre-compiled production-ready universal APK binaries are available on the [GitHub Releases Page](https://github.com/mediamind-hass/WallPanelProV2/releases). 

- **Minimum Android Version:** Android 6.0 (API 23) or greater.
- **Browser Engines:** Mozilla GeckoView 144 + Vitro Native Renderer (Labs).

---

## Screenshots

<img src="img/dashboard2.png" width="640" />
<img src="img/dashboard3.png" width="640" />
<img src="img/dashboard1.png" width="640" />

## Support

For issues, feature requests, or contributions, please use the [GitHub Issues Tracker](https://github.com/mediamind-hass/WallPanelProV2/issues).

## Features

- Web Based Dashboards and Home Automation Platforms support (Home Assistant, etc.).
- **Sendspin Synced Audio Player** for Music Assistant and Home Assistant.
- **Vitro Native Renderer** for lightweight native dashboard performance.
- **Automated Memory Maintenance** during idle/screensaver states.
- Set application as Android Home screen (optional kiosk mode).
- Secure settings access with customizable PIN code.
- Camera support for streaming video, motion detection, face detection, and QR code reading.
- Google Text-to-Speech support for notification messages via MQTT or HTTP.
- MQTT or HTTP commands for remote control of device settings (URL, brightness, wake, etc.).
- Sensor data reporting (temperature, light, pressure, battery, CPU usage, memory usage).
- Remote shell command execution via MQTT/HTTP (opt-in security feature).
- Streaming MJPEG server support using device camera.
- Screensaver feature dismissible with motion or face detection.

## Quick Start

Download and install the Universal APK from the [GitHub Releases Page](https://github.com/mediamind-hass/WallPanelProV2/releases). Open settings by clicking the dashboard floating icon (default PIN code is `1234`), set your Home Assistant / dashboard URL, configure Sendspin or Vitro options, and set up your MQTT broker if desired.

## Building the Application

To build the application locally:
1. Clone the repository:
   ```bash
   git clone https://github.com/mediamind-hass/WallPanelProV2.git
   ```
2. Open the project in Android Studio (Jellyfish / Ladybug or newer recommended, JDK 17).
3. Build using Gradle wrapper:
   ```bash
   ./gradlew :WallPanelPro:assembleProdRelease
   ```
   Or select build flavor (`dev`, `qa`, `prod`) from Android Studio **Build Variants**.

## Contribution

Contributions, feature requests, and bug reports are welcome via Pull Requests or the GitHub issues tracker.

## Special Thanks

- [TheTimeWalker](http://github.com/TheTimeWalker) & [ThanksMister](https://github.com/thanksmister) for maintaining and developing WallPanel.
- [quadportnick](https://github.com/quadportnick) for starting [the original WallPanel (formerly HomeDash)](https://github.com/WallPanel-Project/wallpanel-android).

---

## ⚠️ Disclaimer & Limitation of Liability

This software and its pre-compiled APK binaries are provided **"AS IS"**, without warranty of any kind, express or implied, under the Apache-2.0 License. The user is solely responsible for securing their Home Assistant / MQTT credentials, local network, and optional features such as Remote Shell Commands or MJPEG camera streaming. The author is not responsible for unintended actions, security breaches, or damages resulting from the use of this software.
