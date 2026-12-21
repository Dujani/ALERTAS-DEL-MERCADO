# FASE 53 — RADARES COMO CONTAGIO

Orden de Dujani (2026-12-20, capturas Radar en vivo y
Contagio): mismo diseno de radar de la imagen 2 (Contagio)
en la imagen 1 (Radar en vivo); los circulos del radar en
todo el interior del contorno del mapa de contagio; luces
rojas y verdes moviendose de manera aleatoria por todo el
radar y cambiando de color verde/rojo aleatoriamente; lo
mismo en los otros radares de la app.

## Implementado

- Un solo radar compartido (`Radar43` dentro de
  `PanelRadar51`) en las 4 pantallas con radar: 002 Radar
  en vivo, 018 Contagio, 020 Anomalias (deteccion en vivo)
  y 033 Vigilancia. Radar en vivo y Vigilancia dejaron la
  placa anterior y usan el mismo panel que Contagio.
- Circulos/anillos elipticos de borde a borde: el anillo
  mayor llega a todo el contorno interior del panel y la
  cruz cruza completo; el barrido naranja llega al borde.
  Sin contorno/aro exterior (fase 51 se conserva).
- Luces: los puntos de activo y 16 luces adicionales se
  mueven de manera aleatoria suave por todo el radar
  (trayectorias propias por luz, siempre dentro del
  contorno) y cambian de color rojo/verde aleatoriamente
  en intervalos propios (`Fase53Core.luz53`). La linea
  naranja sigue recorriendo los puntos en movimiento.
- Honesto: las luces son el adorno pedido; los chips de
  las esquinas siguen mostrando simbolo y variacion real
  con su color real. Ningun dato se inventa.
- Version 1.1.38-fase53 vc55. Pruebas `Fase53Test`:
  radares/anillos, luces dentro del contorno y en
  movimiento, cambios de color rojo/verde.
- Ventana de actualizacion (dialogo y tarjeta) con el mismo
  diseno industrial de la app, colores y contornos sin
  excepcion: placa octogonal mecanizada Placa43, textura,
  marco, chips y boton ambar; fuera el AlertDialog generico
  de Material y los colores viejos cian/verde.
