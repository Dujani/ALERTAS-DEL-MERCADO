#!/bin/bash
# Fase 19 v2: scroll emulador CI por lista de pantallas (argumento).
# Captura por tramo hasta imagen sin cambio o 7 tramos; si una
# captura falla, espera dispositivo, relanza y reintenta una vez.
set -u
adb install -r app/build/outputs/apk/debug/app-debug.apk || exit 1
adb shell wm size 1080x2400
adb shell wm density 420
adb shell settings put system font_scale 1.0
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell settings put global hide_error_dialogs 1
adb shell pm disable com.google.android.apps.nexuslauncher || true
mkdir -p capturas-scroll
INDICE=capturas-scroll/indice-scroll.txt
: > "$INDICE"
MAX_TRAMOS=7
capturar() {
  for intento in 1 2; do
    if timeout 20 adb exec-out screencap -p > "$1" \
       && [ -s "$1" ] && head -c 8 "$1" | grep -q PNG; then
      return 0
    fi
    timeout 20 adb wait-for-device || true
    adb shell am start -n com.dujani.cryptoalert/.MainActivity \
      --es seccion "$2" --ez ejemplo true > /dev/null 2>&1
    sleep 4
  done
  return 1
}
for s in "$@"; do
  adb shell am start -W -n com.dujani.cryptoalert/.MainActivity \
    --es seccion "$s" --ez ejemplo true > /dev/null 2>&1
  sleep 3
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
    adb shell input swipe 300 1600 300 900 500
    sleep 1
    if ! adb shell dumpsys window windows 2>/dev/null | grep -q "mCurrentFocus.*com.dujani.cryptoalert"; then
      echo "$s SALIO_A_LAUNCHER tras tramo $i (posible cierre)" >> "$INDICE"
      adb shell am start -n com.dujani.cryptoalert/.MainActivity \
        --es seccion "$s" --ez ejemplo true > /dev/null 2>&1
      sleep 4
      anterior=""
    fi
  done
  echo "$s tramos=$tramos motivo=$motivo" | tee -a "$INDICE"
done
adb logcat -d > capturas-scroll/logcat.txt || true
cat "$INDICE"
