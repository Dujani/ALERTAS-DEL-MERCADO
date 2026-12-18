#!/bin/bash
# Capturas en el emulador efimero de GitHub Actions. Nunca el telefono.
# Uso: capturar_ci.sh PANTALLA... (ESTADOS = consolidacion/diseno)
set -e
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell wm size 1080x2400
adb shell wm density 420
adb shell settings put system font_scale 1.0
adb shell settings put secure immersive_mode_confirmations confirmed
mkdir -p capturas
adb shell am start -W -n com.dujani.cryptoalert/.MainActivity --es seccion INICIO --ez ejemplo true
sleep 8
for s in "$@"; do
  if [ "$s" = "ESTADOS" ]; then
    adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion CONSOLIDACION --es pestana Diseno --ez ejemplo true
  else
    adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion "$s" --ez ejemplo true
  fi
  sleep 4
  adb exec-out screencap -p > "capturas/$s.png"
  echo "capturada $s"
done
ls -l capturas
