# FASE 52 — AUTO TRADING + HUELLA/PIN/COPIA

Orden de Dujani (2026-12-20): activar Auto Trading integral
(Binance, Bitget, Bybit, Bitso; Spot/Futuros/Margen; manual,
semiautomático y automático; Paper primero y dinero real
bloqueado hasta autorización expresa) y Huella/PIN/copia,
con el mismo diseño industrial de placas, relieve y colores.

## Android (pantalla 049 AUTO TRADING)

- Acceso desde Secciones y desde Seguridad (040). Panel con
  Placa43/Chip43/Boton43 del diseño industrial existente.
- Paper Trading real en el teléfono con precios ya cargados
  por la app: capital virtual, disponible, exposición, P/L
  realizado/abierto, comisiones, órdenes Market/Limit/
  Stop-Loss/Take-Profit/Stop-Limit/Trailing/OCO pendientes,
  ejecuciones parciales simuladas por liquidez, deslizamiento
  y comisión estimados, cierre total/parcial, SL/TP/trailing
  que se activan al llegar el precio real.
- Motor de riesgo independiente: capital, riesgo por
  operación, pérdida diaria, exposición, simultáneas,
  perdedoras seguidas, datos obsoletos, liquidez, Stop-Loss
  obligatorio con apalancamiento, perfiles
  Conservador/Moderado/Agresivo/Personalizado y Kill Switch
  con política Proteger/Cerrar/Manual. Idempotencia por
  clientOrderId: un reintento no duplica la orden.
- Apalancamiento: límite inicial del sistema 3x; el efectivo
  es el menor entre usuario, sistema, exchange e instrumento.
  Spot siempre 1x. Isolated/Cross seleccionable.
- Señal IA desde la serie real cargada: dirección, entrada,
  stop, objetivo, confianza informativa (no probabilidad de
  beneficio), evidencias a favor/en contra e invalidación.
  Semiautomático prepara y pide confirmación; automático solo
  Paper y el riesgo puede rechazar.
- Estrategias: tendencia, ruptura, reversión, momentum,
  scalping, swing, volatilidad, macro, flujos, ballenas e
  híbrida IA; crear, duplicar, activar (Paper), pausar,
  detener, eliminar y probar. Ninguna nace activa.
- Backtesting sobre la serie real cargada con comisiones,
  deslizamiento y funding: operaciones, win rate, profit
  factor, expectativa, neto, drawdown y R/B. No garantiza
  rendimiento futuro.
- Exchanges: capacidades declaradas por conector, mercado
  público real (Binance/Bybit/Bitget/Bitso) y credenciales
  que solo se envían al backend propio por HTTPS. Sin backend
  configurado se declara PRÓXIMAMENTE; no se finge conexión,
  balances ni ejecuciones.
- Dinero real: infraestructura y autorización se pueden
  registrar, pero la ejecución queda BLOQUEADA en app y
  backend hasta backend desplegado, claves validadas sin
  retiro, autorización por exchange/modalidad y pruebas
  críticas aprobadas.

## Seguridad (040)

- PIN 4-12 dígitos con PBKDF2-HMAC-SHA256 y sal; puerta de
  bloqueo al abrir y bloqueo automático al salir/1/5/15 min.
- Huella/credencial del teléfono con BiometricPrompt del
  sistema Android; disponibilidad real declarada.
- Copia de seguridad exportable cifrada AES-256-GCM con
  contraseña del usuario (ajustes, Paper y seguridad; nunca
  claves API en claro) e importación con la misma contraseña.

## Backend (`/api/v1/trading/*`)

Exchange Connector Framework con capacidades, credenciales
cifradas AES-256-GCM con `TRADING_MASTER_KEY` del servidor
(KMS externo: adaptador futuro declarado), validación y
balances de solo lectura firmados HMAC según cada exchange
(Binance, Bybit, Bitget con passphrase, Bitso), mercados
públicos, estrategias, señales, órdenes Paper con
idempotencia y motor de riesgo, posiciones, riesgo,
apalancamiento, paper, backtesting, estadísticas,
autorización, emergency-stop y auditoría sin secretos.
Orden real: 403 BLOQUEADO. Migración
`002_auto_trading.sql`. Pruebas backend sin red en
`backend/tests/test_trading.py`.

## Límites honestos

- Sin servidor Casa/Rentado desplegado no hay trading 24/7
  con la app cerrada ni push de eventos de trading; FCM ya
  está integrado en la app y el backend puede enviar cuando
  tenga credencial de servicio.
- WebSocket de exchanges en backend: PRÓXIMAMENTE declarado.
- CCXT no se añadió: conectores oficiales directos, sin
  dependencia innecesaria.
- Ninguna clave de Dujani se pidió ni se guardó en el APK,
  el repositorio o los logs.

Versión 1.1.37-fase52 vc54, rama `fase52-auto-trading`
desde fase51 `e6f02ff`. La captura de Dujani en su RedMagic
manda.

## Botones de Secciones = barra inferior

- Los 8 botones de apartados de Secciones (y Auto Trading /
  Seguridad, para no romper la uniformidad) usan
  `BotonSeccion52`: misma forma octogonal, mismo fondo
  degradado metalOscuro -> fondoSecundario, mismo contorno
  1.4 dp bordeMetalico, misma textura acero al 70 % y mismo
  marco mecanizado con hebillas/tornillos (relieve) que la
  barra inferior. Contorno y textura salen de una sola
  fuente (`DisenoBarraSecciones52`) compartida con la barra.
