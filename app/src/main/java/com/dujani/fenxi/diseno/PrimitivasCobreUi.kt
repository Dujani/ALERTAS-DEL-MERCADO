// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*
import com.dujani.fenxi.R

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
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

val Metal42 = IndustrialRetrofuturistaCore.superficieElevada
val MetalOscuro42 = IndustrialRetrofuturistaCore.fondoSecundario
val Crema42 = IndustrialRetrofuturistaCore.texto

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
    var m = modifier.shadow(IndustrialRetrofuturistaCore.elevacionPanel, forma42, spotColor = Color.Black.copy(alpha=.85f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.metalOscuro, Metal42, MetalOscuro42)))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42) // Fase 61: solo contorno naranja
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        TexturaMetal44()
        FondoShaderOmega(forma42, Cobre41)
        MarcoMetal44()
        // Fase 68: ALTURA DE CONTORNOS en cada placa.
        Box(Modifier.padding(horizontal = 15.dp)
            .rellenoContorno69(13f)) { contenido() }
    }
}

/** Fase 48 cabecera: FĒNXĪ, icono pequeno completo
 *  impregnado en el relieve, campana a la derecha donde estaba
 *  PANTALLA NNN (retirado de todos los apartados). */
@Composable
fun CabeceraCobre42(numero: String, alertas: Int, cargando: Boolean,
                    alActualizar: () -> Unit, irAlertas: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp)
        .clip(forma42Chica)
        .background(Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.metalOscuro, MetalOscuro42)))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42Chica) // Fase 61
        .padding(horizontal = 10.dp).rellenoContorno69(7f)) {
        TexturaMetal44(.7f)
        MarcoMetal44(forma42Chica)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Fase 85: icono zorro tal cual en la esquina superior
            // izquierda, sin contorno y sin fondo dentro; el de
            // escritorio sigue neon con fondo negro.
            Box(Modifier.tamanoContorno69(46)
                .clickable { alActualizar() },
                contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.icono_zorro85), null,
                    Modifier.size(46.dp))
            }
            Spacer(Modifier.width(9.dp))
            // Fase 86: nombre de la cabecera con el mismo diseno
            // graffiti blanco/naranja del icono principal elegido;
            // espacio del 20 % entre nombre, subtitulo y aviso.
            // Fase 88: cabecera movida a la derecha, en el
            // medio justo entre los dos contornos (zorro a la
            // izquierda y compartir a la derecha); nombre,
            // SEÑALES INTELIGENTES y ACTUALIZANDO centrados.
            // Fase 93: FENXI centrado uniforme en medio;
            // SENALES INTELIGENTES a la izquierda, en medio
            // de los dos contornos de ese lado; ACTUALIZANDO
            // a la derecha, centrada entre los dos contornos
            // de ese lado; alineadas sin encimarse.
            Column(Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Image(painterResource(R.drawable.nombre_graffiti86),
                    TemaAjustesCore.nombreApp,
                    Modifier.width(118.dp).height(34.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center)
                Row(Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f),
                        contentAlignment = Alignment.Center) {
                        Text(Idioma57.t(TemaAjustesCore.subtituloApp),
                            color = TemaAjustesCore.naranja,
                            fontSize = 9.sp, lineHeight = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp, maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center)
                    }
                    Box(Modifier.weight(1f),
                        contentAlignment = Alignment.Center) {
                        if (cargando) Text(
                            Idioma57.t("ACTUALIZANDO…"),
                            color = Ambar41, fontSize = 9.sp,
                            lineHeight = 10.sp, maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center)
                    }
                }
            }
            // Fase 78: compartir universal sustituye la campanita.
            UniversalShareAction(alertas)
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
                        IndustrialRetrofuturistaCore.texto, IndustrialRetrofuturistaCore.textoSecundario,
                        IndustrialRetrofuturistaCore.biselIluminado, IndustrialRetrofuturistaCore.texto)),
                    shadow = Shadow(Color.Black.copy(alpha = .9f),
                        Offset(0f, 3f), 14f)),
                fontSize = 32.sp, fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp, textAlign = TextAlign.Center, maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp))
            Ornamento42(Modifier.weight(1f))
        }
        Text(Idioma57.t(p.subtitulo).uppercase(), color = TemaAjustesCore.naranja, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1)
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
    Box(modifier.fillMaxWidth().heightIn(min =
        AlturaContornosCore.altura68(58f,
            LocalTema48.current.alturaContornos).dp)
        .shadow(IndustrialRetrofuturistaCore.elevacionPanel, forma42, spotColor = Color.Black.copy(alpha=.85f))
        .clip(forma42)
        .background(Brush.verticalGradient(listOf(IndustrialRetrofuturistaCore.metalOscuro, IndustrialRetrofuturistaCore.superficieElevada, IndustrialRetrofuturistaCore.fondoSecundario)))
        .border(TemaAjustesCore.bordeDp(LocalTema48.current.contorno), TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma42) // Fase 61: solo contorno naranja
        .clickable { alTocar() }, contentAlignment = Alignment.Center) {
        // Fase 85: mismo color y relieve gris mate que la placa
        // Sin alertas disparadas (Placa43): textura al 50 % y
        // shader de placa, sin la banda blanca brillante que
        // hacia ver el boton negro brillante (Ver radar).
        TexturaMetal44()
        FondoShaderOmega(forma42, Cobre41)
        MarcoMetal44()
        // Fase 88: palabra centrada en todos los botones;
        // la flecha va a la derecha sin desplazarla.
        Text(Idioma57.t(texto).uppercase(),
            color = IndustrialRetrofuturistaCore.texto,
            fontSize = tamanoSp.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 2, softWrap = true,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 34.dp))
        Text("›", color = Ambar41, fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.CenterEnd)
                .padding(end = 16.dp))
    }
}
