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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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

// Fase 26 (autorizada 2026-12-19): reconstrucción del CUERPO de
// cada subpantalla, elemento por elemento, con el skill de
// clonación de diseño actualizado (bucle 1:1). La fase 25 puso el
// panel de cabecera de las 23 subpantallas; el cuerpo bajo el panel
// seguía con las primitivas fase 21 (tarjeta redondeada 16dp).
// Aquí el cuerpo pasa a las primitivas 26: misma forma biselada
// del panel 25/Inicio (esquinas cortadas 4/18dp), riel de acento,
// línea de luz superior, chips y botones biselados, filas con
// separador luminoso y PRÓXIMAMENTE rojo debajo del nombre.
// Datos y controles reales intactos: solo cambia el contenedor
// de cada control del cuerpo, sin captura como fondo y sin
// inventar cifras. Motores reales ya físicos en la APK
// (SceneView/Filament, Haze, AGSL); Canvas solo dibuja datos.

/** Orden de secciones del cuerpo por subpantalla, según su lámina. */
fun ordenCuerpo26(clave: String): List<String> = when (clave) {
    "DETALLE_ALERTA" -> listOf("Puntuación", "Evidencias", "Seguimiento", "Acciones")
    "REGLAS" -> listOf("Reglas activas", "Nueva regla", "Umbrales")
    "SEGUIMIENTO" -> listOf("Reacción", "Comprobaciones", "Resultado")
    "EXPEDIENTE" -> listOf("Fuentes", "Contraste", "Entidades", "Tono")
    "CONTRADICCIONES" -> listOf("Cifras en conflicto", "Fuentes", "Veredicto")
    "DECLARACIONES" -> listOf("Declaración", "Reacción medida", "Contexto")
    "MATRIZ" -> listOf("Matriz", "Pares fuertes", "Lectura")
    "CONTAGIO" -> listOf("Cadena", "Evidencias", "Hipótesis")
    "DIVERGENCIAS" -> listOf("Divergencias", "Umbral", "Investigación")
    "MODOS_IA" -> listOf("Modo", "Proveedor", "Consentimiento")
    "CLAVE_GASTO" -> listOf("Clave", "Límite de gasto", "Vista previa")
    "EVIDENCIAS_IA" -> listOf("A favor", "En contra", "Confianza", "Riesgos")
    "BACKEND" -> listOf("Servidor", "Sincronización", "Estado")
    "PUSH" -> listOf("Prioridades", "Silencio nocturno", "Estado")
    "AUTODIAGNOSTICO" -> listOf("Fuentes", "Latencia", "Errores")
    "ESCENARIOS" -> listOf("Escenarios", "Invalidación", "Objetivo")
    "CALIBRACION" -> listOf("Predicho", "Frecuencia real", "Muestra")
    "APRENDIZAJE" -> listOf("Propuestas", "Aplicar o descartar", "Mejora medida")
    "ACIERTOS" -> listOf("Aciertos", "Fallos", "Sin resultado")
    "MANUAL" -> listOf("Apartados", "Guía", "Buscar")
    "SEGURIDAD" -> listOf("Protección", "Privacidad", "Rendimiento")
    "ACTUALIZACION" -> listOf("Versión", "Comprobar", "Descargar")
    "DETALLE_ACTIVO" -> listOf("Precio", "Gráfico", "Indicadores", "Alertas", "Noticias")
    else -> ordenCuerpo21(clave)
}

/** Forma biselada del cuerpo 26, igual que Panel25/Inicio. */
private val forma26 = forma42 // Fase 42 octogonal remachada

/** Tarjeta del cuerpo 26: bisel, cristal, riel y luz superior. */
@Composable
fun Tarjeta26(
    modifier: Modifier = Modifier,
    acento: Color = Cian,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    var m = modifier
        .shadow(10.dp, forma26, spotColor = acento.copy(alpha = 0.55f))
        .clip(forma26)
        .background(
            Brush.verticalGradient(
                listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
            )
        )
        .border(1.4.dp, TemaAjustesCore.brochaContorno78(LocalTema48.current.colorContorno), forma26)
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        Remaches42()
        Box(
            Modifier.fillMaxWidth(0.42f).height(2.dp)
                .background(Brush.horizontalGradient(listOf(acento, Color.Transparent)))
        )
        Row {
            Box(
                Modifier.width(3.dp).height(44.dp)
                    .background(Brush.verticalGradient(listOf(acento, Verde.copy(alpha = 0.25f))))
            )
            Column(Modifier.weight(1f).padding(horizontal = 13.dp, vertical = 12.dp)) {
                contenido()
            }
        }
    }
}

/** Botón del cuerpo 26: biselado, principal degradado o cristal. */
@Composable
fun Boton26(
    texto: String,
    modifier: Modifier = Modifier,
    principal: Boolean = true,
    color: Color = Cian,
    alTocar: () -> Unit
) {
    Box(
        modifier.heightIn(min = 50.dp)
            .shadow(12.dp, forma26, spotColor = color.copy(alpha = 0.6f))
            .clip(forma26)
            .background(
                if (principal) Brush.linearGradient(listOf(color, Verde))
                else Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF000000)))
            )
            .border(1.dp, if (principal) Color.White.copy(alpha = 0.35f) else color.copy(alpha = 0.7f), forma26)
            .clickable { alTocar() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = if (principal) Color(0xFF180F05) else color,
            fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
            maxLines = 2, softWrap = true,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

