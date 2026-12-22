// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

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
object Fase76Core {
    val negroBrillante = Color(0xFF000000)
    val inventario76 = listOf(
        "tema: background/surface/contenedores negros",
        "botones y chips: contenedor negro, texto de acento",
        "fondos explicitos oscuros heredados a negro",
        "menus, submenus, dialogos y funciones incluidos"
    )
}
