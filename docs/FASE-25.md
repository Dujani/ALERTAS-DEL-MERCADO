# Fase 25 — subpantallas elemento por elemento (cinco puntos)

Base `fase24-reconstruccion` `d9716c1`, rama `fase25-subpantallas`,
versión 1.1.11-fase25 vc28. Sin push, sin firma, sin instalar en
esta corrida: commit local para que la continuidad compile en CI
(emulador qemu efímero, nunca `emulator-5554` ni el RedMagic),
firme en Termux y Dujani valide instalando encima.

## Cinco puntos (método Inicio fase 18 / fase 24)
1. Inventario: tabla 53 → subpantallas abajo; cada subpantalla
   mapea a su lámina de `docs/referencias/` en `ESPEC25`
   (`Fase25Ui.kt`), verificado por `Fase25Test`.
2. Código nuevo por componente: `Fase25Ui.kt` con primitivas
   propias 25 (Panel24 es private): panel biselado con riel,
   chip, trío de cifras, barra, segmentos, medidor, sparkline,
   fila densa, nota y PRÓXIMAMENTE rojo pulsable. Mismos colores
   compartidos Cian/Verde/Rojo/Ambar/Texto/TextoSuave. Cada panel
   se engancha al inicio del cuerpo de su subpantalla existente;
   los controles funcionales de fases anteriores siguen debajo
   intactos.
3. Motores reales ya físicos en la APK (SceneView/Filament en
   Inicio, Haze cristal, AGSL); aquí Canvas solo dibuja datos
   (medidor, sparkline, barras). Nunca la captura como fondo.
4. Datos reales del `UiState`/entidades pasadas a cada panel;
   sin dato, estado honesto («sin dato», «—», denominador 0 sin
   porcentaje) y PRÓXIMAMENTE rojo pulsable con motivo donde
   falta capacidad: push sin Firebase, backend/Nube sin servidor
   Casa/Rentado. Ninguna cifra inventada.
5. Captura CI qemu + SSIM/PSNR/DeltaE honesto pendiente de la
   corrida CI; sin medición no se declara 1:1 ni 100 % (clase E
   medida en fases anteriores).

## Inventario 53 imágenes → estado fase 25
- Pantallas principales (láminas 01–04 IMG-41..44 y compuestas
  IMG-45..53): paneles fase 24 intactos; Inicio fase 18,
  traducción fase 19 y cabecera/nav fase 23 intactas.
- Subpantallas fase-por-fase (IMG-01..40), panel fase 25 nuevo
  al inicio de su cuerpo + cuerpo funcional debajo:
  - Fase 2: detalle de alerta (`fase02-detalle-alerta`, medidor
    de puntuación, nivel, precio/variación al dispararse,
    comprobaciones), reglas (`fase02-reglas`, activas de precio
    y noticias, enfriamiento; enganchado en EditorRegla y en
    PantallaReglasNoticias), seguimiento (`fase02-seguimiento`,
    registradas/pendientes/sin dato y objetivos, antes de la
    sección SEGUIMIENTO DE REACCIÓN de DetalleAlerta).
  - Fase 3: expediente (`fase03-expediente`, estado, fuentes,
    piezas, contradicciones), contradicciones
    (`fase03-contradicciones`, antes de su sección en
    DetalleExpediente, también si no hay ninguna), declaraciones
    (`fase03-declaraciones`, al activar el filtro Declaraciones
    en Noticias, conteos reales de `esDeclaracionMercado`).
  - Fase 4: matriz (`fase04-matriz-correlaciones`, pares con r,
    fuertes, muestras; antes de la matriz de calor), cadena de
    contagio (`fase04-cadena-contagio`, expedientes/aristas/
    activos del elegido; antes de su sección), divergencias
    (`fase04-divergencias`, conteo y umbral del usuario; antes
    de su sección). Correlación nunca como causalidad.
  - Fase 6: modos IA (`fase06-modos-ia`, modo activo, clave,
    servidor Nube con PRÓXIMAMENTE si no hay endpoint), clave y
    límite de gasto (`fase06-clave-limite-gasto`, gasto medido,
    límite, % y barra), evidencias/confianza/riesgos
    (`fase06-evidencias-confianza-riesgos`, medidor de confianza,
    a favor/en contra/riesgos, invalidación; honesto sin
    análisis).
  - Fase 7: backend (`fase07-backend`, latencia/versión/BD si
    hay servidor; PRÓXIMAMENTE 24/7 sin servidor), push
    (`fase07-notificaciones-push`, prioridades/silencio/resumen;
    PRÓXIMAMENTE sin Firebase), autodiagnóstico
    (`fase07-autodiagnostico-fuentes`, salud ponderada, operativas
    con denominador, latencias).
  - Fase 8: escenarios (`fase08-escenarios`, trío de
    probabilidades estimadas y barras por escenario en
    PantallaOportunidades; TarjetaEscenario intacta debajo;
    honesto sin serie suficiente).
  - Fase 9: calibración (`fase09-calibracion-confianza`, error,
    tramos con n, precisión), aprendizaje medido
    (`fase09-aprendizaje-medido`, propuestas con n, aplicados/
    descartados), aciertos y fallos (`fase09-aciertos-fallos`,
    trío, barra proporcional y denominador).
  - Fase 10: manual (`fase10-manual`, temas por nivel y filtro),
    seguridad y rendimiento (`fase10-seguridad-rendimiento`,
    salud de chequeos reales, batería, clave cifrada),
    actualización (`fase10-actualizacion-repositorio`, versión/
    compilación instaladas y estado real de la consulta).
  - Detalle de activo: sin lámina propia en `docs/referencias/`;
    panel con patrón fase 24 (precio, variación 24 h/1 h, volumen
    relativo, hora del dato, sparkline de la serie real) al
    inicio de `PantallaDetalleActivo`. Declarado como patrón, no
    como clon 1:1 de una lámina inexistente.

## Artefactos CI
`.github/workflows/build.yml`: artefactos renombrados
`CryptoAlertAI-fase23-apk` → `CryptoAlertAI-fase25-apk` (3
referencias) y `scroll-fase23-` → `scroll-fase25-` (1 referencia).
Matriz qemu y timeouts sin tocar.

## Pendiente exacto (honesto)
- Compilación y pruebas: sin SDK Android en esta máquina no se
  ejecutó `./gradlew testDebugUnitTest`; queda para CI. Revisión
  de sintaxis/imports hecha a mano (ver informe de la corrida).
- Capturas visuales CI + SSIM/PSNR/DeltaE por subpantalla y
  corrección en bucle: pendiente de la corrida CI; hasta
  medirlo, clase E esperada como en fases anteriores, sin 1:1.
- El cuerpo funcional bajo cada panel conserva la distribución
  de fases 20–22: el panel reconstruye la cabecera elemento por
  elemento de la lámina, no reescribe cada control del cuerpo.
- Push real (proyecto Firebase de Dujani) y backend 24/7 (su
  servidor Casa/Rentado): PRÓXIMAMENTE rojo pulsable en pantalla.
- Comprobación de Dujani en su RedMagic instalando encima de la
  fase 24 tras firmar en Termux: su captura manda.
