-- Crypto Alert AI backend, migracion 001 (PostgreSQL)
CREATE TABLE IF NOT EXISTS dispositivos (
  id BIGSERIAL PRIMARY KEY,
  cliente_id VARCHAR(128) NOT NULL UNIQUE,
  nombre VARCHAR(200) NOT NULL DEFAULT '',
  plataforma VARCHAR(50) NOT NULL DEFAULT 'android',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS push_tokens (
  id BIGSERIAL PRIMARY KEY,
  dispositivo_id BIGINT NOT NULL REFERENCES dispositivos(id) ON DELETE CASCADE,
  token VARCHAR(4096) NOT NULL UNIQUE,
  plataforma VARCHAR(50) NOT NULL DEFAULT 'android',
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_push_tokens_dispositivo ON push_tokens(dispositivo_id);
CREATE TABLE IF NOT EXISTS reglas (
  id BIGSERIAL PRIMARY KEY,
  cliente_id VARCHAR(128) NOT NULL UNIQUE,
  simbolo VARCHAR(30) NOT NULL,
  tipo VARCHAR(50) NOT NULL,
  umbral DOUBLE PRECISION NOT NULL,
  activa BOOLEAN NOT NULL DEFAULT TRUE,
  enfriamiento_minutos INTEGER NOT NULL DEFAULT 60,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_reglas_simbolo ON reglas(simbolo);
CREATE TABLE IF NOT EXISTS seguidos (
  id BIGSERIAL PRIMARY KEY,
  simbolo VARCHAR(30) NOT NULL UNIQUE,
  nombre VARCHAR(200) NOT NULL DEFAULT '',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS alertas_servidor (
  id BIGSERIAL PRIMARY KEY,
  regla_cliente_id VARCHAR(128),
  simbolo VARCHAR(30) NOT NULL,
  tipo VARCHAR(80) NOT NULL,
  titulo VARCHAR(300) NOT NULL,
  mensaje TEXT NOT NULL DEFAULT '',
  valor DOUBLE PRECISION,
  umbral DOUBLE PRECISION,
  fuente VARCHAR(80) NOT NULL DEFAULT '',
  estado VARCHAR(30) NOT NULL DEFAULT 'pendiente',
  estado_envio VARCHAR(30) NOT NULL DEFAULT 'en_cola',
  detalle_envio TEXT NOT NULL DEFAULT '',
  creada_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  confirmada_en TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS ix_alertas_estado ON alertas_servidor(estado);
CREATE INDEX IF NOT EXISTS ix_alertas_creada ON alertas_servidor(creada_en);
CREATE TABLE IF NOT EXISTS estado_fuentes (
  id BIGSERIAL PRIMARY KEY,
  fuente VARCHAR(120) NOT NULL UNIQUE,
  ok BOOLEAN NOT NULL DEFAULT FALSE,
  detalle TEXT NOT NULL DEFAULT '',
  ultimo_intento_en TIMESTAMPTZ,
  ultimo_ok_en TIMESTAMPTZ,
  latencia_ms DOUBLE PRECISION
);
CREATE TABLE IF NOT EXISTS ejecuciones_tareas (
  id BIGSERIAL PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  inicio_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  fin_en TIMESTAMPTZ,
  ok BOOLEAN NOT NULL DEFAULT FALSE,
  error TEXT NOT NULL DEFAULT '',
  detalle TEXT NOT NULL DEFAULT '',
  latencia_ms DOUBLE PRECISION
);
CREATE INDEX IF NOT EXISTS ix_ejecuciones_nombre ON ejecuciones_tareas(nombre);
CREATE TABLE IF NOT EXISTS eventos_calendario (
  id BIGSERIAL PRIMARY KEY,
  fuente VARCHAR(80) NOT NULL,
  fecha VARCHAR(10) NOT NULL,
  titulo VARCHAR(500) NOT NULL,
  url VARCHAR(1000) NOT NULL DEFAULT '',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_evento UNIQUE (fuente, fecha, titulo)
);
CREATE INDEX IF NOT EXISTS ix_eventos_fecha ON eventos_calendario(fecha);
