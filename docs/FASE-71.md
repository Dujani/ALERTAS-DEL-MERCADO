# Fase 71: ADMINISTRADOR UNIVERSAL DE REPOSITORIOS EXTERNOS DE IA

Orden de Dujani (2026-12-21): transformar Repositorios externos
de IA en administrador universal, exclusivamente en
Ajustes -> Administrador de IA Local -> Repositorios externos de
IA, conservando los once botones, sin otro administrador ni
duplicados, con diseño industrial, placas, relieve y colores.

## Auditoría previa

- Pantalla existente: `PanelIaLocal58` en `Fase58Ia.kt`, con
  catálogo Hugging Face GGUF (descarga reanudable, SHA-256,
  cancelación real desde la fase 70) y repositorios externos
  (detectar FreeLLMAPI/GitHub/OpenAI-compatible, clave cifrada
  individual AES-256-GCM + Keystore, /v1/models real, probar
  modelo, principal/respaldo, INICIAR real desde la fase 62).
- Botones existentes: VER/CERRAR, GUARDAR CLAVE,
  VERIFICAR / ACTUALIZAR MODELOS, PROBAR MODELO,
  ELIMINAR REPOSITORIO, INICIAR, PAUSAR, REANUDAR, DETENER.
  Faltaba GUARDAR: se agrega como undécimo botón.
- Sin runtimes locales en la APK: ningún binario llama.cpp,
  ExecuTorch, MLC LLM ni ONNX Runtime; el GGUF descargado se
  declaraba PRÓXIMAMENTE. Esta fase no finge lo contrario.
- FreeLLMAPI: servidor de su app en 127.0.0.1:3001, causa del
  ERROR verificada en la fase 69 (motor apagado).

## Arquitectura implementada

- `Fase71Core.kt`: `UniversalAIManager` (detector universal por
  URL, registro de adaptadores con capacidades reales, análisis
  remoto real GitHub/Hugging Face/Ollama/OpenAI-compatible,
  instalador interno de archivos de modelo en
  files/universal_ai/{runtimes,repositories,models,
  configurations,downloads,cache,logs,manifests} con
  reanudación Range, SHA-256, control de espacio, cancelación
  real y nombre seguro contra path traversal, compatibilidad
  ARM64/RAM/espacio sin asumir GPU/NPU, estados reales de la
  especificación, diagnóstico del dispositivo y controlador de
  runtime honesto) y `MarketAlertsAIProvider` (consulta modelos,
  principal/alternativo, inferencia real cancelable contra
  FreeLLMAPI/Ollama/OpenAI-compatible con tiempo medido y aviso
  de estimación; modelo local sin runtime devuelve
  PRÓXIMAMENTE con el motivo).
- Pantalla existente reutilizada: cabecera con diagnóstico real,
  adaptadores operativos en verde y PRÓXIMAMENTE en rojo con
  motivo, detección universal en cada tarjeta (proveedor,
  tecnología, tipo de recurso, runtime, licencia),
  VERIFICAR / ACTUALIZAR MODELOS ejecuta el análisis remoto real
  y guarda manifiesto, ELIMINAR REPOSITORIO borra registro y
  manifiesto sin borrar modelos instalados compartidos,
  INICIAR/PAUSAR/REANUDAR/DETENER pasan por el controlador
  universal y GUARDAR persiste repositorio, modelo elegido y
  configuración.

## Limitaciones honestas

- llama.cpp (GGUF), ExecuTorch (PTE), MLC LLM y ONNX Runtime
  quedan PRÓXIMAMENTE en rojo: falta integrar su runtime nativo
  Android ARM64 en la APK y probar inferencia real en el
  RedMagic. Los archivos de modelo sí se instalan dentro de la
  app; no se marcan ejecutables sin esa prueba.
- Un repositorio GitHub es código fuente: se analiza (lenguaje,
  licencia) y se declara el runtime que necesita; no se ejecutan
  scripts ni binarios remotos arbitrarios.
- PAUSAR/DETENER sobre un servidor externo detiene las
  solicitudes de esta app; no suspende el servidor ajeno, y así
  se declara en pantalla.
- Segundo plano: cerrar la pantalla no detiene nada (no hay
  proceso propio que detener); no se promete un motor local
  permanente que Android 16 no garantiza.

## Pruebas

`Fase71Test`: detector por tecnología (Hugging Face, Ollama,
OpenAI-compatible, GGUF, ONNX, PTE, FreeLLMAPI), GitHub como
código no ejecutable, URL inválida/desconocida sin clasificar
como motor, adaptadores con capacidades y motivos, nombre
seguro contra path traversal y estados de la especificación.
CI build/backend y comprobación de Dujani en su RedMagic
pendientes al entregar; sin declarar perfecto ni 1:1.

## Agregados 2026-12-21 (Peso, fuentes y radares)
- Peso mexicano: icono solo MXN sin $MXN (Fase49/50) y dinero
  en MXN sin signo $ (Fase56/57): "1,486.29 MXN".
- Descargar fuentes: 500 fuentes reales de Google Fonts
  (metadata oficial cacheado; sin red, cache o las 100 de la
  fase 67 declarado), dos columnas, cada nombre con su propia
  fuente (vista previa TTF real en cache, sin aplicarla). Al
  descargar una fuente la ventana no se cierra; solo retroceder
  con boton o gesto (dismissOnClickOutside=false, sin CERRAR).
- Radares (todos, PanelRadar51+Radar43 compartidos): puntos
  verdes/rojos rebotando aleatoriamente en bucle sin detenerse
  (onda triangular, velocidades por semilla) 30 % mas lento
  (factor 0.7). En lugar de T-02/T-07, icono oficial de cada
  mercado en placa industrial rotando aleatoriamente cada 10 s
  por todo el mercado con cotizacion real, con punto verde
  alcista o rojo bajista al lado segun variacion real.

## Agregados 2026-12-21 (Evidencias IA y Escenarios)
- Evidencias IA (025): grafico PRECIO Y EVIDENCIAS debajo del
  boton BTC/USD. Al presionar ese boton, lista de todos los
  mercados con diseno industrial, placas, relieve y colores
  (buscador y mercados en columnas de 4, mismo patron del
  Simulador fase 69); al elegir, la IA analiza automaticamente
  el elegido (Local solo; Online/Nube con confirmacion de
  destino y coste antes de enviar) y se muestra toda la
  informacion: sesgo, puntuacion, confianza, resumen, riesgos,
  invalidacion, modo/proveedor/modelo y texto remoto si lo hay.
- Escenarios (026): grafico PROYECCIÓN DE PRECIO debajo del
  boton BTC/USD y el mismo selector de mercados con analisis
  automatico e informacion completa del elegido.
