<!-- © 2026 Dujani. Todos los derechos reservados. -->

# Fase 148 — Fuentes externas ETF sin repetir

Versión 1.5.2 Alfa, versionCode 149. Rama
`fase148-fuentes` desde fase 147.

Un punto autorizado por Dujani el 2026-12-25, todo
detallado sin resumir nada:

1. **Lista unificada** — Farside Investors, SoSoValue,
   CoinGlass, The Block, Bloomberg ETF, ETF.com, VettaFi,
   Nasdaq, NYSE, iShares, Vanguard, CME, Deribit, Binance,
   Bybit, OCC, Arkham, Glassnode, CryptoQuant, Kaiko,
   CoinShares, Bitwise, Grayscale, Fidelity, BlackRock,
   SEC EDGAR, FINRA, Cboe, Nasdaq Trader, NYSE TAQ, Tiingo,
   Polygon, Alpha Vantage, OKX, Hyperliquid, Laevitas,
   Velo Data, Whale Alert, Nansen, Etherscan,
   Blockchain.com, verificar gratuitas e implementar sin
   repetir ya implementadas.
   - Ya implementadas antes (no repetidas): Farside y
     SoSoValue en catálogo de APIs, CoinGlass/Arkham/
     Glassnode/CryptoQuant/Whale Alert/Nansen/Etherscan en
     catálogo y proveedores de ballenas, The Block en
     noticias RSS, Binance y Bybit en exchanges, y
     Blockchain.com en ballenas públicas.
   - Verificadas gratuitas sin clave el 2026-12-25 y
     conectadas de verdad a las mini ventanas de la
     gráfica (`FuentesExternas148`, caché 5 minutos, red
     en segundo plano, sin dato = sin señal):
     Farside Investors flujo neto diario ETF BTC/ETH →
     FONDOS/ETF COMPRA/VENTA en la vela activa;
     Deribit opciones BTC/ETH interés abierto call/put →
     DERIVADOS COMPRA/VENTA probable (OI con retraso de
     8 h declarado por Deribit); OKX perpetuo del símbolo
     funding + interés abierto → DERIVADOS; Hyperliquid
     perpetuo funding por hora + interés abierto →
     DERIVADOS. Una mini ventana por tipo con las fuentes
     combinadas en la evidencia.
   - El resto de la lista que faltaba entra al catálogo de
     APIs y al administrador de gratuitas con su acceso
     real declarado: públicas sin clave (iShares,
     Vanguard, CoinShares, Bitwise, Grayscale, Fidelity,
     BlackRock, SEC EDGAR, Blockchain.com) y con clave o
     pago (Bloomberg ETF, ETF.com, VettaFi, Nasdaq, NYSE,
     CME, OCC, Kaiko, FINRA, Cboe, Nasdaq Trader, NYSE
     TAQ, Tiingo, Polygon, Alpha Vantage, Laevitas, Velo
     Data) como PRÓXIMAMENTE sin fingir datos ni activar
     nada de pago sin autorización de Dujani.

Dónde: `graficas/FuentesExternas148.kt`,
`diseno/PrimitivasPantallasUi.kt`, `apis/CatalogoApis.kt`,
`apis/ApisGratuitas.kt`. Prueba nueva `Fase148Test`.

Honesto: no perfecto ni 1:1; falta su comprobación en el
RedMagic (mini ventanas FONDOS/ETF y DERIVADOS en BTC/ETH
y perpetuos en otros símbolos) y su captura manda.
