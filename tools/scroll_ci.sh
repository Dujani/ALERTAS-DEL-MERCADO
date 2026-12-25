#!/bin/bash
# Fase 23: scroll CI sin uiautomator dump (se colgaba y agotaba el
# timeout de 12/18 min), animaciones a 0, timeouts en todo adb,
# foco verificado antes de capturar y PNG validado. El APK viene
# del job build (artefacto), no se recompila en cada matriz.
set -u
APK="${APK:-app/build/outputs/apk/debug/app-debug.apk}"
[ -f "$APK" ] || APK="app-debug.apk"
QEMU=$(timeout 15 adb shell getprop ro.kernel.qemu | tr -d '\r')
MODELO=$(timeout 15 adb shell getprop ro.product.model | tr -d '\r')
HUELLA=$(timeout 15 adb shell getprop ro.build.fingerprint | tr -d '\r')
echo "adb qemu=$QEMU modelo=$MODELO huella=$HUELLA apk=$APK"
if [ "$QEMU" != "1" ]; then echo "ABORTADO: destino ADB sin probar qemu"; exit 1; fi
timeout 180 adb install -r "$APK" || exit 1
timeout 15 adb shell wm size 540x1200
timeout 15 adb shell wm density 210
timeout 15 adb shell settings put system font_scale 1.0
timeout 15 adb shell settings put global window_animation_scale 0
timeout 15 adb shell settings put global transition_animation_scale 0
timeout 15 adb shell settings put global animator_duration_scale 0
timeout 15 adb shell settings put secure immersive_mode_confirmations confirmed
timeout 15 adb shell settings put global hide_error_dialogs 1
timeout 15 adb shell settings put global anr_show_background 0
# Fase 151: causas medidas de los fallos visual/scroll
# (artefactos de captura de ~1,5 KB sin PNG y scroll de
# ~0,5 KB: screencap colgado agotaba 60 s x 5 intentos
# por pantalla y el paso moria a los 15 min). Pantalla
# despierta, sin bloqueo y captura por exec-out con
# timeout corto: mismo PNG validado, sin bajar exigencia.
timeout 15 adb shell settings put global stay_on_while_plugged_in 3
timeout 15 adb shell wm dismiss-keyguard || true
timeout 15 adb shell input keyevent 224 || true
mkdir -p capturas-scroll
timeout 15 adb devices > capturas-scroll/adb-dispositivos.txt || true
INDICE=capturas-scroll/indice-scroll.txt
: > "$INDICE"
MAX_TRAMOS=4
png_valido() { [ -s "$1" ] && [ "$(stat -c%s "$1")" -gt 15000 ] && head -c 8 "$1" | grep -q PNG; }
foco_app() {
  for _ in 1 2 3; do
    if timeout 10 adb shell pidof com.dujani.fenxi >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  return 1
}
lanzar() { timeout 20 adb shell am start -S -W -n com.dujani.fenxi/.MainActivity --es seccion "$1" --ez ejemplo true >/dev/null 2>&1; }
capturar() {
  for intento in 1 2 3; do
    if foco_app && timeout 60 adb shell screencap -p /sdcard/cap.png && timeout 60 adb pull /sdcard/cap.png "$1.tmp" >/dev/null && png_valido "$1.tmp"; then
      mv "$1.tmp" "$1"; return 0
    fi
    echo "captura invalida $1 intento $intento; relanzando $2"
    timeout 15 adb wait-for-device || { adb kill-server; sleep 2; adb start-server; timeout 30 adb wait-for-device || true; }
    lanzar "$2"; sleep 5
  done
  rm -f "$1.tmp"; return 1
}
fallos=""
for s in "$@"; do
  lanzar "$s"; sleep 5
  anterior=""; motivo="limite $MAX_TRAMOS tramos"; tramos=0
  for i in $(seq 0 $MAX_TRAMOS); do
    archivo=$(printf "capturas-scroll/%s-%02d.png" "$s" "$i")
    if ! capturar "$archivo" "$s"; then
      motivo="captura fallida tramo $i tras relanzar"; fallos="$fallos $s"; break
    fi
    huella=$(md5sum "$archivo" | cut -d' ' -f1)
    if [ "$huella" = "$anterior" ]; then
      rm -f "$archivo"; motivo="final alcanzado (imagen sin cambio)"; break
    fi
    anterior="$huella"; tramos=$((i + 1))
    timeout 15 adb shell input swipe 270 950 270 340 300
    sleep 1
  done
  echo "$s tramos=$tramos motivo=$motivo" | tee -a "$INDICE"
done
timeout 30 adb shell logcat -d -t 2000 > capturas-scroll/logcat.txt || true
cat "$INDICE"
if [ -n "$fallos" ]; then echo "Scroll con fallos:$fallos"; exit 1; fi
