// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.ui.graphics.Color

// Fase 75: todo lo que esta dentro de un contorno, fondo negro
// brillante sin excepcion (botones, opciones, tarjetas, menus,
// submenus y dialogos). Base negra pura; el brillo lo dan el
// shader AGSL (banda especular y borde superior) y los contornos
// naranja, que quedan intactos.
object Fase75Core {
    val negroBrillante = Color(0xFF000000)
    val negroBrillanteAlto = Color(0xFF050505)
}
