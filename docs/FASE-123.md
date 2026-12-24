# Fase 123: bajistas solo bajistas, fuentes y mercados seguidos

1. Bajistas solo bajistas: la direccion de ALCISTAS/BAJISTAS
   es la misma senal de la tarjeta (senalIA39 COMPRA/LARGO
   o VENTA/CORTO), no solo la variacion 24 h. Causa captura
   MSTR -15.02 % en BAJISTAS con COMPRA/LARGO alcista.
2. Activos seguidos: en lugar de 15 se muestra el numero
   real de todos los mercados seguidos (universo completo
   por lotes y bajo demanda), con cuantos tienen cotizacion
   real, en base a que se eligen (senal, noticia, volumen
   y los que busques o marques) y cuantos van de cerca.
3. Fuentes activas: conteo por fuente distinta; una fuente
   que falla una vez (429/timeout transitorio, CoinDesk
   429 verificado en vivo 2026-12-24; las 25 RSS + Kraken,
   Yahoo y alternative.me respondieron al probarlas) se
   reintenta una vez antes de declararla sin respuesta.
   Si sigue fallando se declara cual y por que en rojo,
   sin inventar que responde: 28/28 solo si todas responden.
