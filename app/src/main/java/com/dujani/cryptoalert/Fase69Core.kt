// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Fase 69: ALTURA DE CONTORNOS en todos los contornos.
 *
 * Dujani: que se aplique a todos los contornos donde haya
 * contornos, menu, submenu, toda la aplicacion, sin
 * excepcion, controlando la altura y nunca el ancho.
 *
 * La fase 68 solo escalaba el relleno vertical de las placas
 * (11 dp por lado: unos 4 dp de diferencia entre el minimo y
 * el maximo), casi invisible en menus y submenus. Ahora el
 * relleno vertical de cada contorno crece o baja de verdad:
 * en 50 queda como estaba, en 100 cada contorno gana 14 dp
 * por lado (28 dp mas alto) y en 0 pierde lo mismo hasta un
 * minimo de 2 dp por lado para que el texto nunca se corte.
 * El ancho no se toca en ningun caso.
 */
object Fase69Core {
    /** Dp extra por lado segun la barra 0-100 (50 = 0). */
    fun extra69(valor: Int): Float =
        (valor.coerceIn(0, 100) - 50) / 50f * 18f

    /** Relleno vertical real de un contorno de [baseDp]. */
    fun relleno69(baseDp: Float, valor: Int): Float =
        maxOf(2f, baseDp + extra69(valor))

    /** Alto total de un contorno cuadrado de [baseDp] (icono
     *  con contorno): solo crece en vertical. */
    fun altoIcono69(baseDp: Float, valor: Int): Float =
        maxOf(baseDp * 0.6f, baseDp + extra69(valor))

    /** Inventario de contornos cubiertos en la fase 69. */
    val contornos69 = listOf(
        "placas y tarjetas", "menus y submenus", "filas",
        "botones", "chips", "cabecera", "barra inferior",
        "buscador", "campos de texto", "dialogos y ventanas",
        "radar y sus botones", "iconos con contorno",
        "barras", "deslizador", "interruptor",
        "celdas y pastillas sueltas")
}

/** Relleno vertical de contorno segun ALTURA DE CONTORNOS. */
@Composable
fun Modifier.rellenoContorno69(baseDp: Float): Modifier =
    padding(vertical = Fase69Core.relleno69(baseDp,
        LocalTema48.current.alturaContornos).dp)

/** Alto minimo de contorno segun ALTURA DE CONTORNOS. */
@Composable
fun Modifier.altoMinContorno69(baseDp: Float): Modifier =
    heightIn(min = Fase68Core.altura68(baseDp,
        LocalTema48.current.alturaContornos).dp)

/** Alto exacto de contorno segun ALTURA DE CONTORNOS. */
@Composable
fun Modifier.altoContorno69(baseDp: Float): Modifier =
    height(Fase68Core.altura68(baseDp,
        LocalTema48.current.alturaContornos).dp)

/** Caja de icono con contorno: ancho fijo, alto segun la
 *  barra ALTURA DE CONTORNOS. */
@Composable
fun Modifier.tamanoContorno69(baseDp: Int): Modifier =
    size(width = baseDp.dp,
        height = Fase69Core.altoIcono69(baseDp.toFloat(),
            LocalTema48.current.alturaContornos).dp)
