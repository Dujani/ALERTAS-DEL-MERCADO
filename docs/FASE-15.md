# Fase 15 · Actualización como MicMask

Mismo sistema de actualización que MicMask en Crypto Alert AI:

1. **Detección siempre de la más reciente** — se lee el Atom de
   releases (`releases.atom`) con todas las publicadas y se elige la
   versión mayor, aunque se salten números (p. ej. de 1.1.1 a 1.4.0).
2. **Cuándo se consulta** — al abrir, con la app abierta cada
   3 minutos en primer plano, al volver a primer plano y al cambiar
   de pantalla (con freno de 45 s entre consultas seguidas).
3. **Aviso** — al detectarse aparece el diálogo de actualización y
   queda la tarjeta de aviso en pantalla, como MicMask, hasta
   actualizar u ocultarla.
4. **Descarga solo si acepta** — progreso real 0–100, verificación
   SHA-256 si la release lo publica y confirmación de Android.
5. **Fuente robusta sin límite de API** — Atom + `update.json`
   adjunto a la release, siempre sin caché (`Cache-Control:
   no-cache` y parámetro temporal) y con reintento (3 intentos).
   No se usa la API de GitHub, así no hay límite de peticiones.
6. **Sin inventar** — sin release publicada, o sin `update.json`
   con APK válido del repositorio oficial, no se ofrece ninguna
   actualización y se declara el motivo.

## Formato de update.json (adjuntar a cada release)

```json
{
  "tag": "v1.1.1-fase15",
  "name": "Crypto Alert AI 1.1.1",
  "notes": "Novedades de esta versión.",
  "assets": [
    {
      "name": "CryptoAlertAI.apk",
      "url": "https://github.com/Dujani/CryptoAlertAI/releases/download/v1.1.1-fase15/CryptoAlertAI.apk",
      "size": 69972238,
      "sha256": "<sha256 de la APK>"
    }
  ]
}
```

Solo se acepta APK HTTPS de `Dujani/CryptoAlertAI`.
