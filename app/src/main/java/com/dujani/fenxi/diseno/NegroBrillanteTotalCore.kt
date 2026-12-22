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
