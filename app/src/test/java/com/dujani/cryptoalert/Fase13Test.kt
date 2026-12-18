package com.dujani.cryptoalert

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
