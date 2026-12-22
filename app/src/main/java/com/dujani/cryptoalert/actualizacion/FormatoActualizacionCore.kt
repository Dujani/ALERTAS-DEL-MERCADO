package com.dujani.cryptoalert.actualizacion

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
import com.dujani.cryptoalert.diseno.*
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
/** Fase 57: tamanos uniformes en Actualizacion, formato de
 *  dinero simbolo + cantidad + codigo, descarga en segundo
 *  plano e historial de retroceso al momento anterior. */
object FormatoActualizacionCore {
    /** Valor bajo INSTALADA, NUEVA y TAMANO: un solo tamano. */
    const val TAMANO_VALOR_ACTUALIZACION_SP = 16
    /** DESCARGAR E INSTALAR y COMPROBAR ACTUALIZACION con el
     *  mismo tamano que AVISARME DE NUEVAS VERSIONES (16 sp). */
    const val TAMANO_BOTON_ACTUALIZACION_SP = 16
    const val TAMANO_AVISARME_SP = 16

    /** Actualizacion (039) y Seguridad (040) ya tienen su fila
     *  principal en Ajustes y Autodiagnostico (036) sale de
     *  Funciones de Ajustes: no se repiten. Acerca de va al
     *  final de todo el apartado. */
    val REPETIDAS_EN_AJUSTES57 = setOf("036", "039", "040")

    fun mostrarEnSubmenu57(apartadoNumero: String, funcionNumero: String): Boolean =
        funcionNumero != apartadoNumero &&
            !(apartadoNumero == "038" && funcionNumero in REPETIDAS_EN_AJUSTES57)

    /** "$ 1,486.29 USD" / "$ 1,486.29 MXN": signo al inicio,
     *  cantidad en medio y divisa al final. */
    fun formatoDinero57(simbolo: String, cantidad: String, codigo: String): String {
        val cod = codigo.uppercase().trim()
        // Fase 71: el peso mexicano va solo como MXN, sin $MXN.
        if (cod == "MXN") return "${cantidad.trim()} MXN"
        val signo = simbolo.trim().ifBlank { if (cod == "USD") "$" else cod }
        return "$signo ${cantidad.trim()} $cod"
    }

    /** Historial de pantallas: retroceder vuelve a la pantalla
     *  anterior exacta; sin historial se queda en Inicio y
     *  nunca sale de la aplicacion ni salta al menu principal
     *  desde una opcion abierta. */
    fun destinoAtras57(actual: String, historial: List<String>): String =
        historial.lastOrNull { it != actual } ?: if (actual == "001") "001" else "001"

    fun registrarHistorial57(historial: List<String>, actual: String,
                             destino: String): List<String> =
        if (destino == actual || historial.lastOrNull() == actual) historial
        else historial + actual

    /** Cabecera Range para reanudar la descarga parcial. */
    fun rangoReanudar57(bytesYaDescargados: Long): String? =
        if (bytesYaDescargados > 0) "bytes=$bytesYaDescargados-" else null

    fun progreso57(descargados: Long, total: Long): Int =
        if (total <= 0) 0 else ((descargados * 100) / total).toInt().coerceIn(0, 100)
}
