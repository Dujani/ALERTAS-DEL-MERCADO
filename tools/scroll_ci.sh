#!/bin/bash
# Fase 19 v2: scroll emulador CI por lista de pantallas (argumento).
# Captura por tramo hasta imagen sin cambio o 7 tramos; si una
# captura falla, espera dispositivo, relanza y reintenta una vez.
set -u
QEMU=$(timeout 15 adb shell getprop ro.kernel.qemu | tr -d '\r')
MODELO=$(timeout 15 adb shell getprop ro.product.model | tr -d '\r')
HUELLA=$(timeout 15 adb shell getprop ro.build.fingerprint | tr -d '\r')
echo "adb qemu=$QEMU modelo=$MODELO huella=$HUELLA"
if [ "$QEMU" != "1" ]; then echo "ABORTADO: destino ADB sin probar qemu"; exit 1; fi
timeout 120 adb install -r app/build/outputs/apk/debug/app-debug.apk || exit 1
timeout 15 adb shell wm size 720x1600
timeout 15 adb shell wm density 280
timeout 15 adb shell settings put system font_scale 1.0
timeout 15 adb shell settings put secure immersive_mode_confirmations confirmed
timeout 15 adb shell settings put global hide_error_dialogs 1
timeout 15 adb shell settings put global anr_show_background 0
timeout 15 adb shell pm disable com.google.android.apps.nexuslauncher || true
timeout 15 adb shell am force-stop com.google.android.apps.nexuslauncher || true
mkdir -p capturas-scroll
# ADB Visual Inspection (skill2): solo emulador efímero de CI.
# Nunca emulator-5554 ni el RedMagic de Dujani.
adb devices > capturas-scroll/adb-dispositivos.txt || true
timeout 15 adb shell getprop ro.kernel.qemu >> capturas-scroll/adb-dispositivos.txt || true
INDICE=capturas-scroll/indice-scroll.txt
: > "$INDICE"
MAX_TRAMOS=4
capturar() {
  for intento in 1 2; do
    if timeout 20 adb exec-out screencap -p > "$1" \
       && [ -s "$1" ] && head -c 8 "$1" | grep -q PNG; then
      return 0
    fi
    timeout 20 adb wait-for-device || true
    timeout 15 adb shell am start -n com.dujani.cryptoalert/.MainActivity \
      --es seccion "$2" --ez ejemplo true > /dev/null 2>&1
    sleep 4
  done
  return 1
}
for s in "$@"; do
  timeout 15 adb shell am start -S -W -n com.dujani.cryptoalert/.MainActivity \
    --es seccion "$s" --ez ejemplo true > /dev/null 2>&1
  sleep 5
  timeout 15 adb shell am force-stop com.google.android.apps.nexuslauncher || true
  timeout 20 adb shell uiautomator dump /sdcard/jerarquia.xml > /dev/null 2>&1 || true
  timeout 20 adb exec-out cat /sdcard/jerarquia.xml > "capturas-scroll/$s-jerarquia.xml" 2>/dev/null || true
  anterior=""; motivo="limite $MAX_TRAMOS tramos (animaciones impiden huella estable)"; tramos=0
  for i in $(seq 0 $MAX_TRAMOS); do
    archivo=$(printf "capturas-scroll/%s-%02d.png" "$s" "$i")
    if ! capturar "$archivo" "$s"; then
      motivo="captura fallida tramo $i tras relanzar"; rm -f "$archivo"; break
    fi
    huella=$(md5sum "$archivo" | cut -d' ' -f1)
    if [ "$huella" = "$anterior" ]; then
      rm -f "$archivo"; motivo="final alcanzado (imagen sin cambio)"; break
    fi
    anterior="$huella"; tramos=$((i + 1))
    timeout 15 adb shell input swipe 360 1250 360 450 350
    sleep 1
  done
  echo "$s tramos=$tramos motivo=$motivo" | tee -a "$INDICE"
done
adb logcat -d > capturas-scroll/logcat.txt || true
cat "$INDICE"
