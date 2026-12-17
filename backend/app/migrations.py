from __future__ import annotations
import pathlib
from sqlalchemy import text
from .models import Base

DIR = pathlib.Path(__file__).resolve().parent.parent / "migrations"

def aplicar_migraciones(engine) -> list[str]:
    """Idempotente: registra versiones en esquema_migraciones y no reaplica.

    PostgreSQL: ejecuta los .sql versionados (fuente de verdad en produccion).
    SQLite (pruebas/dev local): create_all desde los modelos y registra las
    mismas versiones, porque el SQL usa BIGSERIAL/TIMESTAMPTZ de PostgreSQL.
    """
    archivos = sorted(DIR.glob("*.sql"))
    aplicadas: list[str] = []
    with engine.begin() as conn:
        conn.execute(text("CREATE TABLE IF NOT EXISTS esquema_migraciones (version VARCHAR(200) PRIMARY KEY, aplicada_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"))
        hechas = {r[0] for r in conn.execute(text("SELECT version FROM esquema_migraciones"))}
        pendientes = [a for a in archivos if a.stem not in hechas]
        if not pendientes:
            return aplicadas
        if engine.dialect.name == "sqlite":
            # create_all necesita su propia conexion/transaccion
            pass
        else:
            for a in pendientes:
                for sentencia in a.read_text(encoding="utf-8").split(";\n"):
                    s = sentencia.strip()
                    # quitar comentarios de linea para no ejecutar solo comentarios
                    lineas = [l for l in s.splitlines() if not l.strip().startswith("--")]
                    if "".join(lineas).strip():
                        conn.execute(text(s))
                conn.execute(text("INSERT INTO esquema_migraciones(version) VALUES (:v)"), {"v": a.stem})
                aplicadas.append(a.stem)
            return aplicadas
    if engine.dialect.name == "sqlite":
        Base.metadata.create_all(engine)
        with engine.begin() as conn:
            hechas = {r[0] for r in conn.execute(text("SELECT version FROM esquema_migraciones"))}
            for a in archivos:
                if a.stem not in hechas:
                    conn.execute(text("INSERT INTO esquema_migraciones(version) VALUES (:v)"), {"v": a.stem})
                    aplicadas.append(a.stem)
    return aplicadas

if __name__ == "__main__":
    from .config import Settings
    from .db import crear_engine
    eng = crear_engine(Settings().database_url)
    print("migraciones aplicadas:", aplicar_migraciones(eng) or "ninguna (ya al dia)")
