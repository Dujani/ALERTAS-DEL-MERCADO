package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.graficas.*
import com.dujani.cryptoalert.ia.*
import com.dujani.cryptoalert.mercados.*
import com.dujani.cryptoalert.noticias.*
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
import androidx.compose.ui.graphics.Color

// Fase 49: correccion cierre en secciones (un solo shader AGSL
// compartido), mayusculas en todas las letras visibles, iconos
// centrados en su circulo, sin NEUTRAL ni SENTIMIENTO... y
// numero + etiqueta del velocimetro con el color de la barra.
fun colorMiedo49(valor: Int): Color = when {
    valor < 25 -> Color(0xFFF05B61)   // rojo: miedo extremo
    valor < 45 -> Color(0xFFF08A3C)   // naranja: miedo
    valor < 55 -> Color(0xFFF2B84B)   // amarillo: neutral
    valor < 75 -> Color(0xFFA8D85A)   // lima: codicia
    else -> Color(0xFF36D17A)         // verde: codicia extrema
}

object IconosGraficaCore {
    val puntos = listOf(
        "CORREGIR CIERRE AL ENTRAR A VARIAS SECCIONES",
        "TODAS LAS LETRAS EN MAYUSCULAS SIN EXCEPCION",
        "ICONOS CENTRADOS DENTRO DE SU CIRCULO",
        "QUITAR NEUTRAL DEL VELOCIMETRO",
        "QUITAR SENTIMIENTO MUY NEGATIVO EN EL MERCADO",
        "NUMERO Y MIEDO EXTREMO CON COLOR SEGUN LA BARRA",
        "ICONOS ORIGINALES AUTOMATICOS ESTILO BTC ETH SOL",
        "GRAFICAS EN BARRAS ROJAS BAJISTAS Y VERDES ALCISTAS",
        "RADAR COMO LA IMAGEN DE REFERENCIA",
        "ICONOS DE DISENO METALICOS EN TODA LA APLICACION"
    )
}


/** Fase 49 (ampliacion): icono original automatico por activo.
 *  Detecta el activo por simbolo o nombre (NVDA/NVIDIA incluido)
 *  y devuelve su glifo y color de marca para dibujarlo en el
 *  mismo circulo metalico de BTC/ETH/SOL. Al activarse una
 *  funcion de ese activo, el icono aparece solo, sin generico. */
data class IconoActivo49(val simbolo: String, val glifo: String,
                         val color: Color, val ojoNvidia: Boolean = false)

fun iconoActivo49(simboloONombre: String): IconoActivo49 {
    val limpio = simboloONombre.uppercase()
        .replace("/USDT", "").replace("/USD", "").trim()
    val clave = when {
        "NVIDIA" in limpio || limpio == "NVDA" -> "NVDA"
        "BITCOIN" in limpio -> "BTC"
        "ETHEREUM" in limpio -> "ETH"
        "SOLANA" in limpio -> "SOL"
        "TETHER" in limpio -> "USDT"
        else -> limpio.substringBefore(" ").substringBefore("·").trim()
    }
    return when (clave) {
        "BTC" -> IconoActivo49(clave, "₿", Color(0xFFF7931A))
        "ETH" -> IconoActivo49(clave, "◆", Color(0xFF8A9CFF))
        "SOL" -> IconoActivo49(clave, "≡", Color(0xFF9945FF))
        "USDT" -> IconoActivo49(clave, "₮", Color(0xFF26A17B))
        "USDC" -> IconoActivo49(clave, "$", Color(0xFF2775CA))
        "XRP" -> IconoActivo49(clave, "✕", Color(0xFFE7EDF3))
        "XLM" -> IconoActivo49(clave, "✦", Color(0xFF7D00FF))
        "ADA", "CARDANO" -> IconoActivo49("ADA", "✳", Color(0xFF3468D1))
        "HBAR" -> IconoActivo49(clave, "ℏ", Color(0xFF00E5A0))
        "NVDA" -> IconoActivo49(clave, "", Color(0xFF76B900), ojoNvidia = true)
        "AAPL", "APPLE" -> IconoActivo49("AAPL", "", Color(0xFFE7EDF3))
        "TSLA", "TESLA" -> IconoActivo49("TSLA", "T", Color(0xFFE82127))
        "MSFT", "MICROSOFT" -> IconoActivo49("MSFT", "▦", Color(0xFF00A4EF))
        "AMZN", "AMAZON" -> IconoActivo49("AMZN", "a", Color(0xFFFF9900))
        "GOOGL", "GOOG", "GOOGLE", "ALPHABET" -> IconoActivo49("GOOGL", "G", Color(0xFF4285F4))
        "META" -> IconoActivo49(clave, "∞", Color(0xFF0082FB))
        "ORO", "GOLD", "XAU" -> IconoActivo49("ORO", "Au", Color(0xFFF2B84B))
        "PLATA", "SILVER", "XAG" -> IconoActivo49("PLATA", "Ag", Color(0xFFC0C8D4))
        "WTI", "PETROLEO", "OIL" -> IconoActivo49("WTI", "WTI", Color(0xFF9AA8B6))
        "NASDAQ", "NDX" -> IconoActivo49("NASDAQ", "N", Color(0xFF48A9E8))
        "S&P 500", "SP500", "SPX" -> IconoActivo49("SP500", "S", Color(0xFFE7EDF3))
        "USD", "DXY" -> IconoActivo49("USD", "$", Color(0xFF36D17A))
        "MXN", "USD/MXN" -> IconoActivo49("MXN", "MXN", Color(0xFF36D17A)) // Fase 71: solo MXN, sin $MXN
        else -> IconoActivo49(clave, clave.take(2).ifBlank { "?" }, Color(0xFFF2B84B))
    }
}

/** Colores exactos pedidos: rojo del -2.21 % y verde del SIN DATO. */
val RojoGrafica49 = Color(0xFFF05B61)
val VerdeGrafica49 = Color(0xFF36D17A)
fun colorBarra49(sube: Boolean): Color = if (sube) VerdeGrafica49 else RojoGrafica49
