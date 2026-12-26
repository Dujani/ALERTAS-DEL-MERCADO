# FĒNXĪ fase 166 — Orden estricto real sin bloques en Noticias

Versión 1.7.0 Alfa, versionCode 167, rama `fase166-orden-real`
desde la fase 165. Autorizada por Dujani el 2026-12-25 22:45 CST.

## 1. Orden estricto real de mayor a menor
Corregido el orden estricto real en una sola lista de mayor a
menor impacto, recalculando cada 15 segundos y con noticias nuevas
cada 60 segundos, sin bloques SEC ni Congreso separando la lista.

## 2. Trimestres viejos bajan por antigüedad
Los trimestres viejos con 9.0 bajan abajo porque el impacto
histórico baja con la antigüedad: más de un día resta, más de tres
días resta más y más de un mes resta todavía más, para que lo viejo
no mande arriba de lo nuevo.

## 3. Sin bloque Resultados oficiales SEC XBRL en Noticias
Se oculta el bloque Resultados oficiales SEC XBRL con su título y
explicación en Noticias; las tarjetas SEC quedan mezcladas por
impacto con las demás noticias.

## 4. Sin botón de últimos doce meses en Noticias
Se oculta el botón de últimos doce meses suma de trimestres en
Noticias; ese dato queda en la ficha y el detalle del activo.

## 5. Sin bloque Rastreador del Congreso en Noticias
Se oculta el bloque Rastreador del Congreso; las operaciones del
Congreso quedan mezcladas por impacto con las demás noticias.

## 6. Cierre de la fase
Rama propia tras la fase 165, compilación y pruebas, firma en
Termux sin leer ni mostrar la contraseña, publicación automática
Latest con el commit junto, APK entregada, nada instalado y
comprobación de Dujani en su RedMagic.
