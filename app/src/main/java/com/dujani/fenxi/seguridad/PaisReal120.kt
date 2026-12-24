// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.seguridad

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale
import java.util.TimeZone

/**
 * Fase 120 (correccion): pais real donde se abre la copia
 * alterada, no el pais del idioma configurado. Antes se
 * usaba Locale.getDefault().country y un telefono en Mexico
 * con idioma es-US mostraba ESTADOS UNIDOS. Ahora manda, en
 * orden: red movil conectada, SIM, region de la zona
 * horaria del telefono y, solo al final, el pais del idioma
 * configurado declarando esa fuente. Sin ninguna fuente se
 * declara SIN DATO, nunca un pais al azar.
 */
object PaisReal120 {

    data class PaisDetectado(
        val codigo: String,
        val nombre: String,
        val idiomaDelPais: String,
        val codigoIdiomaDelPais: String,
        val idiomaTelefono: String,
        val codigoIdiomaTelefono: String,
        val fuente: String
    )

    /** Normaliza un codigo ISO de pais o devuelve null. */
    fun normalizar(codigo: String?): String? {
        val c = codigo?.trim()?.uppercase(Locale.US) ?: return null
        return if (c.length == 2 && c.all { it in 'A'..'Z' } &&
            c != "ZZ") c else null
    }

    /**
     * Elige el pais real por prioridad de fuente. Devuelve
     * codigo y fuente, o null si ninguna fuente da un pais.
     */
    fun elegirPais(redMovil: String?, sim: String?,
                   zonaHoraria: String?,
                   idiomaConfigurado: String?):
            Pair<String, String>? {
        normalizar(redMovil)?.let { return it to "RED MÓVIL" }
        normalizar(sim)?.let { return it to "SIM" }
        normalizar(zonaHoraria)?.let {
            return it to "ZONA HORARIA" }
        normalizar(idiomaConfigurado)?.let {
            return it to "IDIOMA CONFIGURADO" }
        return null
    }

    /** Region ISO de una zona horaria, por ejemplo MX. */
    fun regionDeZona(idZona: String?): String? {
        if (idZona.isNullOrBlank()) return null
        return runCatching {
            normalizar(android.icu.util.TimeZone
                .getRegion(idZona))
        }.getOrNull()
    }

    /**
     * Idioma principal del pais detectado, por ejemplo MX
     * -> es. Se maximiza el locale del pais con ICU del
     * sistema; si no, se busca entre los locales conocidos
     * de ese pais. Sin resultado, SIN DATO.
     */
    fun idiomaDelPais(codigoPais: String,
                      mostrarEn: Locale): Pair<String, String> {
        val codigo = runCatching {
            val maximizado = android.icu.util.ULocale
                .addLikelySubtags(
                    android.icu.util.ULocale
                        .forLanguageTag("und-$codigoPais"))
            maximizado.language.takeIf { it.isNotBlank() &&
                it != "und" }
        }.getOrNull() ?: Locale.getAvailableLocales()
            .firstOrNull { it.country == codigoPais &&
                it.language.isNotBlank() }?.language
        if (codigo.isNullOrBlank()) return "SIN DATO" to ""
        val nombre = Locale(codigo)
            .getDisplayLanguage(mostrarEn)
            .ifBlank { codigo }
        return nombre to codigo
    }

    fun detectar(ctx: Context): PaisDetectado {
        val local = Locale.getDefault()
        val telefonia = runCatching {
            ctx.getSystemService(Context.TELEPHONY_SERVICE)
                as? TelephonyManager
        }.getOrNull()
        val elegido = elegirPais(
            redMovil = runCatching {
                telefonia?.networkCountryIso }.getOrNull(),
            sim = runCatching {
                telefonia?.simCountryIso }.getOrNull(),
            zonaHoraria = regionDeZona(
                TimeZone.getDefault().id),
            idiomaConfigurado = local.country)
        val idiomaTelefono = local
            .getDisplayLanguage(local).ifBlank { "SIN DATO" }
        if (elegido == null) return PaisDetectado(
            codigo = "", nombre = "SIN DATO",
            idiomaDelPais = "SIN DATO",
            codigoIdiomaDelPais = "",
            idiomaTelefono = idiomaTelefono,
            codigoIdiomaTelefono = local.language,
            fuente = "SIN FUENTE")
        val (codigo, fuente) = elegido
        val nombre = Locale("", codigo)
            .getDisplayCountry(local).ifBlank { codigo }
        val (idiomaPais, codigoIdiomaPais) =
            idiomaDelPais(codigo, local)
        return PaisDetectado(
            codigo = codigo, nombre = nombre,
            idiomaDelPais = idiomaPais,
            codigoIdiomaDelPais = codigoIdiomaPais,
            idiomaTelefono = idiomaTelefono,
            codigoIdiomaTelefono = local.language,
            fuente = fuente)
    }
}
