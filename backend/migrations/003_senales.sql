-- Fase 70 Enviar y copiar señales: proveedores, destinos de distribución
-- (secreto cifrado AES-256-GCM, nunca en claro), señales validadas con
-- vencimiento e idempotencia, intentos de envío (no_enviado sin conector
-- real; nunca simulados) e historial/auditoría. Dinero real BLOQUEADO:
-- copiar una señal solo registra solicitud paper o bloqueo.
CREATE TABLE IF NOT EXISTS senal_proveedores (
  id VARCHAR(80) PRIMARY KEY,
  nombre VARCHAR(160) NOT NULL UNIQUE,
  descripcion TEXT NOT NULL DEFAULT '',
  autorizado BOOLEAN NOT NULL DEFAULT FALSE,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS senal_destinos (
  id VARCHAR(80) PRIMARY KEY,
  nombre VARCHAR(160) NOT NULL UNIQUE,
  tipo VARCHAR(20) NOT NULL,
  destino VARCHAR(1000) NOT NULL,
  secreto_cifrado TEXT,
  secreto_ultimos4 VARCHAR(8) NOT NULL DEFAULT '',
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS senal_senales (
  id VARCHAR(80) PRIMARY KEY,
  clave_idempotencia VARCHAR(120) NOT NULL UNIQUE,
  huella VARCHAR(64) NOT NULL DEFAULT '',
  proveedor_id VARCHAR(80) NOT NULL,
  simbolo VARCHAR(30) NOT NULL,
  direccion VARCHAR(10) NOT NULL,
  mercado VARCHAR(20) NOT NULL DEFAULT 'futuros',
  exchange VARCHAR(30) NOT NULL DEFAULT 'binance',
  entrada DOUBLE PRECISION NOT NULL,
  stop_loss DOUBLE PRECISION NOT NULL,
  take_profits TEXT NOT NULL DEFAULT '[]',
  apalancamiento INTEGER NOT NULL DEFAULT 1,
  riesgo_pct DOUBLE PRECISION NOT NULL DEFAULT 1,
  nota TEXT NOT NULL DEFAULT '',
  estado VARCHAR(30) NOT NULL DEFAULT 'pendiente',
  motivo_estado TEXT NOT NULL DEFAULT '',
  vence_en TIMESTAMPTZ NOT NULL,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_senal_senales_simbolo ON senal_senales(simbolo);
CREATE INDEX IF NOT EXISTS ix_senal_senales_proveedor ON senal_senales(proveedor_id);
CREATE INDEX IF NOT EXISTS ix_senal_senales_estado ON senal_senales(estado);
CREATE TABLE IF NOT EXISTS senal_envios (
  id VARCHAR(80) PRIMARY KEY,
  senal_id VARCHAR(80) NOT NULL,
  destino_id VARCHAR(80) NOT NULL,
  destino_nombre VARCHAR(160) NOT NULL DEFAULT '',
  tipo VARCHAR(20) NOT NULL,
  estado VARCHAR(30) NOT NULL DEFAULT 'no_enviado',
  motivo TEXT NOT NULL DEFAULT '',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (senal_id, destino_id)
);
CREATE INDEX IF NOT EXISTS ix_senal_envios_senal ON senal_envios(senal_id);
CREATE TABLE IF NOT EXISTS senal_historial (
  id BIGSERIAL PRIMARY KEY,
  senal_id VARCHAR(80),
  entidad VARCHAR(30) NOT NULL,
  entidad_id VARCHAR(80) NOT NULL,
  evento VARCHAR(60) NOT NULL,
  detalle TEXT NOT NULL DEFAULT '',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_senal_historial_senal ON senal_historial(senal_id);
CREATE INDEX IF NOT EXISTS ix_senal_historial_evento ON senal_historial(evento);
