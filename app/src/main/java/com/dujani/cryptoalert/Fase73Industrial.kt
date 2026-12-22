// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Fase 73 (agregado): toda la aplicacion industrial.
 * Diseno industrial, placas, relieve y colores en toda la
 * aplicacion, sin excepcion: se reviso todo elemento que
 * aun se veia generico/plano en cualquier apartado, menu,
 * submenu, dialogo, boton, lista o control ya existente.
 * Sin inventar nuevas funciones ni apartados: solo capa
 * visual sobre lo que ya existe, sin quitar funciones.
 *
 * Causa de lo generico: el MaterialTheme raiz solo fijaba
 * 11 roles de color y 3 formas; el resto de roles (contene-
 * dores primarios/secundarios, superficies contenedor,
 * tinte de superficie, inversos, error contenedor, etc.)
 * quedaba en el morado/gris por defecto de Material, y eso
 * es lo que pintaban botones, chips de filtro, campos de
 * texto, interruptores, deslizadores, progresos, tarjetas
 * y dialogos sin colores propios en toda la app.
 *
 * Correccion: esquema completo con los tokens industriales
 * existentes (Fase47Core grafito/acero + naranja de
 * contorno de Fase48Core) y radios mecanizados cortos de
 * placa en todos los tamanos (MaterialTheme solo acepta
 * CornerBasedShape; la placa octogonal forma42 sigue en
 * Placa43 y primitivas), aplicado en
 * el MaterialTheme raiz: cubre apartados, menus, submenus,
 * dialogos, botones, listas y controles existentes sin
 * tocar logica, datos ni navegacion.
 */
object Fase73Industrial {
    /** Inventario auditado de controles Material existentes
     *  que dependian del tema (conteos en el codigo). */
    val inventario73 = listOf(
        "Button x20, OutlinedButton x7, TextButton x5",
        "FilterChip x22",
        "OutlinedTextField x23, TextField x1, BasicTextField x1",
        "Switch x16, Slider x6",
        "AlertDialog x3, Dialog x6 (placa Placa43 ya industrial)",
        "Card x1, CircularProgressIndicator x4, " +
            "LinearProgressIndicator x4",
        "Scaffold, cabecera, navegacion, menus y submenus",
        "Sin DropdownMenu, Checkbox, RadioButton, TabRow, " +
            "Snackbar ni selectores de fecha/hora en el codigo"
    )

    private val naranja73 = Fase48Core.naranja
    private val ambar73 = Fase47Core.ambarAdvertencia
    private val metal73 = Fase47Core.metalOscuro
    private val elevado73 = Fase47Core.superficieElevada
    private val fondo73 = Fase47Core.fondo
    private val fondo2_73 = Fase47Core.fondoSecundario
    private val borde73 = Fase47Core.bordeMetalico
    private val bisel73 = Fase47Core.biselIluminado
    private val texto73 = Fase47Core.texto
    private val suave73 = Fase47Core.textoSecundario
    private val tenue73 = Fase47Core.textoTenue
    private val verde73 = Fase47Core.verdeEstado
    private val rojo73 = Fase47Core.rojoCritico
    private val azul73 = Fase47Core.azulTecnico
    private val oscuro73 = Color(0xFF140B04)

    /** Todos los roles de color, sin ningun defecto Material. */
    fun esquemaIndustrial73(colorContorno: Int = 0xFFFF7A1A.toInt()): ColorScheme = darkColorScheme(
        primary = naranja73,
        onPrimary = oscuro73,
        primaryContainer = Color(0xFF000000),
        onPrimaryContainer = Color(0xFFFFD9A0),
        inversePrimary = Color(0xFF8A4A12),
        secondary = ambar73,
        onSecondary = oscuro73,
        secondaryContainer = Color(0xFF000000),
        onSecondaryContainer = texto73,
        tertiary = verde73,
        onTertiary = Color(0xFF04140A),
        tertiaryContainer = Color(0xFF000000),
        onTertiaryContainer = Color(0xFFB9F5CE),
        background = fondo73,
        onBackground = texto73,
        surface = Color(0xFF000000),
        onSurface = texto73,
        surfaceVariant = Color(0xFF000000),
        onSurfaceVariant = suave73,
        surfaceTint = Color(0xFF000000),
        inverseSurface = Color(0xFF000000),
        inverseOnSurface = texto73,
        error = rojo73,
        onError = Color(0xFF1A0505),
        errorContainer = Color(0xFF000000),
        onErrorContainer = Color(0xFFFFC9CB),
        // Fase 79: contornos Material (campos, botones, chips)
        // al Color de contornos global elegido.
        outline = Color(colorContorno),
        outlineVariant = Color(colorContorno).copy(alpha = .5f),
        scrim = Color(0xCC000000),
        surfaceBright = Color(0xFF000000),
        surfaceDim = Color(0xFF000000),
        surfaceContainer = Color(0xFF000000),
        surfaceContainerHigh = Color(0xFF000000),
        surfaceContainerHighest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF000000),
        surfaceContainerLowest = Color(0xFF000000)
    )

    /** Radios mecanizados cortos de placa en todos los
     *  tamanos: botones, chips, campos, tarjetas y dialogos
     *  sin redondez: esquina cortada octogonal (fase 75). */
    fun formasIndustriales73(): Shapes = Shapes(
        extraSmall = CutCornerShape(4.dp),
        small = CutCornerShape(Fase47Core.radioControl),
        medium = CutCornerShape(Fase47Core.radioPanel),
        large = CutCornerShape(Fase47Core.radioPanel),
        extraLarge = CutCornerShape(10.dp)
    )

    /** Acentos con significado real, sin cambiar funciones. */
    val acentoInfo73 = azul73
    val acentoBisel73 = bisel73
    val textoTenue73 = tenue73
}
