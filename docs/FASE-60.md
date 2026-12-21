# Fase 60 — Instalar al 100 % y descargar en la ventana

- Causa raíz (hueco de la fase 59): el botón DESCARGAR de la
  ventana de actualización y de la tarjeta cerraba el aviso y
  navegaba al apartado Actualización, y al llegar la descarga
  al 100 % el botón seguía diciendo DESCARGAR con la condición
  `progreso < 0`, así que nunca aparecía Instalar.
- Corrección: DESCARGAR descarga ahí mismo en la ventana (y en
  la tarjeta) con el servicio en segundo plano de la fase 57;
  la ventana se queda abierta mostrando el progreso 0–100 y
  AHORA NO la cierra sin cancelar la descarga.
- Al 100 % con el APK verificado en disco, el botón pasa a
  **INSTALAR** en la ventana, en la tarjeta y en el apartado
  Actualización; si la ventana estaba cerrada, la tarjeta
  reaparece con INSTALAR. Tocar INSTALAR abre el instalador de
  Android, que pide su confirmación.
- 100 % sin archivo (borrado u otra versión) no finge Instalar:
  vuelve a DESCARGAR. Descarga ya completa en una sesión
  anterior se restaura como INSTALAR listo.
- Pruebas: Fase60Test (Instalar al 100 % con archivo,
  Descargando con %, Descargar sin descargar y 100 % sin
  archivo vuelve a Descargar).
- Versión: Alertas de mercados v1.1.45 Alfa, versionCode 62.
