// © 2026 Dujani. Todos los derechos reservados.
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
import androidx.compose.ui.graphics.Color

// Fase 75: todo lo que esta dentro de un contorno, fondo negro
// brillante sin excepcion (botones, opciones, tarjetas, menus,
// submenus y dialogos). Base negra pura; el brillo lo dan el
// shader AGSL (banda especular y borde superior) y los contornos
// naranja, que quedan intactos.
object NegroBrillanteCore {
    val negroBrillante = Color(0xFF000000)
    val negroBrillanteAlto = Color(0xFF050505)
}
