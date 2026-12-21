# Fase 61: fondo gris/negro, solo contorno naranja

Orden de Dujani (2026-12-21, con capturas): en la primera imagen
todo quedo pintado de naranja hasta el fondo; dejar el fondo
gris/negro como la segunda imagen y pintar solo el contorno de
color naranja.

Causa raiz: el shader AGSL compartido (MotorVisualOmega) sumaba
el acento naranja sobre toda la superficie de cada placa
(fresnel, banda diagonal, foco, foco inferior naranja y bordes
superior/inferior), tiñendo el interior aunque la base ya era
grafito desde la fase 59.

Correccion:
- Shader con luz neutra gris azulada; ningun termino de acento
  ni naranja en el interior. Relieve, reticula y vineta quedan.
- Contorno naranja (ambar -> FF7A1A -> cobre oscuro) en las
  primitivas compartidas: Placa42, Placa43, Placa47, cabecera,
  boton principal y chips, con el ancho del ajuste Contorno.
- Interior grafito de Fase47Core intacto; colores de estado
  (verde/rojo de mercado) intactos.

Version 1.1.46-fase61, versionCode 63. Pruebas Fase61Test.
