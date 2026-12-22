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
/**
 * Fase 30: captura CI determinista de Inicio y Oportunidades.
 * La maqueta (extra "ejemplo"=true, solo CI) usa reloj fijo y los
 * mismos datos de la referencia; en uso real nunca se activa y la
 * app muestra datos reales con su hora real.
 */
val PANTALLAS_FASE30 = listOf("INICIO", "OPORTUNIDADES")

/** Instante fijo de la maqueta CI: 2026-12-19 18:00 America/Mexico_City. */
const val AHORA_CAPTURA_30: Long = 1_797_724_800_000L

/** Reloj de la interfaz: fijo solo en captura CI, real en uso normal. */
fun ahoraUi30(): Long =
    if (ModoCaptura.activo) AHORA_CAPTURA_30 else System.currentTimeMillis()
