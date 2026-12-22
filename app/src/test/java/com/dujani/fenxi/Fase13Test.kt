// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
import com.dujani.fenxi.datos.*
import com.dujani.fenxi.diseno.*
import com.dujani.fenxi.graficas.*
import com.dujani.fenxi.ia.*
import com.dujani.fenxi.mercados.*
import com.dujani.fenxi.noticias.*
import com.dujani.fenxi.nucleo.*
import com.dujani.fenxi.pantallas.*
import com.dujani.fenxi.radar.*
import com.dujani.fenxi.seguridad.*
import com.dujani.fenxi.senales.*
import com.dujani.fenxi.servidor.*
import com.dujani.fenxi.trading.*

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
