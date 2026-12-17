from __future__ import annotations
from typing import Literal
from pydantic import BaseModel, Field

class DispositivoIn(BaseModel):
    cliente_id: str = Field(min_length=1, max_length=128)
    nombre: str = Field(default="", max_length=200)
    plataforma: str = Field(default="android", max_length=50)
    push_token: str | None = Field(default=None, max_length=4096)

class ReglaIn(BaseModel):
    cliente_id: str = Field(min_length=1, max_length=128)
    simbolo: str = Field(min_length=1, max_length=30)
    tipo: Literal["precio_mayor", "precio_menor", "variacion_pct_mayor", "variacion_pct_menor"]
    umbral: float
    activa: bool = True
    enfriamiento_minutos: int = Field(default=60, ge=0, le=10080)

class SeguidoIn(BaseModel):
    simbolo: str = Field(min_length=1, max_length=30)
    nombre: str = Field(default="", max_length=200)

class SincronizarIn(BaseModel):
    dispositivo: DispositivoIn
    reglas: list[ReglaIn] = Field(default_factory=list, max_length=500)
    seguidos: list[SeguidoIn] = Field(default_factory=list, max_length=500)

class PushTokenIn(BaseModel):
    dispositivo_id: str = Field(min_length=1, max_length=128)
    token: str = Field(min_length=1, max_length=4096)
    plataforma: str = Field(default="android", max_length=50)
