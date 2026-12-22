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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset

// Fase 47: las primitivas de placa delegan en el acero industrial
// de MaterialesIndustrialesUi (cepillado, marco mecanizado, tornillos). Nombres y
// firmas intactos: solo cambia la capa visual de las 48 pantallas.

val CobreClaro44 = IndustrialRetrofuturistaCore.biselIluminado

/** Fase 47: acero cepillado sutil en cada placa (antes textura cobre). */
@Composable
fun BoxScope.TexturaMetal44(alpha: Float = .5f) = TexturaAcero47(alpha)

/** Fase 47: marco mecanizado doble con hebillas y tornillos de acero. */
@Composable
fun BoxScope.MarcoMetal44(forma: FormaOctogonal42 = forma42) =
    MarcoMecanizado47(forma)

/** Fase 47: tornillo de acero pavonado. */
fun androidx.compose.ui.graphics.drawscope.DrawScope.tornillo44(c: Offset, r: Float) =
    tornillo47(c, r)
