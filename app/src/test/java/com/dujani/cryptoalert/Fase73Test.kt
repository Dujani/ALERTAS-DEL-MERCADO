// © 2026 Dujani. Todos los derechos reservados.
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

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 73: fondo de puntitos verdes/rojos por mitades,
 *  50 botones sin repetir y movimiento 50 % mas lento que
 *  la fase 72, en todos los radares. */
class Fase73Test {

    @Test fun fondoPuntitosPorMitades() {
        assertTrue(RadarPuntitosCore.puntitoVerde73(0f))
        assertTrue(RadarPuntitosCore.puntitoVerde73(0.49f))
        assertFalse(RadarPuntitosCore.puntitoVerde73(0.5f))
        assertFalse(RadarPuntitosCore.puntitoVerde73(0.99f))
        // Textura: hueco sin puntito y alfa visible en el resto.
        assertEquals(0f, RadarPuntitosCore.alfaPuntito73(0), 0.001f)
        for (s in 1..4) assertTrue(RadarPuntitosCore.alfaPuntito73(s) > 0.1f)
        assertTrue(RadarPuntitosCore.radioPuntito73 > 0f)
        assertTrue(RadarPuntitosCore.separacionPuntitos73 >
            RadarPuntitosCore.radioPuntito73 * 2)
    }

    @Test fun cincuentaBotonesYRotacion() {
        assertEquals(50, RadarPuntitosCore.botonesRadar73)
        assertEquals(10_000L, RadarPuntitosCore.rotacionBotonesRadarMs73)
        // Ventana de 50 sin repetir sobre un pool mayor, y la
        // siguiente ventana rota a otros mercados.
        val pool = (1..80).toList()
        val v0 = RadarBotonesCore.ventana(pool, 0,
            RadarPuntitosCore.botonesRadar73)
        assertEquals(50, v0.size)
        assertEquals(50, v0.distinct().size)
        val v1 = RadarBotonesCore.ventana(pool, 50,
            RadarPuntitosCore.botonesRadar73)
        assertEquals(50, v1.size)
        assertEquals(50, v1.distinct().size)
        assertTrue(v1.any { it !in v0 })
        // Pool menor que 50: los que hay, sin repetir ni
        // inventar mercados.
        assertEquals(37, RadarBotonesCore.ventana((1..37).toList(), 0,
            RadarPuntitosCore.botonesRadar73).size)
    }

    @Test fun poolSinRepetirSimboloNiClaveYSoloConCotizacion() {
        fun def(id: String, simbolo: String, clave: String) =
            AssetDef(id, simbolo, simbolo, Categoria.ACCIONES,
                "Yahoo Finance", clave)
        val defs = listOf(
            def("a", "BTC", "BTC-USD"),
            def("b", "BTC", "XXBTZUSD"),   // simbolo repetido
            def("c", "ORO", "GC=F"),
            def("d", "GC", "GC=F"),        // clave repetida
            def("e", "ETH", "ETH-USD"),
            def("f", "SOL", "SOL-USD"))    // sin cotizacion
        val pool = RadarPuntitosCore.poolRadar73(defs,
            setOf("a", "b", "c", "d", "e"))
        assertEquals(listOf("a", "c", "e"), pool.map { it.id })
    }

    @Test fun universoDiezMercadosAlcanzaPara50SinRepetir() {
        // Los diez mercados cargados al abrir el apartado dan
        // mas de 50 mercados unicos (simbolo y clave) para los
        // botones, sin repetir ni inventar.
        val defs = Mercados54.lista.flatMap { it.activos }
        assertEquals(10, Mercados54.lista.size)
        val pool = RadarPuntitosCore.poolRadar73(defs,
            defs.map { it.id }.toSet())
        assertTrue("pool=${pool.size}",
            pool.size >= RadarPuntitosCore.botonesRadar73)
        assertEquals(pool.size,
            pool.map { it.simbolo.uppercase() }.distinct().size)
        assertEquals(pool.size,
            pool.map { it.claveFuente.uppercase() }.distinct().size)
    }

    @Test fun movimientoMitadDeVelocidadQueFase72() {
        assertEquals(0.5f, RadarPuntitosCore.factorSobreFase72, 0.001f)
        assertEquals(0.35f, RadarPuntitosCore.factorVelocidadRadar73,
            0.001f)
        // En 20 s reales el rebote avanza lo que la fase 72
        // avanzaba en 10 s reales (su factor era 0.7).
        assertEquals(RepositoriosIaExtra.factorVelocidadRadar71 * 10f,
            RadarPuntitosCore.tiempoRadar73(20f), 0.001f)
        for (semilla in 1..50) {
            assertEquals(
                RadarRectangularCore.reboteRectangular72(semilla,
                    RadarPuntitosCore.tiempoRadar73(20f)),
                RadarPuntitosCore.rebote73(semilla, 20f))
        }
        // Velocidad media medida: la mitad que en fase 72.
        var dist73 = 0.0
        var dist72 = 0.0
        for (semilla in 1..50) {
            var t = 0f
            while (t < 30f) {
                val a73 = RadarPuntitosCore.rebote73(semilla, t)
                val b73 = RadarPuntitosCore.rebote73(semilla, t + 0.1f)
                dist73 += kotlin.math.abs(b73.first - a73.first) +
                    kotlin.math.abs(b73.second - a73.second)
                val t72 = t * RepositoriosIaExtra.factorVelocidadRadar71
                val a72 = RadarRectangularCore.reboteRectangular72(
                    semilla, t72)
                val b72 = RadarRectangularCore.reboteRectangular72(semilla,
                    t72 + 0.1f *
                        RepositoriosIaExtra.factorVelocidadRadar71)
                dist72 += kotlin.math.abs(b72.first - a72.first) +
                    kotlin.math.abs(b72.second - a72.second)
                t += 0.37f
            }
        }
        val razon = dist73 / dist72
        assertTrue("razon=$razon", razon in 0.45..0.55)
    }

    @Test fun rebote50SinDetenerseDentroDelRectangulo() {
        for (semilla in 1..50) {
            var anterior = RadarPuntitosCore.rebote73(semilla, 0f)
            var recorrido = 0f
            var t = 0f
            while (t < 120f) {
                t += 0.25f
                val p = RadarPuntitosCore.rebote73(semilla, t)
                assertTrue(kotlin.math.abs(p.first) <= 0.92f)
                assertTrue(kotlin.math.abs(p.second) <= 0.92f)
                recorrido += kotlin.math.abs(p.first - anterior.first) +
                    kotlin.math.abs(p.second - anterior.second)
                anterior = p
            }
            // En bucle sin detenerse: recorre de verdad.
            assertTrue("semilla=$semilla recorrido=$recorrido",
                recorrido > 2f)
        }
        // Se mantiene lo de la fase 72.
        assertFalse(RadarRectangularCore.aroGrisRadar72)
        assertEquals(0, RadarRectangularCore.botonesFijosRadar72)
        assertEquals(0, RadarRectangularCore.puntitosSueltosRadar72)
    }

    @Test fun todaLaAplicacionIndustrialSinDefectosMaterial() {
        val e = IndustrialGlobalUi.esquemaIndustrial73()
        // Roles principales con los tokens industriales ya
        // existentes (naranja de contorno, grafito/acero).
        assertEquals(TemaAjustesCore.naranja, e.primary)
        assertEquals(IndustrialRetrofuturistaCore.ambarAdvertencia, e.secondary)
        assertEquals(IndustrialRetrofuturistaCore.verdeEstado, e.tertiary)
        assertEquals(IndustrialRetrofuturistaCore.fondo, e.background)
        assertEquals(IndustrialRetrofuturistaCore.superficieElevada, e.surface)
        assertEquals(IndustrialRetrofuturistaCore.metalOscuro, e.surfaceVariant)
        // Fase 79: outline al Color de contornos global.
        assertEquals(androidx.compose.ui.graphics.Color(0xFFFF7A1A), e.outline)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF00FF00),
            IndustrialGlobalUi.esquemaIndustrial73(0xFF00FF00.toInt()).outline)
        assertEquals(IndustrialRetrofuturistaCore.rojoCritico, e.error)
        // Roles que antes quedaban en el morado/gris por
        // defecto de Material: ahora metal industrial.
        assertEquals(IndustrialRetrofuturistaCore.metalOscuro, e.surfaceTint)
        assertEquals(IndustrialRetrofuturistaCore.metalOscuro,
            e.secondaryContainer)
        assertEquals(IndustrialRetrofuturistaCore.metalOscuro,
            e.surfaceContainerHighest)
        assertEquals(IndustrialRetrofuturistaCore.fondoSecundario,
            e.surfaceContainer)
        assertEquals(IndustrialRetrofuturistaCore.texto, e.onSurface)
        assertEquals(IndustrialRetrofuturistaCore.textoSecundario,
            e.onSurfaceVariant)
        // Ningun rol principal es el morado Material (0xFFD0BCFF
        // / 0xFF6750A4 de la paleta por defecto).
        val morado = androidx.compose.ui.graphics.Color(0xFFD0BCFF)
        assertTrue(e.primary != morado && e.secondary != morado &&
            e.tertiary != morado && e.surfaceTint != morado)
        // Formas: radios mecanizados cortos de placa en todos
        // los tamanos, sin esquina redondeada generica amplia.
        val f = IndustrialGlobalUi.formasIndustriales73()
        assertEquals(
            androidx.compose.foundation.shape.CutCornerShape(4.dp),
            f.extraSmall)
        assertEquals(
            androidx.compose.foundation.shape.CutCornerShape(
                IndustrialRetrofuturistaCore.radioControl), f.small)
        assertEquals(
            androidx.compose.foundation.shape.CutCornerShape(
                IndustrialRetrofuturistaCore.radioPanel), f.medium)
        assertEquals(f.medium, f.large)
        // Inventario auditado sin funciones inventadas.
        assertTrue(IndustrialGlobalUi.inventario73.isNotEmpty())
        assertTrue(IndustrialGlobalUi.inventario73.any {
            it.contains("FilterChip") })
        assertTrue(IndustrialGlobalUi.inventario73.any {
            it.contains("AlertDialog") })
    }
}
