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
object Contornos {
    fun contorno(valor: Int): Int = valor.coerceIn(0, 100)
    fun altura(valor: Int): Int = valor.coerceIn(0, 100)
    /** Grosor real del borde: 0 sin borde, 100 = 2.5 dp. */
    fun bordeDp(contorno: Int) = (contorno(contorno) / 40f).dp
    /** Escala vertical: 50 = altura actual, solo altura. */
    fun escalaAltura(altura: Int): Float =
        AlturaContornosCore.escalaAltura68(altura(altura))
    /** Forma de placa sin redondez: esquina cortada. */
    fun forma(corteDp: Float = 10f) = CutCornerShape(corteDp.dp)
}
