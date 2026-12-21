package com.dujani.cryptoalert

/** Fase 51: radar sin contorno con el fondo ampliado a todo
 *  el panel y campana de alertas funcional. */
object Fase51Core {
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
        "FLUJO ETF SOSOVALUE FARSIDE COINGLASS COINFLOWS THEBLOCK"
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
}
