# Fase 142 — QR que detecta la cartera destino

Tres puntos que Dujani autorizó el 2026-12-24 tras
preguntar si al escanear el QR se puede detectar
automáticamente a qué cartera va, aunque no sea Binance.
Versión 1.4.6-fase142, vc143, desde la fase 141.

1. **Dos caminos claros de donación** — Binance Pay para
   «Escanea para pagar» de Binance y dirección en cadena
   para billetera externa o retiro de otro exchange,
   cada QR declarando dónde se escanea y dónde no
   (selector BINANCE PAY / EN CADENA de la fase 141,
   conservado y ahora con la cartera detectada encima).
2. **Formato estándar de cada red** — Dirección sola o
   URI estándar de la red con monto y etiqueta correctos,
   sin el `chain=` inventado, corrección de errores alta
   y sin icono tapando el centro (fase 141, conservado;
   la prueba de esta fase comprueba que no volvió).
3. **Detectar la cartera destino** — Al elegir moneda,
   red y camino, la placa industrial «CARTERA DESTINO
   DETECTADA AUTOMÁTICAMENTE» dice a qué cartera va:
   cuenta Binance Pay, o depósito en cadena de esa
   moneda por esa red, clasificado por el formato real
   de la dirección (EVM 0x, BTC 1/3/bc1, XRP r, XLM G,
   TRON T, TON UQ/EQ, ADA addr1, HBAR 0.0., AXL axelar1,
   XEC tex1, SOL base58) y contrastado con la red
   elegida. Si el formato no coincide con la red, se
   declara en rojo «NO COINCIDE» y se dice no enviar
   hasta revisarlo; si falta la dirección, se declara
   sin dirección y se indica usar Binance Pay. Cada
   placa declara el camino correcto de escaneo. Honesto:
   el escáner de Binance no se puede cambiar desde
   FĒNXĪ; lo que sí hace la app es detectar la cartera
   destino y decir en qué escáner va cada QR.

Dónde: `ajustes/Carinosa104.kt`
(`detectarCartera142`, `familiaDireccion142`,
`familiaEsperada142` y la placa en el panel), prueba
`Fase142Test`. Sin repetir en este documento valores de
direcciones, etiquetas ni enlaces de donación.
