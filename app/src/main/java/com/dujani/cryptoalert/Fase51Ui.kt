package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Fase 51: panel de radar a sangre. El fondo del radar se
 *  amplia a la totalidad del contorno del panel (sin el
 *  relleno interior de Placa43) y el circulo del radar no
 *  tiene contorno/aro exterior. La cabecera va encima. */
@Composable
fun PanelRadar51(state: UiState, etiqueta: String, derecha: String,
                 colorDerecha: Color = Ambar41) {
    Box(Modifier.fillMaxWidth().height(370.dp)
        .clip(forma42)
        .background(Brush.radialGradient(listOf(
            Color(0xFF1D1712), Color(0xFF100C09), Color(0xFF050403))))
        .border(Fase47Core.bordePanel,
            Brush.verticalGradient(listOf(Fase47Core.biselIluminado,
                Fase47Core.bordeMetalico, Color.Black)), forma42)) {
        Radar43(state, Modifier.fillMaxSize(), margenChipsTop = 48)
        Row(Modifier.align(Alignment.TopStart).fillMaxWidth()
            .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Etiqueta43(etiqueta)
            Spacer(Modifier.weight(1f))
            Text(derecha.uppercase(), color = colorDerecha,
                fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        MarcoMetal44()
    }
}

/** Fase 51: estado compartido de actualizacion entre la
 *  ventana de aviso y el apartado Actualizacion (039).
 *  Detecta Alpha, Beta, Release y Estable sin excepcion.
 *  Avisarme desactivado: no avisa hasta comprobar a mano. */
object Actualizacion51 {
    var release by mutableStateOf<ReleaseRepo?>(null)
    var progreso by mutableIntStateOf(-1)
    var mensaje by mutableStateOf<String?>(null)
    var comprobando by mutableStateOf(false)
    var avisarme by mutableStateOf(true)
    var cargado by mutableStateOf(false)

    fun cargar(ctx: Context) {
        if (cargado) return
        avisarme = ctx.getSharedPreferences("actualizacion51", Context.MODE_PRIVATE)
            .getBoolean("avisarme", true)
        cargado = true
    }

    fun guardarAvisarme(ctx: Context, valor: Boolean) {
        avisarme = valor
        ctx.getSharedPreferences("actualizacion51", Context.MODE_PRIVATE)
            .edit().putBoolean("avisarme", valor).apply()
    }
}
