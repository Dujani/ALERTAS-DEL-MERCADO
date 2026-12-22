// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.cryptoalert.radar

import com.dujani.cryptoalert.*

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
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
/**
 * Fase 73: fondo de puntitos, 50 botones y movimiento
 * 50 % mas lento (orden de Dujani 2026-12-21).
 *
 * 1. Vuelve el diseno de fondo dentro del rectangulo del
 *    radar que la fase 72 dejo tapado (la matriz se dibujaba
 *    antes del rectangulo verde opaco y quedaba cubierta):
 *    puntitos verdes en la mitad izquierda y puntitos rojos
 *    en la mitad derecha, en todos los radares (componente
 *    compartido PanelRadar51 + Radar43). Es textura de fondo,
 *    no puntitos sueltos: no son botones ni datos.
 * 2. 50 botones interactuando dentro del rectangulo, con el
 *    mismo diseno de los ya implementados (icono oficial en
 *    placa industrial y punto verde alcista o rojo bajista
 *    segun la variacion real, gris honesto sin cotizacion),
 *    de mercados aleatorios rotando por todo el mercado.
 *    Se cargan las cotizaciones reales de los diez mercados
 *    para que haya 50 sin repetir ni inventar; si hay menos
 *    con cotizacion se muestran los que hay.
 * 3. Movimiento 50 % mas lento que el de la fase 72 (factor
 *    0.5 sobre su velocidad), rebote aleatorio en bucle sin
 *    detenerse, en todos los radares.
 *
 * Se mantiene lo de la fase 72: sin circulo gris, lineas y
 * circulos abarcando todo el rectangulo, barrido a todos los
 * puntos, sin botones fijos laterales.
 */
object RadarPuntitosCore {
    /** Botones en movimiento dentro del radar. */
    const val botonesRadar73 = 50
    /** Rotan de mercado aleatoriamente cada 10 segundos. */
    const val rotacionBotonesRadarMs73 = 10_000L
    /** Factor sobre la velocidad de la fase 72: 50 % mas lento. */
    const val factorSobreFase72 = 0.5f
    /** Factor absoluto: fase 71 dejo 0.7 y la 72 lo conservo;
     *  la 73 lo multiplica por 0.5, total 0.35. */
    const val factorVelocidadRadar73 =
        RepositoriosIaExtra.factorVelocidadRadar71 * factorSobreFase72

    /** Textura de puntitos del fondo del rectangulo. */
    const val separacionPuntitos73 = 14f
    const val radioPuntito73 = 2.6f

    /** Mitad izquierda verde, mitad derecha roja. */
    fun puntitoVerde73(fraccionX: Float): Boolean =
        fraccionX < 0.5f

    /** Alfa de la textura segun la semilla del hueco (1..4);
     *  la semilla 0 es hueco sin puntito, como el diseno
     *  original de la matriz. */
    fun alfaPuntito73(semilla: Int): Float =
        if (semilla == 0) 0f else 0.14f + 0.07f * semilla

    /** Tiempo del rebote en segundos reales escalado al
     *  ritmo de la fase 73. */
    fun tiempoRadar73(segundosReales: Float): Float =
        segundosReales * factorVelocidadRadar73

    /**
     * Posicion normalizada (-1..1) de un boton en el tiempo
     * real t (segundos): mismo rebote rectangular aleatorio
     * de la fase 72, avanzando a la mitad de su velocidad,
     * en bucle sin detenerse por todo el rectangulo.
     */
    fun rebote73(semilla: Int, segundosReales: Float):
        Pair<Float, Float> = RadarRectangularCore.reboteRectangular72(
            semilla, tiempoRadar73(segundosReales))

    /**
     * Pool de botones: solo mercados con cotizacion real,
     * sin repetir simbolo ni clave de fuente (p. ej. ORO y
     * GC comparten el futuro GC=F y solo entra uno; BTC de
     * Cripto y BTC principal solo entran una vez). Sin
     * inventar: si hay menos de 50, el pool es el que hay.
     */
    fun poolRadar73(defs: List<AssetDef>,
                    conCotizacion: Set<String>): List<AssetDef> {
        val simbolos = HashSet<String>()
        val claves = HashSet<String>()
        return defs.filter { def ->
            def.id in conCotizacion &&
                simbolos.add(def.simbolo.uppercase()) &&
                claves.add(def.claveFuente.uppercase())
        }
    }
}
