# Fase 59 — Eliminar alerta con confirmación

- Botón ELIMINAR industrial en cada alerta creada de la lista
  principal (P006), en rojo con placas/relieve/colores.
- Al tocarlo se abre confirmación industrial (placa octogonal,
  textura de acero, marco mecanizado) con la descripción de la
  alerta y botones CANCELAR / ELIMINAR.
- Cancelar (o tocar fuera) conserva la alerta intacta; solo
  ELIMINAR ejecuta el borrado real en Room y la lista se
  recarga sin esa alerta.
- La misma confirmación protege los borrados de reglas
  (Fase37) y de reglas de noticias: ya no hay borrado directo
  sin confirmación en la interfaz.
- Pruebas: Fase59Test (texto de confirmación y que solo se
  borra si se confirma).
- Versión: Alertas de mercados v1.1.44 Alfa, versionCode 61.
