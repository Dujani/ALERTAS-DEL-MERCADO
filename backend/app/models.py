from __future__ import annotations
from datetime import datetime, timezone
from sqlalchemy import Boolean, DateTime, Float, ForeignKey, Integer, String, Text, UniqueConstraint
from sqlalchemy.orm import DeclarativeBase, Mapped, mapped_column, relationship

def ahora() -> datetime:
    return datetime.now(timezone.utc)

class Base(DeclarativeBase):
    pass

class Dispositivo(Base):
    __tablename__ = "dispositivos"
    id: Mapped[int] = mapped_column(primary_key=True)
    cliente_id: Mapped[str] = mapped_column(String(128), unique=True, index=True)
    nombre: Mapped[str] = mapped_column(String(200), default="")
    plataforma: Mapped[str] = mapped_column(String(50), default="android")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora, onupdate=ahora)
    push_tokens: Mapped[list["PushToken"]] = relationship(back_populates="dispositivo", cascade="all, delete-orphan")

class PushToken(Base):
    __tablename__ = "push_tokens"
    __table_args__ = (UniqueConstraint("token", name="uq_push_token"),)
    id: Mapped[int] = mapped_column(primary_key=True)
    dispositivo_id: Mapped[int] = mapped_column(ForeignKey("dispositivos.id", ondelete="CASCADE"), index=True)
    token: Mapped[str] = mapped_column(String(4096))
    plataforma: Mapped[str] = mapped_column(String(50), default="android")
    activo: Mapped[bool] = mapped_column(Boolean, default=True)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora, onupdate=ahora)
    dispositivo: Mapped[Dispositivo] = relationship(back_populates="push_tokens")

class Regla(Base):
    __tablename__ = "reglas"
    id: Mapped[int] = mapped_column(primary_key=True)
    cliente_id: Mapped[str] = mapped_column(String(128), unique=True, index=True)
    simbolo: Mapped[str] = mapped_column(String(30), index=True)
    tipo: Mapped[str] = mapped_column(String(50))  # precio_mayor|precio_menor|variacion_pct_mayor|variacion_pct_menor
    umbral: Mapped[float] = mapped_column(Float)
    activa: Mapped[bool] = mapped_column(Boolean, default=True)
    enfriamiento_minutos: Mapped[int] = mapped_column(Integer, default=60)
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    actualizado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora, onupdate=ahora)

class Seguido(Base):
    __tablename__ = "seguidos"
    id: Mapped[int] = mapped_column(primary_key=True)
    simbolo: Mapped[str] = mapped_column(String(30), unique=True, index=True)
    nombre: Mapped[str] = mapped_column(String(200), default="")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)

class AlertaServidor(Base):
    __tablename__ = "alertas_servidor"
    id: Mapped[int] = mapped_column(primary_key=True)
    regla_cliente_id: Mapped[str | None] = mapped_column(String(128), nullable=True, index=True)
    simbolo: Mapped[str] = mapped_column(String(30), index=True)
    tipo: Mapped[str] = mapped_column(String(80))
    titulo: Mapped[str] = mapped_column(String(300))
    mensaje: Mapped[str] = mapped_column(Text, default="")
    valor: Mapped[float | None] = mapped_column(Float, nullable=True)
    umbral: Mapped[float | None] = mapped_column(Float, nullable=True)
    fuente: Mapped[str] = mapped_column(String(80), default="")
    estado: Mapped[str] = mapped_column(String(30), default="pendiente", index=True)  # pendiente|confirmada
    estado_envio: Mapped[str] = mapped_column(String(30), default="en_cola", index=True)  # en_cola|enviada|error|sin_dispositivos
    detalle_envio: Mapped[str] = mapped_column(Text, default="")
    creada_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora, index=True)
    confirmada_en: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)

class EstadoFuente(Base):
    __tablename__ = "estado_fuentes"
    id: Mapped[int] = mapped_column(primary_key=True)
    fuente: Mapped[str] = mapped_column(String(120), unique=True, index=True)
    ok: Mapped[bool] = mapped_column(Boolean, default=False)
    detalle: Mapped[str] = mapped_column(Text, default="")
    ultimo_intento_en: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    ultimo_ok_en: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    latencia_ms: Mapped[float | None] = mapped_column(Float, nullable=True)

class EjecucionTarea(Base):
    __tablename__ = "ejecuciones_tareas"
    id: Mapped[int] = mapped_column(primary_key=True)
    nombre: Mapped[str] = mapped_column(String(80), index=True)
    inicio_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
    fin_en: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    ok: Mapped[bool] = mapped_column(Boolean, default=False)
    error: Mapped[str] = mapped_column(Text, default="")
    detalle: Mapped[str] = mapped_column(Text, default="")  # JSON
    latencia_ms: Mapped[float | None] = mapped_column(Float, nullable=True)

class EventoCalendario(Base):
    __tablename__ = "eventos_calendario"
    __table_args__ = (UniqueConstraint("fuente", "fecha", "titulo", name="uq_evento"),)
    id: Mapped[int] = mapped_column(primary_key=True)
    fuente: Mapped[str] = mapped_column(String(80), index=True)
    fecha: Mapped[str] = mapped_column(String(10), index=True)  # ISO YYYY-MM-DD, solo si la fuente la da
    titulo: Mapped[str] = mapped_column(String(500))
    url: Mapped[str] = mapped_column(String(1000), default="")
    creado_en: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=ahora)
