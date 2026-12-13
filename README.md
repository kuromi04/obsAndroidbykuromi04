<p align="center">
  <img src="docs/assets/repo_banner.png" alt="OBS Studio Android by kuromi04 Banner" width="100%" />
</p>

<p align="center">
  <img src="docs/assets/obs_kuromi04_logo.png" alt="OBS Studio Original Logo by kuromi04" width="140" />
</p>

<h1 align="center">obsAndroidbykuromi04 · Studio Noir Edition</h1>

<p align="center">
  <strong>Native OBS Studio for Android ARM64 · by kuromi04</strong><br/>
  <code>libobs</code> · <code>EGL/GLES 3.2</code> · <code>MediaCodec Hardware Zero-Copy</code> · <code>DualCam Hardware</code> · <code>Termux Bridge</code>
</p>

<p align="center">
  <strong>🇺🇸 English</strong> &nbsp;|&nbsp; <a href="README.es.md">🇪🇸 Español</a>
</p>

<p align="center">
  <a href="https://github.com/kuromi04/obsAndroidbykuromi04/releases/latest/download/obsAndroidbykuromi04.apk">
    <img src="https://img.shields.io/badge/⬇%20DOWNLOAD%20APK-v1.0.0%20(ARM64)-D4AF37?style=for-the-badge&logo=android&logoColor=0D0C0E" alt="Download APK" />
  </a>
  <a href="https://github.com/kuromi04/obsAndroidbykuromi04/releases">
    <img src="https://img.shields.io/badge/Releases-GitHub-161418?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Releases" />
  </a>
  <img src="https://img.shields.io/badge/Engine-OBS%20Studio%20(libobs)-0D0C0E?style=for-the-badge&logo=obsstudio&logoColor=white" alt="OBS Studio" />
  <img src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue?style=for-the-badge" alt="GPL-2.0" />
</p>

**`obsAndroidbykuromi04`** is a custom, optimized, and restyled **Native OBS Studio for Android ARM64** (`libobs` + `EGL/GLES 3.2` + `MediaCodec Hardware Zero-Copy`), paired with a lightweight **Termux Bridge** ecosystem and **Simultaneous Dual-Camera Mode**.

---

## 📥 Download & Installation

### Direct Download
- 👉 **[Download `obsAndroidbykuromi04.apk` (Latest ARM64 Release)](https://github.com/kuromi04/obsAndroidbykuromi04/releases/latest/download/obsAndroidbykuromi04.apk)**
- 📦 Browse all builds on **[GitHub Releases](https://github.com/kuromi04/obsAndroidbykuromi04/releases)**

### System Requirements
| Requirement | Details |
| --- | --- |
| **Architecture** | Android **ARM64 (`arm64-v8a`)** |
| **Android Version** | Android 10+ (Android 11+ recommended for Camera2 Concurrent Sessions) |
| **GPU** | OpenGL ES 3.2 + EGL (Mali / Adreno / PowerVR) |
| **Storage** | ~500 MB free space recommended |

### Installation Steps
1. Download **`obsAndroidbykuromi04.apk`** from the link above.
2. Enable **"Install unknown apps"** for your browser or file manager in Android Settings.
3. Install and open the APK.
4. Grant the required permissions: **Camera**, **Microphone**, and **Storage/Media**.
5. On first launch, the **`Kuromi04 DualCam Studio`** scene collection and **`Kuromi04_Pro`** profile (`1280x720 @ 30 FPS`, hardware `android_mediacodec_h264` encoder) are automatically provisioned.

---

## ✨ Key Features

1. **Studio Noir Aesthetic (*Obsidian & Champagne Gold*) + Original OBS Icon (`by kuromi04`):**
   - Clean cinema-grade palette (**Deep Obsidian `#0D0C0E`**, **Warm Charcoal `#161418`**, **Champagne Gold `#D4AF37`**, **Ruby Crimson `#D93848`**, **Soft Ivory `#F5F0EB`**) applied consistently across **Compose Studio**, **Qt 6.9.3 Desktop**, **Flutter Mobile**, and the **Web Remote (`:4455`)**.
   - Adaptive launcher iconography based on the original **OBS Studio** emblem (`by kuromi04`).
2. **Preconfigured Dual-Camera Studio (`Kuromi04 DualCam Studio`):**
   - **`DualCam Nativa (Simultánea)`:** Fullscreen rear camera + Picture-in-Picture front camera framed in Champagne Gold via `Camera2 Concurrent Sessions` (`AHardwareBuffer` → `EGLImage`).
   - **`DualCam Hardware (Termux Bridge)`:** Ready-to-use `udp://127.0.0.1:5000` (Rear) and `udp://127.0.0.1:5001` (Front) hardware-decoded inputs for SoCs/HALs that restrict third-party concurrent camera access.
   - Standalone **`Cámara Trasera (Principal)`** and **`Cámara Frontal (Selfie)`** scenes.
3. **3 Interchangeable UI Engines Sharing One `libobs` Core:**
   - Switch seamlessly between **Compose Studio**, **Qt 6.9.3 Desktop**, and **Flutter Mobile** via CLI (`obs-apk-ctl launch <mode>`).

---

## 🎛️ Usage Guide

### 1. The 3 UI Modes
| UI Mode | CLI Command | Best For |
| --- | --- | --- |
| **Compose Studio** *(Recommended)* | `obs-apk-ctl launch compose` | Daily mobile use: lightweight, fast, zero Flutter/Qt RAM overhead. |
| **Qt 6.9.3 Desktop** | `obs-apk-ctl launch qt` | Full desktop OBS Studio experience: Studio Mode, filters, SRT, NDI, WebRTC, WebSocket QR setup. |
| **Flutter Mobile Studio** | `obs-apk-ctl launch flutter` | Alternative touch-friendly mobile interface styled in Studio Noir. |

### 2. Recording & Live Streaming
- **Default Profile (`Kuromi04_Pro`):** `1280x720 @ 30 FPS`, hardware **`android_mediacodec_h264`** zero-copy encoder.
- **Recording:** Tap **Start Recording** in any UI or run `obs-apk-ctl record start`.
- **Streaming (YouTube / Twitch / Kick / RTMP / SRT):** Open **Qt mode** → **Settings → Stream**, enter your server & stream key, and start streaming from any UI or via `obs-apk-ctl stream start`.

### 3. Dual-Camera Mode (2 Options)

#### Mode A — Native Direct (`DualCam Nativa (Simultánea)`)
- Works out of the box on Android 11+ devices whose Camera2 HAL supports concurrent sessions (`CameraManager.getConcurrentCameraIds()`).
- **Hardware HAL Note (e.g., TECNO KL6 / MediaTek MT6768):** Many MediaTek/Transsion HALs block third-party apps from opening two camera sensors simultaneously at the ISP driver level (`getConcurrentCameraIds() = []`). `CameraGroup.java` includes a MediaTek bypass attempt and gracefully falls back to single-camera mode (`forceSingle = true`) if the HAL rejects the second sensor. Verify your device with:
  ```bash
  adb shell dumpsys media.camera | grep -i -A3 concurrent
  ```
  If empty, use **Mode B (Termux Bridge)** below.

#### Mode B — Termux Hardware Bridge (`DualCam Hardware (Termux Bridge)`)
Bypasses restrictive OEM Camera2 HALs while keeping full hardware acceleration. Source code lives in [`termux-bridge/`](termux-bridge/).

**One-command install in Termux:**
```bash
curl -fsSL https://raw.githubusercontent.com/kuromi04/obsAndroidbykuromi04/main/termux-bridge/install.sh | bash
```
*(Installs `android-tools`, `scrcpy`, `ffmpeg`, `python` and sets up `dualcam-hw`, `obs-apk-ctl`, and `obs-virgl` in `$PREFIX/bin`.)*

**Usage:**
1. Enable **Wireless Debugging** in Android and verify `adb devices` in Termux.
2. Start the hardware bridge:
   ```bash
   dualcam-hw start
   ```
3. In the APK, switch to the **`DualCam Hardware (Termux Bridge)`** scene — both cameras appear immediately via `h264_mediacodec` (`udp://127.0.0.1:5000` & `:5001`).
4. Stop when finished:
   ```bash
   dualcam-hw stop
   ```

### 4. Remote Control via WebSocket v5 (`obs-apk-ctl`) & Web Remote (`:4455`)
1. In **Qt mode**, open **Tools → Web Remote Control (QR)...** and copy the URL or token.
2. Save it once in Termux:
   ```bash
   obs-apk-ctl set-token "PASTE_URL_OR_TOKEN_HERE"
   ```
3. Control OBS from scripts or terminal:
   ```bash
   obs-apk-ctl status
   obs-apk-ctl scenes
   obs-apk-ctl scene "DualCam Hardware (Termux Bridge)"
   obs-apk-ctl record start   # start | stop | toggle
   obs-apk-ctl stream toggle
   ```

---

## 📂 Repository Structure

- `android/` — Android/JNI source (`libobs` EGL/GLES 3.2, `MediaCodec`, `Camera2`, `CameraGroup.java`, `ObsHost`).
- `android/compose-studio/` — Compose Multiplatform UI with **Studio Noir** theme (`ObsTheme.kt`).
- `android/app/src/main/assets/kuromi_default_config/` — Default `Kuromi04_Pro` profile & `Kuromi04 DualCam Studio` scenes.
- `docs/assets/` — Repository banner and original OBS `by kuromi04` logo.
- `flutter_ui/` — Flutter Mobile Studio UI.
- `patches/` — 36 Android ARM64 patches on top of `obsproject/obs-studio`.
- `termux-bridge/` — Termux companion suite (`install.sh`, `dualcam_hw.sh`, `obs-apk-ctl`, `obs-virgl`).

---

## 🔒 Security & Contributing

- Please review [SECURITY.md](SECURITY.md) for security notes (ADB, WebSocket authentication, and vulnerability reporting).
- Contributions are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md).

## 📜 Credits & License

- Built on [OBS Studio](https://github.com/obsproject/obs-studio) and the experimental Android ARM64 port [`derlis189/Obs-Studio---Android-`](https://github.com/derlis189/Obs-Studio---Android-).
- Studio Noir edition, original OBS `by kuromi04` branding, DualCam Hardware integration, and Termux Bridge by **kuromi04**.
- Licensed under **GPL-2.0-or-later** (see [`COPYING`](COPYING)).
