package com.dujani.cryptoalert

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

// Fase 45: piel exacta por pantalla. La pantalla activa manda su
// numero y cada placa, boton y fondo usa los assets recortados de
// ESA imagen subida por Dujani, no los de la 001.
val LocalPiel45 = compositionLocalOf { Fase45Core.pieles.first() }

fun textura45(numero: String): Int = when (numero) {
        "001" -> R.drawable.cobre45_textura_001
        "002" -> R.drawable.cobre45_textura_002
        "003" -> R.drawable.cobre45_textura_003
        "004" -> R.drawable.cobre45_textura_004
        "005" -> R.drawable.cobre45_textura_005
        "006" -> R.drawable.cobre45_textura_006
        "007" -> R.drawable.cobre45_textura_007
        "008" -> R.drawable.cobre45_textura_008
        "009" -> R.drawable.cobre45_textura_009
        "010" -> R.drawable.cobre45_textura_010
        "011" -> R.drawable.cobre45_textura_011
        "012" -> R.drawable.cobre45_textura_012
        "013" -> R.drawable.cobre45_textura_013
        "014" -> R.drawable.cobre45_textura_014
        "015" -> R.drawable.cobre45_textura_015
        "016" -> R.drawable.cobre45_textura_016
        "017" -> R.drawable.cobre45_textura_017
        "018" -> R.drawable.cobre45_textura_018
        "019" -> R.drawable.cobre45_textura_019
        "020" -> R.drawable.cobre45_textura_020
        "021" -> R.drawable.cobre45_textura_021
        "022" -> R.drawable.cobre45_textura_022
        "023" -> R.drawable.cobre45_textura_023
        "024" -> R.drawable.cobre45_textura_024
        "025" -> R.drawable.cobre45_textura_025
        "026" -> R.drawable.cobre45_textura_026
        "027" -> R.drawable.cobre45_textura_027
        "028" -> R.drawable.cobre45_textura_028
        "029" -> R.drawable.cobre45_textura_029
        "030" -> R.drawable.cobre45_textura_030
        "031" -> R.drawable.cobre45_textura_031
        "032" -> R.drawable.cobre45_textura_032
        "033" -> R.drawable.cobre45_textura_033
        "034" -> R.drawable.cobre45_textura_034
        "035" -> R.drawable.cobre45_textura_035
        "036" -> R.drawable.cobre45_textura_036
        "037" -> R.drawable.cobre45_textura_037
        "038" -> R.drawable.cobre45_textura_038
        "039" -> R.drawable.cobre45_textura_039
        "040" -> R.drawable.cobre45_textura_040
        "041" -> R.drawable.cobre45_textura_041
        "042" -> R.drawable.cobre45_textura_042
        "043" -> R.drawable.cobre45_textura_043
        "044" -> R.drawable.cobre45_textura_044
        "045" -> R.drawable.cobre45_textura_045
        "046" -> R.drawable.cobre45_textura_046
        "047" -> R.drawable.cobre45_textura_047
        "048" -> R.drawable.cobre45_textura_048
        else -> R.drawable.cobre45_textura_001
    }

fun boton45(numero: String): Int = when (numero) {
        "001" -> R.drawable.cobre45_boton_001
        "002" -> R.drawable.cobre45_boton_002
        "003" -> R.drawable.cobre45_boton_003
        "004" -> R.drawable.cobre45_boton_004
        "005" -> R.drawable.cobre45_boton_005
        "006" -> R.drawable.cobre45_boton_006
        "007" -> R.drawable.cobre45_boton_007
        "008" -> R.drawable.cobre45_boton_008
        "009" -> R.drawable.cobre45_boton_009
        "010" -> R.drawable.cobre45_boton_010
        "011" -> R.drawable.cobre45_boton_011
        "012" -> R.drawable.cobre45_boton_012
        "013" -> R.drawable.cobre45_boton_013
        "014" -> R.drawable.cobre45_boton_014
        "015" -> R.drawable.cobre45_boton_015
        "016" -> R.drawable.cobre45_boton_016
        "017" -> R.drawable.cobre45_boton_017
        "018" -> R.drawable.cobre45_boton_018
        "019" -> R.drawable.cobre45_boton_019
        "020" -> R.drawable.cobre45_boton_020
        "021" -> R.drawable.cobre45_boton_021
        "022" -> R.drawable.cobre45_boton_022
        "023" -> R.drawable.cobre45_boton_023
        "024" -> R.drawable.cobre45_boton_024
        "025" -> R.drawable.cobre45_boton_025
        "026" -> R.drawable.cobre45_boton_026
        "027" -> R.drawable.cobre45_boton_027
        "028" -> R.drawable.cobre45_boton_028
        "029" -> R.drawable.cobre45_boton_029
        "030" -> R.drawable.cobre45_boton_030
        "031" -> R.drawable.cobre45_boton_031
        "032" -> R.drawable.cobre45_boton_032
        "033" -> R.drawable.cobre45_boton_033
        "034" -> R.drawable.cobre45_boton_034
        "035" -> R.drawable.cobre45_boton_035
        "036" -> R.drawable.cobre45_boton_036
        "037" -> R.drawable.cobre45_boton_037
        "038" -> R.drawable.cobre45_boton_038
        "039" -> R.drawable.cobre45_boton_039
        "040" -> R.drawable.cobre45_boton_040
        "041" -> R.drawable.cobre45_boton_041
        "042" -> R.drawable.cobre45_boton_042
        "043" -> R.drawable.cobre45_boton_043
        "044" -> R.drawable.cobre45_boton_044
        "045" -> R.drawable.cobre45_boton_045
        "046" -> R.drawable.cobre45_boton_046
        "047" -> R.drawable.cobre45_boton_047
        "048" -> R.drawable.cobre45_boton_048
        else -> R.drawable.cobre45_boton_001
    }

fun emblema45(numero: String): Int = when (numero) {
        "001" -> R.drawable.cobre45_emblema_001
        "002" -> R.drawable.cobre45_emblema_002
        "003" -> R.drawable.cobre45_emblema_003
        "004" -> R.drawable.cobre45_emblema_004
        "005" -> R.drawable.cobre45_emblema_005
        "006" -> R.drawable.cobre45_emblema_006
        "007" -> R.drawable.cobre45_emblema_007
        "008" -> R.drawable.cobre45_emblema_008
        "009" -> R.drawable.cobre45_emblema_009
        "010" -> R.drawable.cobre45_emblema_010
        "011" -> R.drawable.cobre45_emblema_011
        "012" -> R.drawable.cobre45_emblema_012
        "013" -> R.drawable.cobre45_emblema_013
        "014" -> R.drawable.cobre45_emblema_014
        "015" -> R.drawable.cobre45_emblema_015
        "016" -> R.drawable.cobre45_emblema_016
        "017" -> R.drawable.cobre45_emblema_017
        "018" -> R.drawable.cobre45_emblema_018
        "019" -> R.drawable.cobre45_emblema_019
        "020" -> R.drawable.cobre45_emblema_020
        "021" -> R.drawable.cobre45_emblema_021
        "022" -> R.drawable.cobre45_emblema_022
        "023" -> R.drawable.cobre45_emblema_023
        "024" -> R.drawable.cobre45_emblema_024
        "025" -> R.drawable.cobre45_emblema_025
        "026" -> R.drawable.cobre45_emblema_026
        "027" -> R.drawable.cobre45_emblema_027
        "028" -> R.drawable.cobre45_emblema_028
        "029" -> R.drawable.cobre45_emblema_029
        "030" -> R.drawable.cobre45_emblema_030
        "031" -> R.drawable.cobre45_emblema_031
        "032" -> R.drawable.cobre45_emblema_032
        "033" -> R.drawable.cobre45_emblema_033
        "034" -> R.drawable.cobre45_emblema_034
        "035" -> R.drawable.cobre45_emblema_035
        "036" -> R.drawable.cobre45_emblema_036
        "037" -> R.drawable.cobre45_emblema_037
        "038" -> R.drawable.cobre45_emblema_038
        "039" -> R.drawable.cobre45_emblema_039
        "040" -> R.drawable.cobre45_emblema_040
        "041" -> R.drawable.cobre45_emblema_041
        "042" -> R.drawable.cobre45_emblema_042
        "043" -> R.drawable.cobre45_emblema_043
        "044" -> R.drawable.cobre45_emblema_044
        "045" -> R.drawable.cobre45_emblema_045
        "046" -> R.drawable.cobre45_emblema_046
        "047" -> R.drawable.cobre45_emblema_047
        "048" -> R.drawable.cobre45_emblema_048
        else -> R.drawable.cobre45_emblema_001
    }

fun color45(hex: String): Color =
    Color(android.graphics.Color.parseColor(hex))

/** Emblema exacto de la pantalla como medallon de fondo con halo. */
@Composable
fun BoxScope.Emblema45(alpha: Float = .20f) {
    val piel = LocalPiel45.current
    Image(
        painterResource(emblema45(piel.numero)),
        contentDescription = null,
        modifier = Modifier.align(Alignment.Center).size(360.dp),
        contentScale = ContentScale.Crop,
        alpha = alpha
    )
}
