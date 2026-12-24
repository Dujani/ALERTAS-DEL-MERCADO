# Fase 113 — Limpiar y organizar código

Skill `limpiar_organizar_codigo`: solo limpiar y organizar como
ingeniero profesional. Sin diseñar, sin cambiar interfaz,
navegación ni comportamiento; sin perder ninguna función.

## Inventario (antes de tocar)

- 152 archivos Kotlin en `app/src/main`, 48.528 líneas;
  114 archivos de prueba unitaria.
- Paquetes ya ordenados por función desde la fase 84:
  actualizacion 8, ajustes 9, alertas 9, analisis 14, apis 2,
  ballenas 2, compartir 1, datos 2, diseno 43, graficas 5,
  ia 12, mercados 4, noticias 9, nucleo 1, pantallas 14,
  radar 7, seguridad 2, senales 2, servidor 2, trading 3,
  más `MainActivity.kt` en la raíz del paquete.
- Sin archivos vacíos. Sin cuerpos de función duplicados
  exactos de más de 400 caracteres. Nombres de función
  duplicados solo receptores de extensión (`Modifier`,
  `BoxScope`), que son legítimos.

## Qué salió (código muerto verificado sin referencias)

- 15 declaraciones privadas sin ningún uso: `Tarjeta10`,
  `Chip10` (actualizacion), `ChipFase5`, `puntuaciones`,
  `Tarjeta9`, `ChipVentana` (analisis), `Panel25`,
  `metal73`, `elevado73`, `fondo2_73`, `borde73` (diseno),
  `ChipFase6`, `EtiquetaFase6` (ia), `ChipFiltro`,
  `TarjetaExpediente` (noticias).
- 2 composables públicos sin ninguna referencia en código
  ni pruebas: `FondoOmega` (diseno/PrimitivasOmegaUi) y
  `TarjetaNoticia67` (noticias/EtiquetadoNoticiasUi).
  `ServicioPushFcm` se conserva: lo declara el manifiesto.
- 84 imports sin uso en todo `app/src` (incluidos los que
  quedaron huérfanos al salir el código muerto). Los
  imports `getValue`/`setValue` se conservan donde hay
  delegación `by`, porque Kotlin los necesita aunque el
  nombre no aparezca en el cuerpo.
- 5 recursos huérfanos sin referencia en código, manifiesto
  ni XML (1,28 MB): `icono_principal49.png`,
  `textura_fondo38.png`, `textura_metal44.png`,
  `zorro_carinosa104.png`, `ic_launcher_omega_frame.xml`.
  Los iconos del lanzador y el zorro del icono se conservan.

## Qué se movió

- Nada: la organización por función de la fase 84 ya era
  correcta y mover archivos solo arriesgaría referencias.
  Cada función sigue en su apartado, en el mismo sitio.

## Qué no se tocó y por qué

- Archivos grandes (MainActivity, BaseDatosLocal,
  PantallasPrincipales): partirlos es reorganizar con
  riesgo de regresión visual; no se hizo en esta pasada.
- Nombres con sufijo de fase (p. ej. `Carinosa104`,
  `Notificaciones111`): las pruebas y el historial los
  referencian por nombre; renombrar no cambia función.
- Backend Python: sin cambios en esta fase.
- Assets `server.mjs` y `cert.pem`: motor interno vivo.

## Resultado

- 152 archivos, 48.057 líneas (−471 líneas de código).
- Versión 1.1.98-fase113, versionCode 115.
- Pruebas de versión actualizadas (18 archivos) y nueva
  `Fase113Test` que fija que lo retirado no vuelve.

## Verificación IA (captura 1000517083)

- FreeLLMAPI motor integrado: 369 modelos y elegido
  AGNES-3.0-FLASH en la captura. Prueba en código: el
  conteo sale de la respuesta del servidor, los duplicados
  no inflan y el elegido está en la lista.
- MLC: Mistral 7B instalado (4206 MB) y Llama 3.2 3B,
  Gemma 3 4B y Phi-4 Mini no instalados en la captura;
  el catálogo trae los 8 modelos con su VRAM tal cual.
  INSTALADO/NO INSTALADO refleja pesos+librería en el
  teléfono; la inferencia real se comprueba con PROBAR
  en el RedMagic, no se declara desde aquí.
- Tokens: se leen del `usage` real de la respuesta;
  sin usage se declara 0, nunca se inventa.
- Algoritmos: 50 nombres distintos (31 originales + 19),
  con serie real calculan al menos 31 y sin serie todos
  declaran sin dato. Todo fijado en `Fase113Test`.

## Cierre de la aplicación (sin Shizuku)

- Sin registro de logcat no se declara una causa inventada.
  Causa probable revisada en código: PROBAR un modelo MLC
  grande (Mistral 7B, 6,0 GB) sin memoria libre suficiente
  puede cerrar por OOM nativo, que no se puede atrapar.
- Corrección: antes de inferir se mide la memoria libre
  real y, si no alcanza para la VRAM del modelo, se declara
  «SIN MEMORIA LIBRE» con cifras en vez de cerrar.
- Nuevo `RegistroCierre113`: el último cierre por error
  queda guardado dentro de la aplicación (fecha, hilo,
  error, causa y pila) para revisar la causa sin Shizuku;
  el manejador anterior se sigue llamando, no se oculta.
