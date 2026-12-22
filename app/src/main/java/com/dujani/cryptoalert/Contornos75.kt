// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.unit.dp

/**
 * Administrador central de contornos (fase 75).
 * CONTORNO (grosor del borde) y ALTURA DE CONTORNOS (alto de
 * cada placa) son globales e independientes: cambiar uno nunca
 * mueve el otro. Se persisten en DataStore (temaContorno y
 * temaAnchoControles, claves historicas) y se aplican en tiempo
 * real via LocalTema48 a toda la aplicacion. Sin redondez:
 * esquinas cortadas octogonales, nunca redondeadas.
 */
object Contornos75 {
    fun contorno(valor: Int): Int = valor.coerceIn(0, 100)
    fun altura(valor: Int): Int = valor.coerceIn(0, 100)
    /** Grosor real del borde: 0 sin borde, 100 = 2.5 dp. */
    fun bordeDp(contorno: Int) = (contorno(contorno) / 40f).dp
    /** Escala vertical: 50 = altura actual, solo altura. */
    fun escalaAltura(altura: Int): Float =
        Fase68Core.escalaAltura68(altura(altura))
    /** Forma de placa sin redondez: esquina cortada. */
    fun forma(corteDp: Float = 10f) = CutCornerShape(corteDp.dp)
}
