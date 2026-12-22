package com.dujani.cryptoalert.diseno

import com.dujani.cryptoalert.*

import com.dujani.cryptoalert.actualizacion.*
import com.dujani.cryptoalert.ajustes.*
import com.dujani.cryptoalert.alertas.*
import com.dujani.cryptoalert.analisis.*
import com.dujani.cryptoalert.apis.*
import com.dujani.cryptoalert.ballenas.*
import com.dujani.cryptoalert.compartir.*
import com.dujani.cryptoalert.datos.*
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
// Fase 45: acabado realista metalico en CADA una de las 48 imagenes
// cobre subidas por Dujani el 2026-12-20, no solo la 001. De cada
// imagen exacta (1152x2048) se recortaron textura de placa, textura
// de los extremos del boton principal y emblema/motivo propio, y se
// midieron fondo, panel, acento y boton. Nunca la captura de fondo.
data class Piel45(
    val numero: String,
    val archivo: String,
    val subida: String,
    val motivo: String,
    val fondo: String,
    val panel: String,
    val acento: String,
    val boton: String,
    val texturaCaja: String,
    val emblemaCaja: String
)

object PielPantallasCore {
    val pieles = listOf(
        Piel45("001", "001-inicio.webp", "1000513363_63_e4tr.webp", "velocímetro miedo/codicia", "#19130E", "#2D1D15", "#CA7235", "#C05514", "192,556,448,812", "330,395,820,885"),
        Piel45("002", "002-radar.webp", "1000513364_34_5kbu.webp", "radar circular", "#1A130F", "#301D16", "#C06B33", "#C25613", "448,748,704,1004", "250,275,900,925"),
        Piel45("003", "003-mercados.webp", "1000513365_38_rvyi.webp", "moneda BTC de mercados", "#1A140F", "#2F1F16", "#C7722F", "#F1801F", "384,940,640,1196", "90,470,240,620"),
        Piel45("004", "004-detalle-activo.webp", "1000513366_39_t7zl.webp", "moneda BTC del detalle", "#19140F", "#2C1C15", "#C96E30", "#EA7821", "384,1196,640,1452", "90,250,300,460"),
        Piel45("005", "005-senal-ia.webp", "1000513367_35_m4d7.webp", "moneda y gráfico de señal", "#19130E", "#342015", "#C57134", "#C15715", "768,620,1024,876", "80,430,330,680"),
        Piel45("006", "006-alertas.webp", "1000513368_20_2ge1.webp", "fila de alerta BTC", "#19130F", "#312016", "#CD702C", "#F07E1D", "640,812,896,1068", "90,760,260,930"),
        Piel45("007", "007-reglas-alerta.webp", "1000513369_21_f5rj.webp", "moneda BTC de reglas", "#1A140F", "#362115", "#C87431", "#F0801B", "448,1516,704,1772", "90,330,300,540"),
        Piel45("008", "008-detalle-alerta.webp", "1000513370_22_6qvg.webp", "campana de alerta disparada", "#19140F", "#2F1D14", "#D17229", "#26140B", "320,876,576,1132", "150,425,430,705"),
        Piel45("009", "009-seguimiento.webp", "1000513371_55_in0x.webp", "moneda BTC en seguimiento", "#19130E", "#362216", "#C76E2F", "#E46D1C", "256,364,512,620", "90,690,280,880"),
        Piel45("010", "010-noticias.webp", "1000513372_56_xv6j.webp", "gráfico BTC de noticias", "#19140E", "#311F14", "#CE722E", "#F37F1C", "320,1452,576,1708", "760,590,1040,870"),
        Piel45("011", "011-expediente.webp", "1000513373_23_79uu.webp", "moneda BTC del expediente", "#1A140F", "#2F1F16", "#D07631", "#F48820", "576,684,832,940", "90,430,300,640"),
        Piel45("012", "012-declaraciones.webp", "1000513374_36_6xee.webp", "edificio FED", "#1A140F", "#362217", "#BA6A35", "#CA5E15", "768,1388,1024,1644", "90,430,260,600"),
        Piel45("013", "013-ballenas.webp", "1000513375_50_7giy.webp", "ballena de movimientos", "#19140F", "#2D1B14", "#C16938", "#CD5B13", "768,1324,1024,1580", "80,415,300,635"),
        Piel45("014", "014-proveedores-ballenas.webp", "1000513376_51_da93.webp", "ballena de proveedores", "#19140F", "#321C16", "#CD7436", "#EF942E", "768,812,1024,1068", "820,230,1040,450"),
        Piel45("015", "015-intermercado.webp", "1000513377_52_w9tj.webp", "curvas intermercado", "#19130F", "#2A1B15", "#C96D33", "#EF8121", "704,428,960,684", "300,400,850,950"),
        Piel45("016", "016-matriz-correlaciones.webp", "1000513378_53_dlo7.webp", "matriz de calor", "#19140F", "#572212", "#D26C24", "#ED7C20", "640,812,896,1068", "300,475,850,1025"),
        Piel45("017", "017-divergencias.webp", "1000513379_40_ew88.webp", "gráfico de divergencia", "#19140F", "#2C1E19", "#C57033", "#C7611B", "384,812,640,1068", "200,425,950,1175"),
        Piel45("018", "018-contagio.webp", "1000513380_41_lym0.webp", "nodo BTC de contagio", "#19140F", "#321B13", "#CA6A31", "#CD5C15", "448,364,704,620", "430,650,720,940"),
        Piel45("019", "019-riesgos.webp", "1000513381_42_q90g.webp", "medidor de riesgo", "#18130E", "#351F15", "#C16A34", "#C55715", "768,620,1024,876", "300,390,850,940"),
        Piel45("020", "020-anomalias.webp", "1000513382_37_ni43.webp", "radar de anomalías", "#1B140F", "#331E13", "#BF6731", "#CA5D18", "192,684,448,940", "250,415,800,965"),
        Piel45("021", "021-flujos.webp", "1000513383_43_dsiy.webp", "cintas de flujo", "#19130F", "#302016", "#C16C30", "#BE5514", "128,1196,384,1452", "250,525,900,1175"),
        Piel45("022", "022-calendario.webp", "1000513384_44_vo07.webp", "reloj del próximo evento", "#1A140F", "#332118", "#C87336", "#C25916", "768,556,1024,812", "120,1570,360,1810"),
        Piel45("023", "023-ia.webp", "1000513385_45_wmap.webp", "cerebro IA", "#1A140F", "#382214", "#C87031", "#BF5713", "256,748,512,1004", "330,480,830,980"),
        Piel45("024", "024-modos-ia.webp", "1000513386_26_ky5z.webp", "icono IA local", "#19130F", "#3B2215", "#C76E31", "#C15815", "640,684,896,940", "90,495,300,705"),
        Piel45("025", "025-evidencias-ia.webp", "1000513387_57_poas.webp", "moneda BTC de evidencias", "#19130F", "#352215", "#CB6D2D", "#F0791A", "128,1388,384,1644", "90,330,300,540"),
        Piel45("026", "026-escenarios.webp", "1000513388_58_n9qy.webp", "flecha alcista", "#19130F", "#2D1E14", "#C97435", "#E87C22", "64,1132,320,1388", "90,495,300,705"),
        Piel45("027", "027-oportunidades.webp", "1000513389_59_ypsd.webp", "moneda BTC de oportunidad", "#19130E", "#372112", "#C56D2A", "#C75613", "704,620,960,876", "170,360,330,520"),
        Piel45("028", "028-simulador.webp", "1000513390_60_opkh.webp", "moneda BTC del simulador", "#19130E", "#2D1C13", "#C46F33", "#C75A17", "576,1388,832,1644", "90,320,300,530"),
        Piel45("029", "029-evaluacion.webp", "1000513391_54_qiwn.webp", "anillo de evaluación", "#19140F", "#2F1D15", "#D17638", "#E6731E", "384,876,640,1132", "330,420,820,910"),
        Piel45("030", "030-aciertos-fallos.webp", "1000513392_27_ec5n.webp", "anillo de precisión", "#19140F", "#2E1E15", "#D77839", "#E87520", "512,556,768,812", "165,430,635,900"),
        Piel45("031", "031-calibracion.webp", "1000513393_28_xjb0.webp", "medidor de calibración", "#1A140F", "#3B2316", "#CC7031", "#E06A1A", "256,1452,512,1708", "300,390,850,940"),
        Piel45("032", "032-aprendizaje.webp", "1000513394_29_p6su.webp", "cerebro hexagonal", "#19130E", "#352015", "#CF7532", "#CA5B14", "704,748,960,1004", "100,430,430,760"),
        Piel45("033", "033-vigilancia.webp", "1000513395_46_3j6h.webp", "radar de vigilancia", "#1A140F", "#351D13", "#B5613B", "#95502B", "320,876,576,1132", "100,760,500,1160"),
        Piel45("034", "034-backend.webp", "1000513396_47_ugfo.webp", "servidor backend", "#19130F", "#311712", "#CB5B35", "#6A3E22", "320,1004,576,1260", "180,610,760,1190"),
        Piel45("035", "035-push-fcm.webp", "1000513397_48_e94o.webp", "campana y teléfono push", "#1A140F", "#351C13", "#BC6135", "#5D3119", "768,1516,1024,1772", "300,600,900,1200"),
        Piel45("036", "036-autodiagnostico.webp", "1000513398_49_tjh4.webp", "medidor de salud", "#19140F", "#2E1F16", "#B96B36", "#BE6017", "320,684,576,940", "225,430,745,950"),
        Piel45("037", "037-fuentes.webp", "1000513399_64_0v5t.webp", "icono de fuente", "#19140F", "#2D1E17", "#C67136", "#A7490B", "768,620,1024,876", "80,650,260,830"),
        Piel45("038", "038-ajustes.webp", "1000513400_65_av5h.webp", "campana de ajustes", "#19140F", "#2A1D17", "#C47136", "#C45C17", "640,364,896,620", "90,360,280,550"),
        Piel45("039", "039-actualizacion.webp", "1000513401_66_2tcz.webp", "medallón de descarga", "#1A130F", "#2E1D16", "#C46E35", "#5D2512", "512,1388,768,1644", "400,330,750,680"),
        Piel45("040", "040-seguridad.webp", "1000513402_67_2dxf.webp", "escudo de seguridad", "#1A140E", "#2E1C14", "#D07737", "#EF7C18", "384,1004,640,1260", "380,300,780,700"),
        Piel45("041", "041-manual.webp", "1000513403_30_rmjp.webp", "libro del manual", "#18130F", "#281C15", "#C3713A", "#C25A17", "768,364,1024,620", "100,595,430,925"),
        Piel45("042", "042-consolidacion.webp", "1000513404_31_vqvv.webp", "moneda BTC de consolidación", "#1A140F", "#311F14", "#BE6F36", "#BE5815", "256,1068,512,1324", "90,420,300,630"),
        Piel45("043", "043-secciones.webp", "1000513405_32_euug.webp", "tile Inicio de secciones", "#19130E", "#321F16", "#C2743D", "#12110F", "384,748,640,1004", "90,475,520,905"),
        Piel45("044", "044-ia-en-la-nube.webp", "1000513406_33_ez23.webp", "nube IA", "#19130F", "#3B1E13", "#CF713C", "#37261C", "640,876,896,1132", "250,340,900,990"),
        Piel45("045", "045-flujo-etf.webp", "1000513407_61_wk56.webp", "monedas BTC y ETH ETF", "#19130F", "#3A1C13", "#CC6D2F", "#CD5E17", "256,1132,512,1388", "150,645,700,1195"),
        Piel45("046", "046-regiones-sentimiento.webp", "1000513408_24_529w.webp", "mapa mundial", "#19120E", "#3A1B13", "#C76026", "#D8650F", "768,556,1024,812", "120,495,1030,1405"),
        Piel45("047", "047-calendario-banxico-bls-inegi.webp", "1000513409_62_fz80.webp", "calendario mensual", "#1A140F", "#311C15", "#C66934", "#E5751E", "768,1324,1024,1580", "120,495,1030,1405"),
        Piel45("048", "048-marca-botones-extra.webp", "1000513410_25_ouqh.webp", "logo Crypto Alert AI", "#1A140E", "#401C13", "#CE672E", "#D16215", "192,364,448,620", "100,760,430,1090"),
    )
    fun porNumero(numero: String): Piel45 =
        pieles.firstOrNull { it.numero == numero } ?: pieles.first()
    val motores = listOf(
        "Assets exactos por imagen" to "textura, boton y emblema de cada 001-048",
        "AGSL RuntimeShader" to "FondoShaderOmega en cada placa",
        "Haze 1.7.0" to "cristal/blur dentro de la APK",
        "SceneView 4.18.0 + Filament" to "3D PBR dentro de la APK",
        "Canvas relieve" to "bisel, hebilla, tornillo, especular y glow"
    )
    val salio = listOf(
        "acabado derivado solo de la imagen 001",
        "textura y boton genericos para las 48",
        "chips, barras y filas planas"
    )
    val entro = listOf(
        "piel metalica propia de cada imagen 001-048",
        "emblema exacto de cada pantalla en el fondo",
        "boton principal con textura de su propia imagen",
        "relieve en chips, filas, barras, anillos, radar y navegacion"
    )
}
