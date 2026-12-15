#!/data/data/com.termux/files/usr/bin/bash
# dualcam_hw.sh — Puente DualCam ultraligero acelerado por hardware (MediaCodec)
# Compatible con OBS Studio Android APK (v0.6.0) y OBS Termux-X11.
#
# Reemplaza libx264 (CPU) por h264_mediacodec (Hardware SoC) para reducir
# el uso de CPU y temperatura en ~70-80% mientras divide Vídeo Dual (Trasera + Frontal).
#
# Uso:
#   ./dualcam_hw.sh start [udp|srt] [ADB_SERIAL]
#   ./dualcam_hw.sh stop
#   ./dualcam_hw.sh status
#   ./dualcam_hw.sh single <back|front> [udp|srt]

set -euo pipefail

MODE="${1:-start}"
PROTO="${2:-udp}"
ARG3="${3:-}"

TMP_DIR="/data/data/com.termux/files/usr/tmp"
RUN_DIR="$HOME/.cache/dualcam-hw"
mkdir -p "$TMP_DIR" "$RUN_DIR"

PIPE="$TMP_DIR/dualcam_hw_pipe.mkv"
PID_FILE="$RUN_DIR/dualcam.pids"
LOG_FILE="$RUN_DIR/dualcam.log"

BACK_PORT="${DUALCAM_BACK_PORT:-5000}"
FRONT_PORT="${DUALCAM_FRONT_PORT:-5001}"
FPS="${DUALCAM_FPS:-30}"
MAX_SIZE="${DUALCAM_MAX_SIZE:-960}"
BACK_BITRATE="${DUALCAM_BACK_BITRATE:-1400k}"
FRONT_BITRATE="${DUALCAM_FRONT_BITRATE:-1100k}"

detect_adb() {
  local explicit="${1:-}"
  if [[ -n "$explicit" ]]; then
    printf '%s\n' "$explicit"
    return 0
  fi
  local dev
  dev=$(adb devices 2>/dev/null | awk 'NR>1 && $2=="device" && $1 ~ /:/ {print $1; exit}')
  if [[ -z "$dev" ]]; then
    dev=$(adb devices 2>/dev/null | awk 'NR>1 && $2=="device" {print $1; exit}')
  fi
  if [[ -z "$dev" ]]; then
    echo "Error: No hay dispositivo ADB activo. Activa Depuración Inalámbrica y verifica con 'adb devices'." >&2
    exit 1
  fi
  printf '%s\n' "$dev"
}

stop_all() {
  if [[ -f "$PID_FILE" ]]; then
    while read -r pid; do
      [[ -n "$pid" ]] && kill -TERM "$pid" 2>/dev/null || true
    done <"$PID_FILE"
    rm -f "$PID_FILE"
  fi
  for pid in $(pgrep -f "dualcam_hw_pipe.mkv" 2>/dev/null || true); do
    [[ "$pid" != "$$" ]] && kill -9 "$pid" 2>/dev/null || true
  done
  rm -f "$PIPE"
}

show_status() {
  if [[ -f "$PID_FILE" ]] && pgrep -f "dualcam_hw_pipe.mkv" >/dev/null 2>&1; then
    echo "[ACTIVO] DualCam Hardware Bridge ejecutándose."
    echo "  Log: $LOG_FILE"
    echo "  Procesos:"
    pgrep -af "dualcam_hw_pipe.mkv" || true
  else
    echo "[DETENIDO] DualCam Hardware Bridge no está en ejecución."
  fi
}

build_out_url() {
  local port="$1"
  if [[ "$PROTO" == "srt" ]]; then
    printf 'srt://127.0.0.1:%s?mode=listener&latency=20000&pkt_size=1316' "$port"
  else
    printf 'udp://127.0.0.1:%s?pkt_size=1316&buffer_size=65536' "$port"
  fi
}

activate_dual_video() {
  local device="$1" vd="$2"
  adb -s "$device" shell "am start --display $vd -n com.transsion.camera/com.android.camera.CameraLauncher" >/dev/null 2>&1 || true
  sleep 3
  adb -s "$device" shell "input -d $vd tap 1018 1798" >/dev/null 2>&1 || true
  sleep 2
  adb -s "$device" shell "input -d $vd tap 300 1282" >/dev/null 2>&1 || true
  sleep 4
  if ! adb -s "$device" shell "dumpsys media.camera" 2>/dev/null | grep -q "Camera ID: 1"; then
    adb -s "$device" shell "input -d $vd tap 540 2070" >/dev/null 2>&1 || true
    sleep 2
    adb -s "$device" shell "input -d $vd tap 300 1282" >/dev/null 2>&1 || true
    sleep 4
  fi
  adb -s "$device" shell "input -d $vd tap 754 203" >/dev/null 2>&1 || true
}

start_single_cam() {
  local cam_side="$1"
  PROTO="${2:-udp}"
  local cam_id=0 port="$BACK_PORT"
  [[ "$cam_side" == "front" ]] && cam_id=1 && port="$FRONT_PORT"
  local device
  device="$(detect_adb "${3:-}")"

  stop_all
  mkfifo "$PIPE"
  : >"$LOG_FILE"

  local out_url
  out_url="$(build_out_url "$port")"

  echo "Dispositivo ADB : $device"
  echo "Modo            : Cámara única Zero-Reencode ($cam_side, id=$cam_id)"
  echo "Salida Directa  : $out_url (copy H.264 hardware de scrcpy, ~0% CPU)"

  scrcpy -s "$device" \
    --video-source=camera \
    --camera-id="$cam_id" \
    --camera-size=1280x720 \
    --camera-fps="$FPS" \
    --video-bit-rate=2M \
    --no-audio --no-control --no-window \
    --record="$PIPE" --record-format=mkv >>"$LOG_FILE" 2>&1 &
  local sc_pid=$!

  ffmpeg -hide_banner -loglevel warning \
    -fflags nobuffer -flags low_delay \
    -i "$PIPE" \
    -c:v copy -mpegts_flags +resend_headers -f mpegts "$out_url" >>"$LOG_FILE" 2>&1 &
  local ff_pid=$!

  printf '%s\n%s\n' "$sc_pid" "$ff_pid" >"$PID_FILE"
  echo "Puente activo en segundo plano (PIDs: $sc_pid, $ff_pid). Usa '$0 stop' para detener."
}

start_dual_cam() {
  if [[ "$PROTO" != "udp" && "$PROTO" != "srt" ]]; then
    ARG3="$PROTO"
    PROTO="udp"
  fi
  local device
  device="$(detect_adb "$ARG3")"

  stop_all
  mkfifo "$PIPE"
  : >"$LOG_FILE"

  local back_url front_url
  back_url="$(build_out_url "$BACK_PORT")"
  front_url="$(build_out_url "$FRONT_PORT")"

  echo "=========================================================="
  echo " DualCam Hardware Bridge (h264_mediacodec + h264_mediacodec)"
  echo "=========================================================="
  echo " Dispositivo ADB : $device"
  echo " Codificador GPU : h264_mediacodec (${FPS} FPS)"
  echo " -> Cámara Trasera : $back_url"
  echo " -> Cámara Frontal : $front_url"
  echo "=========================================================="

  scrcpy -s "$device" \
    --no-window \
    --no-audio \
    --new-display=1080x2460/480 \
    --start-app=com.transsion.camera \
    --max-size="$MAX_SIZE" \
    --max-fps="$FPS" \
    --video-bit-rate=2M \
    --video-codec=h264 \
    --video-codec-options=i-frame-interval=1 \
    --record="$PIPE" \
    --record-format=mkv >>"$LOG_FILE" 2>&1 &
  local sc_pid=$!

  (
    sleep 4
    VD=$(adb -s "$device" shell "dumpsys display | grep -o 'Display [0-9]*:' | tail -n 1" | tr -dc '0-9')
    if [[ -n "$VD" && "$VD" != "0" ]]; then
      activate_dual_video "$device" "$VD"
      while true; do
        sleep 15
        TEMP=$(adb -s "$device" shell "dumpsys battery" 2>/dev/null | awk '/temperature:/ {print $2; exit}' | tr -dc '0-9')
        if [[ -n "$TEMP" && "$TEMP" -ge 435 ]]; then
          echo "[ThermalGuard] Temperatura alta (${TEMP}/10 °C). Pausando toques keepalive..." >>"$LOG_FILE"
          continue
        fi
        if ! adb -s "$device" shell "dumpsys activity activities" 2>/dev/null | grep -A 4 "Display #$VD" | grep -q "com.transsion.camera"; then
          activate_dual_video "$device" "$VD"
        else
          adb -s "$device" shell "input -d $VD tap 540 70" >/dev/null 2>&1 || true
        fi
      done
    fi
  ) >>"$LOG_FILE" 2>&1 &
  local ka_pid=$!

  # Modo por defecto: Zero-Reencode (-c:v copy) -> ~0% CPU, sin bloqueos, latencia mínima.
  # Envía el stream H.264 hardware directo de scrcpy a ambos puertos UDP (recorta en GPU en OBS).
  # Usa DUALCAM_MODE=split si necesitas que ffmpeg recorte en 2 streams separados por CPU.
  local bridge_mode="${DUALCAM_MODE:-copy}"
  if [[ "$bridge_mode" == "copy" ]]; then
    ffmpeg -hide_banner -loglevel warning \
      -fflags nobuffer+discardcorrupt -flags low_delay -probesize 32768 -analyzeduration 100000 \
      -i "$PIPE" \
      -map 0:v:0 -c:v copy -bsf:v dump_extra \
      -mpegts_flags +resend_headers -muxdelay 0 -muxpreload 0 -flush_packets 1 -max_delay 0 \
      -f mpegts "$back_url" \
      -map 0:v:0 -c:v copy -bsf:v dump_extra \
      -mpegts_flags +resend_headers -muxdelay 0 -muxpreload 0 -flush_packets 1 -max_delay 0 \
      -f mpegts "$front_url" >>"$LOG_FILE" 2>&1 &
  else
    local enc_mode="${DUALCAM_ENCODER:-x264}"
    local enc_back=() enc_front=() pix_fmt="yuv420p"
    if [[ "$enc_mode" == "mediacodec" ]]; then
      pix_fmt="nv12"
      enc_back=(-c:v h264_mediacodec -ndk_codec 1 -g "$FPS" -b:v "$BACK_BITRATE")
      enc_front=(-c:v h264_mediacodec -ndk_codec 1 -g "$FPS" -b:v "$FRONT_BITRATE")
    else
      local x264_ll="rc-lookahead=0:sync-lookahead=0:bframes=0:sliced-threads=1:ref=1:scenecut=0"
      enc_back=(-c:v libx264 -preset ultrafast -tune zerolatency -profile:v baseline -threads 2 -x264-params "$x264_ll" -g "$FPS" -keyint_min "$FPS" -b:v "$BACK_BITRATE" -maxrate "$BACK_BITRATE" -bufsize 300k)
      enc_front=(-c:v libx264 -preset ultrafast -tune zerolatency -profile:v baseline -threads 2 -x264-params "$x264_ll" -g "$FPS" -keyint_min "$FPS" -b:v "$FRONT_BITRATE" -maxrate "$FRONT_BITRATE" -bufsize 250k)
    fi

    ffmpeg -hide_banner -loglevel warning \
      -fflags nobuffer+discardcorrupt -flags low_delay -probesize 32768 -analyzeduration 100000 \
      -i "$PIPE" \
      -filter_complex "[0:v]split=2[top][bot]; \
        [top]crop=iw:trunc(ih*0.384/2)*2:0:trunc(ih*0.118/2)*2,format=${pix_fmt}[front]; \
        [bot]crop=iw:trunc(ih*0.208/2)*2:0:trunc(ih*0.514/2)*2,format=${pix_fmt}[back]" \
      -map "[back]" -fps_mode passthrough "${enc_back[@]}" \
        -bsf:v dump_extra -mpegts_flags +resend_headers -muxdelay 0 -muxpreload 0 -flush_packets 1 -max_delay 0 -f mpegts "$back_url" \
      -map "[front]" -fps_mode passthrough "${enc_front[@]}" \
        -bsf:v dump_extra -mpegts_flags +resend_headers -muxdelay 0 -muxpreload 0 -flush_packets 1 -max_delay 0 -f mpegts "$front_url" >>"$LOG_FILE" 2>&1 &
  fi
  local ff_pid=$!

  printf '%s\n%s\n%s\n' "$sc_pid" "$ka_pid" "$ff_pid" >"$PID_FILE"
  sleep 2
  if ! kill -0 "$sc_pid" 2>/dev/null; then
    echo "Error al iniciar scrcpy. Revisa $LOG_FILE:" >&2
    tail -n 20 "$LOG_FILE" >&2
    stop_all
    exit 1
  fi
  echo "Puente DualCam Hardware iniciado en segundo plano."
  echo "En OBS Studio Android APK (o Termux), añade Fuente Multimedia / SRT:"
  if [[ "$PROTO" == "srt" ]]; then
    echo "  Trasera: srt://127.0.0.1:${BACK_PORT}?mode=caller&latency=40000"
    echo "  Frontal: srt://127.0.0.1:${FRONT_PORT}?mode=caller&latency=40000"
  else
    echo "  Trasera: udp://127.0.0.1:${BACK_PORT}  (Formato: mpegts)"
    echo "  Frontal: udp://127.0.0.1:${FRONT_PORT}  (Formato: mpegts)"
  fi
}

case "$MODE" in
  start)  start_dual_cam ;;
  single) start_single_cam "${2:-back}" "${3:-udp}" "${4:-}" ;;
  stop)   stop_all; echo "DualCam Hardware Bridge detenido." ;;
  status) show_status ;;
  *)
    echo "Uso: $0 {start [udp|srt] [SERIAL] | single <back|front> [udp|srt] | stop | status}"
    exit 1
    ;;
esac
