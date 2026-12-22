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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 12: el ejemplo HTML/CSS/JS que Dujani ordenó implementar
// (Crypto_Alert_AI_integrado: index.html + tokens.css + components.css
// + app.js + charts.js), reconstruido en Compose nativo. Sin WebView,
// sin captura como fondo y sin datos ficticios: cada componente recibe
// datos reales de la app; el ejemplo solo aporta tokens, distribución,
// componentes y comportamiento.

/** .panel del ejemplo: gradiente 145°, borde cian 34 %, radio 14, glow. */
@Composable
fun PanelEjemplo(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Box(
        modifier
            .clip(forma27)
            .background(
                Brush.linearGradient(
                    listOf(MotorDiseno.cristalClaro, MotorDiseno.cristalOscuro)
                )
            )
            .border(
                1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno),
                forma27
            )
            .padding(17.dp)
    ) { Column { contenido() } }
}

/** .pill / .tag del ejemplo. */
@Composable
fun PillEjemplo(texto: String, acento: Color = MotorDiseno.cianSuave) {
    Box(
        Modifier
            .clip(forma27Chica)
            .border(1.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma27Chica)
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Text(texto, color = acento, fontSize = 10.sp, maxLines = 1)
    }
}

/** .status del ejemplo: punto verde con glow + texto. */
@Composable
fun EstadoEjemplo(texto: String, activo: Boolean) {
    val color = if (activo) MotorDiseno.verde else MotorDiseno.ambar
    Row(
        Modifier
            .clip(forma27Chica)
            .background(color.copy(alpha = 0.07f))
            .border(1.dp, color.copy(alpha = 0.4f), forma27Chica)
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(7.dp))
        Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

