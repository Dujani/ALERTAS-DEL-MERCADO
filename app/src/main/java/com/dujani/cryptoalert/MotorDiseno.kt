package com.dujani.cryptoalert

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Motor de diseño único OMEGA 300 (fase 14: reconstrucción desde cero
// según Crypto_Alert_AI_OMEGA_300.zip, ultra-futurista.css cascada final): fondo, tarjetas,
// botones, iconos, navegación, diálogos y flotante leen TODOS estos
// valores. Ningún color suelto fuera de este archivo: la paleta medida
// de píxeles (docs/CLONACION-DISENO.md y docs/MANIFIESTO-DISENO.md)
// vive aquí y el resto de la app la consume por nombre.

object MotorDiseno {
    // Paleta medida de las referencias
    val fondo = Color(0xFF01040B)
    val fondoAlto = Color(0xFF020A14)
    val fondoBajo = Color(0xFF01040B)
    val tarjeta = Color(0xFF04101E)
    val tarjeta2 = Color(0xFF061A2C)
    val cristalClaro = Color(0xFF09243A)
    val cristalOscuro = Color(0xFF030C17)
    val cristalMedio = Color(0xFF061A2C)
    val cristalIcono = Color(0xFF0D3B53)
    val cristalIcono2 = Color(0xFF04101E)
    val cristalProfundo = Color(0xFF020711)
    val pistaBarra = Color(0xFF061523)
    val borde = Color(0xFF1B5A72)
    val bordeNeonMedio = Color(0xFF35EAFF)
    val cian = Color(0xFF35EAFF)
    val verde = Color(0xFF35FF9D)
    val rojo = Color(0xFFFF4267)
    val rojoRadar = Color(0xFFFF4267)
    val ambar = Color(0xFFFFB447)
    val naranjaAlto = Color(0xFFFB923C)
    val violeta = Color(0xFF8C74FF)
    val turquesa = Color(0xFF2DD4BF)
    val moradoActor = Color(0xFFB388FF)
    val coralActor = Color(0xFFFF8A65)
    val azulResplandor = Color(0xFF123A8A)
    val pistaApagada = Color(0xFF10283C)
    val texto = Color(0xFFEFFAFF)
    val textoSuave = Color(0xFF7392A8)
    val textoSobreNeon = Color(0xFF001018)
    val textoMapa = Color(0xFFE6F2FF)
    val blanco = Color.White
    val negro = Color.Black
    val transparente = Color.Transparent
    val tarjetaTranslucida = Color(0xAA081828)
    val campoTranslucido = Color(0x66081828)
    val flotante = Color(0xCC0A2036)
    val navegacion = Color(0xFF030A14)
    // Tokens del ejemplo (styles/tokens.css) sin equivalente previo
    val cianSuave = Color(0xFFC9FAFF)
    val azul = Color(0xFF3D8BFF)
    val amarillo = Color(0xFFF5D90A)
    val texto2 = Color(0xFFC9FAFF)
    val chipFondo = Color(0xFF0B354B)
    val chipBorde = Color(0xFF2586A4)
    val campoFondo = Color(0xFF071B2C)
    val campoBorde = Color(0xFF24536D)
    // OMEGA 300: superficie 3, línea HUD y acentos de la cascada final
    val superficie3 = Color(0xFF09243A)
    val lineaHud = Color(0xFF35EAFF)
    val verdeOmega = Color(0xFF35FF9D)
    val violetaOmega = Color(0xFF8C74FF)
    val cortePanel = 13.dp
    val corteBoton = 8.dp
    val reticulaDp = 36.dp

    // Colores de marca por activo (icono circular de la referencia)
    val activoBtc = Color(0xFFF7931A)
    val activoEth = Color(0xFF627EEA)
    val activoXrp = Color(0xFF25A4E8)
    val activoXlm = Color(0xFF7D7DFF)
    val activoHbar = Color(0xFF00B9A3)
    val activoSol = Color(0xFF9945FF)
    val activoOro = Color(0xFFF5C542)
    val activoPlata = Color(0xFFC0C8D8)
    val activoPetroleo = Color(0xFF8A6D3B)
    val activoIndice = Color(0xFF76B900)

    // Geometría (dp) y tipografía (sp) de la referencia
    val radioTarjeta = 8.dp
    val radioBoton = 5.dp
    val radioChip = 4.dp
    val rellenoPantalla = 16.dp
    val rellenoTarjeta = 14.dp
    val separacion = 10.dp
    val altoBoton = 52.dp
    val altoNav = 64.dp
    val tituloSp = 24.sp
    val subtituloSp = 13.sp
    val cuerpoSp = 14.sp
    val chipSp = 11.sp

    // Material cristal: gradientes y glow compartidos
    fun gradienteCristal(): Brush = Brush.linearGradient(
        listOf(cristalClaro, tarjeta, cristalOscuro, tarjeta2)
    )
    fun gradienteBordeNeon(): Brush = Brush.linearGradient(
        listOf(
            cian.copy(alpha = 0.95f), bordeNeonMedio,
            verde.copy(alpha = 0.75f), borde,
            cian.copy(alpha = 0.55f)
        )
    )
    fun gradienteFondo(): Brush = Brush.verticalGradient(
        listOf(fondoAlto, fondo, fondoBajo)
    )
    fun gradienteNeon(): Brush = Brush.linearGradient(listOf(cian, verde))
}

/** Estados completos de cualquier componente, con el material de la imagen. */
enum class EstadoComponente { NORMAL, PRESIONADO, SELECCIONADO, DESACTIVADO }

data class MaterialEstado(
    val fondo: Brush,
    val borde: Brush,
    val texto: Color,
    val alfa: Float,
    val escala: Float,
    val elevacion: Dp
)

fun materialEstado(
    estado: EstadoComponente,
    acento: Color = MotorDiseno.cian
): MaterialEstado = when (estado) {
    EstadoComponente.NORMAL -> MaterialEstado(
        MotorDiseno.gradienteCristal(), MotorDiseno.gradienteBordeNeon(),
        acento, 1f, 1f, 10.dp
    )
    EstadoComponente.PRESIONADO -> MaterialEstado(
        Brush.linearGradient(
            listOf(acento.copy(alpha = 0.42f), MotorDiseno.tarjeta2)
        ),
        Brush.linearGradient(listOf(acento, MotorDiseno.verde)),
        MotorDiseno.texto, 1f, 0.97f, 4.dp
    )
    EstadoComponente.SELECCIONADO -> MaterialEstado(
        MotorDiseno.gradienteNeon(),
        Brush.linearGradient(listOf(MotorDiseno.blanco.copy(alpha = 0.5f), acento)),
        MotorDiseno.textoSobreNeon, 1f, 1f, 14.dp
    )
    EstadoComponente.DESACTIVADO -> MaterialEstado(
        Brush.linearGradient(listOf(MotorDiseno.tarjeta, MotorDiseno.cristalOscuro)),
        Brush.linearGradient(listOf(MotorDiseno.borde, MotorDiseno.borde)),
        MotorDiseno.textoSuave, 0.45f, 1f, 0.dp
    )
}

/**
 * Adaptación sin deformar: factor según ancho disponible y escala de
 * letra del sistema. Nunca por debajo de 0.85 ni por encima de 1.3;
 * el alto mínimo crece con la letra para no encimar ni recortar.
 */
fun factorAdaptacion(anchoDp: Float, escalaLetra: Float): Float {
    val porAncho = when {
        anchoDp < 340f -> 0.88f
        anchoDp < 400f -> 0.96f
        anchoDp > 600f -> 1.12f
        else -> 1f
    }
    val porLetra = escalaLetra.coerceIn(0.85f, 1.3f)
    return (porAncho * porLetra).coerceIn(0.85f, 1.3f)
}

fun altoMinimoAdaptado(base: Dp, escalaLetra: Float): Dp =
    base * escalaLetra.coerceIn(1f, 1.6f)

/** Botón del motor con estados normal/presionado/seleccionado/desactivado. */
@Composable
fun BotonMotor(
    texto: String,
    modifier: Modifier = Modifier,
    acento: Color = MotorDiseno.cian,
    seleccionado: Boolean = false,
    activado: Boolean = true,
    alTocar: () -> Unit = {}
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val estado = when {
        !activado -> EstadoComponente.DESACTIVADO
        presionado -> EstadoComponente.PRESIONADO
        seleccionado -> EstadoComponente.SELECCIONADO
        else -> EstadoComponente.NORMAL
    }
    val material = materialEstado(estado, acento)
    val escalaLetra = LocalDensity.current.fontScale
    Box(
        modifier
            .heightIn(min = altoMinimoAdaptado(MotorDiseno.altoBoton, escalaLetra))
            .scale(material.escala)
            .alpha(material.alfa)
            .shadow(
                material.elevacion, RoundedCornerShape(MotorDiseno.radioBoton),
                ambientColor = acento.copy(alpha = 0.55f),
                spotColor = MotorDiseno.verde.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(MotorDiseno.radioBoton))
            .background(material.fondo)
            .border(1.2.dp, material.borde, RoundedCornerShape(MotorDiseno.radioBoton))
            .clickable(
                interactionSource = interaccion, indication = null,
                enabled = activado
            ) { alTocar() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = material.texto, fontWeight = FontWeight.Bold,
            fontSize = MotorDiseno.cuerpoSp, textAlign = TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Chip del motor con los mismos estados. */
@Composable
fun ChipMotor(
    texto: String,
    acento: Color = MotorDiseno.cian,
    seleccionado: Boolean = false,
    activado: Boolean = true,
    alTocar: () -> Unit = {}
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val estado = when {
        !activado -> EstadoComponente.DESACTIVADO
        presionado -> EstadoComponente.PRESIONADO
        seleccionado -> EstadoComponente.SELECCIONADO
        else -> EstadoComponente.NORMAL
    }
    val material = materialEstado(estado, acento)
    Box(
        Modifier.scale(material.escala).alpha(material.alfa)
            .shadow(
                material.elevacion / 2, RoundedCornerShape(MotorDiseno.radioChip),
                ambientColor = acento.copy(alpha = 0.6f),
                spotColor = acento.copy(alpha = 0.5f)
            )
            .clip(RoundedCornerShape(MotorDiseno.radioChip))
            .background(material.fondo)
            .border(1.dp, material.borde, RoundedCornerShape(MotorDiseno.radioChip))
            .clickable(
                interactionSource = interaccion, indication = null,
                enabled = activado
            ) { alTocar() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto, color = material.texto, fontSize = MotorDiseno.chipSp,
            fontWeight = FontWeight.Bold, maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Tarjeta cristal del motor: mismo material en toda la app. */
@Composable
fun TarjetaMotor(
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Box(
        modifier
            .shadow(
                14.dp, RoundedCornerShape(MotorDiseno.radioTarjeta),
                ambientColor = MotorDiseno.cian.copy(alpha = 0.55f),
                spotColor = MotorDiseno.verde.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(MotorDiseno.radioTarjeta))
            .background(MotorDiseno.gradienteCristal())
            .border(
                1.2.dp, MotorDiseno.gradienteBordeNeon(),
                RoundedCornerShape(MotorDiseno.radioTarjeta)
            )
            .padding(MotorDiseno.rellenoTarjeta)
    ) { contenido() }
}

/**
 * Vista previa fiel construida con el diseño real (mismos componentes
 * del motor que usa la app, no una imagen): fondo, tarjeta, estados,
 * navegación y flotante.
 */
@Composable
fun VistaPreviaDiseno() {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val factor = factorAdaptacion(maxWidth.value, LocalDensity.current.fontScale)
        Box(Modifier.fillMaxSize()) {
            FondoProfundoClon()
            Column(
                Modifier.fillMaxSize().padding(MotorDiseno.rellenoPantalla),
                verticalArrangement = Arrangement.spacedBy(MotorDiseno.separacion)
            ) {
                Text(
                    "VISTA PREVIA DEL DISEÑO", color = MotorDiseno.texto,
                    fontSize = MotorDiseno.tituloSp * factor,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Motor único: fondo, tarjetas, botones, iconos, " +
                        "navegación, diálogos y flotante con los mismos valores.",
                    color = MotorDiseno.textoSuave,
                    fontSize = MotorDiseno.subtituloSp
                )
                TarjetaMotor(Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(MotorDiseno.separacion)
                    ) {
                        Text(
                            "ESTADOS", color = MotorDiseno.cian,
                            fontWeight = FontWeight.Bold,
                            fontSize = MotorDiseno.cuerpoSp
                        )
                        BotonMotor("NORMAL", Modifier.fillMaxWidth())
                        BotonMotor(
                            "SELECCIONADO", Modifier.fillMaxWidth(),
                            seleccionado = true
                        )
                        BotonMotor(
                            "DESACTIVADO", Modifier.fillMaxWidth(),
                            activado = false
                        )
                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(MotorDiseno.separacion)
                        ) {
                            ChipMotor("TODO EL MERCADO", seleccionado = true)
                            ChipMotor("SEGUIDOS")
                            ChipMotor("SIN DATO", activado = false)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                // Navegación inferior del motor con selección luminosa
                Row(
                    Modifier.fillMaxWidth()
                        .height(MotorDiseno.altoNav)
                        .clip(RoundedCornerShape(MotorDiseno.radioTarjeta))
                        .background(MotorDiseno.navegacion)
                        .border(
                            1.dp, MotorDiseno.gradienteBordeNeon(),
                            RoundedCornerShape(MotorDiseno.radioTarjeta)
                        )
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("INICIO", "RADAR", "ALERTAS", "MÁS").forEachIndexed { i, t ->
                        ChipMotor(t, seleccionado = i == 0)
                    }
                }
            }
            // Flotante del motor
            Box(
                Modifier.align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 96.dp)
                    .size(56.dp)
                    .shadow(
                        14.dp, CircleShape,
                        ambientColor = MotorDiseno.cian.copy(alpha = 0.6f),
                        spotColor = MotorDiseno.verde.copy(alpha = 0.5f)
                    )
                    .clip(CircleShape)
                    .background(MotorDiseno.gradienteNeon())
                    .border(
                        1.dp, MotorDiseno.blanco.copy(alpha = 0.4f), CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "+", color = MotorDiseno.textoSobreNeon,
                    fontSize = 26.sp, fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

