# Fase 55 — Alertas de mercados v1.1.40 Alfa (vc57)

1. Ventana de actualización industrial (placas, relieve y colores) 60 % menos alta: tope 430 dp, novedades con scroll (110 dp); antes el fondo a pantalla completa la estiraba a todo el alto.
2. Huella automática al abrir la app si está activada en Seguridad; PIN como respaldo.
3. SOL en Inicio corregido en la causa raíz: la URL del ticker Kraken no incluía SOLUSD aunque el mapa de pares sí; ahora se construye desde el mapa (BTC/ETH/XRP/XLM/HBAR/SOL). Verificado contra Kraken real: SOLUSD responde.
4. Secciones: Manual debajo de Auto/Seguridad, centrado con el icono del librito; Auto/Seguridad 158 dp, mismo tamaño que Señales/Mercado; todos los botones e iconos con diseño industrial (placa octogonal, textura, marco con tornillos, relieve y colores).
5. Icono principal (cabecera 34 dp) y de escritorio más pequeños para verse completos (símbolo al 50 % del lienzo, antes 61 %) con fondo industrial grafito/cobre.
6. Administración de APIs universal en Ajustes: catálogo de 32 APIs (precios, mercados, exchanges, ballenas, on-chain, derivados, DeFi, exploradores, flujo ETF, FCM, IA y servidor) + APIs personalizadas HTTPS; identificación (id, categoría, host, acceso), verificación real HTTP con latencia/código/fecha, seguridad con claves cifradas AES-256-GCM + Keystore enmascaradas y borrables, monitoreo con resumen y estado por API, diseño industrial placas/relieve/colores. Sin clave: PRÓXIMAMENTE rojo.
