package com.dujani.cryptoalert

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

object Fase49Core {
    val puntos = listOf(
        "CORREGIR CIERRE AL ENTRAR A VARIAS SECCIONES",
        "TODAS LAS LETRAS EN MAYUSCULAS SIN EXCEPCION",
        "ICONOS CENTRADOS DENTRO DE SU CIRCULO",
        "QUITAR NEUTRAL DEL VELOCIMETRO",
        "QUITAR SENTIMIENTO MUY NEGATIVO EN EL MERCADO",
        "NUMERO Y MIEDO EXTREMO CON COLOR SEGUN LA BARRA"
    )
}
