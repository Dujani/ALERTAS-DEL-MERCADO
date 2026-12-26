# FĒNXĪ fase 163 — QR válido de donaciones y conversión real

Versión 1.6.7 Alfa, versionCode 164, rama `fase163-qr-donaciones`
desde la fase 162. Autorizada por Dujani el 2026-12-25 22:21 CST.

## 1. QR válido Binance y en cadena
QR en formato estándar de cada red que escanee sin código QR
inválido: Binance Pay para Escanea para pagar; en cadena para
retiro o billetera externa, con moneda, red, memo obligatorio
cuando la red lo exige y monto de precio real. El QR generado se
decodifica dentro de la app y se compara con el destino sin
mostrar valores; la pantalla declara QR VÁLIDO verificado al
generarlo o QR NO VERIFICADO en rojo si no coincide.

## 2. Conversión funcionando sin PRÓXIMAMENTE
Conversión con precio real de la moneda elegida a la cripto y al
revés, con tasa, hora y monto que va en el QR; si la fuente falla
se declara sin precio real y reintenta cada 15 segundos en vez de
quedarse en PRÓXIMAMENTE.

## 3. Altura de contornos ajustada a las letras
Altura de los contornos de donaciones y categorías ajustada al
título, la descripción y el tamaño de fuente elegido, sin letra
pequeña ni cortada dentro de un contorno ancho.

## 4. Títulos con letra principal
VÍA, MONEDA y MONTO SUGERIDO como títulos con letra principal;
BINANCE PAY, EN BINANCE y 100 MXN como descripción, y las
categorías igual.

## 5. Cierre de la fase
Rama propia tras la fase 162, compilación y pruebas, firma en
Termux sin leer ni mostrar la contraseña, publicación automática
Latest con el commit junto, APK entregada, nada instalado y
comprobación de Dujani escaneando de verdad con Binance.
