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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Fase 47: acentos globales del prompt maestro. Los nombres
// historicos se conservan para no tocar llamadas ni acciones:
// Cobre41 ahora es el azul tecnico y Ambar41 la advertencia.
val Cobre41 = IndustrialRetrofuturistaCore.azulTecnico
val Ambar41 = IndustrialRetrofuturistaCore.ambarAdvertencia

/** Fondo industrial negro/grafito/acero, misma firma y sitio. */
@Composable
fun FondoCobre41(modifier: Modifier = Modifier) = FondoIndustrial47(modifier)
