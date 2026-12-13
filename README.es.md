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
  <a href="README.md">🇺🇸 English</a> &nbsp;|&nbsp; <strong>🇪🇸 Español</strong>
</p>

<p align="center">
  <a href="https://github.com/kuromi04/obsAndroidbykuromi04/releases/latest/download/obsAndroidbykuromi04.apk">
    <img src="https://img.shields.io/badge/⬇%20DESCARGAR%20APK-v1.0.0%20(ARM64)-D4AF37?style=for-the-badge&logo=android&logoColor=0D0C0E" alt="Descargar APK" />
  </a>
  <a href="https://github.com/kuromi04/obsAndroidbykuromi04/releases">
    <img src="https://img.shields.io/badge/Releases-GitHub-161418?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Releases" />
  </a>
  <img src="https://img.shields.io/badge/Engine-OBS%20Studio%20(libobs)-0D0C0E?style=for-the-badge&logo=obsstudio&logoColor=white" alt="OBS Studio" />
  <img src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue?style=for-the-badge" alt="GPL-2.0" />
</p>

**`obsAndroidbykuromi04`** es una edición personalizada, optimizada y reestilizada de **OBS Studio Nativo para Android ARM64** (`libobs` + `EGL/GLES 3.2` + `MediaCodec Hardware Zero-Copy`), integrada con un ecosistema ultraligero para **Termux** y **Modo Cámara Dual Simultánea**.

---

## 📥 Descarga e Instalación de la APK

### Descarga directa
- 👉 **[Descargar `obsAndroidbykuromi04.apk` (Última versión ARM64)](https://github.com/kuromi04/obsAndroidbykuromi04/releases/latest/download/obsAndroidbykuromi04.apk)**
- 📦 Ver todas las versiones en **[GitHub Releases](https://github.com/kuromi04/obsAndroidbykuromi04/releases)**

### Requisitos mínimos
| Requisito | Detalle |
| --- | --- |
| **Arquitectura** | Android **ARM64 (`arm64-v8a`)** |
| **Versión de Android** | Android 10 o superior (Android 11+ recomendado para Camera2 Concurrent) |
| **GPU** | OpenGL ES 3.2 + EGL (Mali / Adreno / PowerVR) |
| **Espacio libre** | ~500 MB recomendados (APK + caché de escenas/grabaciones) |

### Pasos de instalación
1. Descarga **`obsAndroidbykuromi04.apk`** desde el botón superior.
2. En Android, habilita **"Instalar apps desconocidas"** para tu navegador o gestor de archivos.
3. Instala la APK y ábrela.
4. Concede los permisos solicitados:
   - **Cámara** (obligatorio para captura de video)
   - **Micrófono** (obligatorio para audio)
   - **Almacenamiento / Multimedia** (para guardar grabaciones y cargar recursos)
5. Al abrirla por primera vez, se cargará automáticamente la colección **`Kuromi04 DualCam Studio`** y el perfil **`Kuromi04_Pro`** (`1280x720 @ 30 FPS`, codificador hardware `android_mediacodec_h264`).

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
   - **`DualCam Nativa (Simultánea)`:** `Cámara Trasera (GPU)` a pantalla completa + `Cámara Frontal (GPU)` en Picture-in-Picture con marco *Champagne Gold* usando `Camera2 Concurrent Sessions` (`AHardwareBuffer` → `EGLImage`).
   - **`DualCam Hardware (Termux Bridge)`:** Escena lista en `udp://127.0.0.1:5000` y `udp://127.0.0.1:5001` (`hw_decode: true`) para dispositivos cuyo chip/HAL bloquea la apertura simultánea estándar, alimentada por `dualcam-hw` con codificación `h264_mediacodec`.
   - **`Cámara Trasera (Principal)`** y **`Cámara Frontal (Selfie)`** individuales.
3. **Lanzamiento Directo por CLI / Termux Desbloqueado:**
   - `LauncherActivity` acepta `--es ui_mode <compose|qt|flutter>` y tanto `QtObsActivity` como `FlutterStudioActivity` y `ComposeStudioActivity` están exportadas limpiamente para abrir cualquier motor desde Termux sin `SecurityException`.

---

## 🎛️ Guía Completa de Funcionamiento y Usabilidad

### 1. Las 3 Interfaces de la APK
La APK incluye el motor completo `libobs` C/C++ compilado para ARM64 con **3 interfaces intercambiables** que comparten exactamente las mismas escenas, fuentes y perfiles:

| Modo | Comando CLI | Cuándo usarlo |
| --- | --- | --- |
| **Compose Studio** *(Recomendado)* | `obs-apk-ctl launch compose` | Uso diario en móvil: ligero, rápido, 0 MB extra de Flutter/Qt, controles táctiles directos sobre `libobs`. |
| **Qt 6.9.3 Desktop** | `obs-apk-ctl launch qt` | Interfaz completa de OBS Studio de PC: Modo Estudio, filtros avanzados, SRT, NDI, WebRTC, configuración de WebSocket y QR remoto. |
| **Flutter Mobile Studio** | `obs-apk-ctl launch flutter` | Interfaz móvil alternativa estilizada con paleta Noir & Champagne. |

---

### 2. Grabación y Transmisión en Vivo (Streaming)
- **Perfil predeterminado (`Kuromi04_Pro`):** `1280x720 @ 30 FPS`, codificador hardware **`android_mediacodec_h264`** (zero-copy GPU → MediaCodec, mínimo consumo de CPU y batería).
- **Para grabar:** Pulsa **Iniciar grabación** desde Compose, Qt, Flutter o ejecuta `obs-apk-ctl record start` en Termux.
- **Para transmitir (YouTube / Twitch / Kick / RTMP / SRT):**
  1. Abre el modo **Qt** (`obs-apk-ctl launch qt`).
  2. Ve a **Ajustes → Emisión**, selecciona tu servicio o servidor RTMP/SRT y pega tu clave de transmisión.
  3. Inicia la transmisión desde cualquiera de las 3 interfaces o con `obs-apk-ctl stream start`.

---

### 3. Cómo Funciona la Cámara Dual (2 Modos Incluidos)

#### Modo A — Nativo Directo (`DualCam Nativa (Simultánea)`)
1. Abre **`obsAndroidbykuromi04`** y concede permisos de **Cámara** y **Micrófono**.
2. Selecciona la escena **`DualCam Nativa (Simultánea)`** (activa por defecto).
3. Si el HAL Camera2 de tu teléfono soporta sesiones concurrentes (`CameraManager.getConcurrentCameraIds()`), **ambas cámaras (trasera + frontal en recuadro dorado) se encenderán al instante con 0% de carga de CPU**.

> **¿Por qué puede no funcionar el Modo Dual Nativo en algunos teléfonos? (ej. TECNO KL6 / MediaTek MT6768):**
> - Aunque `CameraGroup.java` incluye un *bypass* (`bypassEmptyConcurrentTable`) que intenta abrir ambas cámaras simultáneamente incluso si `getConcurrentCameraIds()` devuelve vacío, muchos chips **MediaTek / Transsion** bloquean a nivel de driver/HAL Camera2 que una app de terceros abra 2 sensores a la vez.
> - Cuando el HAL rechaza `openCamera()` para la segunda cámara, la app detecta el fallo, activa `forceSingle = true` y hace *fallback* automático a una sola cámara para evitar cierres forzados.
> - **Cómo comprobar si tu teléfono soporta DualCam Nativo:**
>   ```bash
>   adb shell dumpsys media.camera | grep -i -A3 concurrent
>   ```
>   Si aparece vacío (`[]`), tu HAL bloquea el modo nativo y debes usar el **Modo B (Termux Bridge)** de abajo.

#### Modo B — Puente Hardware Termux (`DualCam Hardware (Termux Bridge)`)
Diseñado específicamente para superar la restricción del HAL en chips MediaTek/Transsion manteniendo fluidez por hardware. El código fuente del puente está incluido en [`termux-bridge/`](termux-bridge/).

**Instalación rápida en Termux (1 comando):**
```bash
curl -fsSL https://raw.githubusercontent.com/kuromi04/obsAndroidbykuromi04/main/termux-bridge/install.sh | bash
```
*(Instala automáticamente `android-tools`, `scrcpy`, `ffmpeg`, `python` y deja listos los comandos globales `dualcam-hw`, `obs-apk-ctl` y `obs-virgl` en `$PREFIX/bin`.)*

**Uso del puente:**
1. Activa **Depuración Inalámbrica** en Android y verifica `adb devices` en Termux.
2. En Termux ejecuta:
   ```bash
   dualcam-hw start
   ```
   *¿Qué hace por dentro?* Crea una pantalla virtual oculta mediante `scrcpy`, activa el modo **Vídeo Dual** nativo de la cámara del fabricante (que sí tiene privilegio de sistema para abrir ambos sensores), recorta ambas cámaras limpias y las codifica usando el chip hardware **`h264_mediacodec`** hacia:
   - `udp://127.0.0.1:5000` (Cámara Trasera)
   - `udp://127.0.0.1:5001` (Cámara Frontal)
3. En la APK cambia a la escena **`DualCam Hardware (Termux Bridge)`** — ¡las dos cámaras aparecerán al instante!
4. Para detener el puente cuando termines:
   ```bash
   dualcam-hw stop
   ```

---

### 4. Control Remoto por WebSocket v5 (`obs-apk-ctl`) y Panel Web (`:4455`)
1. En el modo **Qt** de la APK abre **Herramientas → Salidas y Red → Control Remoto Web (QR)...** y copia la URL o token.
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
   obs-apk-ctl stream toggle                               # Iniciar / detener transmisión
   ```
4. También puedes abrir el **Panel Web Remote** desde cualquier navegador en la misma red Wi-Fi apuntando a `http://<IP_DEL_TELEFONO>:4455`.

---

### 5. Respaldo en Escritorio Linux Termux-X11 (`obs-virgl`)
Si necesitas capturar ventanas de programas Linux dentro de Termux-X11 / XFCE, incluye `termux-bridge/obs-virgl`, que levanta `virgl_test_server_android --angle-gl` (`GALLIUM_DRIVER=virpipe` sobre GPU Mali) + grabación `h264_mediacodec`.

---

## 🛠️ Solución de Problemas Frecuentes (FAQ)

- **Solo se ve una cámara en `DualCam Nativa (Simultánea)`:** Es la limitación del HAL Camera2 de tu dispositivo (confirmada en MediaTek MT6768 / TECNO KL6). Usa el **Modo B (`dualcam-hw start`)** + escena **`DualCam Hardware (Termux Bridge)`**.
- **Pantalla negra en la cámara:** Verifica en Ajustes de Android que la app tenga permiso de **Cámara** y que ninguna otra app esté usando el sensor.
- **`obs-apk-ctl` no conecta:** Asegúrate de tener la APK abierta y haber configurado el token con `obs-apk-ctl set-token`.
- **La escena DualCam Bridge no recibe video:** Verifica que `adb devices` muestre tu dispositivo autorizado y ejecuta `dualcam-hw start` en Termux.

---

## 📂 Estructura del Repositorio

- `android/` — Código fuente Android/JNI (`libobs` EGL/GLES 3.2, `MediaCodec`, `Camera2`, `CameraGroup.java`, `LauncherActivity`, `ObsHost` con inyección DualCam).
- `android/compose-studio/` — Interfaz Compose Multiplatform con el tema **Noir Obsidiana & Champagne Gold** (`ObsTheme.kt`).
- `android/app/src/main/assets/kuromi_default_config/` — Perfil `Kuromi04_Pro` y colección `Sin_título.json` con escenas DualCam preconfiguradas.
- `docs/assets/` — Banner del repositorio y logo oficial OBS `by kuromi04`.
- `flutter_ui/` — Interfaz Flutter Mobile Studio con paleta Noir & Champagne.
- `patches/` — Serie de 36 parches sobre `obsproject/obs-studio` para Android ARM64.
- `termux-bridge/` — Herramientas de acompañamiento para Termux (`dualcam_hw.sh`, `obs-apk-ctl`, `obs-virgl`).

---

## 📜 Créditos y Licencia

- Basado en [OBS Studio](https://github.com/obsproject/obs-studio) y la adaptación experimental Android ARM64 de [`derlis189/Obs-Studio---Android-`](https://github.com/derlis189/Obs-Studio---Android-).
- Personalización Studio Noir, icono OBS original `by kuromi04`, integración DualCam Hardware y puente Termux por **kuromi04**.
- Distribuido bajo licencia **GPL-2.0-or-later** (ver [`COPYING`](COPYING)).
