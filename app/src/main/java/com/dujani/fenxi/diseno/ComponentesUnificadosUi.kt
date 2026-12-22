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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 27 (autorizada 2026-12-19): unificación de los componentes
// específicos que conservaban forma propia tras la fase 26
// (TarjetaAlerta redondeada 18dp, ChipEjemplo 11dp, Tag/EnVivo/
// BotonIcono/Nota/Concepto, Boton/Chip/TarjetaMotor, Pill/Estado/
// PanelEjemplo, EtiquetaFase6, BarraComponente) a la forma
// biselada de Inicio/panel 25/cuerpo 26: esquinas cortadas
// 4/18dp en tarjetas y 3/10dp en chips/etiquetas, riel de acento
// y luz superior en tarjetas. Skill design_cloning, bucle 1:1:
// organización antes que color, datos y destinos intactos, sin
// captura como fondo. Los iconos circulares de activo y los
// medidores conservan su círculo: son el activo, no el contenedor.

/** Forma biselada única de tarjetas/botones, igual que Inicio. */
val forma27 = forma42 // Fase 42 octogonal remachada

/** Forma biselada única de chips, etiquetas y cajas de icono. */
val forma27Chica = forma42Chica // Fase 42

/** Componentes específicos unificados en la fase 27, uno a uno. */
val COMPONENTES_UNIFICADOS_27 = listOf(
    "TarjetaAlerta", "TarjetaExpediente", "ChipFiltro",
    "BotonNeon", "BotonCristal", "ChipRelieve", "TarjetaEjemplo",
    "ChipEjemplo", "TagEjemplo", "EnVivoEjemplo",
    "BotonIconoEjemplo", "NotaEjemplo", "ConceptoEjemplo",
    "TarjetaDeclaracionEjemplo", "TarjetaBallenaEjemplo",
    "BotonMotor", "ChipMotor", "TarjetaMotor",
    "PanelEjemplo", "PillEjemplo", "EstadoEjemplo",
    "ChipFase5", "ChipFase6", "EtiquetaFase6", "ChipVentana",
    "Tarjeta9", "Tarjeta10", "Chip10", "BarraComponente",
    "Tarjeta", "Chip"
)

/** Tarjeta específica unificada: mismo contenedor que el cuerpo 26. */
@Composable
fun Tarjeta27(
    modifier: Modifier = Modifier,
    acento: Color = Cian,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) = Tarjeta26(modifier = modifier, acento = acento, alTocar = alTocar, contenido = contenido)

/** Chip específico unificado: biselado, no píldora ni redondeado. */
@Composable
fun Chip27(
    texto: String,
    color: Color = Cian,
    elegido: Boolean = false,
    alTocar: (() -> Unit)? = null
) {
    var m = Modifier.height(34.dp)
        .shadow(if (elegido) 8.dp else 0.dp, forma27Chica, spotColor = color)
        .clip(forma27Chica)
        .background(
            if (elegido) Brush.horizontalGradient(listOf(color, Verde))
            else Brush.verticalGradient(
                listOf(color.copy(alpha = 0.16f), Color(0xFF000000))
            )
        )
        .border(1.dp, color.copy(alpha = 0.8f), forma27Chica)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        Text(
            texto, color = if (elegido) Color(0xFF180F05) else color,
            fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Botón específico unificado: biselado principal o cristal. */
@Composable
fun Boton27(
    texto: String,
    modifier: Modifier = Modifier,
    principal: Boolean = true,
    color: Color = Cian,
    alTocar: () -> Unit
) = Boton26(texto, modifier, principal = principal, color = color, alTocar = alTocar)

/** Etiqueta pequeña unificada (tag, rol, estado). */
@Composable
fun Etiqueta27(texto: String, color: Color = Cian, destacada: Boolean = false) {
    Box(
        Modifier.clip(forma27Chica)
            .background(color.copy(alpha = if (destacada) 0.3f else 0.14f))
            .border(1.dp, color.copy(alpha = 0.85f), forma27Chica)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = if (destacada) Texto else color,
            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp, maxLines = 1, softWrap = false,
            autoSize = androidx.compose.foundation.text.TextAutoSize
                .StepBased(minFontSize = 7.sp, maxFontSize = 11.sp),
            overflow = TextOverflow.Ellipsis
        )
    }
}

