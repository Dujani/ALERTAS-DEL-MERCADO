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
