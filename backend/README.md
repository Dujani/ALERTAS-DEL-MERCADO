# Backend Crypto Alert AI — Fase 7 (servidor 24/7 + FCM)

Servidor personal de Dujani: guarda reglas y seguidos sincronizados desde la app,
vigila precios reales (Kraken), titulares RSS, anomalías Z de todo el lote de
CoinGecko y calendarios oficiales (Fed, BCE, BEA), y empuja alertas por
Firebase Cloud Messaging (FCM HTTP v1) cuando hay credenciales.

> **Límite honesto:** sin un servidor tuyo encendido (Casa o Rentado) y sin tu
> proyecto Firebase, **no hay 24/7 real ni push**. El código está preparado:
> sin credenciales FCM las alertas quedan **en cola** y `GET /v1/estado` lo dice;
> nunca se finge un envío.

## Qué hay

- `app/main.py` — API FastAPI. `app/worker.py` — tareas programadas.
  `app/tasks.py` — precios/reglas con enfriamiento, RSS, anomalías, calendario, FCM.
  `app/sources.py` — Kraken ticker público, RSS, CoinGecko por lote, parsers de
  calendario acotados (solo fechas completas explícitas; si la página oficial no
  trae fecha parseable se registra y **no se inventa ninguna**).
  `app/fcm.py` — FCM HTTP v1 con cuenta de servicio.
- `migrations/001_inicial.sql` — esquema PostgreSQL versionado; el runner
  (`python -m app.migrations`) es idempotente y registra versiones aplicadas.
  Tablas: `dispositivos`, `push_tokens`, `reglas`, `seguidos`, `alertas_servidor`,
  `estado_fuentes`, `ejecuciones_tareas`, `eventos_calendario`.
- `docker-compose.yml` — `api`, `worker` y `postgres` con volumen y healthchecks.
- `tests/` — pytest con SQLite y TestClient (sin red).

## Endpoints

| Método y ruta | Auth | Qué hace |
|---|---|---|
| `GET /salud` | pública | estado, versión, si FCM está configurado |
| `GET /v1/estado` | Bearer | conteos, cola FCM, última ejecución |
| `POST /v1/sincronizar` | Bearer | dispositivo + reglas + seguidos (sincronización completa: lo no enviado se borra); devuelve conteos |
| `GET /v1/alertas?limite=&solo_pendientes=` | Bearer | alertas del servidor |
| `POST /v1/alertas/{id}/confirmar` | Bearer | marca confirmada |
| `POST /v1/dispositivos/push-token` | Bearer | registra el token FCM del teléfono (no se devuelve ni se registra en logs) |
| `GET /v1/diagnostico` | Bearer | estado por fuente y últimas 50 ejecuciones (inicio/fin/ok/error/latencia) |
| `POST /v1/tareas/{nombre}/ejecutar` | Bearer | ejecuta ya: `precios`, `rss`, `anomalias`, `calendario` o `fcm` |

Seguridad: token Bearer solo por entorno (`CRYPTO_API_TOKEN`), comparación en
tiempo constante, 401 sin token, 503 si el servidor no tiene token configurado,
límite de tamaño de cuerpo (413), CORS cerrado salvo que definas `CORS_ORIGINS`,
logs sin token ni payloads sensibles, contenedor sin root, API escuchando solo
en `127.0.0.1` por defecto.

## Despliegue paso a paso

### Opción Casa (tu PC/mini-PC/Raspberry encendido en casa)

1. Instala Docker y el plugin Compose en esa máquina.
2. Copia esta carpeta `backend/` a la máquina.
3. `cp .env.example .env` y edita `.env`: clave de PostgreSQL larga y
   `CRYPTO_API_TOKEN` largo y aleatorio (p. ej. `openssl rand -hex 32`).
   **Nunca subas `.env` al repositorio.**
4. `docker compose up -d --build` y comprueba `curl http://127.0.0.1:8000/salud`.
5. HTTPS para que el teléfono llegue desde fuera: la vía sin abrir puertos es un
   túnel (p. ej. Cloudflare Tunnel o Tailscale Funnel) apuntando a
   `http://127.0.0.1:8000`; la vía clásica es abrir 443 en el router hacia un
   proxy inverso (Caddy/Nginx) con certificado Let's Encrypt y DNS dinámico si tu
   IP cambia. **No expongas el puerto 8000 en claro a Internet**: el token
   viajaría sin cifrar.
6. En la app, configura la URL HTTPS del servidor y el mismo token.

### Opción Rentado (VPS)

1. Contrata un VPS Linux pequeño con Docker (o instálalo tú). No se citan precios
   porque no están verificados aquí: compara el coste mensual, si la IP es fija
   y si cobran aparte copias de seguridad o tráfico.
2. Mismos pasos 2–4 de Casa.
3. Apunta tu dominio/subdominio al VPS, pon Caddy o Nginx delante con HTTPS
   (Let's Encrypt) hacia `127.0.0.1:8000`, y deja el cortafuegos solo con
   22 (SSH, mejor con clave), 80 y 443.
4. Actualizar: `git pull` (cuando esto esté integrado), `docker compose up -d --build`.
   Las migraciones se aplican solas al arrancar api/worker y son idempotentes.

### Firebase (push real)

1. Crea tu proyecto en Firebase Console y registra la app Android
   (esto requiere tu cuenta; nadie más puede hacerlo por ti).
2. En *Configuración del proyecto → Cuentas de servicio*, genera una clave
   privada JSON. Guárdala **fuera del repositorio**, solo en el servidor.
3. Móntala en los contenedores `api` y `worker` como secreto de solo lectura
   (ejemplo comentado en `docker-compose.yml`) y define en `.env`:
   `FCM_PROJECT_ID=<tu-proyecto>` y `FCM_SERVICE_ACCOUNT_FILE=/run/secrets/firebase.json`.
4. `docker compose up -d` y verifica `GET /v1/estado`: `fcm_configurado: true`.
   Las alertas que estaban en cola se envían en la siguiente tarea `fcm`.
   Los tokens inválidos se desactivan solos.

### Copias de seguridad

- Base de datos: `docker compose exec postgres pg_dump -U crypto crypto > copia.sql`
  (programa esto con cron en el servidor y guarda una copia fuera de la máquina).
- Restaurar: `docker compose exec -T postgres psql -U crypto crypto < copia.sql`.
- Guarda también tu `.env` y la clave de Firebase en tu gestor de contraseñas:
  sin ellos tendrás que regenerar token y credenciales (los datos se conservan).

### Costes (sin precios no verificados)

- **Casa:** electricidad de una máquina encendida 24/7 y tu conexión; sin cuota
  si usas túnel gratuito, pero si se va la luz o Internet, no hay alertas.
- **Rentado:** cuota mensual del VPS + dominio opcional; a cambio, IP fija y
  disponibilidad que no depende de tu casa.
- **Firebase FCM:** el envío de mensajes es el servicio que usarías; revisa en tu
  consola las condiciones vigentes antes de asumir que es gratis para tu uso.
- **Fuentes de datos:** Kraken público, RSS y CoinGecko se usan sin clave en esta
  fase; si una fuente impone límites o exige clave, el diagnóstico lo mostrará
  como error de esa fuente, no como dato inventado.

## Desarrollo y pruebas

```bash
cd backend
python -m venv .venv && .venv/bin/pip install -r requirements-dev.txt
.venv/bin/python -m pytest tests -q
CRYPTO_API_TOKEN=dev uvicorn app.main:app --reload   # SQLite local por defecto
python -m app.worker                                  # worker en local
```

Variables: ver `.env.example` (intervalos de cada tarea, URLs RSS y de
calendarios oficiales, límite de cuerpo, CORS).

## Límites declarados

- Sin servidor encendido y sin Firebase de Dujani no hay vigilancia 24/7 ni push;
  la app sigue con su sondeo local (WorkManager) como hasta la fase 6.
- Un solo usuario (token único): no es un servicio multiusuario.
- Precios de reglas solo para símbolos con par en Kraken; el resto se lista como
  `sin_precio_kraken` en el detalle de la tarea, no se sustituye por otro dato.
- El calendario depende de que las páginas oficiales traigan fechas completas en
  el HTML; si cambian de formato, el parser devuelve cero eventos y queda
  registrado en el diagnóstico hasta ajustar el parser.
- Anomalía Z = desviación estadística del lote, no una causa ni una recomendación.
