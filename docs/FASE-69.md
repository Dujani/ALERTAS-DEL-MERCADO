# Fase 69: ALTURA DE CONTORNOS en todos los contornos

Orden de Dujani (2026-12-21): que ALTURA DE CONTORNOS se
aplique a todos los contornos donde haya contornos, menú,
submenú y toda la aplicación, sin excepción, controlando la
altura y nunca el ancho.

## Causa de que apenas se notara

La fase 68 escalaba el relleno vertical de las placas
(11 dp por lado con escala 0,65–1,35): entre el mínimo y el
máximo solo había unos 4 dp por lado de diferencia. Además
quedaban contornos sin conectar: botones del menú Secciones
(158 dp fijos), campos de texto, celdas y pastillas sueltas,
iconos con contorno y el diálogo genérico de Auto Trading.

## Corrección

- `Fase69Core`: relleno vertical real por contorno. En 50
  queda como estaba; en 100 cada contorno gana 14 dp por
  lado (28 dp más alto); en 0 pierde lo mismo hasta un
  mínimo de 2 dp por lado para no cortar el texto. El ancho
  no se toca nunca.
- Aplicado en: Placa42/43/47 (placas, tarjetas, filas de
  menús y submenús), Chip43, PRÓXIMAMENTE, botón principal,
  cabecera y su campana, barra inferior, botones de
  Secciones (158/110 dp ahora escalan), buscador, campos de
  texto (clave API, portafolio, moneda, idioma, Auto
  Trading), radar y sus botones/pastilla EN VIVO, iconos con
  contorno (oficiales, de diseño, industriales y campana),
  celdas de correlación/calendario, barras, deslizador e
  interruptor.
- Diálogos y ventanas (eliminar alerta, licencia, descargar
  fuentes, actualización y confirmación de Auto Trading)
  van en Placa43 industrial, sin diálogo genérico.

## Verificación

Pruebas `Fase69Test` (50 = igual, 100 = +28 dp por placa,
0 = menor altura sin cortar, monotonía e inventario).
CI build/backend y comprobación de Dujani en su RedMagic
pendientes al entregar; sin declarar perfecto ni 1:1.
