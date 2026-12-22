# Fase 75 — Fondo negro brillante dentro de contornos

- Todo lo que esta dentro de un contorno: fondo negro, negro
  brillante, sin excepcion, en toda la aplicacion (botones,
  opciones, tarjetas, menus, submenus y dialogos).
- Shader AGSL compartido: base gris azulada sustituida por negro
  puro con banda especular, fresnel y borde superior reforzados
  para el brillo; alfa 1.0. Contornos naranja intactos.
- 45 fondos interiores oscuros heredados (degradados cobre y
  superficies) en lineas background/gradient pasan a negro.
- Tokens centrales ya negros desde fase 74; Fase75Core los fija
  y Fase75Test los verifica.

- Excepcion: los radares conservan su fondo (verde con puntitos
  verde/rojo); PanelRadar51/Radar43 no se tocaron.
