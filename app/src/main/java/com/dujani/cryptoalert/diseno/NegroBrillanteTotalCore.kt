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

// Fase 76: negro brillante total. Todo lo que esta dentro de un
// contorno y el mismo fondo, negro brillante sin excepcion, hasta
// botones, menus, submenus y funciones. Base negra pura en todos
// los roles de superficie/contenedor/fondo del tema y en los
// fondos explicitos; el brillo lo dan el shader AGSL y los
// contornos naranja. Los acentos de estado (verde/rojo/ambar)
// quedan solo en texto, iconos y contornos, nunca de fondo.
// Los radares conservan su fondo de puntitos verde/rojo pedido
// por Dujani en la fase 73.
object NegroBrillanteTotalCore {
    val negroBrillante = Color(0xFF000000)
    val inventario76 = listOf(
        "tema: background/surface/contenedores negros",
        "botones y chips: contenedor negro, texto de acento",
        "fondos explicitos oscuros heredados a negro",
        "menus, submenus, dialogos y funciones incluidos"
    )
}
