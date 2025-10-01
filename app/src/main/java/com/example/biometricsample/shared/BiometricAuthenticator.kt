package com.example.biometricsample.shared

import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.biometricsample.shared.AppCrypto.Companion.AES_KEY_ALIAS
import com.example.biometricsample.shared.AppCrypto.Companion.ANDROID_KEYSTORE
import com.example.biometricsample.shared.AppCrypto.Companion.EC_KEY_ALIAS
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException


enum class ConfirmType {
    Encrypt,
    Decrypt,
    Sign
}

class BiometricAuthenticator(
    private val activityRetriever: ActivityRetriever,
    private val appCrypto: AppCrypto,
) {
    companion object {
        private const val AES_MODE = "AES/GCM/NoPadding"
    }

    private fun getEncryptCryptoObject(): BiometricPrompt.CryptoObject {
        appCrypto.ensureEncryptKey()
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val key = ks.getKey(AES_KEY_ALIAS, null) as SecretKey
        val cipher = Cipher.getInstance(AES_MODE)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return BiometricPrompt.CryptoObject(cipher)
    }

    private fun getDecryptCryptoObject(iv: ByteArray): BiometricPrompt.CryptoObject {
        appCrypto.ensureEncryptKey()
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val key = ks.getKey(AES_KEY_ALIAS, null) as SecretKey
        val cipher = Cipher.getInstance(AES_MODE)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        return BiometricPrompt.CryptoObject(cipher)
    }

    private fun getSignCryptoObject(): BiometricPrompt.CryptoObject {
        appCrypto.ensureSignKey()
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val privateKey = ks.getKey(EC_KEY_ALIAS, null) as PrivateKey
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        return BiometricPrompt.CryptoObject(signature)
    }

    suspend fun confirmFingerprint(
        type: ConfirmType,
        title: String? = null,
        subtitle: String? = null,
        iv: String? = null,
    ): BiometricPrompt.AuthenticationResult? {
        val activity = activityRetriever.getOrNull() ?: return null
        val executor = ContextCompat.getMainExecutor(activity)
        return suspendCancellableCoroutine { continuation ->
            val biometricPrompt = BiometricPrompt(
                activity, executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        continuation.resume(result)
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
                            || errorCode == BiometricPrompt.ERROR_CANCELED
                            || errorCode == BiometricPrompt.ERROR_USER_CANCELED
                        )
                            continuation.resume(null)
                        else
                            continuation.resumeWithException(
                                RuntimeException("Biometric authentication error: $errString")
                            )
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        continuation.resumeWithException(RuntimeException("Biometric authentication failed"))
                    }
                })
            biometricPrompt.authenticate(
                BiometricPrompt.PromptInfo.Builder()
                    .setTitle(title.orEmpty())
                    .setSubtitle(subtitle)
                    .setNegativeButtonText("Cancel")
                    .build(),
                when (type) {
                    ConfirmType.Encrypt -> getEncryptCryptoObject()
                    ConfirmType.Decrypt -> getDecryptCryptoObject(
                        iv?.let {
                            Base64.decode(it, Base64.NO_WRAP)
                        } ?: throw RuntimeException("Biometric authentication failed")
                    )

                    else -> getSignCryptoObject()
                }
            )
        }
    }

    fun getEnrollmentStatus(): Int? {
        val context = activityRetriever.getOrNull() ?: return null
        val biometricManager = BiometricManager.from(context)
        return biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
    }

    fun isEnrolled(): Boolean {
        return getEnrollmentStatus() != BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
    }
}
