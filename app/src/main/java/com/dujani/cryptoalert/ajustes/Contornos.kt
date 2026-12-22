// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.ajustes

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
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
