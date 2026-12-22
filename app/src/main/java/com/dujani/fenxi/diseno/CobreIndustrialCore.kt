// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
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
