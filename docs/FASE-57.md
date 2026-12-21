# Fase 57 — Actualización, dinero, descarga en fondo y retroceso

- Valor bajo INSTALADA, NUEVA y TAMAÑO con el mismo tamaño (16 sp).
- DESCARGAR E INSTALAR y COMPROBAR ACTUALIZACIÓN a 16 sp, igual que
  AVISARME DE NUEVAS VERSIONES.
- Dinero en toda la app: signo al inicio, cantidad convertida en
  medio y divisa al final (`$ 1,486.29 USD`, `$ 1,486.29 MXN`),
  según la divisa elegida en MONEDA. BTC/ETH/SOL incluidos.
- Descarga de actualización en servicio en primer plano con
  notificación y progreso persistido: retroceder, salir de la app
  o bloquear la pantalla no la cancela; parcial en filesDir con
  reanudación Range, reintentos y verificación SHA-256. Al abrir
  la app se retoma si quedó a medias. La instalación sigue
  pidiendo la confirmación de Android.
- Retroceso con botón y gesto (predictive back activado): vuelve
  al momento anterior exacto; en Ajustes cierra primero la última
  opción abierta, sin salir ni saltar al menú principal.
- Seguridad (y Actualización) ya no se repiten en Funciones de
  Ajustes: queda su fila principal. Acerca de va al final de
  Ajustes.
- Idioma universal: la fila Idioma abre la lista industrial
  completa de todos los idiomas ISO y variantes regionales,
  con buscador, nombre nativo y en español. El elegido se
  guarda y manda en el Locale; en los idiomas con modelo
  ML Kit en el teléfono traduce la interfaz (navegación,
  títulos, filas, botones y etiquetas) y cachea el
  diccionario. Sin modelo ML Kit, la traducción de interfaz
  queda PRÓXIMAMENTE en rojo.
- Autodiagnóstico sale de Funciones de Ajustes y Actualización
  no se repite ahí (queda su fila principal).
