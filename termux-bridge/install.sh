#!/data/data/com.termux/files/usr/bin/bash
# install.sh — Instalador automático del Termux Bridge para obsAndroidbykuromi04
# Instala dependencias (android-tools, scrcpy, ffmpeg, python) y los comandos:
#   - dualcam-hw   (Puente DualCam Hardware via scrcpy + h264_mediacodec)
#   - obs-apk-ctl  (Control remoto CLI WebSocket v5 + lanzador de interfaces)
#   - obs-virgl    (Respaldo OBS en Termux-X11 con GPU VirGL)

set -euo pipefail

PREFIX_BIN="${PREFIX:-/data/data/com.termux/files/usr}/bin"
REPO_RAW="https://raw.githubusercontent.com/kuromi04/obsAndroidbykuromi04/main/termux-bridge"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" 2>/dev/null && pwd || true)"

echo "============================================================"
echo "  obsAndroidbykuromi04 · Instalador de Termux Bridge"
echo "============================================================"

echo "[1/3] Instalando paquetes necesarios en Termux..."
pkg update -y >/dev/null 2>&1 || true
pkg install -y android-tools ffmpeg python scrcpy curl

echo "[2/3] Instalando comandos en ${PREFIX_BIN}..."
install_tool() {
  local src_name="$1"
  local dst_name="$2"
  if [ -n "${SCRIPT_DIR}" ] && [ -f "${SCRIPT_DIR}/${src_name}" ]; then
    cp "${SCRIPT_DIR}/${src_name}" "${PREFIX_BIN}/${dst_name}"
  else
    curl -fsSL "${REPO_RAW}/${src_name}" -o "${PREFIX_BIN}/${dst_name}"
  fi
  chmod +x "${PREFIX_BIN}/${dst_name}"
  echo "  ✓ ${dst_name} instalado"
}

install_tool "dualcam_hw.sh" "dualcam-hw"
install_tool "obs-apk-ctl" "obs-apk-ctl"
install_tool "obs-virgl" "obs-virgl"

echo "[3/3] Verificando instalación..."
command -v dualcam-hw obs-apk-ctl obs-virgl

echo ""
echo "¡Instalación completa!"
echo "  • Para iniciar Cámara Dual Hardware:  dualcam-hw start"
echo "  • Para detener Cámara Dual Hardware:  dualcam-hw stop"
echo "  • Para lanzar la APK (Compose/Qt):    obs-apk-ctl launch compose"
echo "  • Para ver estado de OBS:             obs-apk-ctl status"
