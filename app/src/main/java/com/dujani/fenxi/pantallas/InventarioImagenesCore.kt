// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.pantallas

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*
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

