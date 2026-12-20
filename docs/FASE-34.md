# Fase 34 · Solo el diseño del ZIP (53 imágenes)

ZIP `ai_179_syeb.zip`, SHA-256
`f1c6ad9052ab85de2dd3493c8c19d335ffc9ed0a7b63e8b7ceee11eeae66550e`,
idéntico al paquete aprobado: 13 láminas + 40 pantallas fase por
fase (fases 1–10, 4 por fase). Inventario completo en
`INVENTARIO_ZIP_34` (Fase34Core.kt), verificado por Fase34Test.

Orden de Dujani (2026-12-19): skill de clonación elemento por
elemento, solamente el diseño del ZIP; quitar lo que sobre en el
código/diseño y no esté en el ZIP; implementar lo que falte del
ZIP. Sin quitar funciones reales que el ZIP muestra: lo que no
tiene capacidad real sigue presente y pulsable con PRÓXIMAMENTE
en rojo y motivo (24/7 sin servidor, push sin Firebase, modo
Nube sin endpoint, flujo billeteras/ETF, Regiones, Sentimiento
social, Banxico/BLS/INEGI).

## Quitado (visible, no está en el ZIP)

1. Marca «CRYPTO ALERT / AI OMEGA 300%» de la cabecera.
2. Icono de persona en cabecera.
3. Subtítulo de Inicio «INTELIGENCIA • SEÑALES • OPORTUNIDADES».
4. Chip «OMEGA 300» y eyebrow «OMEGA 300 // TÍTULO» en títulos.
5. Panel de proveedores Ballenas integral (8 proveedores) de la
   pantalla Ballenas: fase05-ballenas muestra trío
   COMPRAS/VENTAS/TRANSFERENCIAS, filtros, tarjetas, gráfico e
   interpretación prudente. El código de proveedores queda en el
   repo sin mostrarse; sin clave guardada no se consultaba ninguno.
6. Botones «Ver radar →» y «Alertas (N reglas) →» al final de
   Inicio (duplican la navegación inferior del ZIP).
7. Nota de texto «Fase 19 (1.1.5): …» al final de Inicio.

## Implementado del ZIP (faltaba)

1. Cabecera «Crypto Alert AI» (AI en cian) tal cual las 40
   pantallas del ZIP.
2. Engranaje hexagonal de ajustes en cabecera (antes persona),
   junto a la campana, como en el ZIP.
3. Subtítulo de Inicio «ALERTAS · RADAR · MERCADOS» de
   fase01-inicio.

## Conservado y por qué

- Funciones reales que el ZIP muestra en sus 40 pantallas
  (alertas, noticias con traducción, intermercado, ballenas,
  IA, vigilancia, escenarios, evaluación, consolidación,
  actualización) con datos reales; ninguna se quitó.
- Acceso a Ballenas y Todo el mercado desde Inicio: son
  pantallas del ZIP (fase05-ballenas) y de su orden de todo el
  mercado; quitar el acceso dejaría la función inaccesible.
- Motores visuales reales dentro de la APK (SceneView/Filament,
  Haze, AGSL): son el medio para el relieve del ZIP, no diseño
  extra visible.
- PRÓXIMAMENTE rojo donde el ZIP muestra función sin capacidad
  real todavía, con motivo dentro de su pantalla.

Versión 1.1.19-fase34 vc36, rama fase34-solo-diseno-zip desde
fase32 7a815db. Sin 1:1 ni 100 % sin medición CI; tabla
antes/después en el informe visual de la fase.
