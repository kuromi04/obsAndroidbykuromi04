<p align="center">
  <img src="docs/assets/repo_banner.png" alt="OBS Studio Android by kuromi04 Banner" width="100%" />
</p>

<p align="center">
  <img src="docs/assets/obs_kuromi04_logo.png" alt="OBS Studio Original Logo by kuromi04" width="140" />
</p>

<h1 align="center">obsAndroidbykuromi04 · Studio Noir Edition</h1>

<p align="center">
  <strong>OBS Studio Nativo para Android ARM64 · by kuromi04</strong><br/>
  <code>libobs</code> · <code>EGL/GLES 3.2</code> · <code>MediaCodec Hardware Zero-Copy</code> · <code>DualCam Hardware</code> · <code>Termux Bridge</code>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%20ARM64-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android ARM64" />
  <img src="https://img.shields.io/badge/Engine-OBS%20Studio%20(libobs)-0D0C0E?style=for-the-badge&logo=obsstudio&logoColor=white" alt="OBS Studio" />
  <img src="https://img.shields.io/badge/Edition-by%20kuromi04-D4AF37?style=for-the-badge" alt="by kuromi04" />
  <img src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue?style=for-the-badge" alt="GPL-2.0" />
</p>

**`obsAndroidbykuromi04`** es una edición personalizada, optimizada y reestilizada de **OBS Studio Nativo para Android ARM64** (`libobs` + `EGL/GLES 3.2` + `MediaCodec Hardware Zero-Copy`), integrada con un ecosistema ultraligero para **Termux** y **Modo Cámara Dual Simultánea**.

---

## ✨ Novedades de la Edición `obsAndroidbykuromi04`

1. **Estética Sofisticada *Noir Obsidiana & Champagne Gold* + Icono OBS Original (`by kuromi04`):**
   - Sin degradados neón morados/verdes genéricos.
   - Paleta editorial de estudio de cine: **Obsidiana Profundo (`#0D0C0E`)**, **Carbón Cálido (`#161418`)**, **Oro Champán (`#D4AF37`)**, **Carmesí Rubí (`#D93848`)** y **Marfil Suave (`#F5F0EB`)** aplicada en:
     - **Compose Studio UI** (interfaz nativa sin carga extra de RAM).
     - **Qt 6.9.3 Desktop UI** (tema base `Yami.obt` reestilizado).
     - **Flutter Mobile Studio** (`obs_theme.dart`).
     - **Panel Web Remote (`:4455`)** e iconografía adaptativa basada en el **logo original de OBS Studio (`by kuromi04`)**.
2. **Modo Cámara Dual Preconfigurado de Fábrica (`Kuromi04 DualCam Studio`):**
   - Al instalar y abrir la app por primera vez, se inyecta automáticamente la colección de escenas **`Kuromi04 DualCam Studio`** y el perfil **`Kuromi04_Pro`** (`1280x720 @ 30 FPS`, codificador hardware `android_mediacodec_h264`):
     - **`DualCam Nativa (Simultánea)`:** Activa al mismo tiempo `Cámara Trasera (GPU)` a pantalla completa + `Cámara Frontal (GPU)` en Picture-in-Picture con marco *Champagne Gold* usando `Camera2 Concurrent Sessions` (`AHardwareBuffer` → `EGLImage`).
     - **`DualCam Hardware (Termux Bridge)`:** Escena lista en `udp://127.0.0.1:5000` y `udp://127.0.0.1:5001` (`hw_decode: true`) para dispositivos cuyo chip/HAL bloquea la apertura simultánea estándar, alimentada por `dualcam-hw` con codificación `h264_mediacodec`.
     - **`Cámara Trasera (Principal)`** y **`Cámara Frontal (Selfie)`** individuales.
3. **Lanzamiento Directo por CLI / Termux Desbloqueado:**
   - `LauncherActivity` acepta `--es ui_mode <compose|qt|flutter>` y tanto `QtObsActivity` como `FlutterStudioActivity` y `ComposeStudioActivity` están exportadas limpiamente para abrir cualquier motor desde Termux sin `SecurityException`.

---

## 🚀 Guía Completa: Cómo Funciona Todo

### 1. Las 3 Interfaces de la APK (`obs-apk-ctl launch`)
La APK contiene el motor completo `libobs` C/C++ compilado para ARM64 con 3 modos de interfaz que comparten tus escenas y perfiles:

```bash
obs-apk-ctl launch compose   # (Recomendado) Interfaz Kotlin Compose directa sobre libobs (0 MB extra de Flutter/Qt)
obs-apk-ctl launch qt        # Interfaz completa OBS Studio de PC (Qt 6.9.3: Modo Estudio, Filtros, SRT, NDI, WebRTC)
obs-apk-ctl launch flutter   # Interfaz móvil Flutter Studio
```

### 2. Cómo Funciona la Cámara Dual (2 Modos Incluidos)

#### Modo A — Nativo Directo (Sin ADB ni Termux)
1. Abre **`obsAndroidbykuromi04`** y concede permisos de **Cámara** y **Micrófono**.
2. La escena activa por defecto es **`DualCam Nativa (Simultánea)`**.
3. Si el HAL Camera2 de tu teléfono soporta sesiones concurrentes (`CameraManager.getConcurrentCameraIds()`), **ambas cámaras (trasera + frontal en recuadro dorado) se encenderán al instante con 0% de carga de CPU**.

> **Limitación verificada (TECNO KL6 / MediaTek MT6768):** el HAL Camera2 devuelve `getConcurrentCameraIds() = []` y el driver solo permite una cámara abierta por app de terceros. Ningún parche en la APK puede saltarse esto; la segunda cámara falla en `openCamera()` y el código vuelve a modo de una cámara. Comprueba tu equipo con `adb shell dumpsys media.camera | grep -i -A3 concurrent`. Si no lista combinaciones, usa el Modo B.

#### Modo B — Puente Hardware Termux (`dualcam-hw`) para HALs restringidos (ej. MediaTek / Transsion)
Muchos procesadores bloquean abrir cámara frontal y trasera a la vez desde una misma app estándar. Para superarlo sin perder fluidez:
1. Activa **Depuración Inalámbrica** en Android y verifica `adb devices` en Termux.
2. En Termux ejecuta:
   ```bash
   dualcam-hw start
   ```
   *¿Qué hace por dentro?* Crea una pantalla virtual oculta mediante `scrcpy`, activa el modo **Vídeo Dual** nativo de la cámara del fabricante (que sí tiene permiso de hardware para abrir ambos sensores), recorta ambas cámaras limpias y las codifica usando el chip hardware **`h264_mediacodec`** hacia `udp://127.0.0.1:5000` (Trasera) y `udp://127.0.0.1:5001` (Frontal).
3. En la APK cambia a la escena **`DualCam Hardware (Termux Bridge)`** — ¡las dos cámaras aparecerán al instante!
4. Para detener el puente cuando termines:
   ```bash
   dualcam-hw stop
   ```

### 3. Control Automático por WebSocket v5 (`obs-apk-ctl`)
1. En el modo Qt de la APK abre **Herramientas → Salidas y Red → Control Remoto Web (QR)...** y copia la URL o token.
2. En Termux regístralo una sola vez:
   ```bash
   obs-apk-ctl set-token "PEGA_AQUI_URL_O_TOKEN"
   ```
3. Comandos disponibles desde terminal o scripts:
   ```bash
   obs-apk-ctl status                                      # FPS, CPU, RAM, estado de grabación
   obs-apk-ctl scenes                                      # Ver lista de escenas
   obs-apk-ctl scene "DualCam Hardware (Termux Bridge)"    # Cambiar escena en vivo
   obs-apk-ctl record start                                # start | stop | toggle
   obs-apk-ctl stream toggle
   ```

### 4. Respaldo en Escritorio Linux Termux-X11 (`obs-virgl`)
Si necesitas capturar ventanas de programas Linux dentro de Termux-X11 / XFCE, incluye `termux-bridge/obs-virgl`, que levanta `virgl_test_server_android --angle-gl` (`GALLIUM_DRIVER=virpipe` sobre GPU Mali) + grabación `h264_mediacodec`.

---

## 📂 Estructura del Repositorio

- `android/` — Código fuente Android/JNI (`libobs` EGL/GLES 3.2, `MediaCodec`, `Camera2`, `LauncherActivity`, `ObsHost` con inyección DualCam).
- `android/compose-studio/` — Interfaz Compose Multiplatform con el tema **Noir Obsidiana & Champagne Gold** (`ObsTheme.kt`).
- `android/app/src/main/assets/kuromi_default_config/` — Perfil `Kuromi04_Pro` y colección `Sin_título.json` con escenas DualCam preconfiguradas.
- `flutter_ui/` — Interfaz Flutter Mobile Studio con paleta Noir & Champagne.
- `patches/` — Serie de 36 parches sobre `obsproject/obs-studio` para Android ARM64.
- `termux-bridge/` — Herramientas de acompañamiento para Termux:
  - `dualcam_hw.sh` (`dualcam-hw`)
  - `obs-apk-ctl`
  - `obs-virgl`

---

## 📜 Créditos y Licencia

- Basado en [OBS Studio](https://github.com/obsproject/obs-studio) y la adaptación experimental Android ARM64 de [`derlis189/Obs-Studio---Android-`](https://github.com/derlis189/Obs-Studio---Android-).
- Personalización Studio Noir, integración DualCam Hardware y puente Termux por **kuromi04**.
- Distribuido bajo licencia **GPL-2.0-or-later** (ver [`COPYING`](COPYING)).
