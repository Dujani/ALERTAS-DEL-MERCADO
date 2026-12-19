# Fase 20 — Pantallas restantes reconstruidas una por una

Versión 1.1.6-fase20 (versionCode 23), rama `fase20-pantallas`
desde `fase19-traduccion` (917c545). Autorizada por Dujani el
2026-12-19: reconstruir las demás pantallas como Inicio fase 18.
Sin instalar nada, sin release, `main` intacto. Traducción fase 19
e Inicio fase 18 conservadas.

## Qué se reconstruyó

Cada pantalla restante abre ahora con su cabecera y su panel
principal reconstruidos desde cero según las láminas del paquete
de 53 imágenes (`ai_53_uzzd.zip`) y las imágenes fase-por-fase
para las que no tienen lámina, con datos reales del estado y
controles pulsables que navegan de verdad. Debajo sigue el cuerpo
funcional completo de cada pantalla (funciones intactas):

1. Radar — RADAR MUNDIAL, mapa de puntos luminosos con arcos,
   leyenda Bajo/Medio/Alto/Crítico, activos vigilados, señales
   activas y riesgo calculado. «Regiones» lleva PRÓXIMAMENTE en
   rojo: la app no tiene dato regional real.
2. Noticias — chips Todas/Cripto/Mercados/Oro/Regulación,
   titular real más reciente con fuente y antigüedad, categoría,
   fuente primaria, conteo de titulares y expedientes. La
   traducción fase 19 sigue en el cuerpo.
3. Alertas — pestañas CRÍTICO/ALTO/MODERADO/Todas y medidor de
   arco grueso /100 con nivel desde volatilidad real, reglas y
   alertas reales.
4. Oportunidades — HIPÓTESIS ACTIVA, resumen del análisis IA o
   activo líder real, gráfico de su serie real y barra de
   confianza.
5. Riesgos — MAPA DE CALOR por activo con variación 24 h real,
   RIESGOS ACUMULADOS con medidor y anomalías Z reales.
6. Intermercado — RELACIONES EN VIVO: grafo de nodos BTC,
   NASDAQ, ORO, USD, MXN y PETRÓLEO con variación real de cada
   uno; correlaciones calculadas en el cuerpo.
7. IA — ESCENARIOS alcista/bajista/neutral con barras desde el
   análisis real y su confianza; sin análisis lo dice y no
   inventa porcentajes.
8. Mercados — chips de categoría, cabecera ACTIVO/PRECIO/24H,
   filas con icono circular, precio, fuente, mini gráfico de
   serie real y variación; índice global como media real.
9. Todo el mercado — misma reconstrucción de Mercados con el
   universo completo en el cuerpo.
10. Flujos — FLUJOS DE CAPITAL con nodos EXCHANGES →
    STABLECOINS → LIBRO, liquidez por destino y «ETF» con
    PRÓXIMAMENTE en rojo (sin fuente ETF real conectada).
11. Ballenas — misma distribución de Flujos con nodo BALLENAS;
    movimientos reales en el cuerpo.
12. Calendario — CALENDARIO ECONÓMICO, chips Hoy/Esta
    semana/Próximos, EVENTO CLAVE real (Fed/BCE/BEA) con cuenta
    atrás días/hrs/min/seg en cajas como la lámina.
13. Simulador — valor y variación 24 h reales de BTC, gráfico
    de su serie real, escenarios Pesimista/Base/Optimista.
14. Historial — medidor /100, seguimientos registrados reales.
15. Evaluación — donut de evaluadas reales, alertas,
    seguimientos y memorias.
16. Informes — chips Diario/Semanal/Mensual y donut de resumen
    con conteos reales; exportación en el cuerpo.
17. Fuentes — Sistema operativo, salud % desde proveedores
    reales, filas con ACTIVO/RETRASO, barra y latencia ms;
    «Sentimiento social» con PRÓXIMAMENTE en rojo.
18. Vigilancia 24/7 — misma reconstrucción de Fuentes con
    estado de vigilancia; backend y diagnóstico en el cuerpo.
19. Consolidación — tarjetas SEGURIDAD/RENDIMIENTO/MANUAL y
    actualización solo con aceptación y progreso 0–100.
20. Ajustes — Modo de operación LOCAL/AUTOMÁTICO como la
    lámina, activos prioritarios e intervalo reales.
21. Secciones — rejilla de accesos principales pulsables sobre
    la lista completa con descripciones.

## Alcance honesto

La cabecera y el panel principal de cada pantalla están
reconstruidos; el cuerpo funcional de cada pantalla conserva sus
tarjetas anteriores (no repintadas en esta entrega) para no
romper funciones. La reconstrucción píxel a píxel del cuerpo
completo de las 21 pantallas queda pendiente de la revisión de
Dujani en el RedMagic y de la tabla SSIM de esta fase.

## Verificación

- Pruebas unitarias nuevas `Fase20Test` (títulos/subtítulos de
  las 21 pantallas, nivel de riesgo, etiquetas de nivel).
- CI: build + backend + visual + scroll de las 22 pantallas en
  emulador efímero de GitHub Actions (nunca el teléfono ni
  emulator-5554), artefactos `scroll-fase20-<pantalla>`.
- SSIM/PSNR/% píxeles distintos y mapa de calor por pantalla en
  el informe de la entrega, contra el recorte de su lámina.
