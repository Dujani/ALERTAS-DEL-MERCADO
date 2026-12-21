# FASE 50 — CIERRE DE AJUSTES, ICONOS OFICIALES CENTRADOS

Registros leídos en el RedMagic (`dumpsys activity exit-info` y
`dumpsys dropbox --print data_app_crash`): cierres de
`com.dujani.cryptoalert` el 2026-12-20 20:15:54 y 20:15:59,
pid 18305, `reason=4 (APP CRASH(EXCEPTION))`, con v51
(1.1.34-fase49) instalada. Excepción idéntica:
`java.util.UnknownFormatConversionException: Conversion = 'F'`
en `Fase43Pantallas2Kt.P038` (AJUSTES), línea 664.

Causa exacta: la conversión a mayúsculas de la fase 48 cambió
`%.1f` a `%.1F`; Java no acepta la conversión `F` mayúscula.
Por eso la aplicación se cerraba solo al entrar a AJUSTES
desde la fase 48. No era el shader AGSL.

Correcciones:

- `%.1F` → `%.1f` en AJUSTES y en la otra pantalla que lo
  usaba; `%+.2F` → `%+.2f` en señal IA e intermercado;
  `%S` → `%s`. Auditoría de todos los `.format(` del código:
  no quedan conversiones mayúsculas inválidas.
- Prueba de regresión `Fase50Test` del formato de sensibilidad
  y del catálogo de marcas.
- Iconos oficiales por activo detectado o agregado
  (`Fase50Core`/`Fase50Ui`): BTC, ETH, SOL, XRP, XLM, HBAR,
  USDT/USDC y demás cripto; oro, plata, WTI, NASDAQ, S&P 500,
  DXY, USD y USD/MXN; NVDA y empresas frecuentes. Detección
  por símbolo, par (`BTC/USDT`), clave de fuente (`^GSPC`,
  `MXN=X`) o nombre (NVIDIA, Nasdaq Composite). Un activo
  nuevo no catalogado muestra monograma centrado sin fingir
  que es el logo oficial.
- Icono oficial exactamente centrado dentro del círculo:
  se retiran los bitmap de moneda descentrados y el brillo
  desplazado a la esquina; la marca se dibuja centrada en el
  mismo círculo metálico cobre.
- Icono principal de escritorio más pequeño y adaptable:
  foreground 432×432 con el contenido reducido del 77 % al
  61 % del ancho (zona segura adaptativa), centrado y con
  fondo transparente; iconos legacy regenerados desde la
  misma fuente con Lanczos, sin perder calidad.

- Radar: fondo con textura metálica dentro del disco, puntos
  brillantes con halo naranja y núcleo verde alcista o rojo
  bajista según la variación real, y línea naranja luminosa
  recorriendo los puntos uno por uno con pulso animado.

Versión 1.1.35-fase50 vc52, rama `fase50-ajustes-iconos`
desde fase49 `de398ea`. Sin instalar por Muse y sin release.
La captura de Dujani en su RedMagic manda.
