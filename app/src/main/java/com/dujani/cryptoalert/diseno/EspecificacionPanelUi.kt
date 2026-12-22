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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Fase 25 (autorizada 2026-12-19): reconstrucción elemento por
// elemento (cinco puntos) de las SUBPANTALLAS que la fase 24 dejó
// como pendiente exacto, más el detalle de activo. Método del
// skill de clonación de diseño:
//  1. Inventario: cada subpantalla mapea a su lámina de
//     docs/referencias/ en ESPEC25 (docs/FASE-25.md).
//  2. Código nuevo por componente: primitivas propias 25 (Panel24
//     es private) con el mismo bisel/cristal/riel de Inicio y de
//     ComponentesPanelUi, reutilizando Cian/Verde/Rojo/Ambar/Texto/TextoSuave.
//     Cada panel se engancha al INICIO del cuerpo de su subpantalla
//     existente sin tocar sus controles, que siguen debajo.
//  3. Motores reales ya físicos en la APK (SceneView/Filament en
//     Inicio, Haze cristal, AGSL); aquí Canvas solo dibuja datos.
//  4. Datos REALES del UiState/entidades pasadas; sin dato, estado
//     honesto y PRÓXIMAMENTE rojo pulsable con motivo (push sin
//     Firebase, backend sin servidor). Ninguna cifra inventada.
//  5. Captura CI qemu + SSIM/PSNR/DeltaE honesto; sin medición no
//     se declara 1:1 ni 100 % (clase E en fases anteriores).

/** Especificación de una subpantalla fase 25 y su lámina. */
data class Espec25(
    val clave: String,
    val referencia: String,
    val titulo: String,
    val subtitulo: String
)

val ESPEC25: List<Espec25> = listOf(
    Espec25("DETALLE_ALERTA", "fase02-detalle-alerta.webp",
        "DETALLE DE ALERTA", "Puntuación, nivel y evidencias"),
    Espec25("REGLAS", "fase02-reglas.webp",
        "REGLAS DE ALERTA", "Umbrales que vigilan por ti"),
    Espec25("SEGUIMIENTO", "fase02-seguimiento.webp",
        "SEGUIMIENTO", "Reacción medida tras la alerta"),
    Espec25("EXPEDIENTE", "fase03-expediente.webp",
        "EXPEDIENTE", "Evidencias y contraste de fuentes"),
    Espec25("CONTRADICCIONES", "fase03-contradicciones.webp",
        "CONTRADICCIONES", "Cifras que no coinciden entre fuentes"),
    Espec25("DECLARACIONES", "fase03-declaraciones.webp",
        "DECLARACIONES", "Impacto medido, sin preferencia"),
    Espec25("MATRIZ", "fase04-matriz-correlaciones.webp",
        "MATRIZ DE CORRELACIONES", "Pearson real, nunca causalidad"),
    Espec25("CONTAGIO", "fase04-cadena-contagio.webp",
        "CADENA DE CONTAGIO", "Activos conectados con evidencia"),
    Espec25("DIVERGENCIAS", "fase04-divergencias.webp",
        "DIVERGENCIAS DE HOY", "Contra lo esperado: a investigar"),
    Espec25("MODOS_IA", "fase06-modos-ia.webp",
        "MODOS DE IA", "Local, Online, Nube o Automático"),
    Espec25("CLAVE_GASTO", "fase06-clave-limite-gasto.webp",
        "CLAVE Y LÍMITE DE GASTO", "Seguridad y control de tu gasto"),
    Espec25("EVIDENCIAS_IA", "fase06-evidencias-confianza-riesgos.webp",
        "EVIDENCIAS, CONFIANZA Y RIESGOS", "A favor, en contra y contexto"),
    Espec25("BACKEND", "fase07-backend.webp",
        "BACKEND 24/7", "Tu servidor Casa o Rentado"),
    Espec25("PUSH", "fase07-notificaciones-push.webp",
        "NOTIFICACIONES PUSH", "Prioridades y silencio nocturno"),
    Espec25("AUTODIAGNOSTICO", "fase07-autodiagnostico-fuentes.webp",
        "AUTODIAGNÓSTICO DE FUENTES", "Latencia y último error reales"),
    Espec25("ESCENARIOS", "fase08-escenarios.webp",
        "ESCENARIOS", "Tres caminos, probabilidad estimada"),
    Espec25("CALIBRACION", "fase09-calibracion-confianza.webp",
        "CALIBRACIÓN DE CONFIANZA", "Predicho frente a frecuencia real"),
    Espec25("APRENDIZAJE", "fase09-aprendizaje-medido.webp",
        "APRENDIZAJE MEDIDO", "Sin fingir resultados"),
    Espec25("ACIERTOS", "fase09-aciertos-fallos.webp",
        "ACIERTOS Y FALLOS", "Transparencia total, sin maquillar"),
    Espec25("MANUAL", "fase10-manual.webp",
        "MANUAL", "Guía de uso por apartados"),
    Espec25("SEGURIDAD", "fase10-seguridad-rendimiento.webp",
        "SEGURIDAD Y RENDIMIENTO", "Protección y privacidad"),
    Espec25("ACTUALIZACION", "fase10-actualizacion-repositorio.webp",
        "ACTUALIZACIÓN", "Desde el repositorio, solo si aceptas"),
    // Sin lámina propia en docs/referencias/: patrón de panel de
    // Mercados fase 24, declarado como tal, no como clon 1:1.
    Espec25("DETALLE_ACTIVO", "(sin lámina propia; patrón fase 24)",
        "DETALLE DE ACTIVO", "Precio, variación y fuente reales")
)

fun espec25(clave: String): Espec25 =
    ESPEC25.firstOrNull { it.clave == clave }
        ?: Espec25(clave, "(sin referencia)", clave, "")

/** Fracción 0..1 honesta: sin denominador, 0 (no se inventa). */
fun fraccion25(parte: Int, total: Int): Float =
    if (total <= 0) 0f else (parte.toFloat() / total).coerceIn(0f, 1f)

/** Porcentaje entero o null sin denominador real. */
fun pct25(parte: Int, total: Int): Int? =
    if (total <= 0) null else (parte * 100 / total).coerceIn(0, 100)

/** Salud 0..100 de fuentes por estado; null sin comprobaciones. */
fun salud25(estados: List<String>): Int? {
    if (estados.isEmpty()) return null
    val puntos = estados.sumOf {
        when (it) {
            "OPERATIVA" -> 100
            "DEGRADADA" -> 55
            else -> 0
        }
    }
    return (puntos / estados.size).coerceIn(0, 100)
}

/** Panel biselado tipo Inicio/Fase24: esquinas cortadas y riel. */
@Composable
private fun Panel25(acento: Color = Cian, contenido: @Composable () -> Unit) {
    val forma = RoundedCornerShape(
        topStart = 4.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp
    )
    Box(
        Modifier.fillMaxWidth().clip(forma)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF000000), Color(0xFF000000), Color(0xFF000000))
                )
            )
            .border(1.dp, acento.copy(alpha = 0.55f), forma)
            .padding(14.dp)
    ) {
        Box(
            Modifier.fillMaxWidth(0.42f).height(2.dp)
                .background(Brush.horizontalGradient(listOf(acento, Color.Transparent)))
        )
        Column(Modifier.padding(top = 6.dp)) { contenido() }
    }
}

