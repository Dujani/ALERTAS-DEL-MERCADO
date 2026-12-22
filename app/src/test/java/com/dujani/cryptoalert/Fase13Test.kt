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

import org.junit.Assert.assertEquals
import org.junit.Test

// Fase 13: patrón del ejemplo en todas las pantallas; variantes
// .stmt/.wcard mapeadas desde los tipos reales de la app.
class Fase13Test {
    @Test fun variantesDeclaracionDelEjemplo() {
        assertEquals(
            VarianteDeclaracion.PRES,
            varianteDeclaracion(TipoActor.PRESIDENTE_GOBIERNO)
        )
        assertEquals(
            VarianteDeclaracion.CEO,
            varianteDeclaracion(TipoActor.CEO_EMPRESARIO)
        )
        assertEquals(
            VarianteDeclaracion.EMP, varianteDeclaracion(TipoActor.EMPRESA)
        )
        assertEquals(
            VarianteDeclaracion.BANK,
            varianteDeclaracion(TipoActor.BANCO_CENTRAL)
        )
        assertEquals(
            VarianteDeclaracion.RUMOR, varianteDeclaracion(TipoActor.RUMOR)
        )
        assertEquals(MotorDiseno.azul, acentoDeclaracion(VarianteDeclaracion.PRES))
        assertEquals(MotorDiseno.rojo, acentoDeclaracion(VarianteDeclaracion.RUMOR))
    }

    @Test fun variantesBallenaDelEjemplo() {
        assertEquals(
            VarianteBallena.BUY, varianteBallena(TipoMovimiento.COMPRA_GRANDE)
        )
        assertEquals(
            VarianteBallena.SELL, varianteBallena(TipoMovimiento.VENTA_GRANDE)
        )
        assertEquals(
            VarianteBallena.XFER, varianteBallena(TipoMovimiento.TRANSFERENCIA)
        )
        assertEquals(
            VarianteBallena.EXCH,
            varianteBallena(TipoMovimiento.HACIA_EXCHANGE)
        )
        assertEquals(
            VarianteBallena.EXCH,
            varianteBallena(TipoMovimiento.DESDE_EXCHANGE)
        )
        assertEquals(MotorDiseno.verde, acentoBallena(VarianteBallena.BUY))
        assertEquals(MotorDiseno.rojo, acentoBallena(VarianteBallena.SELL))
    }
}
