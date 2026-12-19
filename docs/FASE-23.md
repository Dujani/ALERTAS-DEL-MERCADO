# Fase 23 — scroll CI, capturas válidas y correcciones por captura de Dujani

Base `fase22-distribucion` `4153377`, rama `fase23-scroll-ci`,
versión 1.1.9-fase23 vc26. Modalidad 3 Teléfono Android + GitHub:
CI compila/prueba/captura en emulador qemu efímero (nunca
`emulator-5554` ni el RedMagic), firma en Termux, Dujani instala
y valida. Sin release, `main` intacto.

## Método Inicio fase 18 aplicado a las 53 imágenes (orden de Dujani)
1. Inventario píxel por imagen (53/53 en `VALIDACION-53-IMAGENES.md`).
2. Código nuevo por componente, sin distribución anterior debajo.
3. Motores reales físicos en APK: SceneView/Filament (globo Inicio
   ARM64), Haze cristal, AGSL; código propio solo adaptador.
4. Datos reales; sin dato, estado honesto/PRÓXIMAMENTE rojo.
5. Captura CI + comparación SSIM/PSNR/ΔE + corrección en bucle,
   clase honesta sin declarar 1:1 sin medición.

Estado honesto fase 23: Inicio reconstruida desde cero (fase 18) y
corregida por captura; Mercados/Radar/Alertas corregidas por
captura en esta fase (abajo). Las demás pantallas traen cabecera/
panel (20), cuerpo (21) y distribución interna (22) reconstruidos,
pero NO la reconstrucción elemento por elemento completa de cada
una de las 53: quedan pendientes exactas en el inventario y la
continuidad sigue pantalla por pantalla sin declarar completo.

## Causa raíz scroll/capturas inválidas y corrección
- Visual: 12 arranques de emulador secuenciales, timeout 7 min y
  `continue-on-error`; `screencap` moría a mitad, dejaba PNG vacío
  y el script lo daba por capturado → RIESGOS/IA/VIGILANCIA/
  OPORTUNIDADES/EVALUACION/CONSOLIDACION inválidas.
- Scroll: recompilaba la APK en cada job de la matriz y
  `uiautomator dump` se colgaba hasta agotar el timeout.
- Corrección: un solo arranque para las 12 pantallas, APK del job
  build reutilizada en visual/scroll, sin uiautomator, animaciones
  a 0, timeouts en todo adb, foco verificado, PNG validado
  (cabecera+tamaño) con reintentos y salida ≠0 si algo falla.

## Correcciones por captura de Dujani (su captura manda)
1. Mercados (`1000512195`): cabecera unificada y sin duplicar
   chips/tabla (panel = resumen global; única tabla = cuerpo con
   buscador/categorías).
2. Radar (`1000512194`): globo con volumen (esfera con luz,
   meridianos, órbitas, barrido, nodos con resplandor), sin
   segundo radar duplicado en el cuerpo, navegación hexagonal.
3. Inicio indicadores (`1000512193`): rejilla compacta de
   2 columnas en vez de tarjetas grandes repetidas.
4. Inicio superior (`1000512197`): panel más alto, fuera texto
   NEUTRAL recortado, actualizado visible y etiqueta de precio
   del gráfico sin encimarse con el eje.
5. Alertas (`1000512196`): deduplicación por huella
   regla/activo/descripción/precio/dato (3 S&P 500 idénticas → 1),
   candado de evaluación concurrente y cabecera/nav unificadas.
6. Cabecera en todas: CRYPTO ALERT / AI OMEGA 300% + campana con
   badge real + perfil hexagonales; fuera chip OMEGA 300/refresh.
7. Navegación inferior hexagonal en todas las pantallas.
