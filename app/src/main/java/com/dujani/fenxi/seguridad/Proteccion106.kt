// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi.seguridad

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Fase 106: proteccion de toda la app.
 *  - Verificacion de firma: el certificado que firma la APK
 *    instalada debe ser el de Dujani; si no coincide se
 *    declara, nunca se finge.
 *  - Datos cifrados: AES-256-GCM con llave en Android
 *    Keystore (no sale del telefono) para direcciones y
 *    enlaces de donativo guardados.
 *  - Ofuscacion R8 en la compilacion release (build.gradle). */
object Proteccion106 {
    /** Fase 119: paquete original de FĒNXĪ. Una copia
     *  clonada cambiando el paquete (para instalarla junto
     *  a la original) deja de coincidir aqui aunque la
     *  vuelvan a firmar, y se detecta al abrir, no solo
     *  dentro de donaciones como hasta la fase 117. */
    const val PAQUETE_ORIGINAL = "com.dujani.fenxi"
    const val CERTIFICADO_DUJANI =
        "49348fd38046f6b797230f5c2eddef4d2c17fa3ca99fde4c0d4eef80a7cffc8a"
    private const val ALIAS = "fenxi-proteccion106"
    private const val PREFIJO = "cif106:"

    fun huellaCertificado(ctx: Context): String? = runCatching {
        val pm = ctx.packageManager
        val info = if (Build.VERSION.SDK_INT >= 28)
            pm.getPackageInfo(ctx.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES)
        else @Suppress("DEPRECATION") pm.getPackageInfo(
            ctx.packageName, PackageManager.GET_SIGNATURES)
        val firmas = if (Build.VERSION.SDK_INT >= 28)
            info.signingInfo?.apkContentsSigners
        else @Suppress("DEPRECATION") info.signatures
        val bytes = firmas?.firstOrNull()?.toByteArray()
            ?: return null
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }.getOrNull()

    fun firmaVerificada(ctx: Context): Boolean =
        huellaCertificado(ctx) == CERTIFICADO_DUJANI

    fun paqueteVerificado(ctx: Context): Boolean =
        ctx.packageName == PAQUETE_ORIGINAL

    /** Fase 119: motivo de copia alterada, o null si es la
     *  original. El paquete distinto cuenta siempre. La
     *  firma distinta cuenta en la app instalada de verdad
     *  (release firmada por Dujani); en compilacion de
     *  prueba depurable la firma es la de depuracion del
     *  emulador CI y no se marca, pero el paquete sigue
     *  exigiendose igual. Logica pura para probarla. */
    fun motivoCopiaAlterada(paquete: String?, huella: String?,
                            depurable: Boolean): String? {
        val paqueteMal = paquete != PAQUETE_ORIGINAL
        val firmaMal = !depurable && huella != CERTIFICADO_DUJANI
        return when {
            paqueteMal && firmaMal -> "PAQUETE_Y_FIRMA"
            paqueteMal -> "PAQUETE"
            firmaMal -> "FIRMA"
            else -> null
        }
    }

    fun motivoCopiaAlterada(ctx: Context): String? =
        motivoCopiaAlterada(ctx.packageName,
            huellaCertificado(ctx),
            (ctx.applicationInfo.flags and
                ApplicationInfo.FLAG_DEBUGGABLE) != 0)

    /** True si es copia clonada/alterada: paquete cambiado
     *  o firma distinta. Se comprueba al abrir la app. */
    fun copiaAlterada(ctx: Context): Boolean =
        motivoCopiaAlterada(ctx) != null

    private fun llave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore")
            .apply { load(null) }
        (almacen.getEntry(ALIAS, null)
            as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generador.init(KeyGenParameterSpec.Builder(ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).build())
        return generador.generateKey()
    }

    fun cifrar(texto: String): String {
        if (texto.isBlank()) return texto
        return runCatching {
            val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
            cifrador.init(Cipher.ENCRYPT_MODE, llave())
            val datos = cifrador.doFinal(
                texto.toByteArray(Charsets.UTF_8))
            PREFIJO + Base64.encodeToString(
                cifrador.iv + datos, Base64.NO_WRAP)
        }.getOrDefault(texto)
    }

    /** Descifra; texto antiguo sin cifrar se lee tal cual
     *  para migrarlo al guardar. */
    fun descifrar(texto: String): String {
        if (!texto.startsWith(PREFIJO)) return texto
        return runCatching {
            val todo = Base64.decode(
                texto.removePrefix(PREFIJO), Base64.NO_WRAP)
            val iv = todo.copyOfRange(0, 12)
            val datos = todo.copyOfRange(12, todo.size)
            val cifrador = Cipher.getInstance("AES/GCM/NoPadding")
            cifrador.init(Cipher.DECRYPT_MODE, llave(),
                GCMParameterSpec(128, iv))
            String(cifrador.doFinal(datos), Charsets.UTF_8)
        }.getOrDefault("")
    }
}
