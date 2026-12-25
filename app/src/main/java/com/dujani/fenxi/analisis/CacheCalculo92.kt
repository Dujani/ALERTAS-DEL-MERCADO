// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.analisis

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Fase 92, optimizacion para que no se congele: los calculos
 * pesados (algoritmos, ordenamiento de noticias por impacto,
 * correlacion y senales) corren en segundo plano, fuera del
 * hilo principal que pinta la pantalla y responde a los
 * toques al entrar a apartados, menus y submenus. El
 * resultado se guarda en cache y se reutiliza mientras los
 * datos no cambien; solo se recalcula cuando llega un
 * precio nuevo, una noticia nueva o cambia el activo, que
 * es lo que cambia la clave.
 */
object CacheCalculo92 {
    private val cache = ConcurrentHashMap<String, Any>()

    @Suppress("UNCHECKED_CAST")
    fun <T> obtener(clave: String): T? = cache[clave] as T?

    fun guardar(clave: String, valor: Any) {
        if (cache.size > 120) cache.clear()
        cache[clave] = valor
    }

    /**
     * Correccion del cierre real del 2026-12-25 16:45
     * (v1.5.6-fase152 instalada, registro del sistema
     * data_app_crash): un calculo legitimo puede devolver
     * null (la maquina del tiempo sin plan guardado y sin
     * senal al arrancar) y guardarlo con `nuevo as Any`
     * lanzaba NullPointerException "null cannot be cast
     * to non-null type kotlin.Any" en el hilo principal,
     * cerrando la app en primer plano. Un resultado null
     * no se guarda en cache y no cierra nada: la pantalla
     * sigue mostrando su estado sin dato declarado.
     */
    fun <T> guardarSiNoNulo92(clave: String,
                              valor: T?): Boolean {
        if (valor == null) return false
        guardar(clave, valor as Any)
        return true
    }

    fun tamano(): Int = cache.size
}

/**
 * Calcula en segundo plano y entrega el resultado cuando
 * esta; mientras tanto se ve [inicial] (o el resultado
 * anterior ya calculado) y la pantalla sigue respondiendo.
 */
@Composable
fun <T> calculoSegundoPlano92(clave: String, inicial: T,
                              calculo: () -> T): T {
    var valor by remember {
        mutableStateOf(CacheCalculo92.obtener<T>(clave) ?: inicial)
    }
    LaunchedEffect(clave) {
        val guardado = CacheCalculo92.obtener<T>(clave)
        if (guardado != null) {
            valor = guardado
        } else {
            val nuevo = withContext(Dispatchers.Default) { calculo() }
            CacheCalculo92.guardarSiNoNulo92(clave, nuevo)
            valor = nuevo
        }
    }
    return valor
}

/**
 * Fase 92: listas por partes. Noticias, mercados y buscador
 * pintan solo el primer tramo y cargan mas conforme Dujani
 * baja, en vez de componer cientos de tarjetas de golpe.
 */
@Composable
fun <T> listaPorPartes92(lista: List<T>, clave: String,
                         tramo: Int = 15): Pair<List<T>, () -> Unit> {
    var visibles by remember(clave) {
        mutableStateOf(tramo) }
    val mostrar = lista.take(visibles)
    val cargarMas: () -> Unit = { visibles += tramo }
    return mostrar to cargarMas
}
