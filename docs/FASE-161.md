# FĒNXĪ fase 161 — Corrección de detección de actualizaciones del repositorio

Versión 1.6.5 Alfa, versionCode 162, rama `fase161-actualizaciones`
desde la fase 160. Autorizada por Dujani el 2026-12-25 20:50 CST:
«Sí, corrige por qué no se detectan actualizaciones del
repositorio».

## 1. Causa real medida
La revisión al abrir, al volver a primer plano y periódica sí
consultaba el Atom de releases de Dujani/FENXI y elegía la etiqueta
más reciente comparando versiones, pero el `update.json` corto
publicado en las releases recientes trae solo versión, versionCode,
nombre del APK en el campo «apk», tamaño en «tamano» y sha256, sin
URL de descarga. El parser anterior solo aceptaba «apk_name» con
«apk_url» o la lista completa de assets, así que rechazaba ese
update.json como sin APK válido y la app no detectaba v1.6.0 ni
v1.6.1 ya publicadas como Latest. Medido en el código y reproducido
en prueba con el update.json exacto de v1.6.1.

## 2. Corrección de la detección
El parser acepta el formato corto: el nombre del APK construye la
URL oficial de descarga de esa etiqueta en el repositorio, el tamaño
real sale de «tamano» y el sha256 se conserva para verificar.
Detección al abrir y al volver a primer plano sin esperar, revisión
periódica cada 60 segundos en primer plano declarada, reintento al
recuperar conexión en la siguiente vuelta, diálogo con versión,
tamaño real y notas, y descarga e instalación solo si Dujani acepta
con progreso de 0 a 100, sin actualizarse sola y actualizando encima
sin perder datos con la misma firma. Las copias anteriores a esta
fase con el parser viejo necesitan instalar esta una vez a mano;
desde esta versión la detección queda corregida.

## 3. Diagnóstico guardado
Cada revisión guarda la última hora de revisión, la versión
instalada, la versión encontrada y el motivo si falla, para saber
por qué no detecta sin adivinar. Prueba con el update.json exacto
publicado: la versión anterior detecta la siguiente publicada. La
comprobación en el RedMagic de Dujani manda.

## 4. Cierre de la fase
Rama propia tras 158, 159 y 160, compilación y pruebas, firma en
Termux sin leer ni mostrar la contraseña, publicación automática
Latest con el commit junto mostrando versión, rama, hash completo,
mensaje y enlaces, APK entregada, nada instalado por Muse.
