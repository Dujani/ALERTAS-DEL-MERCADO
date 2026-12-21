-- Fase 52 Auto Trading: cuentas, credenciales cifradas, estrategias,
-- ordenes Paper, posiciones, configuracion y auditoria.
CREATE TABLE IF NOT EXISTS trading_cuentas (
  id BIGSERIAL PRIMARY KEY,
  exchange VARCHAR(30) NOT NULL UNIQUE,
  alias VARCHAR(120) NOT NULL DEFAULT '',
  estado VARCHAR(40) NOT NULL DEFAULT 'sin_validar',
  permisos TEXT NOT NULL DEFAULT '{}',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS trading_credenciales (
  id BIGSERIAL PRIMARY KEY,
  exchange VARCHAR(30) NOT NULL UNIQUE,
  cifrado TEXT NOT NULL,
  ultimos4 VARCHAR(8) NOT NULL DEFAULT '',
  sin_retiro_confirmado BOOLEAN NOT NULL DEFAULT FALSE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS trading_estrategias (
  id VARCHAR(80) PRIMARY KEY,
  nombre VARCHAR(160) NOT NULL,
  datos TEXT NOT NULL DEFAULT '{}',
  activa BOOLEAN NOT NULL DEFAULT FALSE,
  pausada BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE IF NOT EXISTS trading_ordenes (
  id VARCHAR(80) PRIMARY KEY,
  client_order_id VARCHAR(120) NOT NULL UNIQUE,
  exchange VARCHAR(30) NOT NULL,
  mercado VARCHAR(20) NOT NULL DEFAULT 'spot',
  simbolo VARCHAR(30) NOT NULL,
  lado VARCHAR(10) NOT NULL,
  tipo VARCHAR(30) NOT NULL DEFAULT 'market',
  estado VARCHAR(30) NOT NULL DEFAULT 'pendiente',
  precio DOUBLE PRECISION NOT NULL DEFAULT 0,
  monto_usd DOUBLE PRECISION NOT NULL DEFAULT 0,
  ejecutado_usd DOUBLE PRECISION NOT NULL DEFAULT 0,
  comision DOUBLE PRECISION NOT NULL DEFAULT 0,
  paper BOOLEAN NOT NULL DEFAULT TRUE,
  motivo TEXT NOT NULL DEFAULT '',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_trading_ordenes_simbolo ON trading_ordenes(simbolo);
CREATE TABLE IF NOT EXISTS trading_posiciones (
  id VARCHAR(80) PRIMARY KEY,
  exchange VARCHAR(30) NOT NULL,
  mercado VARCHAR(20) NOT NULL DEFAULT 'spot',
  simbolo VARCHAR(30) NOT NULL,
  lado VARCHAR(10) NOT NULL,
  precio_entrada DOUBLE PRECISION NOT NULL,
  cantidad DOUBLE PRECISION NOT NULL,
  monto_usd DOUBLE PRECISION NOT NULL,
  apalancamiento INTEGER NOT NULL DEFAULT 1,
  stop_loss DOUBLE PRECISION,
  take_profit DOUBLE PRECISION,
  paper BOOLEAN NOT NULL DEFAULT TRUE,
  abierta BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_trading_posiciones_simbolo ON trading_posiciones(simbolo);
CREATE TABLE IF NOT EXISTS trading_config (
  clave VARCHAR(80) PRIMARY KEY,
  valor TEXT NOT NULL DEFAULT '{}'
);
CREATE TABLE IF NOT EXISTS trading_auditoria (
  id BIGSERIAL PRIMARY KEY,
  tipo VARCHAR(60) NOT NULL,
  detalle TEXT NOT NULL DEFAULT '',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_trading_auditoria_tipo ON trading_auditoria(tipo);
