"""Worker programado: bucle con intervalos por tarea, sin solapar una tarea
consigo misma (un solo proceso). SIGTERM/SIGINT paran limpio."""
from __future__ import annotations
import logging, signal, time
from .config import Settings
from .db import crear_session_factory, inicializar
from .tasks import ejecutar_tarea

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")
log = logging.getLogger("crypto_backend.worker")
_parar = False

def _senal(signum, frame):  # noqa: ARG001
    global _parar
    _parar = True

def main() -> None:
    settings = Settings()
    engine, session_factory = crear_session_factory(settings.database_url)
    inicializar(engine)
    intervalos = {"precios": settings.intervalo_precios_s, "rss": settings.intervalo_rss_s,
                  "anomalias": settings.intervalo_anomalias_s, "calendario": settings.intervalo_calendario_s,
                  "fcm": settings.intervalo_fcm_s}
    signal.signal(signal.SIGTERM, _senal); signal.signal(signal.SIGINT, _senal)
    proxima = {nombre: 0.0 for nombre in intervalos}  # todas al arrancar
    log.info("Worker iniciado; intervalos=%s fcm_configurado=%s", intervalos, settings.fcm_configurado)
    while not _parar:
        ahora_mono = time.monotonic()
        for nombre, intervalo in intervalos.items():
            if _parar:
                break
            if ahora_mono >= proxima[nombre]:
                with session_factory() as session:
                    resultado = ejecutar_tarea(session, settings, nombre)
                log.info("Tarea %s ok=%s latencia_ms=%s", nombre, resultado["ok"], resultado.get("latencia_ms"))
                proxima[nombre] = time.monotonic() + max(10, intervalo)
        time.sleep(1)
    log.info("Worker detenido")

if __name__ == "__main__":
    main()
