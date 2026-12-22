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
