package com.dujani.cryptoalert.actualizacion

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.ajustes.*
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
