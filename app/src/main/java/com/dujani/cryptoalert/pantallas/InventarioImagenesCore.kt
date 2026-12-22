package com.dujani.cryptoalert.pantallas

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
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
// Fase 37: inventario de las imagenes fase02 del ZIP (1008x2240) y
// recreacion total de fase01-inicio. Colores HEX medidos de pixeles:
// fondo #000C18, panel #071826/#0C2432, cian #22C8EE, verde #22F05E,
// rojo #FF2E35, ambar #FFC02E, naranja #FF7A00, azul #2E9BFF.
// Entra: Centro de Alertas (niveles/puntuacion/resumen/activas),
// Reglas (precio/variacion/volumen/enfriamiento), Detalle (grafico/
// evidencias/desglose) y Seguimiento (linea de tiempo 6 hitos).
// Sale de Inicio: globo 3D y cuadro negro (no estan en la imagen).
val IMAGENES_FASE37 = listOf(
    "fase01-inicio", "fase02-alertas", "fase02-reglas",
    "fase02-detalle-alerta", "fase02-seguimiento"
)

fun etiquetaHito37(minutos: Int): String = when {
    minutos < 60 -> "+$minutos MINUTOS"
    minutos == 60 -> "+60 MINUTOS"
    minutos < 1440 -> "+${minutos / 60} HORAS"
    else -> "+24 HORAS"
}

