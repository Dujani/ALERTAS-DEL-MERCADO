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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.sin

// Fase 35: Inicio reconstruida DESDE CERO conforme a fase01-inicio.
// Fase 36: relieve y colores de la imagen original sobre esa misma
// organizacion, sin moverla. Motores reales en la ruta de render:
// SceneView 4.18.0 + Filament (globo PBR en el radar, ARM64 fisico;
// respaldo Compose en emulador), Haze 1.7.0 (cristal/blur de paneles),
// AGSL RuntimeShader (FondoShaderOmega) y relieve multicapa
// (sombra/cristal/bisel/glow). Colores HEX medidos de pixeles de
// fase01-inicio (1008x2240): fondo #000C18, panel #071826/#0C2432,
// cian #2080A0-#22C8EE, verde #00E040, rojo #E02020, ambar #E08000.
private val Cian35 = Color(0xFFE88434)
private val Verde35 = Color(0xFF22F05E)
private val Panel35 = Color(0xFF1F1209)

@Composable
private fun Panel35(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    val forma = forma42
    Box(
        modifier.fillMaxWidth()
            .shadow(30.dp, forma, ambientColor = Color.Black, spotColor = Cian35.copy(alpha = .8f))
            .hazeEffect(estadoHazeOmega) {
                blurRadius = 26.dp
                noiseFactor = 0.10f
                backgroundColor = Panel35.copy(alpha = .55f)
                tints = listOf(HazeTint(Cian35.copy(alpha = 0.20f)), HazeTint(Verde35.copy(alpha = 0.08f)))
            }
            .relieve1000(Cian35, forma, elevacion = 30)
            .clip(forma)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xCC2A180C), Color(0xB31B0D07), Color(0xE600060F)),
                    start = Offset(0f, 0f), end = Offset(900f, 900f)
                )
            )
            .border(
                1.8.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno),
                forma
            )
    ) {
        // AGSL fase38 (profundidad/foco/fresnel) + micro-hexagonos.
        FondoShaderOmega(forma, Cian35)
        CapasRelieve1000(Cian35)
        // Marco interior de cristal y linea especular superior.
        Box(Modifier.matchParentSize().padding(3.dp).border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42))
        Box(Modifier.align(Alignment.TopCenter).fillMaxWidth(.72f).height(2.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = .9f), Cian35, Color.Transparent))))
        Box(Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) { contenido() }
    }
}

// ------------------------------------------------------------------
// fase01-radar / fase01-mercados / fase01-fuentes-ajustes, desde cero
// ------------------------------------------------------------------

