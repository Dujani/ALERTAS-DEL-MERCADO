# Fase 141 — QR de Binance e Invítame una cariñosa corregidos

Once puntos del informe de revisión que Dujani autorizó
corregir el 2026-12-24, tras fallar el escaneo del QR en
la billetera de Binance. Versión 1.4.5-fase141, vc142.

1. **Causa principal, escáner equivocado** — La pantalla
   «Escanea para pagar» de Binance solo acepta Binance
   Pay, Sobre Rojo o billetera Web3, y el QR mostrado era
   de dirección XRP en cadena. Ahora el apartado separa
   los dos caminos con selector industrial BINANCE PAY /
   EN CADENA, Binance Pay primero, y cada QR declara en
   qué escáner va y en cuál no.
2. **Binance Pay escondido** — El enlace de Binance Pay ya
   dentro de la app ahora tiene su propio camino visible;
   ya no queda tapado cuando la moneda tiene dirección.
3. **Formato del QR inventado** — Fuera el parámetro
   `chain=` y el `memo=` genérico. Formato estándar por
   red: BTC/LTC/DOGE BIP-21, XRP con `dt=` (destination
   tag), XLM SEP-7 con `memo_type=MEMO_TEXT`, SOL Solana
   Pay, TON `ton://transfer` con nanotons y comentario,
   moneda nativa EVM EIP-681 con chainId y valor en wei.
   Donde no hay estándar seguro (tokens ERC20/BEP20/
   TRC20 sin contrato conocido, HBAR, ADA, AXL, XEC y
   demás) el QR lleva solo la dirección, que es lo que
   espera el escaneo de retiro de Binance, y la pantalla
   declara que la cantidad y la etiqueta se teclean.
4. **Icono al centro y corrección baja** — Sin icono
   tapando el centro del QR; corrección de errores ALTA
   (ErrorCorrectionLevel.H), margen de silencio y UTF-8,
   para que se lea también desde una captura guardada.
5. **Montos redondeados distintos en pantalla y QR** — La
   cantidad se muestra con la misma precisión que lleva
   el QR (hasta 8 decimales sin ceros de relleno), el
   monto en MXN muestra sus centavos y una cantidad menor
   que 0.00000001 se declara en rojo con el QR sin monto,
   nunca un monto cero escondido.
6. **Tasa vieja afirmando «Tasa actual»** — Fuera esa
   afirmación: la conversión muestra la fuente del precio
   y su hora y la antigüedad de la tasa MXN; la tasa se
   refresca si tiene más de una hora. Al cambiar de
   moneda, mientras no hay precio real el QR en cadena
   declara «QR SIN MONTO» en rojo. Se advierte que
   Binance puede rechazar un depósito bajo su mínimo o
   menor que la comisión de red, sin inventar mínimos.
7. **La fila Red mostraba la moneda** — Ahora muestra la
   red real (p. ej. XRP Ledger) y el aviso de seguridad
   `avisoRed` se muestra bajo el QR en cadena: enviar
   solo esa moneda por esa red y etiqueta obligatoria.
8. **Dirección truncada y copiar sin etiqueta** —
   Dirección completa en monoespaciada, con mayúsculas y
   minúsculas tal cual son; copiar dirección, copiar
   etiqueta por separado y botón COPIAR DIRECCIÓN +
   ETIQUETA.
9. **Textos encimados y recortados** — Monto libre con
   etiqueta dentro del contorno con aire y MXN sin pisar
   el campo; Conversión con renglones que se adaptan
   dentro del contorno sin salirse.
10. **Sin dirección prometía moneda y monto** — Ya no hay
    sustitución silenciosa: en Binance Pay el título, la
    fila y el texto dicen que moneda y monto se eligen
    dentro de Binance y el monto es solo sugerido; en
    cadena sin dirección se declara PRÓXIMAMENTE en rojo.
11. **Solo informe sin corregir** — Era el estado del
    informe; esta fase aplica la corrección completa.

Dónde: `ajustes/Carinosa104.kt`, prueba `Fase141Test`,
pruebas heredadas 106/110/112 actualizadas al formato
estándar. Sin repetir en este documento valores de
direcciones, etiquetas ni enlaces de donación.
