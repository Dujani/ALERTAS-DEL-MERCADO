# Fase 3 (0.3.0-fase3): verificación de noticias

- **17 feeds RSS** públicos gratuitos verificados en vivo el 2026-12-17
  (ver `docs/FUENTES.md`): cripto, mercados ES/EN, macro, regulación,
  geopolítica y tecnología, con la Reserva Federal, el BCE, la SEC y la
  CFTC como fuentes primarias oficiales. Enlace siempre al original; no
  se reproducen artículos completos.
- **Expedientes por acontecimiento**: el mismo hecho contado por varias
  fuentes se agrupa con un umbral transparente (similitud de Jaccard de
  títulos ≥ 0,45, o ≥ 0,28 con 3+ palabras compartidas, una entidad o
  activo común y una palabra poco común; ventana de 72 h). Deduplicación
  por enlace exacto y duplicado de la misma fuente; el contraste entre
  fuentes distintas se conserva.
- **Estados honestos** definidos en la app: Confirmada (primaria oficial
  o 2+ fuentes independientes coincidiendo en lo esencial),
  Parcialmente confirmada, En desarrollo, No verificada (una fuente) y
  Desmentida solo con negación explícita. El estado se recalcula al
  llegar fuentes y la evolución queda en la línea de tiempo del
  expediente, con el motivo visible. El estado describe el contraste,
  no certifica la verdad.
- **Contradicciones de cifras** entre fuentes marcadas con el valor de
  cada una, sin elegir cuál es la buena. **Republicadas** detectadas por
  fecha de publicación frente a primera vez vista por la app.
- **Entidades, activos afectados y tono** por diccionario y léxico
  locales deterministas, declarados como tales; el tono es orientativo.
  Sin IA en esta fase (llega en la 6) y sin presentar lo local como IA.
- **Pantalla Noticias** con el diseño aprobado: buscador y filtros por
  categoría, estado y activo; detalle de expediente con resumen breve
  propio, evidencias, contradicciones, línea de tiempo y fuentes con
  enlace al original.
- **Alertas de noticias opcionales**, desactivadas por defecto: regla
  por activo o palabra clave con nivel mínimo de verificación y
  enfriamiento; nunca dos avisos del mismo expediente por la misma
  regla; la notificación abre el expediente. Se evalúan al actualizar
  en la app y, si hay reglas activas, en la revisión de segundo plano
  cada 15 minutos con conexión.
- Base Room v3 con migración desde la v2 conservando reglas, alertas,
  ajustes y caché; sin conexión se muestran los expedientes guardados
  con su antigüedad.
