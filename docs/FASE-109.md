# Fase 109 — Direcciones de Dujani dentro de la aplicación

© 2026 Dujani. Todos los derechos reservados.

- Lista de direcciones pasada por Dujani el 2026-12-23 para
  recibir donaciones desde cualquier exchange, ya dentro de
  cada actualización sin pegarlas manualmente en cada
  teléfono. Identificadas por su formato, sin inventar
  ninguna: BTC (empieza en 1), EVM 0x (Ethereum ERC20, BNB
  Smart Chain BEP20 y demás redes EVM de Binance comparten
  esta dirección), Tron T (TRX y TRC20), Solana, TON (UQ),
  Axelar (axelar1), Stellar G (XLM), XRP (r), Cardano
  (addr1), Hedera (0.0.x) y eCash (tex1).
- En Binance una misma dirección sirve para todas las
  monedas de una red (USDT TRC20 y TRX comparten la Tron;
  tokens ERC20/BEP20 comparten la 0x), por eso se resuelve
  por familia de red en `direccionDentro` de
  `ajustes/Carinosa104.kt`; en redes nativas solo para su
  moneda. Si en el teléfono hubiera otra dirección guardada
  para esa red, manda la guardada. Red sin dirección pasada
  (p. ej. DOGE, LTC): sin inventar, Binance Pay o
  PRÓXIMAMENTE rojo como antes.
- Memo faltante declarado, sin inventar: XRP, XLM, HBAR y
  TON exigen etiqueta/memo en Binance y Dujani aún no lo
  pasó; sin memo el QR de esas redes va PRÓXIMAMENTE en
  rojo «FALTA TU MEMO … DE BINANCE», porque enviar sin memo
  puede no acreditarse a su cuenta. La dirección sí se
  muestra y se puede copiar.
- Son direcciones públicas de depósito: no dan acceso a su
  cuenta de Binance.
- Donaciones en el idioma elegido en la aplicación,
  completo: todo el texto visible del panel pasa por el
  diccionario ML Kit de Idioma57 y los textos del panel
  entraron a `textosUi()` para traducirse al elegir idioma;
  en español queda tal cual su imagen.
- Direcciones, memos y QR de PayPal/Binance Pay cifrados
  y ofuscados dentro de la aplicación (XOR + Base64, nunca
  en claro en el código) con verificación de integridad
  SHA-256 al descifrar; APK release ofuscada con R8 y
  firmada, y el panel verifica la firma CN=Dujani antes de
  mostrar destinos: copia alterada o firmada por otro no
  muestra direcciones ni QR, declara «FIRMA NO VERIFICADA».
- Aviso COPIA ALTERADA DETECTADA como la imagen de Dujani
  `1000517011_175_hhbu.webp`: placa industrial, zorro del
  icono, DETECTADA en rojo, fecha/hora/firma distinta/
  versión/país/idioma reales del teléfono, apartado
  Donaciones modificado, acceso denegado, donaciones
  impedidas, banner de archivo alterado, ENTENDIDO y VER
  DETALLE con aviso para Dujani y huella de la firma
  encontrada frente a la original; protección de integridad
  activa con ID de detección. Sin firma verificada no se
  muestran direcciones ni QR.
- Versión 1.1.94-fase109, versionCode 111, APK solo en el
  chat, sin release y sin instalar, como ordenó Dujani.
