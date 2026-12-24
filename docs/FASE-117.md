# Fase 117 — Ballenas con lo público sin clave

Capturas de Dujani: en Ballenas, Entradas/Salidas/Flujo Neto
decían «sin proveedor» y Últimos Movimientos PRÓXIMAMENTE,
aunque en Proveedores Blockchain.com y Blockstream dicen
«API PUBLICA SIN CLAVE».

## Verificado en vivo sin clave (2026-12-24)

- Blockstream Esplora `GET https://blockstream.info/api/mempool/recent`
  → HTTP 200, transacciones BTC recientes con valor en satoshis.
- Blockchain.com `GET https://blockchain.info/unconfirmed-transactions?format=json`
  → HTTP 200, transacciones BTC sin confirmar con entradas/salidas.

## Qué se implementó

1. `ballenas/BallenasPublicas117.kt`: parsers de ambas fuentes
   (movimiento grande real, monto, hora, destino no
   identificado declarado) y `resumenFlujo117` honesto:
   entradas = compras grandes + hacia exchange conocido,
   salidas = ventas grandes + desde exchange conocido,
   neto = entradas − salidas, y lo sin etiquetar sumado
   aparte sin fingir entrada ni salida.
2. `Red.ballenas` consulta ambas fuentes en paralelo con las
   ya existentes (Kraken, mempool.space, Blockscout, Horizon,
   Hedera, XRPL, SEC); misma transacción BTC entre fuentes se
   deduplica por hash (`btc-tx-<hash>`).
3. Pantalla Ballenas (P013) ya no es marcador fijo: carga
   movimientos reales al abrir, muestra entradas/salidas/flujo
   neto recientes, total sin etiquetar declarado y últimos
   movimientos con monto, fuente y hora. Etiquetado completo
   de ballenas/exchanges queda PRÓXIMAMENTE solo donde falta
   la clave API del proveedor.
4. Proveedores que requieren clave siguen enlistados en
   Proveedores (P014), no se quita ninguno; sin clave no se
   consultan ni se inventan datos.
5. Alertas de movimiento grande: el motor existente
   (`MotorBallenas`, enfriamiento 1 h) ahora también recibe
   los movimientos de Blockchain.com y Blockstream, con monto
   y fuente, sin afirmar compra/venta si no hay etiquetado.

Versión 1.2.2-fase117, versionCode 119. Sin release y sin
instalar, por orden vigente de Dujani: APK solo en el chat.

## Añadido Invítame una cariñosa

Solo contornos industriales del tema con interior negro,
letras dentro de cada contorno (monto rápido, monto libre,
moneda y conversión), iconos oficiales de la moneda en
selector y centro del QR, peso oficial con icono MXN sin $
y PayPal oficial con doble P solapada azul oscuro/claro
dentro de su contorno industrial. Sin quitar funciones:
monto, moneda, conversión, QR, dirección y PayPal siguen.

## Añadidos noticias y tamaños Inicio

Noticias traducidas al idioma elegido: al cambiar el
idioma se limpian y se vuelven a traducir las visibles y
el calendario al momento. Análisis regulatorio en el
resumen extenso solo con datos del expediente; en noticia
regulatoria el activo enlazado por el feed no inventa
mercado si no aparece en titular/resumen.

Tamaños principal/descripción en Inicio: Señal Destacada
y Entrada/Objetivo/Stop etiquetados principal, sus
números descripción, cada barra manda solo en su etiqueta.

SegWit, Kava EVM y Lightning retiradas de todas las
criptomonedas en donaciones: no aparecen en el catálogo
Binance ni en el buscador; KAVA por su red nativa sigue.
