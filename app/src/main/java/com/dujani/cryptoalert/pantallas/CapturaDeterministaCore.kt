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
