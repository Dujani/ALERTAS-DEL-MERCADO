package com.dujani.cryptoalert

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset

// Fase 47: las primitivas de placa delegan en el acero industrial
// de Fase47Ui (cepillado, marco mecanizado, tornillos). Nombres y
// firmas intactos: solo cambia la capa visual de las 48 pantallas.

val Negro44 = Fase47Core.fondo
val Metal44 = Fase47Core.superficieElevada
val CobreClaro44 = Fase47Core.biselIluminado
val Boton44 = Fase47Core.metalOscuro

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
