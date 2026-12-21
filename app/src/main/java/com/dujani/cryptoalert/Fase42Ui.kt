package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 42: primitivas cobre a detalle de las 48 imagenes.
// Forma octogonal de placa metalica (esquinas cortadas en las 4),
// remaches en esquinas, borde cobre con glow y luz superior.

class FormaOctogonal42(private val corte: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val c = minOf(corte * density.density, size.minDimension / 3f)
        val p = Path().apply {
            moveTo(c, 0f); lineTo(size.width - c, 0f); lineTo(size.width, c)
            lineTo(size.width, size.height - c); lineTo(size.width - c, size.height)
            lineTo(c, size.height); lineTo(0f, size.height - c); lineTo(0f, c); close()
        }
        return Outline.Generic(p)
    }
}
val forma42 = FormaOctogonal42(16f)
val forma42Chica = FormaOctogonal42(9f)

val Metal42 = Fase47Core.superficieElevada
val MetalOscuro42 = Fase47Core.fondoSecundario
val Crema42 = Fase47Core.texto

@Composable
fun androidx.compose.foundation.layout.BoxScope.Remaches42() {
    Canvas(Modifier.matchParentSize()) {
        val m = 13f
        listOf(Offset(m,m), Offset(size.width-m,m), Offset(m,size.height-m), Offset(size.width-m,size.height-m)).forEach { c ->
            tornillo44(c, 7f)
        }
    }
}

/** Placa octogonal remachada: contenedor de cada panel cobre. */
@Composable
fun Placa42(modifier: Modifier = Modifier, acento: Color = Cobre41,
            alTocar: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    var m = modifier.shadow(Fase47Core.elevacionPanel, forma42, spotColor = Color.Black.copy(alpha=.85f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(Fase47Core.metalOscuro, Metal42, MetalOscuro42)))
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42) // Fase 61: solo contorno naranja
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        TexturaMetal44()
        FondoShaderOmega(forma42, Cobre41)
        MarcoMetal44()
        // Fase 68: ALTURA DE CONTORNOS en cada placa.
        Box(Modifier.padding(horizontal = 15.dp,
            vertical = Fase68Core.altura68(13f,
                LocalTema48.current.alturaContornos).dp)) { contenido() }
    }
}

/** Fase 48 cabecera: ALERTAS DE MERCADO, icono pequeno completo
 *  impregnado en el relieve, campana a la derecha donde estaba
 *  PANTALLA NNN (retirado de todos los apartados). */
@Composable
fun CabeceraCobre42(numero: String, alertas: Int, cargando: Boolean,
                    alActualizar: () -> Unit, irAlertas: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp)
        .clip(forma42Chica)
        .background(Brush.verticalGradient(listOf(Fase47Core.metalOscuro, MetalOscuro42)))
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42Chica) // Fase 61
        .padding(horizontal = 10.dp,
            vertical = Fase68Core.altura68(7f,
                LocalTema48.current.alturaContornos).dp)) {
        TexturaMetal44(.7f)
        MarcoMetal44(forma42Chica)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Icono impregnado: hundido en placa del mismo relieve
            // gris/negro, completo y sin verse por encima.
            Box(Modifier.size(46.dp).clip(forma42Chica)
                .background(Brush.verticalGradient(listOf(
                    Fase47Core.fondoSecundario, Fase47Core.metalOscuro)))
                .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42Chica) // Fase 61
                .clickable { alActualizar() },
                contentAlignment = Alignment.Center) {
                TexturaMetal44(.55f)
                Image(painterResource(R.drawable.icono_principal49), null,
                    Modifier.size(40.dp)) // Fase 67: icono globo/radar/campana/velas completo
                MarcoMetal44(forma42Chica)
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(Fase48Core.nombreApp, color = Crema42,
                    fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1)
                Text(Idioma57.t(Fase48Core.subtituloApp), color = Fase48Core.naranja,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp, maxLines = 1)
                if (cargando) Text(Idioma57.t("ACTUALIZANDO…"), color = Ambar41, fontSize = 10.sp)
            }
            // Campana en el sitio de PANTALLA NNN, letra centrada debajo.
            Box(Modifier.width(64.dp).clip(forma42Chica)
                .background(Brush.verticalGradient(listOf(Fase47Core.metalOscuro, MetalOscuro42)))
                .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42Chica) // Fase 61
                .clickable { irAlertas() }, contentAlignment = Alignment.Center) {
                TexturaMetal44(.7f)
                MarcoMetal44(forma42Chica)
                Column(Modifier.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    // Fase 62: campana sin badge numerico; solo
                    // senal (punto ambar) si hay alertas.
                    Box(contentAlignment = Alignment.TopEnd) {
                        CampanaIndustrial54(30)
                        if (alertas > 0) Box(Modifier.size(8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Ambar41))
                    }
                    Text(Idioma57.t("ALERTAS"), color = Fase48Core.naranja, fontSize = 9.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                        textAlign = TextAlign.Center, maxLines = 1)
                }
            }
        }
    }
}

/** Titulo grande metalico centrado con ornamentos, como cada imagen. */
@Composable
fun TituloPantalla42(p: Pantalla42) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Ornamento42(Modifier.weight(1f))
            Text(Idioma57.t(p.titulo).uppercase(), style = TextStyle(
                    brush = Brush.verticalGradient(listOf(
                        Fase47Core.texto, Fase47Core.textoSecundario,
                        Fase47Core.biselIluminado, Fase47Core.texto)),
                    shadow = Shadow(Color.Black.copy(alpha = .9f),
                        Offset(0f, 3f), 14f)),
                fontSize = 32.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp, textAlign = TextAlign.Center, maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp))
            Ornamento42(Modifier.weight(1f))
        }
        Text(Idioma57.t(p.subtitulo).uppercase(), color = Fase48Core.naranja, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth(.55f).height(1.5.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, Ambar41, Color.Transparent))))
    }
}

@Composable
private fun Ornamento42(modifier: Modifier = Modifier) {
    Canvas(modifier.height(12.dp)) {
        val y = size.height / 2f
        drawLine(Cobre41, Offset(0f, y), Offset(size.width, y), 2.5f)
        drawLine(Ambar41.copy(alpha=.7f), Offset(size.width*.25f, y-4f), Offset(size.width, y-4f), 1.5f)
        drawCircle(Ambar41, 3f, Offset(size.width, y))
    }
}

/** Boton principal ambar octogonal ancho de las imagenes. */
@Composable
fun BotonAmbar42(texto: String, modifier: Modifier = Modifier,
                 tamanoSp: Int = 16, alTocar: () -> Unit) {
    Box(modifier.fillMaxWidth().height(
        Fase68Core.altura68(58f,
            LocalTema48.current.alturaContornos).dp)
        .shadow(Fase47Core.elevacionControl, forma42, spotColor = Color.Black.copy(alpha=.9f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(Fase47Core.metalOscuro, Fase47Core.superficieElevada, Fase47Core.fondoSecundario)))
        .border(Fase48Core.bordeDp(LocalTema48.current.contorno), Brush.verticalGradient(listOf(Ambar41, Color(0xFFFF7A1A), Color(0xFF7A3E0E))), forma42) // Fase 61: solo contorno naranja
        .clickable { alTocar() }, contentAlignment = Alignment.Center) {
        TexturaAcero47(.8f)
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(
                Color.White.copy(alpha = .38f), Color.Transparent,
                Color.Black.copy(alpha = .28f))))
            drawLine(Fase47Core.biselIluminado.copy(alpha = .95f),
                Offset(20f, 3f), Offset(size.width - 20f, 3f), 3.5f)
        }
        MarcoMetal44()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Idioma57.t(texto).uppercase(), color = Fase47Core.texto, fontSize = tamanoSp.sp, fontWeight = FontWeight.ExtraBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.width(14.dp))
            Text("›", color = Ambar41, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
