// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.ajustes

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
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
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

/**
 * Fase 63: todas las letras en mayusculas sin excepcion.
 * El Text compartido de la app pasa por aqui: cualquier texto
 * que se pinte se convierte a mayusculas en el momento de
 * mostrarse, venga de un literal, de datos reales o de una
 * descripcion guardada. Los campos de escritura no se tocan:
 * lo que Dujani escribe se guarda tal cual.
 */
object MayusculasCore {
    const val rotacionTarjetasMs = 10_000L
    fun mayusculas63(texto: String): String = texto.uppercase()

    /** Decimales de entrada/objetivo/stop segun magnitud:
     *  HBAR a $0.04 ya no sale $0. */
    fun decimales63(v: Double): Int = when {
        kotlin.math.abs(v) >= 1000 -> 0
        kotlin.math.abs(v) >= 1 -> 2
        kotlin.math.abs(v) >= 0.01 -> 4
        else -> 6
    }
    val puntos = listOf(
        "ROTACION DE TARJETAS CADA 10 SEGUNDOS",
        "LA MAS FUERTE AHORA AL TAMANO DE HIPOTESIS",
        "IA CALIBRADA CENTRADO DEBAJO DEL BOTON",
        "VENTA CORTO ROJO Y COMPRA LARGO VERDE",
        "SENAL DESTACADA IA AL TAMANO DEL BOTON",
        "HBAR ICONO OFICIAL VECTORIAL",
        "ELIMINAR EN ALERTAS DISPARADAS Y REGLAS",
        "TODAS LAS LETRAS EN MAYUSCULAS SIN EXCEPCION"
    )
}


/** Fase 67: escala el tamano segun la barra principal o de
 *  descripcion (0-100) elegida en FUENTES, en toda la app. */
object Tamanos110 {
    // Fase 112, captura de Dujani: titulos al tamano del
    // titular de la tarjeta de Noticias y descripcion,
    // numeros y etiquetas al tamano de su descripcion,
    // sin excepcion en toda la app. Solo dos tamanos.
    const val TITULO = 16f
    const val DESCRIPCION = 13f
    const val NUMERO = DESCRIPCION
    const val ETIQUETA = DESCRIPCION
    /** Fase 116: etiqueta de cada texto. Principal =
     *  titulos y botones; descripcion = textos de apoyo,
     *  etiquetas y numeros (los numeros siempre como la
     *  descripcion, aunque vengan en tamano grande). */
    fun esPrincipal(base: Float, texto: String,
                    peso: FontWeight?): Boolean {
        // Fase 117: Inicio, Senal Destacada y Entrada/
        // Objetivo/Stop etiquetados principal de verdad
        // (sus numeros siguen descripcion por digitos).
        val limpio117 = texto.uppercase().trim()
            .trim('↑', '↓', ' ', '·')
        if (limpio117 in setOf(
                "SEÑAL DESTACADA IA", "SENAL DESTACADA IA",
                "ENTRADA", "OBJETIVO", "STOP", "STOP LOSS",
                "COMPRA / LARGO", "VENTA / CORTO"))
            return true
        val alnum = texto.filter { it.isLetterOrDigit() }
        val digitos = alnum.count { it.isDigit() }
        if (alnum.isNotEmpty() && digitos * 2 >= alnum.length)
            return false
        val negrita = peso != null &&
            peso.weight >= FontWeight.Bold.weight
        return base >= 15f || (negrita && base >= 14f)
    }
    fun unificado(base: Float, texto: String,
                  peso: FontWeight?): Float =
        if (esPrincipal(base, texto, peso)) TITULO
        else DESCRIPCION
    /** Fase 116: las barras 0-100 de FUENTES mandan de
     *  verdad. Con 50/50 quedan los dos tamanos de la
     *  captura de Noticias (titulo 16, descripcion y
     *  numeros 13); al mover cada barra solo cambia su
     *  etiqueta, al momento, en toda la aplicacion. */
    fun aplicado(base: Float, texto: String,
                 peso: FontWeight?, principal: Int,
                 descripcion: Int): Float =
        unificado(base, texto, peso) *
            EtiquetadoNoticiasCore.escalaFuente67(
                if (esPrincipal(base, texto, peso)) principal
                else descripcion)
}

@Composable
private fun tamano67(fontSize: TextUnit, style: TextStyle,
                     texto: String = "",
                     peso: FontWeight? = null): TextUnit {
    val tema = LocalTema48.current
    val base = when {
        fontSize.isSpecified -> fontSize.value
        style.fontSize.isSpecified -> style.fontSize.value
        else -> Tamanos110.DESCRIPCION
    }
    // Fase 116: causa del fallo de la captura: la fase 114
    // dejo las barras sin efecto. Ahora el tema vigente
    // (state.ajustes, aplicado al momento al guardar)
    // escala cada etiqueta con su propia barra.
    return Tamanos110.aplicado(base, texto, peso,
        tema.tamanoPrincipal, tema.tamanoDescripcion).sp
}

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val tamanoFinal = tamano67(fontSize, style, text, fontWeight)
    androidx.compose.material3.Text(
        text = MayusculasCore.mayusculas63(text), modifier = modifier,
        color = color, autoSize = null,
        fontSize = tamanoFinal,
        // Fase 88: tipo y estilo de fuente a todas sin
        // excepcion; la vista previa conserva su familia.
        fontStyle = if (LocalTema48.current.estiloFuente ==
            "ITÁLICA") FontStyle.Italic else FontStyle.Normal,
        fontWeight = if (LocalTema48.current.estiloFuente ==
            "BOLD") FontWeight.Bold else fontWeight,
        fontFamily = fontFamily ?: style.fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = if (lineHeight.isSpecified &&
            tamanoFinal.isSpecified &&
            lineHeight.value < tamanoFinal.value * 1.2f)
            (tamanoFinal.value * 1.25f).sp else lineHeight, overflow = overflow,
        softWrap = softWrap, maxLines = maxLines,
        minLines = minLines, onTextLayout = onTextLayout,
        style = style)
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val enMayusculas = AnnotatedString(
        MayusculasCore.mayusculas63(text.text),
        text.spanStyles.map { rango ->
            androidx.compose.ui.text.AnnotatedString.Range(
                rango.item.copy(
                    fontSize = TextUnit.Unspecified),
                rango.start, rango.end, rango.tag)
        }, text.paragraphStyles)
    val tamanoFinal = tamano67(fontSize, style, text.text, fontWeight)
    androidx.compose.material3.Text(
        text = enMayusculas, modifier = modifier,
        color = color, autoSize = null,
        fontSize = tamanoFinal,
        // Fase 88: tipo y estilo de fuente a todas sin
        // excepcion; la vista previa conserva su familia.
        fontStyle = if (LocalTema48.current.estiloFuente ==
            "ITÁLICA") FontStyle.Italic else FontStyle.Normal,
        fontWeight = if (LocalTema48.current.estiloFuente ==
            "BOLD") FontWeight.Bold else fontWeight,
        fontFamily = fontFamily ?: style.fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = if (lineHeight.isSpecified &&
            tamanoFinal.isSpecified &&
            lineHeight.value < tamanoFinal.value * 1.2f)
            (tamanoFinal.value * 1.25f).sp else lineHeight, overflow = overflow,
        softWrap = softWrap, maxLines = maxLines,
        minLines = minLines, inlineContent = inlineContent,
        onTextLayout = onTextLayout ?: {}, style = style)
}
