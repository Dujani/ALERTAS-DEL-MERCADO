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
// Fase 36: relieve y colores de la imagen original sobre la
// organizacion fase35 (sin moverla). Tokens HEX medidos de pixeles
// de fase01-inicio/radar/mercados/fuentes-ajustes (1008x2240,
// cuantizacion y clusters saturados, 2026-12-20):
// fondo #000C18, panel #071826, panel claro #0C2432,
// cian #2080A0..#22C8EE, verde #00E040, rojo #E02020, ambar #E08000.
val TOKENS36_HEX = mapOf(
    "fondo" to "#000C18",
    "panel" to "#071826",
    "panelClaro" to "#0C2432",
    "cian" to "#22C8EE",
    "verde" to "#22F05E",
    "rojo" to "#FF2E35",
    "ambar" to "#E08000"
)

// Motor -> donde se ve en fase01 (ruta de render real, no solo
// dependencia). SceneView/Filament solo compone en ARM64 fisico;
// en emulador x86_64 queda el radar Compose como respaldo declarado.
val MOTORES36_DONDE_SE_VEN = listOf(
    "SceneView 4.18.0 + Filament" to
        "globo PBR con anillos orbitales en el centro del RADAR DE MERCADO de Inicio (ARM64 fisico)",
    "Haze 1.7.0" to
        "cristal/blur real detras de cada Panel35 de fase01 (Inicio, Radar, Mercados, Fuentes)",
    "AGSL RuntimeShader" to
        "FondoShaderOmega: cristal, fresnel y reticula dentro de cada Panel35",
    "Relieve multicapa Compose" to
        "sombra, cristal, bisel luminoso y glow en paneles, chips, iconos y velocimetro"
)
