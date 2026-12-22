package com.dujani.cryptoalert.pantallas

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
import com.dujani.cryptoalert.radar.*
import com.dujani.cryptoalert.seguridad.*
import com.dujani.cryptoalert.senales.*
import com.dujani.cryptoalert.servidor.*
import com.dujani.cryptoalert.trading.*
// Fase 46: cada funcion en su apartado, menu y submenu
// correspondiente al diseno de cada imagen. Secciones (043) es
// solo la rejilla de 8 apartados de su imagen; la rejilla
// numerada 001-048 salio. Cada pantalla 001-048 tiene un
// apartado principal y se alcanza por su nombre desde el
// submenu "Funciones de este apartado" de la pantalla principal
// de ese apartado, comparado uno a uno funcion <-> apartado.
data class Funcion46(
    val numero: String, val nombre: String, val detalle: String,
    val proximamente: Boolean = false
)

data class Apartado46(
    val numero: String, val titulo: String, val subtitulo: String,
    val funciones: List<Funcion46>
)

object ApartadosCore {
    val apartados = listOf(
        Apartado46("001", "Inicio", "Resumen del mercado", listOf(
            Funcion46("001", "Inicio", "Resumen del mercado"),
            Funcion46("002", "Radar en vivo", "Escaneo del mercado en tiempo real"),
            Funcion46("009", "Seguimiento", "Reacción medida tras la alerta")
        )),
        Apartado46("005", "Señales", "Oportunidades IA", listOf(
            Funcion46("005", "Señal destacada IA", "Entrada, objetivo y stop loss calculados"),
            Funcion46("017", "Divergencias", "Precio contra indicadores"),
            Funcion46("018", "Contagio", "Propagación entre mercados"),
            Funcion46("019", "Riesgos", "Panel de riesgo del mercado"),
            Funcion46("020", "Anomalías", "Detección en vivo"),
            Funcion46("023", "Inteligencia IA", "Sesgo y confianza con evidencias"),
            Funcion46("024", "Modos de IA", "Elige cómo piensa tu asistente"),
            Funcion46("025", "Evidencias IA", "A favor, en contra y riesgos"),
            Funcion46("026", "Escenarios", "Probabilidades por reglas visibles"),
            Funcion46("027", "Oportunidades", "Hipótesis con confianza e invalidación"),
            Funcion46("028", "Simulador", "Simulación sin dinero real"),
            Funcion46("029", "Evaluación IA", "Precisión medida con denominador"),
            Funcion46("030", "Aciertos y fallos", "Casos reales cerrados"),
            Funcion46("031", "Calibración IA", "Predicho frente a frecuencia real"),
            Funcion46("032", "Aprendizaje IA", "Mejora solo con muestra medida"),
            Funcion46("042", "Consolidación", "Estado general de la aplicación"),
            Funcion46("043", "Secciones", "Todas las herramientas en un solo lugar"),
            Funcion46("044", "IA en la nube", "Endpoint propio o PRÓXIMAMENTE", true),
            Funcion46("049", "Auto Trading", "Paper primero, dinero real bloqueado"),
            Funcion46("050", "Vulnerabilidades", "Debilidades medidas del mercado")
        )),
        Apartado46("003", "Mercado", "Precios en vivo", listOf(
            Funcion46("003", "Mercados", "Precios reales de todo el mercado"),
            Funcion46("004", "Detalle de activo", "Precio, velas e indicadores reales"),
            Funcion46("015", "Intermercado", "Relaciones con evidencia real"),
            Funcion46("016", "Matriz de correlaciones", "Correlaciones calculadas"),
            Funcion46("021", "Flujos", "Liquidez y profundidad reales"),
            Funcion46("022", "Calendario", "Eventos que mueven el mercado"),
            Funcion46("037", "Fuentes", "Estado medido de cada proveedor"),
            Funcion46("045", "Flujo ETF", "Sin fuente verificada se declara", true),
            Funcion46("046", "Regiones y sentimiento", "Sentimiento por región", true),
            Funcion46("047", "Calendario económico", "Banxico · BLS · INEGI", true),
            Funcion46("051", "Portafolio", "Tus posiciones con precios reales"),
            Funcion46("052", "Bonos", "Rendimientos y bonos reales"),
            Funcion46("053", "ETF", "Fondos cotizados reales"),
            Funcion46("054", "Derivados", "Futuros e indices derivados"),
            Funcion46("055", "REITs", "Bienes raices cotizados"),
            Funcion46("056", "Mercado monetario", "Liquidez y letras del tesoro"),
            Funcion46("057", "Diez mercados", "Modulos completos de todos los mercados")
        )),
        Apartado46("013", "Ballenas", "Grandes movimientos", listOf(
            Funcion46("013", "Ballenas", "Movimientos grandes con etiquetado honesto"),
            Funcion46("014", "Proveedores Ballenas", "Ningún proveedor conectado todavía", true)
        )),
        Apartado46("010", "Noticias", "Lo que mueve el precio", listOf(
            Funcion46("010", "Noticias", "Titulares verificados por fuentes"),
            Funcion46("011", "Expediente", "Ficha completa del activo"),
            Funcion46("012", "Declaraciones", "Que mueven el mercado")
        )),
        Apartado46("006", "Alertas", "Tus avisos activos", listOf(
            Funcion46("006", "Alertas", "Vigilancia activa en tiempo real"),
            Funcion46("007", "Reglas de alerta", "Configura cuando avisarte"),
            Funcion46("008", "Detalle de alerta", "Evidencias y puntuación explicable"),
            Funcion46("035", "Notificaciones push FCM", "Firebase configurado", true)
        )),
        Apartado46("041", "Manual", "Guía de uso", listOf(
            Funcion46("041", "Manual", "Guía en español buscable")
        )),
        Apartado46("038", "Ajustes", "Personaliza la app", listOf(
            Funcion46("038", "Ajustes", "Activos, sondeo y modos"),
            Funcion46("033", "Vigilancia 24/7", "Sin servidor conectado se declara", true),
            Funcion46("034", "Backend y servidor", "Servidor Casa o Rentado", true),
            Funcion46("036", "Autodiagnóstico", "Latencia real por fuente"),
            Funcion46("039", "Actualización", "Solo con release real"),
            Funcion46("040", "Seguridad", "Protección, privacidad y rendimiento"),
            Funcion46("048", "Marca y botones extra", "Botones extra en preparación", true)
        ))
    )

    fun apartadoDe(numero: String): Apartado46? =
        apartados.firstOrNull { a -> a.funciones.any { it.numero == numero } }

    val salio = listOf(
        "rejilla numerada TODAS LAS PANTALLAS 001-048 en Secciones",
        "boton Ver radar suelto en Secciones",
        "tarjetas de Secciones con PANTALLA NNN en vez del subtitulo de la imagen",
        "temas del Manual enlazando a Secciones en vez de a su funcion"
    )
    val entro = listOf(
        "Secciones tal cual su imagen: 8 apartados en 2 columnas con subtitulo y Senales destacada",
        "submenu Funciones de este apartado con nombre en Inicio, Senales, Mercado, Ballenas, Noticias, Alertas y Ajustes",
        "cada funcion 001-048 alcanzable por su nombre desde su apartado correspondiente",
        "PRÓXIMAMENTE rojo en el submenu donde falta capacidad real"
    )
}
