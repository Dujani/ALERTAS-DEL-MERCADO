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
