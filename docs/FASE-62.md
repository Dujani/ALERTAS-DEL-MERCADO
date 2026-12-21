# Fase 62: cierre al instalar, FreeLLMAPI real y lista GGUF

## Cierre tras descargar e instalar
Causa raiz: desde la fase 57 la APK descargada vive en
`filesDir/actualizaciones`, pero `res/xml/file_paths.xml` solo
declaraba `cache-path`. Al tocar INSTALAR,
`FileProvider.getUriForFile` lanzaba `IllegalArgumentException`
("Failed to find configured root") fuera de `runCatching` y la app
se cerraba. El registro logcat por Shizuku no respondio en esta
corrida (timeout de conexion con Shizuku); la causa se comprobo en
codigo y queda cubierta por regresion en `Fase62Test`.
Correccion: raiz `files-path actualizaciones/` declarada,
`getUriForFile` protegido en pantalla y en el servicio.

## FreeLLMAPI
El enlace `github.com/tashfeenahmed/freellmapi` ya no se guarda como
repositorio GitHub con 0 modelos: se conecta al servidor de la app
FreeLLMAPI en el mismo telefono (`http://127.0.0.1:3001`) y trae los
modelos reales de `GET /v1/models`. El guardado anterior se convierte
solo conservando id y clave. INICIAR/REANUDAR verifican el servidor y
solo marcan EN EJECUCION si responde con modelos; si el motor esta
apagado, el mensaje dice abrir FreeLLMAPI y encenderlo (puerto 3001).
Al agregarlo se activa solo. Otro enlace GitHub sigue siendo codigo
fuente, sin fingir conexion.

## Hugging Face
Los modelos sin archivo GGUF ya no aparecen en la lista (esta app no
ejecuta otros formatos en local). Cada nombre de archivo lleva el
mismo diseno industrial de boton que DESCARGAR.
