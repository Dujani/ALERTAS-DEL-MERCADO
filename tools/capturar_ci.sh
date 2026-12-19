#!/bin/bash
# Capturas en el emulador efimero de GitHub Actions. Nunca el telefono.
# Uso: capturar_ci.sh PANTALLA... (ESTADOS = consolidacion/diseno)
set -e
# Fase 22: probar que el destino ADB es emulador qemu antes de
# instalar/capturar. Sin marcador qemu se aborta: podria ser un
# telefono fisico (nunca emulator-5554 ni el RedMagic).
QEMU=$(adb shell getprop ro.kernel.qemu | tr -d '\r')
MODELO=$(adb shell getprop ro.product.model | tr -d '\r')
HUELLA=$(adb shell getprop ro.build.fingerprint | tr -d '\r')
echo "adb qemu=$QEMU modelo=$MODELO huella=$HUELLA"
if [ "$QEMU" != "1" ]; then echo "ABORTADO: destino ADB sin probar qemu"; exit 1; fi
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell wm size 1080x2400
adb shell wm density 420
adb shell settings put system font_scale 1.0
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell settings put global hide_error_dialogs 1
adb shell pm disable com.google.android.apps.nexuslauncher || true
adb shell am force-stop com.google.android.apps.nexuslauncher || true
mkdir -p capturas
adb logcat -c || true
adb shell am start -W -n com.dujani.cryptoalert/.MainActivity --es seccion INICIO --ez ejemplo true
sleep 8
for s in "$@"; do
  if [ "$s" = "ESTADOS" ]; then
    adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion CONSOLIDACION --es pestana Diseno --ez ejemplo true
  else
    adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion "$s" --ez ejemplo true
  fi
  sleep 4
  # Fase 18: si el emulador quedo en el launcher, relanzar la app y
  # esperar; una captura del launcher no mide la pantalla.
  if ! adb shell dumpsys window windows 2>/dev/null | grep -q "mCurrentFocus.*com.dujani.cryptoalert"; then
    echo "foco fuera de la app en $s; relanzando"
    adb shell am start -n com.dujani.cryptoalert/.MainActivity --es seccion "$s" --ez ejemplo true || true
    sleep 6
  fi
  adb shell am force-stop com.google.android.apps.nexuslauncher || true
  for intento in 1 2 3 4 5; do
    if timeout 30 adb exec-out screencap -p > "capturas/$s.png" && [ -s "capturas/$s.png" ] && head -c 8 "capturas/$s.png" | grep -q PNG; then
      break
    fi
    echo "reintento captura $s ($intento)"; sleep 3
    timeout 10 adb wait-for-device || true
  done
  echo "capturada $s"
done
ls -l capturas

adb logcat -d > capturas/logcat.txt || true
