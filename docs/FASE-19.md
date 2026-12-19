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
  siempre. Indicador: «Traducido automáticamente · ver original»
  (tocarlo muestra el original y viceversa).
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
  tramos, motivo de parada). Artefacto `scroll-fase19`.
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
