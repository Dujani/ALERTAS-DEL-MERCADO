package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 11: distribución reconstruida de cada referencia fase01-fase10.
// Geometría medida sobre el rectángulo de pantalla de cada lámina
// (la maqueta trae marco y fondo exterior que no forman parte de la
// interfaz): margen lateral ~3,4 % del ancho, cabecera ~7 % del alto,
// chip de fase ~3 %, título grande ~9-12 %, tarjetas a todo el ancho
// con separación ~1 % y navegación inferior ~7 %. Los valores viven
// aquí y las pantallas los consumen; detalle en docs/FASE-11.md.
object DistribucionReferencia {
    val margenPantalla = 14.dp
    val separacionBloques = 10.dp
    val radioTarjeta = 16.dp
    val rellenoTarjeta = 14.dp
    val altoBarraFase = 52.dp
    val altoCabecera = 64.dp
    val altoNavegacion = 66.dp
    val tituloGrandeSp = 37.sp
    val tituloTarjetaSp = 15.sp
    val subtituloSp = 13.sp
    val etiquetaSp = 11.sp
}

/**
 * Barra de fase de la referencia (Inicio y Consolidación): tarjeta
 * baja con icono en hexágono, «FASE N · NOMBRE», subtítulo y chip de
 * estado a la derecha. Sustituye al título grande donde la lámina
 * no lo trae.
 */
@Composable
fun BarraFaseReferencia(
    etiquetaFase: String,
    subtitulo: String,
    chip: String? = null,
    chipColor: Color = Verde,
    icono: ImageVector = Icons.Filled.RocketLaunch
) {
    Box(
        Modifier.fillMaxWidth()
            .height(DistribucionReferencia.altoBarraFase)
            .glowCristal(16)
            .clip(RoundedCornerShape(DistribucionReferencia.radioTarjeta))
            .background(gradienteCristal())
            .border(
                1.2.dp, Fase48Core.brochaContorno78(LocalTema48.current.colorContorno),
                RoundedCornerShape(DistribucionReferencia.radioTarjeta)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoHexagonoDetalle(icono, Cian, 40)
            Spacer(Modifier.width(10.dp))
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                Text(
                    etiquetaFase, color = Texto, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1
                )
                Text(
                    subtitulo, color = TextoSuave, fontSize = 11.sp,
                    maxLines = 1
                )
            }
            if (chip != null) ChipRelieve(chip, chipColor)
        }
    }
}

/** Línea de acento cian→verde bajo títulos, como en las láminas. */
@Composable
fun LineaAcentoReferencia(ancho: Int = 64) {
    Box(
        Modifier.width(ancho.dp).height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.horizontalGradient(listOf(Cian, Verde)))
    )
}

/** Icono pequeño en hexágono para cabeceras de tarjeta. */
@Composable
fun IconoTarjetaReferencia(icono: ImageVector, color: Color = Cian) {
    Box(contentAlignment = Alignment.Center) {
        IconoHexagonoDetalle(icono, color, 34)
    }
    Spacer(Modifier.width(8.dp))
}
