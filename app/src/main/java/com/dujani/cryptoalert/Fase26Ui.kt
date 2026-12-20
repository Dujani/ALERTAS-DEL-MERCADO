package com.dujani.cryptoalert

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
                listOf(Color(0xFF281909), Color(0xFF1B1006), Color(0xFF010A13))
            )
        )
        .border(1.4.dp, Brush.verticalGradient(listOf(Ambar41, Cobre41.copy(alpha=.6f))), forma26)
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

/** Marcador hexagonal de sección del cuerpo 26. */
@Composable
fun Hexagono26(color: Color = Cian, tamano: Int = 18) {
    Canvas(Modifier.size(tamano.dp)) {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val ruta = Path()
        for (i in 0 until 6) {
            val ang = Math.toRadians(60.0 * i - 90.0)
            val x = cx + (r * kotlin.math.cos(ang)).toFloat()
            val y = cy + (r * kotlin.math.sin(ang)).toFloat()
            if (i == 0) ruta.moveTo(x, y) else ruta.lineTo(x, y)
        }
        ruta.close()
        drawPath(ruta, color.copy(alpha = 0.16f))
        drawPath(ruta, color, style = Stroke(2f))
        drawCircle(color, r * 0.22f, Offset(cx, cy))
    }
}

/** Título de sección del cuerpo 26. */
@Composable
fun TituloCuerpo26(titulo: String, subtitulo: String = "", acento: Color = Cian) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Hexagono26(acento)
            Spacer(Modifier.width(8.dp))
            Text(
                titulo.uppercase(), color = Texto, fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier.weight(1f).height(2.dp).clip(RoundedCornerShape(2.dp))
                    .background(Brush.horizontalGradient(listOf(acento, Verde, Color.Transparent)))
            )
        }
        if (subtitulo.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(subtitulo, color = TextoSuave, fontSize = 12.sp)
        }
    }
}

/** Sección completa del cuerpo 26. */
@Composable
fun CuerpoSeccion26(
    titulo: String,
    subtitulo: String = "",
    acento: Color = Cian,
    contenido: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        TituloCuerpo26(titulo, subtitulo, acento)
        Tarjeta26(Modifier.fillMaxWidth(), acento = acento) { contenido() }
        Spacer(Modifier.height(12.dp))
    }
}

/** Chip del cuerpo 26, pulsable si lleva acción. */
@Composable
fun Chip26(
    texto: String,
    color: Color = Cian,
    elegido: Boolean = false,
    alTocar: (() -> Unit)? = null
) {
    var m = Modifier.clip(RoundedCornerShape(50))
        .background(
            if (elegido) Brush.horizontalGradient(listOf(color, Verde))
            else Brush.horizontalGradient(listOf(color.copy(alpha = 0.14f), color.copy(alpha = 0.06f)))
        )
        .border(1.dp, color.copy(alpha = 0.75f), RoundedCornerShape(50))
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m.padding(horizontal = 11.dp, vertical = 5.dp)) {
        Text(
            texto, color = if (elegido) Color(0xFF180F05) else color,
            fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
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
        modifier.height(50.dp)
            .shadow(12.dp, forma26, spotColor = color.copy(alpha = 0.6f))
            .clip(forma26)
            .background(
                if (principal) Brush.linearGradient(listOf(color, Verde))
                else Brush.verticalGradient(listOf(Color(0xFF2B1C0C), Color(0xFF1B1006)))
            )
            .border(1.dp, if (principal) Color.White.copy(alpha = 0.35f) else color.copy(alpha = 0.7f), forma26)
            .clickable { alTocar() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = if (principal) Color(0xFF180F05) else color,
            fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Fila etiqueta/valor del cuerpo 26 con separador luminoso. */
@Composable
fun FilaDato26(etiqueta: String, valor: String, colorValor: Color = Texto) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(etiqueta, color = TextoSuave, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
            Text(
                valor, color = colorValor, fontSize = 13.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            Modifier.fillMaxWidth().height(1.dp)
                .background(Brush.horizontalGradient(listOf(Cian.copy(alpha = 0.25f), Color.Transparent)))
        )
    }
}

/** Leyenda PRÓXIMAMENTE en rojo, debajo del nombre. */
@Composable
fun Proximamente26(motivo: String = "") {
    Column {
        Text(
            "PRÓXIMAMENTE", color = Rojo, fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp
        )
        if (motivo.isNotBlank()) Text(motivo, color = TextoSuave, fontSize = 11.sp)
    }
}

/** Nombre con estado: sin capacidad, PRÓXIMAMENTE rojo debajo. */
@Composable
fun NombreConEstado26(nombre: String, disponible: Boolean, motivo: String = "") {
    Column {
        Text(nombre, color = Texto, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        if (!disponible) Proximamente26(motivo)
    }
}

/** Punto de estado con brillo. */
@Composable
fun PuntoEstado26(color: Color) {
    Box(
        Modifier.size(9.dp).shadow(6.dp, CircleShape, spotColor = color)
            .clip(CircleShape).background(color)
    )
}
