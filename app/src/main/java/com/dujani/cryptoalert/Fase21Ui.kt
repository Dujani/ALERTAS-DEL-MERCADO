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

// Fase 21 (autorizada 2026-12-19): reconstrucción del cuerpo
// completo de las 21 pantallas restantes y subpantallas
// alcanzables, según las imágenes del paquete de 53. La fase 20
// reconstruyó cabecera + panel principal; aquí se sustituyen las
// tarjetas y contenedores anteriores del cuerpo por estas
// primitivas nuevas (material cristal oscuro, borde luminoso,
// riel de acento lateral, línea de luz superior y marcador
// hexagonal de sección, como las láminas), reordenando cada
// cuerpo en el orden de su referencia y conservando datos,
// funciones y controles reales. Sin captura como fondo.
// Lo que no tiene capacidad real lleva «PRÓXIMAMENTE» en rojo
// debajo del nombre y sigue pulsable.

/** Orden de secciones del cuerpo por pantalla, según su referencia. */
fun ordenCuerpo21(clave: String): List<String> = when (clave) {
    "RADAR" -> listOf("Resumen", "Filtros", "Activos en el radar", "Escaneo completo")
    "NOTICIAS" -> listOf("Titulares", "Expedientes", "Declaraciones", "Reglas de noticias")
    "ALERTAS" -> listOf("Reglas", "Alertas activas", "Historial", "Seguimiento")
    "HISTORIAL" -> listOf("Seguimiento", "Resultados", "Precisión")
    "OPORTUNIDADES" -> listOf("Hipótesis", "Evidencias", "Invalidación", "Riesgos")
    "RIESGOS" -> listOf("Mapa de calor", "Anomalías", "Riesgos acumulados")
    "INTERMERCADO" -> listOf("Grafo", "Correlaciones", "Divergencias", "Contagio")
    "IA" -> listOf("Modo", "Análisis", "Escenarios", "Evidencias y riesgos", "Historial")
    "MERCADOS" -> listOf("Categorías", "Activos", "Todo el mercado")
    "TODO_MERCADO" -> listOf("Buscador", "Universo completo", "Seguidos")
    "FLUJOS" -> listOf("Flujos de capital", "Liquidez", "Stablecoins", "Interés abierto")
    "BALLENAS" -> listOf("Movimientos grandes", "Compras y ventas", "Transferencias")
    "CALENDARIO" -> listOf("Evento clave", "Próximos eventos", "Recordatorios")
    "SIMULADOR" -> listOf("Parámetros", "Escenarios", "Resultados históricos")
    "EVALUACION" -> listOf("Evaluación", "Aciertos y fallos", "Calibración", "Aprendizaje medido")
    "INFORMES" -> listOf("Resumen", "Informes", "Memoria histórica", "Exportar")
    "FUENTES" -> listOf("Proveedores", "Salud de fuentes", "Latencia")
    "VIGILANCIA" -> listOf("Estado", "Backend", "Notificaciones push", "Autodiagnóstico")
    "CONSOLIDACION" -> listOf("Seguridad", "Rendimiento", "Manual", "Actualización")
    "AJUSTES" -> listOf("Modo de operación", "Activos", "Intervalos", "Traducción", "Permisos")
    "SECCIONES" -> listOf("Accesos principales", "Todas las secciones")
    "DETALLE_ACTIVO" -> listOf("Precio", "Gráfico", "Indicadores", "Alertas", "Noticias")
    else -> listOf("Resumen", "Detalle")
}

/** Tarjeta del cuerpo fase 21: cristal con riel de acento y luz superior. */
@Composable
fun Tarjeta21(
    modifier: Modifier = Modifier,
    acento: Color = Cian,
    alTocar: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    var m = modifier
        .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = acento.copy(alpha = 0.55f))
        .clip(RoundedCornerShape(16.dp))
        .background(
            Brush.verticalGradient(
                listOf(Color(0xFF072634), Color(0xFF03121E), Color(0xFF020A14))
            )
        )
        .border(1.dp, acento.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
    if (alTocar != null) m = m.clickable { alTocar() }
    Box(m) {
        // Línea de luz superior y riel lateral de acento, como la lámina.
        Box(
            Modifier.fillMaxWidth().height(2.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, acento, Verde, Color.Transparent)))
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

/** Marcador hexagonal de sección del cuerpo. */
@Composable
fun Hexagono21(color: Color = Cian, tamano: Int = 18) {
    Canvas(Modifier.size(tamano.dp)) {
        val r = size.minDimension / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val ruta = Path()
        for (i in 0 until 6) {
            val ang = Math.toRadians((60.0 * i - 90.0))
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

/** Título de sección del cuerpo: hexágono, título y regla degradada. */
@Composable
fun TituloCuerpo21(titulo: String, subtitulo: String = "", acento: Color = Cian) {
    Column(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Hexagono21(acento)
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

/** Sección completa del cuerpo: título reconstruido + tarjeta nueva. */
@Composable
fun CuerpoSeccion21(
    titulo: String,
    subtitulo: String = "",
    acento: Color = Cian,
    contenido: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        TituloCuerpo21(titulo, subtitulo, acento)
        Tarjeta21(Modifier.fillMaxWidth(), acento = acento) { contenido() }
        Spacer(Modifier.height(12.dp))
    }
}

/** Chip del cuerpo fase 21, pulsable si lleva acción. */
@Composable
fun Chip21(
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
            texto, color = if (elegido) Color(0xFF02131A) else color,
            fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Botón del cuerpo fase 21: principal degradado o cristal. */
@Composable
fun Boton21(
    texto: String,
    modifier: Modifier = Modifier,
    principal: Boolean = true,
    color: Color = Cian,
    alTocar: () -> Unit
) {
    Box(
        modifier.height(50.dp)
            .shadow(12.dp, RoundedCornerShape(14.dp), spotColor = color.copy(alpha = 0.6f))
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (principal) Brush.linearGradient(listOf(color, Verde))
                else Brush.verticalGradient(listOf(Color(0xFF0A2A3A), Color(0xFF03121E)))
            )
            .border(1.dp, if (principal) Color.White.copy(alpha = 0.35f) else color.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable { alTocar() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = if (principal) Color(0xFF02131A) else color,
            fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Fila etiqueta/valor del cuerpo, con separador luminoso. */
@Composable
fun FilaDato21(etiqueta: String, valor: String, colorValor: Color = Texto) {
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
}

/** Leyenda PRÓXIMAMENTE en rojo, debajo del nombre. */
@Composable
fun Proximamente21(motivo: String = "") {
    Column {
        Text(
            "PRÓXIMAMENTE", color = Rojo, fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp
        )
        if (motivo.isNotBlank()) {
            Text(motivo, color = TextoSuave, fontSize = 11.sp)
        }
    }
}

/** Nombre con estado: si no hay capacidad, PRÓXIMAMENTE rojo debajo. */
@Composable
fun NombreConEstado21(nombre: String, disponible: Boolean, motivo: String = "") {
    Column {
        Text(nombre, color = Texto, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        if (!disponible) Proximamente21(motivo)
    }
}

/** Punto de estado con brillo (activo/retraso/error). */
@Composable
fun PuntoEstado21(color: Color) {
    Box(
        Modifier.size(9.dp).shadow(6.dp, CircleShape, spotColor = color)
            .clip(CircleShape).background(color)
    )
}
