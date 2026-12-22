# Fase 79 — motor integrado, compartir, contornos, campana

- Motor FreeLLMAPI integrado: causa raíz del ERROR 0 modelos, la
  tarjeta guardada seguía buscando 127.0.0.1:3001 (otra app) y el
  texto rojo pedía abrir FreeLLMAPI. Todo FreeLLMAPI local se
  convierte al motor integrado 127.0.0.1:3002; verificar, iniciar,
  probar modelo e inferir encienden el motor dentro de la app
  (asegurar78) y traen modelos reales de /v1/models. Fuera el
  mensaje de abrir la otra aplicación.
- Compartir: causa, se enviaban varias imágenes de pantalla con
  solape (repetidas y cortadas). Ahora los segmentos se unen en
  UNA sola imagen completa sin repeticiones ni recortes.
- Color de contornos global: 87+ contornos fijos (cian/ámbar/
  cobre/azul) pasan a la brocha central; marco mecanizado interior
  y marco de fondo siguen el color elegido (antes azul/gris fijo,
  p. ej. Acerca de); outline Material al color elegido. Quedan
  solo colores con significado: verde/rojo de estado, niveles y
  muestras del selector.
- Campana de la barra inferior como Inicio/Señales/Secciones/
  Ajustes, sin contorno extra.
- v1.1.64 Alfa vc81, instalable encima de v1.1.63, sin instalar.
