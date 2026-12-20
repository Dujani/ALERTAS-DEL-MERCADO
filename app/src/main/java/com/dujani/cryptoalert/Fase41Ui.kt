package com.dujani.cryptoalert

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Fase 47: acentos globales del prompt maestro. Los nombres
// historicos se conservan para no tocar llamadas ni acciones:
// Cobre41 ahora es el azul tecnico y Ambar41 la advertencia.
val Cobre41 = Fase47Core.azulTecnico
val Ambar41 = Fase47Core.ambarAdvertencia

/** Fondo industrial negro/grafito/acero, misma firma y sitio. */
@Composable
fun FondoCobre41(modifier: Modifier = Modifier) = FondoIndustrial47(modifier)
