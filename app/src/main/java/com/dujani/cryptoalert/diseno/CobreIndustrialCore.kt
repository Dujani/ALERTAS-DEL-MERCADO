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
// Fase 41 opcion 3: estilo 02 cobre industrial, 48 imagenes 001-048
// pixel por pixel. HEX medidos de 001-inicio (1152x2048): fondo metal
// #121212, panel #1C1917, cobre #E88434, ambar #F5A623, texto #F3E9DC,
// verde codicia #58C94C, rojo miedo #E23B2E. Paneles octogonales
// remachados, cabecera con icono hexagonal exacto recortado de 001.
object CobreIndustrialCore {
    val pantallasCobre = DisenoDoscientosCore.pantallas200
    val salio = listOf("fondo azul 200%", "globo cabecera 200%", "acentos cian")
    val entro = listOf(
        "textura metal cobre de 001", "icono hexagonal cobre exacto de 001",
        "paleta cobre/ambar en todo el codigo", "remaches y glow cobre animado"
    )
}
