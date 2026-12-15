package qa

import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.Mac

class CryptoUse {
    fun strong(data: ByteArray): ByteArray {
        val kg = KeyGenerator.getInstance("AES") // @cbom AES-256
        kg.init(256)
        val key = kg.generateKey()
        val c = Cipher.getInstance("AES/GCM/NoPadding") // @cbom AES-256-GCM
        c.init(Cipher.ENCRYPT_MODE, key)
        return c.doFinal(data)
    }

    fun weak() {
        Cipher.getInstance("DES/ECB/PKCS5Padding") // @cbom DES-ECB
        Cipher.getInstance("DESede/CBC/PKCS5Padding") // @cbom 3DES-CBC
        MessageDigest.getInstance("MD5") // @cbom MD5
        MessageDigest.getInstance("SHA-1") // @cbom SHA-1
        val g = KeyPairGenerator.getInstance("RSA") // @cbom RSA-1024
        g.initialize(1024)
    }

    fun other() {
        Signature.getInstance("SHA256withRSA") // @cbom RSA-PKCS1v1.5-SHA-256
        Mac.getInstance("HmacSHA256") // @cbom HMAC-SHA-256
    }
}
