// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.datos

import com.dujani.fenxi.*

import com.dujani.fenxi.actualizacion.*
import com.dujani.fenxi.ajustes.*
import com.dujani.fenxi.alertas.*
import com.dujani.fenxi.analisis.*
import com.dujani.fenxi.apis.*
import com.dujani.fenxi.ballenas.*
import com.dujani.fenxi.compartir.*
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
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

// ---------- WebSocket público de Kraken v2 (0.4.2) ----------
// Verificado en vivo el 2026-12-17: wss://ws.kraken.com/v2, canales
// ticker y ohlc (1 min) para BTC/ETH/XRP/XLM/HBAR en USD, snapshot y
// actualizaciones en menos de 1 s. Sin clave. Si se desconecta, la app
// vuelve al sondeo y lo declara; nunca finge tiempo real.

class KrakenWs(
    private val alTick: (TickKraken) -> Unit,
    private val alVela: (String, Vela) -> Unit,
    private val alEstado: (Boolean) -> Unit
) {
    private val cliente = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .build()
    private var socket: WebSocket? = null
    @Volatile private var activo = false
    private var reintentos = 0

    fun iniciar() {
        if (activo) return
        activo = true
        conectar()
    }

    fun detener() {
        activo = false
        socket?.close(1000, "app en segundo plano")
        socket = null
        alEstado(false)
    }

    private fun conectar() {
        if (!activo) return
        val peticion = Request.Builder().url("wss://ws.kraken.com/v2").build()
        socket = cliente.newWebSocket(peticion, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reintentos = 0
                alEstado(true)
                val simbolos = "\"BTC/USD\",\"ETH/USD\",\"XRP/USD\",\"XLM/USD\",\"HBAR/USD\",\"SOL/USD\",\"ZEC/USD\""
                webSocket.send(
                    """{"method":"subscribe","params":{"channel":"ticker","symbol":[$simbolos]}}"""
                )
                webSocket.send(
                    """{"method":"subscribe","params":{"channel":"ohlc","symbol":[$simbolos],"interval":1}}"""
                )
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val ahora = System.currentTimeMillis()
                    parseWsTicker(text, ahora).forEach(alTick)
                    parseWsVela(text)?.let { (id, vela) -> alVela(id, vela) }
                } catch (_: Exception) { /* mensaje no esperado: se ignora */ }
            }

            override fun onFailure(
                webSocket: WebSocket, t: Throwable, response: Response?
            ) {
                alEstado(false)
                reconectar()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                alEstado(false)
                reconectar()
            }
        })
    }

    /** Reconexión con espera creciente (2, 4, 8… hasta 60 s). */
    private fun reconectar() {
        if (!activo) return
        reintentos++
        val espera = minOf(60_000L, 2_000L shl minOf(reintentos, 5))
        Thread {
            try { Thread.sleep(espera) } catch (_: InterruptedException) { }
            if (activo) conectar()
        }.apply { isDaemon = true }.start()
    }
}
