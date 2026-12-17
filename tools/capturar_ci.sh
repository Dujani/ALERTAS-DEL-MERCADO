#!/bin/bash
# Capturas en el emulador efimero de GitHub Actions. Nunca el telefono.
set -e
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell wm size 1080x2400
adb shell wm density 420
adb shell settings put system font_scale 1.0
mkdir -p capturas
for s in INICIO ALERTAS NOTICIAS INTERMERCADO RIESGOS IA VIGILANCIA OPORTUNIDADES EVALUACION CONSOLIDACION; do
  adb shell am force-stop com.dujani.cryptoalert
  adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion "$s" --ez ejemplo true
  sleep 6
  adb exec-out screencap -p > "capturas/$s.png"
  echo "capturada $s"
done
adb shell am force-stop com.dujani.cryptoalert
adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion CONSOLIDACION --es pestana Diseno --ez ejemplo true
sleep 6
adb exec-out screencap -p > capturas/ESTADOS.png
ls -l capturas
