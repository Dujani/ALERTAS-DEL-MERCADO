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
// Fase 42: cobre industrial A DETALLE, no solo colores.
// Procedimiento FreeLLMAPI imagen por imagen 001-048: organizacion
// conforme a cada imagen, assets exactos, modulo real en su sitio.
// Inventario comun medido en las 48 (1152x2048): placa cabecera
// icono hexagonal + Crypto Alert AI + SEÑALES INTELIGENTES +
// campana en placa + PANTALLA NNN; titulo grande metalico centrado
// con ornamentos laterales y subtitulo; paneles octogonales
// remachados cobre/ambar sobre metal negro #121212; tarjetas en
// filas/columnas segun imagen; boton principal ambar octogonal
// ancho con icono circular y chevron; navegacion inferior en
// placa metalica con seleccionado ambar octogonal.
data class Pantalla42(val numero: String, val titulo: String, val subtitulo: String)

object InventarioCobreCore {
    val pantallas = listOf(
        Pantalla42("001","INICIO","Panel principal del mercado"),
        Pantalla42("002","RADAR","Escaneo del mercado en tiempo real"),
        Pantalla42("003","MERCADOS","Precios reales de todo el mercado"),
        Pantalla42("004","DETALLE DE ACTIVO","Precio, velas e indicadores reales"),
        Pantalla42("005","SEÑAL DESTACADA IA","Entrada, objetivo y stop loss calculados"),
        Pantalla42("006","ALERTAS","Vigilancia activa en tiempo real"),
        Pantalla42("007","REGLAS DE ALERTA","Umbrales reales por activo"),
        Pantalla42("008","DETALLE DE ALERTA","Evidencias y puntuación explicable"),
        Pantalla42("009","SEGUIMIENTO","Reacción medida tras la alerta"),
        Pantalla42("010","NOTICIAS","Titulares verificados por fuentes"),
        Pantalla42("011","EXPEDIENTE","Contraste de fuentes del acontecimiento"),
        Pantalla42("012","DECLARACIONES","Reacción medida, sin causalidad"),
        Pantalla42("013","BALLENAS","Movimientos grandes con etiquetado honesto"),
        Pantalla42("014","PROVEEDORES","Claves cifradas o PRÓXIMAMENTE"),
        Pantalla42("015","INTERMERCADO","Relaciones con evidencia real"),
        Pantalla42("016","MATRIZ","Correlaciones calculadas"),
        Pantalla42("017","DIVERGENCIAS","Movimientos que se separan"),
        Pantalla42("018","CONTAGIO","Cadena como hipótesis con invalidación"),
        Pantalla42("019","RIESGOS","Mapa de riesgos del mercado"),
        Pantalla42("020","ANOMALÍAS","Puntuación Z en todo el mercado"),
        Pantalla42("021","FLUJOS","Liquidez y profundidad reales"),
        Pantalla42("022","CALENDARIO","Eventos macro oficiales"),
        Pantalla42("023","INTELIGENCIA IA","Sesgo y confianza con evidencias"),
        Pantalla42("024","MODOS IA","Local, Online, Nube y Automático"),
        Pantalla42("025","EVIDENCIAS IA","A favor, en contra y riesgos"),
        Pantalla42("026","ESCENARIOS","Probabilidades por reglas visibles"),
        Pantalla42("027","OPORTUNIDADES","Hipótesis con confianza e invalidación"),
        Pantalla42("028","SIMULADOR","Ventanas históricas reales"),
        Pantalla42("029","EVALUACIÓN","Precisión medida con denominador"),
        Pantalla42("030","ACIERTOS Y FALLOS","Casos reales cerrados"),
        Pantalla42("031","CALIBRACIÓN","Predicho frente a frecuencia real"),
        Pantalla42("032","APRENDIZAJE","Mejora solo con muestra medida"),
        Pantalla42("033","VIGILANCIA 24/7","Sin servidor conectado se declara"),
        Pantalla42("034","BACKEND","Servidor Casa o Rentado"),
        Pantalla42("035","PUSH FCM","Firebase configurado"),
        Pantalla42("036","AUTODIAGNÓSTICO","Latencia real por fuente"),
        Pantalla42("037","FUENTES","Estado medido de cada proveedor"),
        Pantalla42("038","AJUSTES","Activos, sondeo y modos"),
        Pantalla42("039","ACTUALIZACIÓN","Solo con release real"),
        Pantalla42("040","SEGURIDAD","Protección, privacidad y rendimiento"),
        Pantalla42("041","MANUAL","Guía en español buscable"),
        Pantalla42("042","CONSOLIDACIÓN","Estado general de la aplicación"),
        Pantalla42("043","SECCIONES","Todas las secciones"),
        Pantalla42("044","IA EN LA NUBE","Endpoint propio o PRÓXIMAMENTE"),
        Pantalla42("045","FLUJO ETF","Sin fuente verificada se declara"),
        Pantalla42("046","REGIONES","Sentimiento por región"),
        Pantalla42("047","CALENDARIO OFICIAL","Banxico, BLS e INEGI"),
        Pantalla42("048","MARCA","Botones extra de la marca")
    )
    fun porNumero(n: String) = pantallas.firstOrNull { it.numero == n } ?: pantallas[0]
    val salio = listOf("cabecera sin numero de pantalla","titulo de seccion pequeno a la izquierda","tarjetas biseladas 4/18 sin remaches","navegacion redondeada luminosa","botones sin placa ambar")
    val entro = listOf("placa cabecera PANTALLA NNN 001-048","titulo grande metalico centrado con ornamentos","paneles octogonales remachados en todo el cuerpo","navegacion placa metalica seleccionado ambar","boton principal ambar octogonal")
}
