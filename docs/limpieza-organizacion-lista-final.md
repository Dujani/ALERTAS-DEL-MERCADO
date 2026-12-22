# Limpiar y organizar código en Fēnxī — lista final (punto 4)

Estado: cambios solo en el clon local `~/workspace/crypto-alert-fase52`, rama
`fase83-graficas` (HEAD `24a5d29`), sin commit, sin push, sin compilar y sin
instalar, como se ordenó punto por punto. La app instalada en el teléfono no
cambió: sigue siendo la fase 83 / v1.1.68 Alfa.

## Qué salió (punto 2, limpieza)

1. **285 declaraciones muertas** — pantallas y piezas viejas con cero llamadas
   en código, pruebas y XML (74 iniciales + sus ayudantes en cadena, 6 rondas
   hasta 0). Ninguna era entrada del manifiesto: `MainActivity`,
   `ServicioDescarga`, `MotorInterno` y `ServicioPushFcm` verificados vivos.
2. **9 archivos que quedaron vacíos** — `BallenasIntegralUi`, `Fase31Ui`,
   `Fase37Ui`, `Fase39Ui`, `Fase40Ui`, `Fase56IconoIA`, `Fase7Ui`,
   `IconoAnimadoUi`, `UnoAUnoUi`.
3. **154 imágenes huérfanas en `res/`** — 48×3 `cobre45_textura/boton/emblema`,
   `textura200_fase40`, `globo200_fase40`, iconos/texturas cobre fase 41,
   monedas y texturas fase 44, `icono_radar`, `asset_cohete37`.
   2.696.564 bytes que ya no viajarían en la APK. Siguen en el historial git.
4. **723 imports sin uso** en 40 archivos. Los `getValue/setValue` de
   delegación `by` se conservaron.
5. Medido en el punto 2: 19.468 líneas borradas, 0 añadidas;
   main Kotlin 144 → 135 archivos.

## Qué se movió y dónde quedó (punto 3, organización)

135 archivos Kotlin de un paquete plano a 20 subpaquetes por función bajo
`app/src/main/java/com/dujani/cryptoalert/`, 0 archivos `FaseNN.kt` en main.
Mapa archivo por archivo (antes → ahora): `docs/organizacion-por-funcion.md`.

| Paquete | Archivos | Qué contiene |
|---|---:|---|
| raíz | 1 | `MainActivity.kt` (por el manifiesto) |
| nucleo | 1 | `ModelosBase.kt` |
| datos | 2 | base local, Kraken WebSocket |
| mercados | 3 | catálogo, diez mercados/portafolio, selector |
| graficas | 5 | velas OHLC, temporalidad, gráficos de velas |
| analisis | 11 | anomalías, escenarios, evaluación, indicadores/VWAP, aprendizaje, simulador, intermercado |
| alertas | 4 | reglas, UI, vigilancia, eliminar alerta |
| ballenas | 2 | ballenas e integral |
| noticias | 8 | verificación, traducción, etiquetado, universales |
| ia | 9 | IA híbrida, administradores, repositorios, motores locales, `MotorInterno.kt`, señal destacada |
| apis | 2 | administradores de APIs |
| servidor | 2 | backend/push |
| actualizacion | 8 | actualización y `ServicioDescarga.kt` |
| trading | 3 | Auto Trading Paper |
| senales | 2 | enviar/copiar señales |
| seguridad | 1 | seguridad |
| compartir | 1 | `CompartirUniversal.kt` |
| ajustes | 8 | fuentes, moneda, idioma, mayúsculas, contornos, tema, acerca de |
| pantallas | 13 | pantallas, secciones, apartados, inventarios |
| diseno | 42 | primitivas, placas, materiales industriales, cobre, relieve, negro brillante, marcas |
| radar | 7 | radares y botones del radar |

Renombres de símbolos `FaseNN…` a nombre por función en main y pruebas
(p. ej. `Fase58Ia` → `AdministradoresIa`, `MotorInterno78` → `MotorInterno`,
`ServicioDescarga57` → `ServicioDescarga`, `Contornos75` → `Contornos`,
`Graficos75` → `GraficosVelas`). Manifiesto actualizado a las nuevas rutas:
`.actualizacion.ServicioDescarga`, `.ia.MotorInterno`, `.servidor.ServicioPushFcm`.
Las pruebas conservan sus nombres `FaseNNTest`; solo se actualizaron
referencias e imports.

Estado verificado al cerrar el punto 4: 135 archivos Kotlin en main,
39.905 líneas (incluye los imports comodín del punto 3), 0 `Fase*.kt` en main;
git: 384 archivos cambiados en el diff (2.418 inserciones, 54.857 borrados,
contando movimientos como borrado en la ruta vieja) más 21 rutas nuevas sin
trackear (los subpaquetes y estos documentos).

## Qué no se pierde

- Ninguna función alcanzable: todo lo borrado tenía cero llamadas; navegación,
  pantallas actuales, servicios y manifiesto quedan intactos en intención.
- Diseño, interfaz y funcionalidad no se rediseñaron: organizar no es rediseñar.
- Lo borrado sigue recuperable del historial git mientras no se haga commit
  de la limpieza; y aun con commit, del historial anterior.

## Pendientes honestos (no tocados y por qué)

1. **Sin compilar ni probar** — se ordenó no compilar en los 4 puntos, así que
   esta limpieza **no está verificada compilando**. Antes de cualquier APK hay
   que compilar, correr las pruebas y corregir lo que salga. No declarar éxito
   hasta eso y tu comprobación en el RedMagic.
2. **Imports comodín** — cada archivo importa los demás subpaquetes con
   `import ….*` para no romper referencias sin compilar. Pasar a imports
   explícitos cuando se autorice compilar.
3. **Duplicados vivos sin fusionar** — `guardar/leer/borrar` por almacén
   cifrado (×62 nombres repetidos) y líneas de relieve/colores repetidas
   (×149): fusionarlos cambia código vivo y exige compilar/probar.
4. **Olores sin tocar** — 26 `catch` vacíos, 24 `!!`, 44 TODO/FIXME del
   inventario: no son código muerto; tocarlos cambia comportamiento.
5. **Archivos gigantes** — `MainActivity.kt` y otros siguen grandes; partirlos
   es otro trabajo con compilación.
6. **Pruebas, backend y docs** — fuera de estos puntos, salvo referencias
   actualizadas en pruebas y estos dos documentos.
7. **Sin commit ni push** — todo vive solo en el clon local. Publicarlo sería
   una fase nueva con tu autorización, rama, CI, firma y APK como siempre.
