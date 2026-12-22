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
// Fase 43: reconstruccion DESDE CERO siguiendo cada pixel de las
// 48 imagenes cobre industrial (1152x2048). El cuerpo anterior
// (HeroFase24 + pantallas fases 1-42) ya no se compone: cada
// destino renderiza su cuerpo nuevo Fase43 con la organizacion de
// su imagen: placa cabecera, titulo metalico, paneles octogonales
// remachados en filas/columnas de la imagen, boton principal
// ambar ancho y navegacion Inicio/Senales/Alertas/Ajustes.
// Regiones medidas sobre 1152x2048 (fracciones de alto):
// cabecera 0.015-0.085, titulo 0.085-0.145, cuerpo 0.145-0.865,
// boton principal 0.865-0.925, navegacion 0.925-0.99.
// HEX medidos: fondo #121110, metal #1C1917/#2A211A, cobre
// #E88434, ambar #F5A623, crema #F3E9DC, rojo proximamente
// #E23B2E, verde subida #3DDC84.
data class Pantalla43(
    val numero: String, val titulo: String, val subtitulo: String,
    val cta: String, val nav: String, val bloques: List<String>
)

object InventarioPantallasCore {
    val pantallas = listOf(
        Pantalla43("001","INICIO","Panel principal del mercado","Ver radar","Inicio",listOf("medidor miedo/codicia","BTC ETH SOL","senal destacada IA","alertas recientes")),
        Pantalla43("002","RADAR EN VIVO","Escaneo del mercado en tiempo real","Activar radar","Radar",listOf("radar circular","miedo dominancia volumen","movimientos detectados")),
        Pantalla43("003","MERCADOS","Precios reales de todo el mercado","Ver todos los mercados","Mercados",listOf("buscador","filtros","filas activo sparkline precio","capitalizacion volumen")),
        Pantalla43("004","DETALLE DE ACTIVO","Precio, velas e indicadores reales","Crear alerta de precio","Mercados",listOf("par precio variacion","rangos","grafico velas","max min volumen RSI","analisis IA")),
        Pantalla43("005","SEÑAL DESTACADA IA","Entrada, objetivo y stop loss calculados","Crear alerta","Señales",listOf("par precio","grafico","entrada objetivo stop","confianza precision","analisis")),
        Pantalla43("006","ALERTAS","Vigilancia activa en tiempo real","Nueva alerta","Alertas",listOf("filtros","activas hoy criticas","filas regla interruptor")),
        Pantalla43("007","REGLAS DE ALERTA","Configura cuando avisarte","Guardar regla","Alertas",listOf("activo precio","condiciones","confirmacion IA","aviso push sonido vibracion","repeticion silencio")),
        Pantalla43("008","DETALLE DE ALERTA","Evidencias y puntuación explicable","Ver señal","Alertas",listOf("disparada par umbral","precio actual","grafico umbral","confianza regla","historial","analisis")),
        Pantalla43("009","SEGUIMIENTO","Reacción medida tras la alerta","Añadir a seguimiento","Inicio",listOf("en seguimiento activas cerca objetivo","filas activo objetivo progreso","proxima alerta")),
        Pantalla43("010","NOTICIAS","Titulares verificados por fuentes","Activar alertas de noticias","Inicio",listOf("filtros","titular impacto","analisis sentimiento","titulares","sentimiento mercado")),
        Pantalla43("011","EXPEDIENTE","Ficha completa del activo","Abrir expediente completo","Señales",listOf("par precio riesgo","resumen IA","cap volumen max min miedo","registros")),
        Pantalla43("012","DECLARACIONES","Que mueven el mercado","Crear alerta de declaraciones","Señales",listOf("tarjetas declaracion impacto","sentimiento tras declaraciones")),
        Pantalla43("013","BALLENAS","Movimientos grandes con etiquetado honesto","Conectar proveedor","Señales",listOf("proximamente","movimientos grandes","entradas salidas flujo neto","ultimos movimientos","etiquetado honesto")),
        Pantalla43("014","PROVEEDORES BALLENAS","Ningún proveedor conectado todavía","Añadir clave API","Ajustes",listOf("proximamente","fuentes ballenas","no se inventan datos")),
        Pantalla43("015","INTERMERCADO","Relaciones con evidencia real","Conectar proveedores","Inicio",listOf("proximamente","grafico correlaciones","pares correlacion","lectura intermercado")),
        Pantalla43("016","MATRIZ DE CORRELACIONES","Correlaciones calculadas","Conectar proveedor","Señales",listOf("proximamente","ventanas","matriz calor","escala")),
        Pantalla43("017","DIVERGENCIAS","Precio contra indicadores","Crear alerta de divergencia","Señales",listOf("par divergencia","grafico precio indicador","RSI MACD volumen","fuerza confianza","otras divergencias")),
        Pantalla43("018","CONTAGIO","Propagación entre mercados","Activar alerta de contagio","Señales",listOf("mapa nodos","riesgo contagio","velocidad correlacion","rutas contagio")),
        Pantalla43("019","RIESGOS","Panel de riesgo del mercado","Crear alerta de riesgo","Señales",listOf("medidor riesgo global","volatilidad liquidez apalancamiento liquidaciones miedo correlacion","riesgo principal","recomendacion IA")),
        Pantalla43("020","ANOMALÍAS","Detección en vivo","Crear alerta de anomalía","Señales",listOf("radar deteccion","filas anomalia","hoy criticas precision","riesgo mercado")),
        Pantalla43("021","FLUJOS","Liquidez y profundidad reales","Ver flujos en vivo","Señales",listOf("flujo neto","exchanges billeteras ETF","entradas salidas neto","flujo por hora","activos")),
        Pantalla43("022","CALENDARIO","Eventos que mueven el mercado","Activar recordatorio","Señales",listOf("semana","eventos impacto","proximo evento cuenta atras")),
        Pantalla43("023","INTELIGENCIA IA","Sesgo y confianza con evidencias","Preguntar a la IA","Señales",listOf("cerebro activos","sesgo confianza","modos","analisis","precision senales aciertos")),
        Pantalla43("024","MODOS DE IA","Elige cómo piensa tu asistente","Guardar modo","Señales",listOf("local online nube automatico","modo actual velocidad privacidad precision")),
        Pantalla43("025","EVIDENCIAS IA","A favor, en contra y riesgos","Ver análisis completo","Señales",listOf("par verificadas","evidencias barras","grafico","fuentes verificadas")),
        Pantalla43("026","ESCENARIOS","Probabilidades por reglas visibles","Crear alerta de escenario","Señales",listOf("par","alcista neutral bajista","proyeccion precio")),
        Pantalla43("027","OPORTUNIDADES","Hipótesis con confianza e invalidación","Activar radar IA","Señales",listOf("filtros","ranking activo precio confianza barra")),
        Pantalla43("028","SIMULADOR","Simulación sin dinero real","Simular operación","Señales",listOf("par","capital entrada objetivo stop","riesgo apalancamiento","grafico","ganancia perdida ratio")),
        Pantalla43("029","EVALUACIÓN IA","Precisión medida con denominador","Ver informe completo","Señales",listOf("puntuacion general","precision rentabilidad riesgo drawdown","rendimiento periodo","ultima evaluacion")),
        Pantalla43("030","ACIERTOS Y FALLOS","Casos reales cerrados","Ver historial completo","Señales",listOf("precision aciertos fallos","racha mejor rentabilidad","ultimos resultados","precision semanal")),
        Pantalla43("031","CALIBRACIÓN IA","Predicho frente a frecuencia real","Recalibrar ahora","Señales",listOf("medidor confianza","umbral sensibilidad riesgo","precision por confianza")),
        Pantalla43("032","APRENDIZAJE IA","Mejora solo con muestra medida","Actualizar aprendizaje","Señales",listOf("nivel progreso","senales patrones mejora","lo aprendido")),
        Pantalla43("033","VIGILANCIA 24/7","Sin servidor conectado se declara","Conectar servidor","Ajustes",listOf("proximamente","radar estado","funciones en espera")),
        Pantalla43("034","BACKEND Y SERVIDOR","Servidor Casa o Rentado","Configurar servidor","Ajustes",listOf("proximamente","servidor base datos motor sincronizacion","API historial usuarios")),
        Pantalla43("035","NOTIFICACIONES PUSH FCM","Firebase configurado","Conectar Firebase","Alertas",listOf("proximamente","campana telefono","push proyecto token prueba","tipo avisos")),
        Pantalla43("036","AUTODIAGNÓSTICO","Latencia real por fuente","Ejecutar diagnóstico","Ajustes",listOf("estado general salud","conexion datos IA notificaciones almacenamiento actualizaciones","progreso")),
        Pantalla43("037","FUENTES","Estado medido de cada proveedor","Probar conexión","Señales",listOf("resumen latencia actualizado","filas fuente interruptor")),
        Pantalla43("038","AJUSTES","Activos, sondeo y modos","Guardar ajustes","Ajustes",listOf("notificaciones idioma moneda intervalo tema sonido vibracion sensibilidad")),
        Pantalla43("039","ACTUALIZACIÓN","Solo con release real","Descargar actualización","Ajustes",listOf("nueva version","instalada nueva tamano","novedades","progreso descarga","avisarme")),
        Pantalla43("040","SEGURIDAD","Protección, privacidad y rendimiento","Revisar seguridad","Ajustes",listOf("proteccion activa nivel","huella PIN bloqueo claves copia","claves nunca salen")),
        Pantalla43("041","MANUAL","Guía en español buscable","Ver guía completa","Señales",listOf("buscador","guia uso","primeros pasos crear alertas interpretar riesgo","como funciona 1 2 3")),
        Pantalla43("042","CONSOLIDACIÓN","Estado general de la aplicación","Crear alerta de ruptura","Señales",listOf("par rango activo","grafico compresion","volatilidad duracion compresion ruptura","analisis IA")),
        Pantalla43("043","SECCIONES","Todas las herramientas en un solo lugar","Ver radar","Señales",listOf("rejilla inicio senales mercado ballenas noticias alertas manual ajustes")),
        Pantalla43("044","IA EN LA NUBE","Endpoint propio o PRÓXIMAMENTE","Disponible próximamente","Señales",listOf("nube IA","proximamente","analisis modelos sincronizacion sin carga")),
        Pantalla43("045","FLUJO ETF","Sin fuente verificada se declara","Avísame al activarse","Señales",listOf("proximamente","BTC ETH barras","entradas salidas neto","billeteras institucionales")),
        Pantalla43("046","REGIONES Y SENTIMIENTO","Sentimiento por región","Avísame al activarse","Señales",listOf("proximamente","mapa mundo","america europa asia","sentimiento social")),
        Pantalla43("047","CALENDARIO ECONÓMICO","Banxico · BLS · INEGI","Avísame al activarse","Alertas",listOf("proximamente","mes calendario","banxico bls inegi","eventos por confirmar")),
        Pantalla43("048","MARCA Y BOTONES EXTRA","Botones extra en preparación","Avísame al activarse","Ajustes",listOf("proximamente","marca iconos","compartir favoritos copiar exportar widget acceso")),
        Pantalla43("049","AUTO TRADING","Paper primero, dinero real bloqueado","Abrir Auto Trading","Señales",listOf("paper estrategias riesgo kill switch")),
        Pantalla43("050","VULNERABILIDADES","Debilidades medidas del mercado","Ver riesgos","Señales",listOf("miedo dispersion amplitud alertas concentracion liquidez")),
        Pantalla43("051","PORTAFOLIO","Tus posiciones con precios reales","Agregar posicion","Mercado",listOf("valor coste pnl peso posiciones")),
        Pantalla43("052","BONOS","Rendimientos y bonos reales","Actualizar bonos","Mercado",listOf("tesoro 10 anos bonos corporativos")),
        Pantalla43("053","ETF","Fondos cotizados reales","Actualizar ETF","Mercado",listOf("SPY QQQ IBIT ETHA")),
        Pantalla43("054","DERIVADOS","Futuros e indices derivados","Actualizar derivados","Mercado",listOf("ES NQ YM futuros")),
        Pantalla43("055","REITS","Bienes raices cotizados","Actualizar REITs","Mercado",listOf("VNQ XLRE Realty Income")),
        Pantalla43("056","MERCADO MONETARIO","Liquidez y letras del tesoro","Actualizar monetario","Mercado",listOf("BIL SGOV letras tesoro")),
        Pantalla43("057","DIEZ MERCADOS","Modulos completos de todos los mercados","Ver mercados","Mercado",listOf("cripto acciones forex materias indices bonos ETF derivados REITs monetario"))
    )
    fun porNumero(n: String) = pantallas.firstOrNull { it.numero == n } ?: pantallas[0]
    val salio = listOf(
        "cuerpo anterior fases 1-42 bajo cabecera cobre",
        "HeroFase24 generico encima del cuerpo",
        "navegacion Inicio Radar Alertas Mercados Secciones",
        "organizacion funcional anterior de cada pantalla"
    )
    val entro = listOf(
        "cuerpo nuevo desde cero por imagen 001-048",
        "organizacion filas columnas de cada imagen cobre",
        "navegacion Inicio Senales Alertas Ajustes de las imagenes",
        "boton principal ambar ancho de cada imagen",
        "datos reales en los huecos y PRÓXIMAMENTE rojo sin capacidad"
    )
    // Destino inicial por seccion/flags existentes.
    fun numeroInicial(seccion: Seccion, verBallenas: Boolean, verTodas: Boolean,
                      verMercadoCompleto: Boolean, hayDetalle: Boolean): String = when {
        hayDetalle -> "004"; verBallenas -> "013"; verTodas -> "043"
        verMercadoCompleto -> "003"
        else -> when (seccion) {
            Seccion.INICIO -> "001"; Seccion.RADAR -> "002"
            Seccion.MERCADOS -> "003"; Seccion.ALERTAS -> "006"
            Seccion.HISTORIAL -> "009"; Seccion.NOTICIAS -> "010"
            Seccion.INTERMERCADO -> "015"; Seccion.RIESGOS -> "020"
            Seccion.FLUJOS -> "021"; Seccion.CALENDARIO -> "022"
            Seccion.IA -> "023"; Seccion.OPORTUNIDADES -> "027"
            Seccion.SIMULADOR -> "028"; Seccion.EVALUACION -> "029"
            Seccion.INFORMES -> "042"; Seccion.VIGILANCIA -> "033"
            Seccion.FUENTES -> "037"; Seccion.AJUSTES -> "038"
            Seccion.CONSOLIDACION -> "042"
        }
    }
}
