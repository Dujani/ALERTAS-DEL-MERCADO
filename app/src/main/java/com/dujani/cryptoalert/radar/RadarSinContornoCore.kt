package com.dujani.cryptoalert.radar

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
/** Fase 51: radar sin contorno con el fondo ampliado a todo
 *  el panel y campana de alertas funcional. */
object RadarSinContornoCore {
    val puntos = listOf(
        "CONTAGIO CON EL MISMO DISENO DE RADAR QUE ANOMALIAS",
        "RADAR SIN CONTORNO DEL CIRCULO EN CONTAGIO Y ANOMALIAS",
        "FONDO DEL RADAR AMPLIADO A TODO EL CONTORNO DEL PANEL",
        "CAMPANA DE ALERTAS FUNCIONAL PARA VER LAS DISPARADAS",
        "ALERTAS DISPARADAS LISTADAS Y TOCABLES EN ALERTAS",
        "FIREBASE INTEGRADO PROYECTO ALERTAS DE MERCADO",
        "NOMBRE ALERTAS DEL MERCADO",
        "REPOSITORIO ALERTAS-DEL-MERCADO",
        "ACTUALIZACION ALPHA BETA RELEASE ESTABLE SIN EXCEPCION",
        "SECCIONES INDUSTRIAL SIN AZUL VERDOSO",
        "19 LINKS PROVEEDORES Y EXPLORADORES API PUBLICA",
        "FLUJO ETF SOSOVALUE FARSIDE COINGLASS COINFLOWS THEBLOCK",
        "REGIONES 29 LINKS FUENTES MUNDIALES",
        "CALENDARIO 42 LINKS MEXICO EEUU INTERNACIONALES"
    )
    const val radarSinContorno = true
    const val fondoAmpliadoAlPanel = true
    const val destinoCampana = "006"

    /** La insignia de la campana cuenta alertas disparadas;
     *  esas mismas deben verse en la pantalla de alertas. */
    fun insigniaCampana51(disparadas: Int): Int = disparadas.coerceAtLeast(0)

    fun disparadasVisibles51(filtro: String): Boolean =
        filtro == "Todas" || filtro == "Disparadas"

    /** Canal de la release, sin excepcion: Alpha, Beta,
     *  Release o Estable segun etiqueta, nombre o notas. */
    fun canal51(etiqueta: String, nombre: String = "", notas: String = ""): String {
        val t = "$etiqueta $nombre $notas".lowercase()
        return when {
            "alpha" in t || "alfa" in t -> "ALPHA"
            "beta" in t -> "BETA"
            "estable" in t || "stable" in t -> "ESTABLE"
            else -> "RELEASE"
        }
    }

    /** Tamano legible de la version nueva. */
    fun tamano51(bytes: Long): String = when {
        bytes <= 0 -> "SIN DATO"
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(java.util.Locale.US, "%.1f MB", bytes / 1048576.0)
    }

    /** Avisarme desactivado: no avisa hasta comprobar a mano. */
    fun debeAvisar51(avisarme: Boolean, comprobacionManual: Boolean): Boolean =
        avisarme || comprobacionManual

    /** 19 links: proveedores y exploradores con API publica.
     *  pideClave: donde la API pide clave, se guarda cifrada
     *  en el telefono; sin clave no se consulta ni se finge. */
    data class Enlace51(
        val id: String, val nombre: String, val tipo: String,
        val aporta: String, val link: String, val api: String,
        val pideClave: Boolean
    )

    val enlaces19: List<Enlace51> = listOf(
        Enlace51("arkham", "Arkham", "PROVEEDOR",
            "Etiquetas de entidades y wallets",
            "https://arkm.com", "https://arkm.com/api/docs", true),
        Enlace51("whalealert", "Whale Alert", "PROVEEDOR",
            "Transferencias grandes multi-red",
            "https://whale-alert.io",
            "https://developer.whale-alert.io/api-account/documentation", true),
        Enlace51("lookonchain", "Lookonchain", "PROVEEDOR",
            "Smart money seguido por analistas; sin API publica verificada",
            "https://www.lookonchain.com", "https://www.lookonchain.com", false),
        Enlace51("nansen", "Nansen", "PROVEEDOR",
            "Smart money y flujos por wallet",
            "https://www.nansen.ai", "https://docs.nansen.ai", true),
        Enlace51("coinglass", "CoinGlass", "PROVEEDOR",
            "Derivados, liquidaciones y flujos",
            "https://www.coinglass.com", "https://docs.coinglass.com", true),
        Enlace51("cryptoquant", "CryptoQuant", "PROVEEDOR",
            "Flujos exchange y reservas on-chain",
            "https://cryptoquant.com", "https://docs.cryptoquant.com", true),
        Enlace51("santiment", "Santiment", "PROVEEDOR",
            "Ballenas, sentimiento y metricas sociales",
            "https://santiment.net",
            "https://academy.santiment.net/sanapi/accessing-the-api", true),
        Enlace51("dexcheck", "DexCheck", "PROVEEDOR",
            "Wallets DEX y rastreo on-chain",
            "https://dexcheck.ai",
            "https://dexcheck.readme.io/docs/dexcheck-api-overview", true),
        Enlace51("glassnode", "Glassnode", "PROVEEDOR",
            "Datos en cadena institucionales",
            "https://glassnode.com", "https://docs.glassnode.com", true),
        Enlace51("etherscan", "Etherscan", "EXPLORADOR",
            "Ethereum: bloques, wallets y contratos",
            "https://etherscan.io", "https://etherscan.io/apis", true),
        Enlace51("bscscan", "BscScan", "EXPLORADOR",
            "BNB Chain: bloques, wallets y contratos",
            "https://bscscan.com", "https://bscscan.com/apis", true),
        Enlace51("polygonscan", "PolygonScan", "EXPLORADOR",
            "Polygon: bloques, wallets y contratos",
            "https://polygonscan.com", "https://polygonscan.com/apis", true),
        Enlace51("arbiscan", "Arbiscan", "EXPLORADOR",
            "Arbitrum: bloques, wallets y contratos",
            "https://arbiscan.io", "https://arbiscan.io/apis", true),
        Enlace51("basescan", "BaseScan", "EXPLORADOR",
            "Base: bloques, wallets y contratos",
            "https://basescan.org", "https://basescan.org/apis", true),
        Enlace51("solscan", "Solscan", "EXPLORADOR",
            "Solana: cuentas, tokens y transacciones",
            "https://solscan.io", "https://docs.solscan.io", true),
        Enlace51("blockchair", "Blockchair", "EXPLORADOR",
            "Multi-red: BTC, ETH y mas, API publica",
            "https://blockchair.com", "https://blockchair.com/api/docs", true),
        Enlace51("blockchaincom", "Blockchain.com", "EXPLORADOR",
            "Bitcoin y Ethereum, API publica",
            "https://www.blockchain.com/explorer",
            "https://www.blockchain.com/api", false),
        Enlace51("blockstream", "Blockstream", "EXPLORADOR",
            "Bitcoin y Liquid, API publica Esplora",
            "https://blockstream.info",
            "https://github.com/Blockstream/esplora/blob/master/API.md", false),
        Enlace51("tronscan", "TronScan", "EXPLORADOR",
            "Tron: cuentas, tokens y transacciones",
            "https://tronscan.org", "https://developers.tron.network", true)
    )
    /** Fuentes de flujo ETF pedidas: link + API/docs y
     *  clave cifrada donde la API la pide. Sin clave o sin
     *  API publica verificada no se inventa el flujo. */
    val fuentesEtf51: List<Enlace51> = listOf(
        Enlace51("sosovalue", "SoSoValue", "FLUJO ETF",
            "Entradas y salidas ETF BTC y ETH",
            "https://sosovalue.com", "https://sosovalue.com", false),
        Enlace51("farside", "Farside Investors", "FLUJO ETF",
            "Tablas diarias por fondo BTC y ETH",
            "https://farside.co.uk", "https://farside.co.uk", false),
        Enlace51("farside-btc", "BTC ETF Farside", "FLUJO ETF",
            "Flujo diario ETF Bitcoin por fondo",
            "https://farside.co.uk/btc", "https://farside.co.uk/btc", false),
        Enlace51("farside-eth", "ETH ETF Farside", "FLUJO ETF",
            "Flujo diario ETF Ethereum por fondo",
            "https://farside.co.uk/eth", "https://farside.co.uk/eth", false),
        Enlace51("coinglass-etf", "CoinGlass ETF", "FLUJO ETF",
            "Flujos ETF y derivados; API con clave",
            "https://www.coinglass.com", "https://docs.coinglass.com", true),
        Enlace51("coinflows", "CoinFlows", "FLUJO ETF",
            "Flujos ETF BTC y ETH en tiempo real",
            "https://coinflows.org", "https://coinflows.org", false),
        Enlace51("theblock", "The Block", "FLUJO ETF",
            "Datos e investigacion institucional ETF",
            "https://www.theblock.co", "https://www.theblock.co", false),
        Enlace51("glassnode-etf", "Glassnode", "FLUJO ETF",
            "On-chain institucional; API con clave",
            "https://glassnode.com", "https://docs.glassnode.com", true),
        Enlace51("arkham-etf", "Arkham", "FLUJO ETF",
            "Entidades y billeteras ETF; API con clave",
            "https://arkm.com", "https://arkm.com/api/docs", true)
    )
    /** Regiones: 29 links de fuentes mundiales. Clave
     *  cifrada donde la API la pide; sin clave o sin API
     *  publica verificada no se inventa sentimiento. */
    val enlacesRegiones29: List<Enlace51> = listOf(
        Enlace51("chainalysis", "Chainalysis", "REGIONES",
            "Adopcion cripto por pais y region",
            "https://www.chainalysis.com", "https://www.chainalysis.com", false),
        Enlace51("trm", "TRM Labs", "REGIONES",
            "Riesgo y cumplimiento on-chain",
            "https://www.trmlabs.com", "https://www.trmlabs.com", false),
        Enlace51("allium", "Allium", "REGIONES",
            "Datos blockchain empresariales; API con clave",
            "https://allium.so", "https://docs.allium.so", true),
        Enlace51("crystal", "Crystal", "REGIONES",
            "Analitica blockchain y riesgo",
            "https://crystalblockchain.com", "https://crystalblockchain.com", false),
        Enlace51("elliptic", "Elliptic", "REGIONES",
            "Riesgo cripto por jurisdiccion; API con clave",
            "https://www.elliptic.co", "https://www.elliptic.co", true),
        Enlace51("coindance", "Coin Dance", "REGIONES",
            "Estadisticas Bitcoin por pais",
            "https://coin.dance", "https://coin.dance", false),
        Enlace51("google-trends", "Google Trends", "REGIONES",
            "Interes de busqueda por region",
            "https://trends.google.com", "https://trends.google.com", false),
        Enlace51("similarweb", "Similarweb", "REGIONES",
            "Trafico web por pais; API con clave",
            "https://www.similarweb.com", "https://www.similarweb.com", true),
        Enlace51("gdelt", "GDELT", "REGIONES",
            "Noticias y eventos mundiales, API publica",
            "https://www.gdeltproject.org", "https://www.gdeltproject.org", false),
        Enlace51("acled", "ACLED", "REGIONES",
            "Conflictos y eventos por region; API con clave",
            "https://acleddata.com", "https://acleddata.com", true),
        Enlace51("kaiko", "Kaiko", "REGIONES",
            "Datos de mercado institucionales; API con clave",
            "https://www.kaiko.com", "https://www.kaiko.com", true),
        Enlace51("coinmetrics", "Coin Metrics", "REGIONES",
            "Metricas on-chain y de mercado; API con clave",
            "https://coinmetrics.io", "https://docs.coinmetrics.io", true),
        Enlace51("ccdata", "CCData", "REGIONES",
            "Datos cripto CryptoCompare; API con clave",
            "https://www.ccdata.io", "https://www.ccdata.io", true),
        Enlace51("coingecko", "CoinGecko", "REGIONES",
            "Mercado cripto mundial; API con clave",
            "https://www.coingecko.com", "https://docs.coingecko.com", true),
        Enlace51("coinmarketcap", "CoinMarketCap", "REGIONES",
            "Mercado cripto mundial; API con clave",
            "https://coinmarketcap.com", "https://coinmarketcap.com/api", true),
        Enlace51("defillama", "DefiLlama", "REGIONES",
            "TVL DeFi por cadena y region, API publica",
            "https://defillama.com", "https://defillama.com/docs/api", false),
        Enlace51("dune", "Dune", "REGIONES",
            "Consultas on-chain; API con clave",
            "https://dune.com", "https://docs.dune.com", true),
        Enlace51("fmi", "FMI", "REGIONES",
            "Fondo Monetario Internacional, datos por pais",
            "https://www.imf.org", "https://www.imf.org/en/Data", false),
        Enlace51("banco-mundial", "Banco Mundial", "REGIONES",
            "Indicadores por pais, API publica",
            "https://www.worldbank.org", "https://datahelpdesk.worldbank.org", false),
        Enlace51("ocde", "OCDE", "REGIONES",
            "Datos economicos paises OCDE, API publica",
            "https://www.oecd.org", "https://www.oecd.org/en/data.html", false),
        Enlace51("bis", "BIS", "REGIONES",
            "Banco de Pagos Internacionales, estadisticas",
            "https://www.bis.org", "https://www.bis.org/statistics", false),
        Enlace51("fred", "FRED", "REGIONES",
            "Series economicas Fed St Louis; API con clave",
            "https://fred.stlouisfed.org",
            "https://fred.stlouisfed.org/docs/api/fred", true),
        Enlace51("unctad", "UNCTAD", "REGIONES",
            "Comercio y desarrollo por pais",
            "https://unctad.org", "https://unctad.org/statistics", false),
        Enlace51("wto", "WTO", "REGIONES",
            "Organizacion Mundial del Comercio, datos",
            "https://www.wto.org", "https://www.wto.org/english/res_e/statis_e/statis_e.htm", false),
        Enlace51("eurostat", "Eurostat", "REGIONES",
            "Estadisticas Union Europea, API publica",
            "https://ec.europa.eu/eurostat",
            "https://ec.europa.eu/eurostat/web/main/data/web-services", false),
        Enlace51("bea", "BEA", "REGIONES",
            "PIB y cuentas de EE UU; API con clave",
            "https://www.bea.gov", "https://apps.bea.gov/api", true),
        Enlace51("bls", "BLS", "REGIONES",
            "Empleo e inflacion EE UU; API con clave",
            "https://www.bls.gov", "https://www.bls.gov/developers", true),
        Enlace51("banxico", "Banxico", "REGIONES",
            "Banco de Mexico, series; API con clave",
            "https://www.banxico.org.mx",
            "https://www.banxico.org.mx/SieAPIRest/service/v1", true),
        Enlace51("inegi", "INEGI", "REGIONES",
            "Estadisticas de Mexico; API con clave",
            "https://www.inegi.org.mx",
            "https://www.inegi.org.mx/servicios/api_indicadores.html", true)
    )
    /** Calendario: 42 links Mexico, EEUU, internacionales
     *  y complementarios. Clave cifrada donde la API la
     *  pide; sin fuente verificada no se inventan eventos. */
    val enlacesCalendario42: List<Enlace51> = listOf(
        Enlace51("banxico-cal", "Banxico", "MEXICO",
            "Politica monetaria y series",
            "https://www.banxico.org.mx", "https://www.banxico.org.mx/SieAPIRest/service/v1", true),
        Enlace51("inegi-cal", "INEGI", "MEXICO",
            "Inflacion, PIB y empleo Mexico",
            "https://www.inegi.org.mx", "https://www.inegi.org.mx/servicios/api_indicadores.html", true),
        Enlace51("shcp", "SHCP", "MEXICO",
            "Hacienda y deuda publica",
            "https://www.gob.mx/shcp", "https://www.gob.mx/shcp", false),
        Enlace51("bmv", "BMV", "MEXICO",
            "Bolsa Mexicana de Valores",
            "https://www.bmv.com.mx", "https://www.bmv.com.mx", false),
        Enlace51("biva", "BIVA", "MEXICO",
            "Bolsa Institucional de Valores",
            "https://biva.mx", "https://biva.mx", false),
        Enlace51("dof", "DOF", "MEXICO",
            "Diario Oficial de la Federacion",
            "https://www.dof.gob.mx", "https://www.dof.gob.mx", false),
        Enlace51("sener", "SENER", "MEXICO",
            "Energia Mexico",
            "https://www.gob.mx/sener", "https://www.gob.mx/sener", false),
        Enlace51("sat", "SAT", "MEXICO",
            "Impuestos y recaudacion",
            "https://www.sat.gob.mx", "https://www.sat.gob.mx", false),
        Enlace51("cetes", "Cetes Directo", "MEXICO",
            "Subastas y tasas Cetes",
            "https://www.cetesdirecto.com", "https://www.cetesdirecto.com", false),
        Enlace51("conasami", "CONASAMI", "MEXICO",
            "Salario minimo Mexico",
            "https://www.gob.mx/conasami", "https://www.gob.mx/conasami", false),
        Enlace51("fed", "Reserva Federal", "EEUU",
            "FOMC y politica monetaria",
            "https://www.federalreserve.gov", "https://www.federalreserve.gov", false),
        Enlace51("bls-cal", "BLS", "EEUU",
            "Empleo e inflacion EEUU",
            "https://www.bls.gov", "https://www.bls.gov/developers", true),
        Enlace51("bea-cal", "BEA", "EEUU",
            "PIB y PCE EEUU",
            "https://www.bea.gov", "https://apps.bea.gov/api", true),
        Enlace51("census", "Census Bureau", "EEUU",
            "Ventas minoristas y vivienda",
            "https://www.census.gov", "https://www.census.gov/data/developers.html", true),
        Enlace51("treasury", "Tesoro EEUU", "EEUU",
            "Subastas y rendimientos",
            "https://home.treasury.gov", "https://home.treasury.gov", false),
        Enlace51("sec", "SEC", "EEUU",
            "Regulacion y filings ETF",
            "https://www.sec.gov", "https://www.sec.gov", false),
        Enlace51("cftc", "CFTC", "EEUU",
            "Futuros y posicionamiento COT",
            "https://www.cftc.gov", "https://www.cftc.gov", false),
        Enlace51("eia", "EIA", "EEUU",
            "Inventarios petroleo y energia",
            "https://www.eia.gov", "https://www.eia.gov/opendata", true),
        Enlace51("fred-cal", "FRED", "EEUU",
            "Series economicas Fed St Louis",
            "https://fred.stlouisfed.org", "https://fred.stlouisfed.org/docs/api/fred", true),
        Enlace51("atlanta-fed", "Atlanta Fed", "EEUU",
            "GDPNow crecimiento EEUU",
            "https://www.atlantafed.org", "https://www.atlantafed.org", false),
        Enlace51("ny-fed", "New York Fed", "EEUU",
            "Mercados y expectativas",
            "https://www.newyorkfed.org", "https://www.newyorkfed.org", false),
        Enlace51("cleveland-fed", "Cleveland Fed", "EEUU",
            "Inflacion esperada y nowcast",
            "https://www.clevelandfed.org", "https://www.clevelandfed.org", false),
        Enlace51("chicago-fed", "Chicago Fed", "EEUU",
            "Actividad nacional CFNAI",
            "https://www.chicagofed.org", "https://www.chicagofed.org", false),
        Enlace51("dallas-fed", "Dallas Fed", "EEUU",
            "Manufactura y energia Texas",
            "https://www.dallasfed.org", "https://www.dallasfed.org", false),
        Enlace51("bce", "BCE", "INTERNACIONAL",
            "Banco Central Europeo",
            "https://www.ecb.europa.eu", "https://www.ecb.europa.eu", false),
        Enlace51("eurostat-cal", "Eurostat", "INTERNACIONAL",
            "Datos Union Europea",
            "https://ec.europa.eu/eurostat", "https://ec.europa.eu/eurostat/web/main/data/web-services", false),
        Enlace51("boe", "Banco de Inglaterra", "INTERNACIONAL",
            "Politica monetaria Reino Unido",
            "https://www.bankofengland.co.uk", "https://www.bankofengland.co.uk", false),
        Enlace51("boj", "Banco de Japon", "INTERNACIONAL",
            "Politica monetaria Japon",
            "https://www.boj.or.jp/en", "https://www.boj.or.jp/en", false),
        Enlace51("boc", "Banco de Canada", "INTERNACIONAL",
            "Politica monetaria Canada",
            "https://www.bankofcanada.ca", "https://www.bankofcanada.ca", false),
        Enlace51("rba", "RBA Australia", "INTERNACIONAL",
            "Politica monetaria Australia",
            "https://www.rba.gov.au", "https://www.rba.gov.au", false),
        Enlace51("snb", "Banco Suizo SNB", "INTERNACIONAL",
            "Politica monetaria Suiza",
            "https://www.snb.ch/en", "https://www.snb.ch/en", false),
        Enlace51("fmi-cal", "FMI", "INTERNACIONAL",
            "Perspectivas mundiales WEO",
            "https://www.imf.org", "https://www.imf.org/en/Data", false),
        Enlace51("banco-mundial-cal", "Banco Mundial", "INTERNACIONAL",
            "Indicadores por pais",
            "https://www.worldbank.org", "https://datahelpdesk.worldbank.org", false),
        Enlace51("ocde-cal", "OCDE", "INTERNACIONAL",
            "Datos paises OCDE",
            "https://www.oecd.org", "https://www.oecd.org/en/data.html", false),
        Enlace51("bis-cal", "BIS", "INTERNACIONAL",
            "Estadisticas bancos centrales",
            "https://www.bis.org", "https://www.bis.org/statistics", false),
        Enlace51("opep", "OPEP", "INTERNACIONAL",
            "Petroleo y cuotas OPEP",
            "https://www.opec.org", "https://www.opec.org", false),
        Enlace51("investing-cal", "Investing Calendario", "COMPLEMENTARIO",
            "Calendario economico mundial",
            "https://www.investing.com/economic-calendar", "https://www.investing.com/economic-calendar", false),
        Enlace51("tradingeconomics", "Trading Economics", "COMPLEMENTARIO",
            "Calendario y API con clave",
            "https://tradingeconomics.com", "https://docs.tradingeconomics.com", true),
        Enlace51("fxstreet-cal", "FXStreet Calendario", "COMPLEMENTARIO",
            "Calendario economico FX",
            "https://www.fxstreet.com/economic-calendar", "https://www.fxstreet.com/economic-calendar", false),
        Enlace51("forexfactory", "Forex Factory", "COMPLEMENTARIO",
            "Calendario economico forex",
            "https://www.forexfactory.com/calendar", "https://www.forexfactory.com/calendar", false),
        Enlace51("dailyfx-cal", "DailyFX Calendario", "COMPLEMENTARIO",
            "Calendario economico DailyFX",
            "https://www.dailyfx.com/economic-calendar", "https://www.dailyfx.com/economic-calendar", false),
        Enlace51("nasdaq-cal", "Nasdaq Calendario", "COMPLEMENTARIO",
            "Resultados y eventos EEUU",
            "https://www.nasdaq.com/market-activity/earnings", "https://www.nasdaq.com", false)
    )
}
