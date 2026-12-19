# Fase 19 — Traducción automática + Inicio inferior + scroll total

Versión 1.1.5-fase19 (versionCode 22), rama `fase19-traduccion`
desde `fase18-inicio`. Sin instalar nada, sin release, `main` intacto.

## 1. Traducción automática al español
- Motor: ML Kit Translate 17.0.3 + Language ID 17.0.6 (últimas en el
  Maven de Google, verificado 2026-12-18). Gratuito, sin clave, en el
  dispositivo: el modelo de cada idioma (~30 MB) se descarga una vez
  con red y luego traduce sin conexión. Ningún titular se envía a un
  servidor de traducción.
- Se detecta el idioma de título+resumen; si es español no se traduce;
  si la detección duda manda el idioma declarado del RSS.
- Titulares, resúmenes, declaraciones y expedientes se muestran en
  español; el original, la fuente, el enlace y la fecha se conservan
  siempre. Marca con el idioma detectado: «Traducido del inglés ·
  ver original» (tocarla muestra el original y viceversa). Las
  noticias cargan primero en su idioma y se traducen en segundo
  plano sin esperar al motor. Cifras, porcentajes y tickers se
  protegen con marcadores antes de traducir y se restauran; si la
  traducción los altera, se muestra el original. Caché por huella
  SHA-256 del texto original; «Vaciar caché de traducción» en
  Ajustes. El calendario macro (Fed/BCE/BEA) también se traduce
  con la misma marca, sin tocar fuente, hora ni enlace.
- Fallo: se muestra el original marcado «Sin traducir» con el motivo
  en español llano y botón «Reintentar traducción»; también reintenta
  solo en la próxima actualización de noticias.
- Caché en Room v11 (migración 10→11, columnas junto al original) y
  caché de textos en memoria; trabajo en segundo plano por lotes sin
  bloquear la pantalla (pinta el original y sustituye al terminar).
- Límite honesto: la primera traducción de un idioma exige red para
  descargar su modelo; sin red queda «sin traducir» con motivo.

## 2. Apartado inferior de Inicio (capturas de Dujani)
- Sin banda diagonal: retirada la banda de cristal que cruzaba texto
  y filas en `relieve1000` (afecta a todas las pantallas; el relieve
  queda en bisel, cristal, bordes y glow).
- Botón Ballenas sin barra oscura: relleno cristal propio en
  BotonCristal. Todo el mercado degradado cian→verde como la captura.
- INDICADORES DE ACTIVOS + chip SONDEO/EN VIVO + Ver mercados.
- Filas de activos: icono circular 54 dp con símbolo de marca,
  símbolo/nombre/fuente·antigüedad, precio y variación reales,
  mini-velas reales (o sparkline real si aún no hay velas), chevron,
  e icono de volumen con ratio ×N solo cuando la fuente da volumen
  real (sin volumen real no se inventa).
- Ver radar / Alertas (N reglas) con botones OMEGA con relieve
  (antes planos). Pie actualizado a fase 19.

## 3. Scroll emulador CI de todas las pantallas
- Job `scroll` en GitHub Actions (emulador efímero, nunca el teléfono
  ni emulator-5554): `tools/scroll_ci.sh` recorre las 19 secciones
  del enum + BALLENAS + TODO_MERCADO + SECCIONES, desplaza ~70% por
  tramo y captura cada tramo hasta que la imagen deja de cambiar
  (final real) o 14 tramos, con `indice-scroll.txt` (pantalla,
  tramos, motivo de parada). Una pantalla por emulador CI en
  paralelo (22 jobs), con force-stop antes de abrir cada una para
  que el extra de sección mande. Artefactos `scroll-fase19-<pantalla>`.
- Las capturas se revisan tramo a tramo: 3D/futurista OMEGA en todo
  el recorrido o lista de dónde se ve plano/genérico.

## 4. Diseños de los ZIP entregados (inventario sin omitir)
`ai_17_i83q.zip`: 53 imágenes (13 láminas + 40 fase-por-fase).
`Crypto_Alert_AI_OMEGA_300_67_waeb.zip`: las mismas 53 imágenes más el
ejemplo HTML/CSS/JS (tokens/components/ultra-futurista + charts/app),
ya implementado en Compose nativo en las fases 12–14 (patrón ejemplo,
OMEGA 300) y aplicado vía componentes compartidos (PanelOmega,
relieve1000, ChipOmega, navegación consola, FondoOmega). Ninguna
imagen se usa como fondo/captura: todo es Compose con datos reales.

| Diseño ZIP | Pantalla/componente en la app |
|---|---|
| `fase-por-fase/fase01-fuentes-ajustes.webp` | FUENTES + AJUSTES |
| `fase-por-fase/fase01-inicio.webp` | INICIO (InicioOmega + indicadores) |
| `fase-por-fase/fase01-mercados.webp` | MERCADOS |
| `fase-por-fase/fase01-radar.webp` | RADAR |
| `fase-por-fase/fase02-alertas.webp` | ALERTAS |
| `fase-por-fase/fase02-detalle-alerta.webp` | ALERTAS detalle |
| `fase-por-fase/fase02-reglas.webp` | ALERTAS reglas |
| `fase-por-fase/fase02-seguimiento.webp` | HISTORIAL/seguimiento |
| `fase-por-fase/fase03-contradicciones.webp` | NOTICIAS contradicciones |
| `fase-por-fase/fase03-declaraciones.webp` | NOTICIAS declaraciones |
| `fase-por-fase/fase03-expediente.webp` | NOTICIAS expediente |
| `fase-por-fase/fase03-noticias.webp` | NOTICIAS |
| `fase-por-fase/fase04-cadena-contagio.webp` | INTERMERCADO contagio |
| `fase-por-fase/fase04-divergencias.webp` | INTERMERCADO divergencias |
| `fase-por-fase/fase04-intermercado.webp` | INTERMERCADO |
| `fase-por-fase/fase04-matriz-correlaciones.webp` | INTERMERCADO matriz |
| `fase-por-fase/fase05-anomalias.webp` | RIESGOS |
| `fase-por-fase/fase05-ballenas.webp` | BALLENAS |
| `fase-por-fase/fase05-calendario-macro.webp` | CALENDARIO |
| `fase-por-fase/fase05-flujos-liquidez.webp` | FLUJOS |
| `fase-por-fase/fase06-analisis-ia.webp` | IA |
| `fase-por-fase/fase06-clave-limite-gasto.webp` | IA clave/gasto |
| `fase-por-fase/fase06-evidencias-confianza-riesgos.webp` | IA evidencias |
| `fase-por-fase/fase06-modos-ia.webp` | IA modos |
| `fase-por-fase/fase07-autodiagnostico-fuentes.webp` | VIGILANCIA autodiagnóstico |
| `fase-por-fase/fase07-backend.webp` | VIGILANCIA backend |
| `fase-por-fase/fase07-notificaciones-push.webp` | VIGILANCIA push |
| `fase-por-fase/fase07-vigilancia-24-7.webp` | VIGILANCIA |
| `fase-por-fase/fase08-escenarios.webp` | OPORTUNIDADES escenarios |
| `fase-por-fase/fase08-informes-memoria.webp` | INFORMES |
| `fase-por-fase/fase08-oportunidades-riesgos.webp` | OPORTUNIDADES |
| `fase-por-fase/fase08-simulador.webp` | SIMULADOR |
| `fase-por-fase/fase09-aciertos-fallos.webp` | EVALUACION aciertos |
| `fase-por-fase/fase09-aprendizaje-medido.webp` | EVALUACION aprendizaje |
| `fase-por-fase/fase09-calibracion-confianza.webp` | EVALUACION calibración |
| `fase-por-fase/fase09-evaluacion.webp` | EVALUACION |
| `fase-por-fase/fase10-actualizacion-repositorio.webp` | CONSOLIDACION actualización |
| `fase-por-fase/fase10-consolidacion.webp` | CONSOLIDACION |
| `fase-por-fase/fase10-manual.webp` | CONSOLIDACION manual |
| `fase-por-fase/fase10-seguridad-rendimiento.webp` | CONSOLIDACION seguridad |
| `laminas/01-inicio-radar-noticias-alertas.webp` | INICIO/RADAR/NOTICIAS/ALERTAS |
| `laminas/02-oportunidades-riesgos-intermercado-ia.webp` | OPORTUNIDADES/RIESGOS/INTERMERCADO/IA |
| `laminas/03-mercados-flujos-calendario-simulador.webp` | MERCADOS/FLUJOS/CALENDARIO/SIMULADOR |
| `laminas/04-historial-informes-fuentes-ajustes.webp` | HISTORIAL/INFORMES/FUENTES/AJUSTES |
| `laminas/fase01-futurista.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fase01-lamina.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fase02-futurista.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fase02-lamina.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fase03-lamina.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fase04-lamina.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fases05-07-lamina.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/fases08-10-lamina.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |
| `laminas/futurista-actual.webp` | lámina de conjunto: componentes OMEGA compartidos (panel/bisel/glow/navegación) en todas las pantallas |

### Qué falta / límites del diseño
- Fidelidad medida anterior: clase E (SSIM ~0,28–0,43), sin 1:1; las
  láminas son conceptos con datos de ejemplo y texto deformado.
- Subpestañas internas (IA modos, Evaluación pestañas, Vigilancia
  bloques, Consolidación pestañas) se recorren por scroll de su
  pantalla; no todas tienen ruta directa por extra en CI.
- El globo 3D SceneView/Filament solo es físico en ARM64 (RedMagic);
  en el emulador x86_64 va el respaldo Compose declarado.

## 5. PRÓXIMAMENTE (sin función real, pulsable, sin fingir)
Leyenda roja bajo el nombre + banner con motivo arriba en su pantalla:
1. Flujo por billeteras (Exchange Inflow/Outflow) y flujos ETF
   (Flujos): falta fuente gratuita verificada o proveedor de pago
   aprobado por Dujani. Prioridad media; alternativa actual: libro
   Kraken, stablecoins DefiLlama y ballenas on-chain reales.
2. Vigilancia 24/7 real (Vigilancia): falta servidor Casa/Rentado
   encendido con el backend de `backend/`. Sin él, WorkManager cada
   15 min con la app instalada (declarado, no 24/7).
3. Push FCM real (Vigilancia → Notificaciones push): falta el
   proyecto Firebase de Dujani (`google-services.json`).
4. Calendario Banxico/BLS/INEGI: sin fuente legible por máquina
   verificada (403/JS); Fed/BCE/BEA sí son reales.
Todo lo demás del menú (19 secciones + Ballenas + Todo el mercado +
Secciones) abre pantalla real con datos reales o aviso honesto; sin
leyenda PRÓXIMAMENTE. Al conectar cada función se retira su leyenda.

## 6. Scroll CI: primera corrida y corrección
Run 50429673971: build/backend/visual verdes; scroll falló por
tiempo (25 min): las animaciones impiden huella idéntica y varias
pantallas llegaron al límite de 15 tramos; el emulador dejó de
capturar en INTERMERCADO. Índice real: INICIO 4 final, RADAR 1
final, NOTICIAS 5 final, ALERTAS/OPORTUNIDADES/RIESGOS límite,
resto captura fallida tras la caída del emulador. Corrección v2:
7 tramos, dos mitades paralelas, relanzar ante captura fallida.


## 7. Skill OMEGA 300 aplicada como guía (2026-12-18 21:59 CST)
Dujani subió `ai_53_uzzd.zip` (mismo paquete de 53 imágenes:
53 webp) y la skill
`omega-300-universal-apk-engine-ecosystem/SKILL.md`. Se leyó solo el
SKILL.md (sin ejecutar scripts) y se aplica como guía dentro del
alcance ya autorizado: inventario con ID, trazabilidad
IMAGEN → PANTALLA → COMPONENTE → FUNCIÓN → ESTADO → PRUEBA,
estados FUNCTIONAL / PARTIALLY_FUNCTIONAL / PENDING_AUDIT, leyenda
PRÓXIMAMENTE roja en lo pendiente y ninguna declaración de 100 %
sin métrica. La tabla de la sección 4 es el mapeo imagen → pantalla;
el estado por pantalla y la evidencia de scroll van en el informe
de entrega. Fidelidad medida: clase E (SSIM 0,28–0,37 en la última
comparación CI), sin 1:1: estado visual
VALIDATED_WITH_DOCUMENTED_LIMITATIONS, no VISUAL_VALIDATED.

| ID | Imagen | Bytes |
|---|---|---:|
| IMG-0001 | `fase-por-fase/fase01-fuentes-ajustes.webp` | 304088 |
| IMG-0002 | `fase-por-fase/fase01-inicio.webp` | 262180 |
| IMG-0003 | `fase-por-fase/fase01-mercados.webp` | 281426 |
| IMG-0004 | `fase-por-fase/fase01-radar.webp` | 309144 |
| IMG-0005 | `fase-por-fase/fase02-alertas.webp` | 332832 |
| IMG-0006 | `fase-por-fase/fase02-detalle-alerta.webp` | 311526 |
| IMG-0007 | `fase-por-fase/fase02-reglas.webp` | 289758 |
| IMG-0008 | `fase-por-fase/fase02-seguimiento.webp` | 302038 |
| IMG-0009 | `fase-por-fase/fase03-contradicciones.webp` | 339340 |
| IMG-0010 | `fase-por-fase/fase03-declaraciones.webp` | 389546 |
| IMG-0011 | `fase-por-fase/fase03-expediente.webp` | 382778 |
| IMG-0012 | `fase-por-fase/fase03-noticias.webp` | 347814 |
| IMG-0013 | `fase-por-fase/fase04-cadena-contagio.webp` | 345166 |
| IMG-0014 | `fase-por-fase/fase04-divergencias.webp` | 316554 |
| IMG-0015 | `fase-por-fase/fase04-intermercado.webp` | 329188 |
| IMG-0016 | `fase-por-fase/fase04-matriz-correlaciones.webp` | 316442 |
| IMG-0017 | `fase-por-fase/fase05-anomalias.webp` | 357912 |
| IMG-0018 | `fase-por-fase/fase05-ballenas.webp` | 331420 |
| IMG-0019 | `fase-por-fase/fase05-calendario-macro.webp` | 327958 |
| IMG-0020 | `fase-por-fase/fase05-flujos-liquidez.webp` | 317612 |
| IMG-0021 | `fase-por-fase/fase06-analisis-ia.webp` | 301970 |
| IMG-0022 | `fase-por-fase/fase06-clave-limite-gasto.webp` | 281502 |
| IMG-0023 | `fase-por-fase/fase06-evidencias-confianza-riesgos.webp` | 373644 |
| IMG-0024 | `fase-por-fase/fase06-modos-ia.webp` | 356176 |
| IMG-0025 | `fase-por-fase/fase07-autodiagnostico-fuentes.webp` | 377472 |
| IMG-0026 | `fase-por-fase/fase07-backend.webp` | 340476 |
| IMG-0027 | `fase-por-fase/fase07-notificaciones-push.webp` | 350268 |
| IMG-0028 | `fase-por-fase/fase07-vigilancia-24-7.webp` | 334258 |
| IMG-0029 | `fase-por-fase/fase08-escenarios.webp` | 320760 |
| IMG-0030 | `fase-por-fase/fase08-informes-memoria.webp` | 320174 |
| IMG-0031 | `fase-por-fase/fase08-oportunidades-riesgos.webp` | 358448 |
| IMG-0032 | `fase-por-fase/fase08-simulador.webp` | 320216 |
| IMG-0033 | `fase-por-fase/fase09-aciertos-fallos.webp` | 341574 |
| IMG-0034 | `fase-por-fase/fase09-aprendizaje-medido.webp` | 351640 |
| IMG-0035 | `fase-por-fase/fase09-calibracion-confianza.webp` | 288048 |
| IMG-0036 | `fase-por-fase/fase09-evaluacion.webp` | 296192 |
| IMG-0037 | `fase-por-fase/fase10-actualizacion-repositorio.webp` | 314550 |
| IMG-0038 | `fase-por-fase/fase10-consolidacion.webp` | 313702 |
| IMG-0039 | `fase-por-fase/fase10-manual.webp` | 304982 |
| IMG-0040 | `fase-por-fase/fase10-seguridad-rendimiento.webp` | 302252 |
| IMG-0041 | `laminas/01-inicio-radar-noticias-alertas.webp` | 439966 |
| IMG-0042 | `laminas/02-oportunidades-riesgos-intermercado-ia.webp` | 405230 |
| IMG-0043 | `laminas/03-mercados-flujos-calendario-simulador.webp` | 463718 |
| IMG-0044 | `laminas/04-historial-informes-fuentes-ajustes.webp` | 374764 |
| IMG-0045 | `laminas/fase01-futurista.webp` | 514526 |
| IMG-0046 | `laminas/fase01-lamina.webp` | 432866 |
| IMG-0047 | `laminas/fase02-futurista.webp` | 478224 |
| IMG-0048 | `laminas/fase02-lamina.webp` | 398928 |
| IMG-0049 | `laminas/fase03-lamina.webp` | 443338 |
| IMG-0050 | `laminas/fase04-lamina.webp` | 443870 |
| IMG-0051 | `laminas/fases05-07-lamina.webp` | 523454 |
| IMG-0052 | `laminas/fases08-10-lamina.webp` | 468674 |
| IMG-0053 | `laminas/futurista-actual.webp` | 554330 |

## 8. Skill2 omega-300-visual-fidelity + ADB Visual Inspection
Modalidad elegida por Dujani: Teléfono+GitHub (CI compila/captura,
firma en Termux, él instala y valida en su RedMagic). ADB solo en
el emulador efímero de GitHub Actions: identificar emulador
(`adb-dispositivos.txt`), instalar APK de prueba, navegar por extra
de sección, scroll con screencap por tramo, jerarquía uiautomator
por pantalla (`<pantalla>-jerarquia.xml`), comparación píxel por
píxel con SSIM/PSNR/% píxeles distintos/mapa de calor, corrección y
recaptura en CI. Nunca `emulator-5554` ni el RedMagic. Scripts de
la skill inspeccionados, no ejecutados sin alcance; veredicto
VALIDATED_WITH_DOCUMENTED_LIMITATIONS (clase E, sin 1:1).
