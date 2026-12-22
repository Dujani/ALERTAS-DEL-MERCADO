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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Fase 47: prompt maestro Industrial Retrofuturista Metalico
// Esqueuomorfico. SOLO capa visual: tokens globales negro/grafito/
// acero oscuro. No se toca logica, datos, APIs, BD, navegacion,
// permisos, validaciones ni acciones: las primitivas compartidas
// (FondoCobre41, Placa42/43, Textura/Marco44, MotorDiseno y
// MaterialTheme) leen estos tokens y cubren las 48 pantallas,
// menus, submenus y dialogos sin reescribir cada pantalla.
object IndustrialRetrofuturistaCore {
    val fondo = Color(0xFF000000)
    val fondoSecundario = Color(0xFF000000)
    val superficieElevada = Color(0xFF000000)
    val metalOscuro = Color(0xFF000000)
    val bordeMetalico = Color(0xFF394552)
    val biselIluminado = Color(0xFF566575)
    val texto = Color(0xFFE7EDF3)
    val textoSecundario = Color(0xFF9AA8B6)
    val textoTenue = Color(0xFF687684)
    val verdeEstado = Color(0xFF36D17A)
    val ambarAdvertencia = Color(0xFFF2B84B)
    val rojoCritico = Color(0xFFF05B61)
    val azulTecnico = Color(0xFF48A9E8)

    // Geometria mecanizada: radios moderados, sin capsulas de juguete.
    val radioPanel = 8.dp
    val radioControl = 6.dp
    val radioChip = 4.dp
    val elevacionPanel = 6.dp
    val elevacionControl = 3.dp
    val bordePanel = 1.2.dp
    val bordeControl = 1.dp
    val rellenoPantalla = 10.dp
    val separacion = 10.dp
    val altoBoton = 56.dp
    val tituloSp = 30.sp
    val cuerpoSp = 14.sp
    val etiquetaSp = 11.sp

    val condiciones = listOf(
        "Fidelidad visual industrial en todas las pantallas",
        "Integridad funcional: solo capa visual",
        "Verificacion visual y funcional obligatoria"
    )
    val inventario = listOf(
        "48 pantallas 001-048 en 8 apartados (fase 46)",
        "cabecera placa, titulo, navegacion y submenus",
        "placas, tarjetas, filas, chips y botones fisicos",
        "buscador hundido, interruptores y deslizadores",
        "velocimetro, radar, graficas, barras y medidores",
        "dialogos MaterialTheme, estados vacio/error/carga",
        "PRÓXIMAMENTE rojo con motivo donde falta capacidad"
    )
    val salio = listOf(
        "paleta cobre/naranja dominante", "brasas y glow permanente",
        "textura cobre de imagen en cada placa",
        "boton ambar luminoso tipo casino", "sombras de acento de color"
    )
    val entro = listOf(
        "tokens globales negro/grafito/acero del prompt maestro",
        "acero cepillado sutil y microestrias en superficies",
        "bisel superior iluminado y sombra inferior coherente",
        "marco mecanizado doble, hebillas y tornillos de acero",
        "botones de consola con estados normal/presionado/seleccionado",
        "colores de estado solo con significado real"
    )
    // Las 48 funciones siguen en su apartado de la fase 46.
    val pantallas = ApartadosCore.apartados.flatMap { it.funciones }
}
