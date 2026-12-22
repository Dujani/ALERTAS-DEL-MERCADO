package com.dujani.cryptoalert.noticias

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
import com.dujani.cryptoalert.nucleo.*
import com.dujani.cryptoalert.pantallas.*
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
/**
 * Fase 29: Noticias, Estados y Riesgos reales (peor SSIM fase 28:
 * RIESGOS 0,2459, NOTICIAS 0,2489, ESTADOS 0,2602).
 * - NOTICIAS: titulo duplicado y cinco filas de filtros empujaban
 *   la primera tarjeta fuera de pantalla; referencia = buscador,
 *   Estado/Activo y estados. Filtros secundarios plegados tras el
 *   boton Filtros, sin perder opciones.
 * - RIESGOS: el panel mapa de calor/contagio ocupaba la primera
 *   pantalla y Anomalias (su referencia) quedaba bajo el pliegue,
 *   ademas del dialogo ANR de Pixel Launcher en la captura CI.
 *   El panel pasa al final del cuerpo de Anomalias.
 * - ESTADOS: se capturaba la vista previa de diseno contra la
 *   referencia de Consolidacion; ahora captura el estado general
 *   real de Consolidacion.
 */
val PANTALLAS_FASE29 = listOf("NOTICIAS", "ESTADOS", "RIESGOS")

/** Pestana real que representa ESTADOS en Consolidacion. */
const val PESTANA_ESTADOS_29 = "Consolidación"

/** Filtros de Noticias visibles sin abrir el boton Filtros. */
val FILTROS_VISIBLES_NOTICIAS_29 = listOf("Estado", "Activo")
