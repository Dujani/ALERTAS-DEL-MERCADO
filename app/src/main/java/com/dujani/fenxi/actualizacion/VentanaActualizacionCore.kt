// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.actualizacion

import com.dujani.fenxi.*

import com.dujani.fenxi.ajustes.*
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
/** Fase 55: ventana compacta, huella automatica, SOL en Inicio,
 *  Secciones (Manual abajo centrado) e icono completo. */
object VentanaActualizacionCore {
    // Ventana de actualizacion: 60 % menos alta que a pantalla
    // completa; tope duro en dp y novedades con scroll.
    const val ventanaAltoMaxDp = 430
    const val novedadesAltoMaxDp = 110
    // Secciones: Auto/Seguridad mismo alto que Senales/Mercado.
    const val botonSeccionAltoDp = 158
    const val manualAltoDp = 110
    // Icono principal/escritorio: simbolo al 50 % del lienzo,
    // completo con fondo industrial (antes 61 % sin fondo).
    const val iconoFraccion = 0.50f
    val seccionesSinManual = setOf("001", "006", "038", "041")
}
