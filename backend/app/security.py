from __future__ import annotations
import hmac
from fastapi import Header, HTTPException, Request

def exigir_token(request: Request, authorization: str | None = Header(default=None)) -> None:
    esperado: str = request.app.state.settings.api_token
    if not esperado:
        raise HTTPException(status_code=503, detail="Servidor sin CRYPTO_API_TOKEN configurado")
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Falta token Bearer")
    recibido = authorization[len("Bearer "):].strip()
    if not recibido or not hmac.compare_digest(recibido, esperado):
        raise HTTPException(status_code=401, detail="Token no valido")
