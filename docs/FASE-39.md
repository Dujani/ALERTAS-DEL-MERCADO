# Fase 39 — SEÑAL DESTACADA IA por criptomoneda + Inicio oscuro/compacto

Orden de Dujani (2026-12-20): «Estas opciones tal cual están en la
imagen a cada criptomoneda», con captura de SEÑAL DESTACADA IA
BTC/USDT. Autorizada pese al aviso de riesgo de ejecución.

- Panel en Inicio tras MIEDO Y CODICIA, tal cual la captura: caja IA,
  chip CONFIANZA %, ACTIVA, selector de cada criptomoneda
  (BTC/ETH/XRP/XLM/HBAR), icono, par /USDT, variación 24 h, precio
  actual, cajas ENTRADA/OBJETIVO/STOP LOSS, FUERZA DE SEÑAL
  segmentada con etiqueta, anillo PRECISIÓN IA y botón biselado
  VER ANÁLISIS COMPLETO que abre el detalle real del activo.
- Datos reales calculados (`Fase39Core.senalIA39`): tendencia de la
  serie real (media corta vs larga) + variación 24 h deciden
  alcista/bajista; volatilidad real de la serie fija entrada,
  objetivo y stop loss; fuerza y confianza derivadas del impulso.
  Sin cotización no hay señal y se declara. Aviso visible de que no
  es recomendación de compra o venta.
- Inicio más oscuro y compacto como fase01-inicio: paneles casi
  negros con brillo fino (borde 1,8→1,2 dp), radar 206→176 dp,
  velocímetro 116→96 dp.
- `Fase39Test`: sin dato no hay señal, niveles ordenados en alcista
  y bajista, cada cripto tiene señal, proporciones más compactas.
- Versión 1.1.24-fase39 vc41. Rama `fase39-senal-ia` desde fase38
  `cfbfbab`. Sin instalar, sin release, `main` intacto.
- 8 apartados faltantes conforme a sus imágenes 01-08 en Secciones
  (`Fase39ApartadosUi.kt`): Proveedores Ballenas, Vigilancia 24/7,
  Push FCM, IA en la nube, Flujo billeteras/ETF, Regiones y
  sentimiento social, Calendario Banxico/BLS/INEGI y Marca/botones
  extra, elemento por elemento con datos reales donde existen y
  PRÓXIMAMENTE rojo donde no hay capacidad real (Glassnode, sin
  servidor, FCM sin Firebase, servidor IA propio, flujo ETF,
  sentimiento por región, calendario Banxico/BLS/INEGI, Auto
  Trading). Skill de clonación releído y aplicado.
- Limpieza de código (antes de cerrar): paleta fase39 unificada en
  `Fase39Ui.kt` (cian/verde/rojo/ámbar compartidos), eliminadas las
  definiciones duplicadas `CianA/VerdeA/RojoA/AmbarA` de apartados,
  sin imports sin uso ni TODO en los archivos fase39, estructura
  Core (cálculo) / Ui (señal) / ApartadosUi (8 paneles) / Test.
  Ninguna función perdida.
- Skill limpiar_organizar_codigo aplicado: inventario 68 archivos
  Kotlin (36.813 líneas) y 40 de prueba en un solo paquete por
  función (Core/Ui por fase); sin nombres duplicados reales.
  Limpio: paleta fase39 y estructura Core/Ui/ApartadosUi/Test.
  No tocado y por qué: fases 1-38 (36k líneas) no se reordenan en
  esta fase para no romper funciones verificadas; su limpieza
  completa sería una fase propia con CI por pantalla.
