package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
val forma27 = RoundedCornerShape(
    topStart = 4.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp
)

/** Forma biselada única de chips, etiquetas y cajas de icono. */
val forma27Chica = RoundedCornerShape(
    topStart = 3.dp, topEnd = 10.dp, bottomEnd = 3.dp, bottomStart = 10.dp
)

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
                listOf(color.copy(alpha = 0.16f), Color(0xFF03141F))
            )
        )
        .border(1.dp, color.copy(alpha = 0.8f), forma27Chica)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        Text(
            texto, color = if (elegido) Color(0xFF02131A) else color,
            fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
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
            letterSpacing = 0.5.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Caja de icono unificada: biselada con cristal y borde de acento. */
@Composable
fun CajaIcono27(
    simbolo: String,
    color: Color = Cian,
    tamano: Int = 50,
    alTocar: (() -> Unit)? = null
) {
    var m = Modifier.size(tamano.dp)
        .shadow(8.dp, forma27Chica, spotColor = color.copy(alpha = 0.55f))
        .clip(forma27Chica)
        .background(
            Brush.verticalGradient(listOf(Color(0xFF0A2A3A), Color(0xFF03141F)))
        )
        .border(1.dp, color.copy(alpha = 0.7f), forma27Chica)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m, contentAlignment = Alignment.Center) {
        Text(simbolo, color = color, fontSize = (tamano * 0.44f).sp)
    }
}
