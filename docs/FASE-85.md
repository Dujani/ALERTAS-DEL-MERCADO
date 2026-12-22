# Fase 85 — Botones gris mate, cabecera neón y fallos emulador CI

## Botones
Todos los botones principales (Boton43/BotonAmbar42, Chip43 y
BotonSeccion52) usan ahora el mismo color y relieve que la placa
«Sin alertas disparadas» (Placa43/SinDato43): degradado
metalOscuro/superficieElevada/fondoSecundario, TexturaMetal44 al
50 %, FondoShaderOmega y MarcoMetal44. Fuera la banda blanca
brillante (alpha .38) y la textura al 80 % que hacían ver el botón
«Ver radar» negro brillante.

## Cabecera
FĒNXĪ fuera del icono con degradado neón dorado/blanco y resplandor
ámbar, mismos colores del diseño de dentro del icono, no blanco
plano. Espacio del 20 % (5 dp con renglones ajustados) entre
FĒNXĪ, SEÑALES INTELIGENTES y ACTUALIZANDO….

## Registros CI fase 84: por qué falló el scroll
No fue el scroll de la app: murió el emulador qemu de CI.
- scroll BALLENAS (job 157778159451, run 51094482352):
  `ERROR | bad color buffer handle 210`, captura inválida en los
  3 intentos y `adb: device 'emulator-5554' not found`.
- scroll TODO_MERCADO: captura inválida tramo 3 tras relanzar.
- visual 013-024: `device 'emulator-5554' not found` repetido.
- En el run siguiente (51099422627) BALLENAS y TODO_MERCADO
  pasaron y fallaron otros (visual 025-036, scroll INTERMERCADO)
  con la misma firma: fallo intermitente del emulador, no de una
  pantalla concreta.
Corrección: `-gpu swiftshader` en vez de `swiftshader_indirect`
(la ruta del color buffer que murió), max-parallel 10 → 6 y
reintentos de captura 3 → 5 con reinicio de adb si el dispositivo
desaparece, en visual y scroll.

Versión 1.1.70-fase85, versionCode 87; paquete nuevo com.dujani.fenxi, NO actualiza encima de com.dujani.cryptoalert.
Sin declarar perfecto: comprobación en RedMagic pendiente, su
captura manda.

## Nombre y paquete
Nombre en el teléfono y en todos los lugares visibles: FĒNXĪ
(etiqueta del manifiesto, cabecera, Acerca de, Seguridad,
notificaciones, informes y compartir; fuera Crypto Alert AI y
ALERTAS DEL MERCADO como nombre de la app). Paquete nuevo
`com.dujani.fenxi` (applicationId, namespace, código, pruebas y
scripts CI). Avisado: NO actualiza encima de la instalada
`com.dujani.cryptoalert`; es una app nueva, se instala aparte y
empieza sin los datos/ajustes de la vieja. Firebase: el
google-services.json lleva el paquete nuevo, pero el proyecto
Firebase tiene registrada la app vieja; para push real hay que
registrar `com.dujani.fenxi` en la consola Firebase y sustituir
el json. Sin eso, push sigue sin emisor como antes.

## MLC LLM
Apartado MLC LLM junto a llama.cpp/ONNX/ExecuTorch con diseño
industrial, placas, relieve y colores del mismo diseño de la
app. Catálogo: Phi-3.5 mini, Qwen3 0.6B/1.7B, Gemma 2 2B,
Llama 3.2 3B y Mistral 7B, descarga real 0-100 por modelo desde
los repos MLC oficiales de mlc-ai en Hugging Face (Qwen3 sin
build MLC oficial: PRÓXIMAMENTE) y eliminar sin residuos.
Verificado 2026-12-22: MLC no publica AAR Android; binary-mlc-llm-libs
solo trae la APK demo y el runtime/librería de cada modelo se
compila por modelo y chip con TVM/NDK/Rust/OpenCL. Sin esa
librería compilada en la APK la inferencia MLC queda
PRÓXIMAMENTE honesto en pantalla y al probar, sin fingir
respuesta; Análisis IA local sigue con llama.cpp/GGUF.
