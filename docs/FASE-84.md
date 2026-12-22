# Fase 84 — Verificación funcional en emulador (skill functional_verification_emulator)

Compila la limpieza/organización de los puntos 2–3 (285 declaraciones
muertas, 154 imágenes huérfanas y 723 imports fuera; 135 archivos en 20
subpaquetes por función, 0 `FaseNN.kt` en main) y la audita función por
función en el emulador qemu de CI (nunca el teléfono ni `emulator-5554`;
los scripts abortan si `ro.kernel.qemu != 1`).

## Inventario auditado

- 19 secciones (`Seccion`): Inicio, Radar, Noticias, Alertas,
  Oportunidades, Anomalías, Intermercado, IA, Mercados, Flujos,
  Calendario, Simulador, Historial, Evaluación, Informes, Fuentes,
  Vigilancia, Consolidación, Ajustes — scroll CI por sección.
- 57 pantallas numeradas 001–057 en inventario; visual CI captura
  001–048 en emulador y las compara; scroll recorre 22 destinos.
- Pruebas unitarias completas + lint + backend en CI; `Fase84Test`
  fija el inventario (19 secciones, 57 pantallas) y los PRÓXIMAMENTE.

## Lista 1–22 del skill

1. Inventario por apartado: sí, arriba y `Fase84Test`.
2. Botón por botón: parcial honesto — emulador CI abre y desplaza cada
   pantalla/sección; no pulsa cada botón. Pendiente de dispositivo.
3. Interruptores/selectores: cubiertos por pruebas unitarias de ajustes;
   persistencia visual pendiente de dispositivo.
4. Campos de texto con teclado: no probado en emulador CI. Pendiente.
5. Descargas 0–100: lógica probada en unitarias; descarga real de
   actualización/modelos pendiente de dispositivo y red real.
6. Subidas/importaciones: no probado en emulador. Pendiente.
7. Exportar/compartir: compartir universal Full HD (fase 82) y nuevo
   compartir/copiar de P048; menú nativo pendiente de dispositivo.
8. Eliminar sin residuos: lógica probada en unitarias (alertas/voz no
   aplica aquí); visual pendiente.
9. Persistir tras cerrar/reabrir/actualizar encima: pendiente de
   dispositivo (instalación encima de v1.1.68).
10. Búsqueda/filtros/orden: unitarias + pantallas en emulador.
11. Estados vacío/carga/error/sin conexión: declarados en UI y
    unitarias; corte real de red pendiente de dispositivo.
12. Red con/sin/corte: pendiente de dispositivo.
13. Permisos: pendiente de dispositivo.
14. Segundo plano/primer plano: pendiente de dispositivo.
15. Actualización solo si acepta: lógica y release reales; detección
    en la app instalada pendiente de dispositivo.
16. Dos emuladores OTG/depuración USB: NO APLICA — Fēnxī no tiene
    depuración USB/OTG (eso es de FreeLLMAPI/cSploit). Omitido.
17. Material real: capturas CI con maqueta declarada; datos reales en
    uso normal. Pendiente su RedMagic.
18. Serie repetida si falla: CI visual/scroll por matriz completa.
19. PRÓXIMAMENTE función por función: corregidos los implementables
    de P048 (Compartir señal, Copiar señal, Favoritos). Quedan rojos
    con motivo: Widget y Acceso rápido (sin proveedor de widget ni
    atajos del lanzador), MLC LLM (sin runtime Android listo, se
    compila por modelo/chip), proveedores sin clave del usuario,
    backend/push sin servidor emisor desplegado, dinero real
    bloqueado por seguridad, recepción automática de señales sin
    backend receptor, Banxico/BLS/INEGI sin fuente oficial legible.
20. Corrección de causa raíz y repetición: P048 + `Fase84Test`.
21. Lista final: este documento; porcentaje honesto en el informe de
    entrega según CI (build/backend/visual/scroll).
22. Depuración inalámbrica: NO APLICA, igual que el 16. Omitido.

## Corregido en esta fase

- P048 Marca y botones extra: Compartir señal abre el menú nativo con
  resumen real de cotizaciones (o SIN COTIZACIÓN honesto), Copiar
  señal copia ese resumen al portapapeles, Favoritos va a Mercados
  (★ seguidos), Exportar informe a Consolidación. Fuera el
  PRÓXIMAMENTE general de la pantalla.
- Versión 1.1.69-fase84, versionCode 86, instalable encima de 1.1.68.

Sin declarar perfecto ni sin errores: lo probado fuera del RedMagic
no sustituye su comprobación; su captura manda.

## Icono paleta neón elegido

Dragón dorado/blanco neón con nombre FĒNXĪ, sin mercado ni IA, tal
cual la imagen elegida: icono principal con fondo negro (mipmaps y
adaptativo fondo negro + primer plano completo) e icono dentro de la
app el mismo sin fondo (`icono_principal49` transparente). Sin
cambiar el diseño.
