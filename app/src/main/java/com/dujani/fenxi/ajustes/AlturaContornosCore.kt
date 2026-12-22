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
