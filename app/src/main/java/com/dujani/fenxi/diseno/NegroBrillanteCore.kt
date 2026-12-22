// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.diseno

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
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
