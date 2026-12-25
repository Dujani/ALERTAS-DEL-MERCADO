#!/bin/bash
# Fase 23: capturas en UN solo arranque de emulador CI (antes: 12
# arranques secuenciales con timeout de 7 min; screencap fallaba,
# dejaba PNG vacio y se daba por capturado -> capturas invalidas
# RIESGOS/IA/VIGILANCIA/OPORTUNIDADES/EVALUACION/CONSOLIDACION).
# Ahora: timeouts en todo adb, foco verificado, PNG validado
# (cabecera + tamano), reintentos con relanzamiento y salida != 0
# si alguna pantalla no se captura valida. Nunca el telefono.
set -u
APK="${APK:-app/build/outputs/apk/debug/app-debug.apk}"
[ -f "$APK" ] || APK="app-debug.apk"
QEMU=$(timeout 15 adb shell getprop ro.kernel.qemu | tr -d '\r')
MODELO=$(timeout 15 adb shell getprop ro.product.model | tr -d '\r')
HUELLA=$(timeout 15 adb shell getprop ro.build.fingerprint | tr -d '\r')
echo "adb qemu=$QEMU modelo=$MODELO huella=$HUELLA apk=$APK"
if [ "$QEMU" != "1" ]; then echo "ABORTADO: destino ADB sin probar qemu"; exit 1; fi
timeout 180 adb install -r "$APK" || exit 1
timeout 15 adb shell wm size 720x1600
timeout 15 adb shell wm density 280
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
mkdir -p capturas
timeout 15 adb logcat -c || true
lanzar() {
  local seccion="$1" pestana="${2:-}"
  if [ -n "$pestana" ]; then
    timeout 20 adb shell am start -W -n com.dujani.fenxi/.MainActivity \
      --es seccion "$seccion" --es pestana "$pestana" --ez ejemplo true >/dev/null 2>&1
  else
    timeout 20 adb shell am start -W -n com.dujani.fenxi/.MainActivity \
      --es seccion "$seccion" --ez ejemplo true >/dev/null 2>&1
  fi
}
foco_app() {
  for _ in 1 2 3; do
    if timeout 10 adb shell pidof com.dujani.fenxi >/dev/null 2>&1; then
      return 0
    fi
    sleep 2
  done
  return 1
}
png_valido() {
  [ -s "$1" ] && [ "$(stat -c%s "$1")" -gt 20000 ] && head -c 8 "$1" | grep -q PNG
}
fallos=""
for s in "$@"; do
  seccion="$s"; pestana=""
  # Fase 29: ESTADOS es el estado general de Consolidacion (su
  # referencia), no la vista previa de diseno.
  if [ "$s" = "ESTADOS" ]; then seccion="CONSOLIDACION"; pestana="Consolidación"; fi
  ok=0
  for intento in 1 2 3; do
    lanzar "$seccion" "$pestana"
    sleep 5
    if ! foco_app; then echo "foco fuera de la app en $s (intento $intento)"; timeout 20 adb shell logcat -d -t 800 > "capturas/logcat-$s.txt"; echo "pidof: $(timeout 10 adb shell pidof com.dujani.fenxi || echo ninguno)" || true; timeout 15 adb shell am force-stop com.dujani.fenxi || true; sleep 3; continue; fi
    # Fase 29: el dialogo ANR de Pixel Launcher tapo RIESGOS en
    # la fase 28 (PSNR 7,25); se detiene el launcher del emulador
    # antes de capturar, la app sigue en primer plano.
    timeout 15 adb shell am force-stop com.google.android.apps.nexuslauncher >/dev/null 2>&1 || true
    sleep 1
    if timeout 25 adb exec-out screencap -p > "capturas/$s.png.tmp" && png_valido "capturas/$s.png.tmp"; then
      mv "capturas/$s.png.tmp" "capturas/$s.png"; ok=1; break
    fi
    echo "screencap invalido en $s (intento $intento)"
    timeout 15 adb wait-for-device || { adb kill-server; sleep 2; adb start-server; timeout 30 adb wait-for-device || true; }
    sleep 3
  done
  rm -f "capturas/$s.png.tmp"
  if [ "$ok" = 1 ]; then echo "capturada $s $(stat -c%s "capturas/$s.png") bytes";
  else echo "FALLO captura $s"; fallos="$fallos $s"; fi
done
timeout 30 adb shell logcat -d -t 2000 > capturas/logcat.txt || true
ls -l capturas
if [ -n "$fallos" ]; then echo "Capturas invalidas:$fallos"; exit 1; fi
