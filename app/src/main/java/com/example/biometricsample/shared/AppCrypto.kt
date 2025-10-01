package com.example.biometricsample.shared

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.charset.StandardCharsets
import java.security.InvalidKeyException
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

class AppCrypto() {
    companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val AES_KEY_ALIAS = "bank_aes_key"
        const val EC_KEY_ALIAS = "bank_ec_key"
    }

    private var keyStore: KeyStore? = null

    private fun getKeyStore(): KeyStore {
        if (keyStore == null) {
            keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        }
        return requireNotNull(keyStore)
    }

    suspend fun decrypt(cipher: Cipher, cipherText: String): String {
        ensureEncryptKey()
        return withContext(Dispatchers.IO) {
            val plain = cipher.doFinal(
                Base64.decode(cipherText, Base64.NO_WRAP)
            )
            String(plain, StandardCharsets.UTF_8)
        }
    }

    suspend fun encrypt(cipher: Cipher, plainText: String): Pair<String, String> {
        ensureEncryptKey()
        return withContext(Dispatchers.IO) {
            val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            Base64.encodeToString(
                cipherText, Base64.NO_WRAP
            ) to Base64.encodeToString(
                cipher.iv,
                Base64.NO_WRAP
            )
        }
    }

    fun ensureSignKey() {
        if (!getKeyStore().containsAlias(EC_KEY_ALIAS)) {
            val kpg = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                EC_KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA512)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build()
            kpg.initialize(spec)
            kpg.generateKeyPair()
        }
    }

    fun ensureEncryptKey(): SecretKey {
        if (!getKeyStore().containsAlias(AES_KEY_ALIAS)) {
            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                AES_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build()
            keyGen.init(spec)
            return keyGen.generateKey()
        }
        return getKeyStore().getKey(AES_KEY_ALIAS, null) as SecretKey
    }

    fun isKeyChanged(): Boolean {
        return try {
            val secretKey = ensureEncryptKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            false
        } catch (e: KeyPermanentlyInvalidatedException) {
            e.printStackTrace()
            true
        } catch (e: InvalidKeyException) {
            e.printStackTrace()
            true
        }
    }

    fun deleteKeys() {
        val keyStore = getKeyStore()
        keyStore.deleteEntry(AES_KEY_ALIAS)
        keyStore.deleteEntry(EC_KEY_ALIAS)
    }

    suspend fun signPayload(signature: Signature, payload: String): String {
        ensureSignKey()
        return withContext(Dispatchers.IO) {
            signature.update(payload.toByteArray(Charsets.UTF_8))
            val signed = signature.sign()
            Base64.encodeToString(signed, Base64.NO_WRAP)
        }
    }

    fun verifySignature(payload: String, signed: String): Boolean {
        ensureSignKey()
        val ks = getKeyStore()
        val cert = ks.getCertificate(EC_KEY_ALIAS)
        val publicKey = cert.publicKey
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initVerify(publicKey)
        signature.update(payload.toByteArray())
        return signature.verify(Base64.decode(signed, Base64.NO_WRAP))
    }

    fun verifySignature(payload: String, signed: String, publicKey: String): Boolean {
        ensureSignKey()
        return try {
            val keyBytes = Base64.decode(publicKey, Base64.NO_WRAP)

            val keySpec = X509EncodedKeySpec(keyBytes)
            val kf = KeyFactory.getInstance("EC")
            val pubKey: PublicKey = kf.generatePublic(keySpec)

            val signature = Signature.getInstance("SHA256withECDSA")
            signature.initVerify(pubKey)

            signature.update(payload.toByteArray(Charsets.UTF_8))
            val sigBytes = Base64.decode(signed, Base64.NO_WRAP)
            signature.verify(sigBytes)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getPublicKeyPem(): String {
        val ks = getKeyStore()
        val cert = ks.getCertificate(EC_KEY_ALIAS)
        val pub = cert.publicKey.encoded
        return Base64.encodeToString(pub, Base64.NO_WRAP)
    }

    fun isKeyActivated(): Boolean {
        return getKeyStore().containsAlias(AES_KEY_ALIAS)
    }

}