package com.dujani.cryptoalert

// Fase 41 opcion 3: estilo 02 cobre industrial, 48 imagenes 001-048
// pixel por pixel. HEX medidos de 001-inicio (1152x2048): fondo metal
// #121212, panel #1C1917, cobre #E88434, ambar #F5A623, texto #F3E9DC,
// verde codicia #58C94C, rojo miedo #E23B2E. Paneles octogonales
// remachados, cabecera con icono hexagonal exacto recortado de 001.
object Fase41Core {
    val pantallasCobre = Fase40Core.pantallas200
    val salio = listOf("fondo azul 200%", "globo cabecera 200%", "acentos cian")
    val entro = listOf(
        "textura metal cobre de 001", "icono hexagonal cobre exacto de 001",
        "paleta cobre/ambar en todo el codigo", "remaches y glow cobre animado"
    )
}
