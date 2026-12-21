# Fase 70: ENVIAR Y COPIAR SEÑALES dentro de AUTO TRADING

Orden de Dujani (2026-12-21): nuevo apartado independiente
«Enviar y copiar señales» dentro de Auto Trading, al mismo
nivel que Panel general, Estrategias IA, Ejecución automática
y Administrador de riesgo, con diseño industrial, placas,
relieve y colores, mismo diseño de la aplicación.

## Auditoría inicial

- Auto Trading era una sola pantalla (049,
  `PantallaAutoTrading52`) con control, kill switch, mercado y
  señal IA, exchanges, operaciones Paper, posiciones, órdenes,
  estrategias, capital/riesgo/apalancamiento, estadísticas y
  registro. No existían apartados separados navegables.
- Motor de ejecución existente: `Motor52.ejecutarPaper` con
  idempotencia por clientOrderId, comisiones/deslizamiento
  estimados y posiciones Paper con precios reales.
- Administrador de riesgo existente: `Motor52.motivosRiesgo`
  (kill switch, pausa, saldo/margen, riesgo por operación,
  simultáneas, exposición, pérdida diaria, perdedoras
  seguidas, liquidez, capacidades del exchange).
- IA central existente: `Motor52.senal` sobre serie real
  (medias, momentum, volatilidad), sin serie suficiente no
  genera señal.
- Exchanges existentes: Binance, Bitget, Bybit y Bitso con
  capacidades declaradas; credenciales solo al backend por
  HTTPS, nunca en el APK, sin permiso de retiro.
- Dinero real bloqueado: `Motor52.EJECUCION_REAL_PERMITIDA =
  false` y backend que rechaza órdenes reales. Esta fase no
  lo cambia: copiar una señal solo puede crear Paper.
- Persistencia de Auto Trading: JSON local
  (`Fase52Store`); secretos cifrados AES-256-GCM + Keystore
  con llave individual (`BovedaProveedores`).

## Arquitectura implementada

- Menú de apartados de Auto Trading (9): Panel general,
  Estrategias IA, Ejecución automática, **Enviar y copiar
  señales**, Administrador de riesgo, Conexiones de
  exchanges, Estadísticas y rendimiento, Historial de
  operaciones y Configuración. Los apartados existentes
  viven en el panel general; el nuevo es pantalla propia
  independiente, sin mezclarse con Ejecución automática ni
  con Administrador de riesgo.
- Ocho subapartados con navegación y persistencia propias:
  Panel de señales, Enviar señales, Copiar señales, Señales
  recibidas, Proveedores de señales, Rendimiento de señales,
  Historial de señales y Configuración de señales.
- `Fase70Core.kt`: modelos, validación determinista,
  normalización de señales externas (texto y JSON),
  evaluación IA honesta, copia subordinada a riesgo,
  emergencia, estadísticas, distribución y persistencia.
- `Fase70Ui.kt`: las ocho pantallas con Placa43/Chip43 y el
  resto de primitivas industriales existentes.
- Flujo de copia: recepción/generación → normalización →
  validación → análisis IA → administrador de riesgo →
  confirmación opcional → ejecución Paper del motor
  existente → seguimiento → historial y estadísticas.
  No hay segundo motor de ejecución ni administrador de IA
  duplicado. La IA no anula controles deterministas.

## Funciones

- Generación IA con el motor central sobre mercados con
  cotización y serie reales; sin oportunidad válida no
  inventa. Creación manual completa: mercado, exchange,
  activo, par, LONG/SHORT, entrada o rango, Stop Loss,
  TP1/TP2/TP3, temporalidad, apalancamiento sugerido,
  riesgo, descripción/justificación, id único y vencimiento.
  No se publica ni se copia nada incompleto o inválido
  (dirección de stop/TP, orden TP2/TP3, capacidades del
  exchange, spot sin SHORT, vencimiento).
- Distribución real por destino: Telegram Bot API (token
  cifrado + chat id), webhook HTTPS (secreto cifrado en
  cabecera) y API propia (backend `/api/v1/trading/signals`).
  Sin destino o secreto configurado devuelve el motivo
  exacto; nunca simula conexión ni envío. Límite de
  frecuencia por destino y resultado de entrega registrado.
  Publicar, actualizar (republicar), cancelar localmente y
  consultar entrega; la cancelación en canales externos no
  se finge.
- Copia: orígenes internos y externos con adaptador de
  importación (texto/JSON). Proveedor externo desactivado o
  sin copia automática autorizada no copia solo; límites por
  proveedor (capital, apalancamiento, riesgo, simultáneas,
  mercados) recortan el tamaño y nunca superan los tuyos.
  Señal vencida durante la aprobación no se ejecuta.
  Duplicadas detectadas por huella; idempotencia por id.
- Bandeja con filtros (todas, internas, externas,
  pendientes, aprobadas, rechazadas, copiadas, vencidas,
  duplicadas) y acciones: analizar IA, aprobar, rechazar,
  copiar, publicar, cancelar, desactivar proveedor, cerrar
  Paper registrando resultado.
- Proveedores: agregar, activar/desactivar, eliminar,
  autorizar/revocar copia automática y límites individuales.
  Rendimiento solo verificable de tu historial; nadie se
  asume confiable por nombre o rentabilidad declarada.
- Rendimiento separado: Paper (neto, acierto, medias,
  drawdown, comisiones, deslizamiento, por proveedor,
  mercado y temporalidad), real N/D bloqueado y estimado
  (backtesting) declarado como estimación. Sin resultados
  cerrados: N/D, sin inventar.
- Historial con trazabilidad completa y orden asociada.
- Ocho modos de funcionamiento cambiables sin reiniciar.
- Botón de emergencia: pausa recepción, detiene copias y
  ejecución y cancela pendientes de señales; no cierra
  posiciones. Cerrar posiciones es acción separada,
  explícita y confirmada.
- Configuración: orígenes, generación/distribución/
  recepción/copia automáticas, confirmación manual,
  exchange y mercados de destino, capital, tamaño,
  apalancamiento máximo, riesgo, pérdida diaria máxima,
  simultáneas y notificaciones, persistida.

## Backend

Endpoints de señales en el backend existente (ver
`backend/app/trading.py` y sus tests): registro validado e
idempotente, proveedores, destinos e historial, con dinero
real bloqueado igual que el resto de trading.

## Limitaciones externas honestas

- Recepción entrante automática (Telegram/webhook) exige tu
  backend desplegado como receptor verificado: sin él queda
  PRÓXIMAMENTE en rojo y solo entra importación manual
  validada. No se extraen sesiones ni cookies de Telegram.
- Telegram/webhook/API solo envían si tú configuras destino
  y secreto reales; sin eso no hay envío que fingir.
- Dinero real sigue bloqueado hasta backend desplegado,
  claves validadas sin retiro, autorización por
  exchange/modalidad y pruebas críticas. Esta fase no usa
  dinero real ni para pruebas.
- Resultados Paper cerrados por Stop/Take automáticos sin
  cierre manual quedan sin resultado registrado (N/D), no
  se reconstruyen inventados.

## Pruebas

`Fase70Test`: estructura de apartados/subapartados/modos,
validación LONG/SHORT/exchange, duplicada y vencida,
normalización texto/JSON externa, IA sin serie no inventa,
copia Paper por riesgo con idempotencia, proveedor no
autorizado, rechazo del administrador de riesgo, emergencia
sin cerrar posiciones, estadísticas sin inventar,
distribución con aviso y persistencia sin secretos.
CI build/backend y comprobación de Dujani en su RedMagic
pendientes al entregar; sin declarar perfecto ni 1:1.

## Agregados de Dujani en la misma fase

- **Descarga Hugging Face lenta y CANCELAR que no cancelaba**
  (Administrador de IA Local). Causas: la búsqueda pedía
  `full=true` (ficha entera de cada modelo); el progreso
  recomponía todo el panel en cada bloque de 256 KB; el
  SHA-256 releía el archivo completo de gigas al terminar; y
  CANCELAR solo cancelaba la corrutina mientras la lectura de
  red bloqueante seguía descargando hasta el final.
  Corrección: búsqueda con `expand[]` de solo los campos
  usados, progreso solo al cambiar el porcentaje, buffer de
  1 MB con salida amortiguada, SHA-256 en el flujo cuando
  empieza de cero y cancelación real con bandera +
  desconexión de la conexión (`ControlDescarga58`),
  conservando el parcial para reanudar.
- **Repetidos fuera de Señales, sin eliminar funciones:**
  SECCIONES (043) sale del submenú de Señales porque ya está
  en el centro de la barra inferior; MARCA Y BOTONES EXTRA
  (048) sale de Señales y pasa al apartado Ajustes, donde se
  sigue abriendo. Catálogo completo de 57 funciones intacto.
