package com.dujani.cryptoalert

import com.dujani.cryptoalert.actualizacion.*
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

import org.junit.Assert.assertTrue
import org.junit.Test

class Fase61Test {
    @Test fun fondoGrisNegroSinTinteNaranja() {
        assertTrue(ContornoNaranjaCore.esNeutro(ContornoNaranjaCore.fondoOscuro))
        assertTrue(ContornoNaranjaCore.esNeutro(ContornoNaranjaCore.fondoElevado))
        assertTrue(ContornoNaranjaCore.esNeutro(ContornoNaranjaCore.metalOscuro))
    }

    @Test fun soloElContornoEsNaranja() {
        assertTrue(ContornoNaranjaCore.esNaranja(ContornoNaranjaCore.contornoNaranja))
        assertTrue(ContornoNaranjaCore.esNaranja(ContornoNaranjaCore.contornoOscuro))
    }
}
