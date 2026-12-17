from __future__ import annotations
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from .models import Base

def crear_engine(database_url: str):
    kwargs = {}
    if database_url.startswith("sqlite"):
        kwargs["connect_args"] = {"check_same_thread": False}
    else:
        kwargs.update(pool_pre_ping=True, pool_size=5, max_overflow=5)
    return create_engine(database_url, **kwargs)

def crear_session_factory(database_url: str):
    engine = crear_engine(database_url)
    return engine, sessionmaker(bind=engine, expire_on_commit=False)

def inicializar(engine) -> None:
    """Migraciones versionadas en PostgreSQL; create_all en SQLite (pruebas/dev)."""
    from .migrations import aplicar_migraciones
    aplicar_migraciones(engine)
