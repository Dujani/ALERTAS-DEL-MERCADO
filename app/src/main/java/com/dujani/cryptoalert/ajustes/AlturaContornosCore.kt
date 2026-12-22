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
/**
 * Fase 68: ALTURA DE CONTORNOS.
 *
 * Dujani renombro "ANCHO DE CONTROLES Y CONTORNOS" a
 * ALTURA DE CONTORNOS: la barra 0-100 ya no ensancha nada,
 * controla la altura de cada contorno sin excepcion (placas,
 * tarjetas, botones, chips, filas, barras, cabecera, buscador
 * y radar), mas alto o de menor altura, nunca mas ancho.
 *
 * 50 es la altura actual (escala 1.0); 0 baja a 0.65 y 100
 * sube a 1.35. El valor guardado se conserva tal cual (misma
 * clave de ajustes de fases anteriores): quien lo tenia en 5
 * sigue en 5, solo cambia el nombre y que ahora manda en la
 * altura de todos los contornos.
 */
object AlturaContornosCore {
    const val etiqueta68 = "ALTURA DE CONTORNOS"

    /** Inteligencia IA: botones con los nombres de los
     *  Mercados acomodados en cuatro columnas. */
    const val columnasMercados68 = 4

    /** Titulos principales de Inteligencia IA para la barra
     *  de tamano principal; sus valores (SIN CASOS, 0, 0/0)
     *  son descripciones. */
    val titulosPrincipales68 =
        listOf("PRECISIÓN", "SEÑALES", "ACIERTOS")
    const val tamanoTituloPrincipal68 = 14
    const val tamanoDescripcion68 = 12

    /** Altura de contornos 0-100 -> escala vertical real. */
    fun escalaAltura68(valor: Int): Float =
        0.65f + valor.coerceIn(0, 100) / 100f * 0.7f

    /** Altura real en dp de un contorno de [baseDp] dp. */
    fun altura68(baseDp: Float, valor: Int): Float =
        baseDp * escalaAltura68(valor)
}
