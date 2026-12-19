#!/bin/bash
# Fase 19: scroll automatizado en el emulador efímero de GitHub
# Actions (nunca el teléfono ni emulator-5554 local). Recorre cada
# pantalla/subsección alcanzable por extra, captura por tramo de
# desplazamiento hasta que la imagen deja de cambiar (final real) o
# hasta el límite de tramos, y deja índice con el motivo de parada.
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
# Todas las secciones del enum + subsecciones por extra.
PANTALLAS="INICIO RADAR NOTICIAS ALERTAS OPORTUNIDADES RIESGOS INTERMERCADO IA MERCADOS FLUJOS CALENDARIO SIMULADOR HISTORIAL EVALUACION INFORMES FUENTES VIGILANCIA CONSOLIDACION AJUSTES BALLENAS TODO_MERCADO SECCIONES"
MAX_TRAMOS=14
for s in $PANTALLAS; do
  adb shell am start -W -n com.dujani.cryptoalert/.MainActivity \
    --es seccion "$s" --ez ejemplo true > /dev/null 2>&1
  sleep 4
  if ! adb shell dumpsys window windows 2>/dev/null | grep -q "mCurrentFocus.*com.dujani.cryptoalert"; then
    adb shell am start -n com.dujani.cryptoalert/.MainActivity \
      --es seccion "$s" --ez ejemplo true > /dev/null 2>&1
    sleep 5
  fi
  anterior=""
  motivo="limite $MAX_TRAMOS tramos"
  tramos=0
  for i in $(seq 0 $MAX_TRAMOS); do
    archivo=$(printf "capturas-scroll/%s-%02d.png" "$s" "$i")
    for intento in 1 2 3; do
      if timeout 30 adb exec-out screencap -p > "$archivo" \
         && [ -s "$archivo" ] && head -c 8 "$archivo" | grep -q PNG; then
        break
      fi
      sleep 2
    done
    if [ ! -s "$archivo" ]; then motivo="captura fallida tramo $i"; break; fi
    huella=$(md5sum "$archivo" | cut -d' ' -f1)
    if [ "$huella" = "$anterior" ]; then
      # Sin cambio tras desplazar: final de la pantalla alcanzado.
      rm -f "$archivo"
      motivo="final alcanzado (imagen sin cambio)"
      break
    fi
    anterior="$huella"
    tramos=$((i + 1))
    # Desplazar ~70% de la altura útil (sin tocar navegación inferior).
    adb shell input swipe 540 1750 540 650 350
    sleep 1
  done
  echo "$s tramos=$tramos motivo=$motivo" | tee -a "$INDICE"
done
adb logcat -d > capturas-scroll/logcat.txt || true
ls capturas-scroll | wc -l
cat "$INDICE"
