package com.example.biometricsample.screen.home

import androidx.biometric.BiometricManager
import androidx.lifecycle.MutableLiveData
import com.example.biometricsample.data.repository.PaymentRepository
import com.example.biometricsample.data.repository.SettingsRepository
import com.example.biometricsample.data.repository.TokenRepository
import com.example.biometricsample.shared.AppCrypto
import com.example.biometricsample.shared.BaseViewModel
import com.example.biometricsample.shared.BiometricAuthenticator
import com.example.biometricsample.shared.ConfirmType
import com.example.biometricsample.shared.DialogNavigator
import com.example.biometricsample.shared.ScreenNavigator
import com.example.biometricsample.shared.SingleLiveEvent

class HomeViewModel(
    private val screenNavigator: ScreenNavigator,
    private val dialogNavigator: DialogNavigator,
    private val biometricAuthenticator: BiometricAuthenticator,
    private val paymentRepository: PaymentRepository,
    private val appCrypto: AppCrypto,
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
) : BaseViewModel() {

    val successMessage = SingleLiveEvent<String>()
    val errorMessage = SingleLiveEvent<String>()
    val fingerprintEnabled = settingsRepository.getFingerprintEnabledLive()

    fun load() {
        launch {
            if (!appCrypto.isKeyActivated()) return@launch
            if (appCrypto.isKeyChanged() || !biometricAuthenticator.isEnrolled()) {
                tokenRepository.clearAll()
                if (dialogNavigator.confirmReLoginAfterFingerprintChanged()) {
                    screenNavigator.navigateToLogin()
                }
            }
        }
    }

    fun performPayment() {
        launch {
            if (!settingsRepository.isFingerprintEnabled()) {
                dialogNavigator.showRequireEnabledFingerprintFirst()
                return@launch
            }
            val signature = biometricAuthenticator.confirmFingerprint(
                ConfirmType.Sign,
                "Confirm Payment",
                "Authenticate to approve payment"
            )?.cryptoObject?.signature ?: return@launch

            val (request, payload) = paymentRepository.createPaymentRequest(
                1000L,
                "recipient_account_123"
            )
            paymentRepository.requestPay(
                request.copy(
                    pub = appCrypto.getPublicKeyPem(),
                    signature = appCrypto.signPayload(signature, payload)
                )
            )
            successMessage.value = "Payment success"
        }
    }

    fun logout() {
        launch {
            appCrypto.deleteKeys()
            tokenRepository.clearAll()
            screenNavigator.navigateToLogin()
        }
    }

    fun backToLogin() {
        screenNavigator.navigateToLogin()
    }

    fun setFingerprintEnabled(isEnabled: Boolean) {
        launch {
            val previousEnabled = !isEnabled
            try {
                if (!isEnabled) {
                    disableFingerprintFeature()
                    return@launch
                }
                val status = biometricAuthenticator.getEnrollmentStatus()
                if (status == BiometricManager.BIOMETRIC_SUCCESS) {
                    enableFingerprintFeature()
                    return@launch
                }
                if (status == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
                    refreshFingerprintFeatureFlag()
                    if (dialogNavigator.confirmOpenSettingsEnrollFingerprint() ?: return@launch) {
                        screenNavigator.awaitNavigateToBiometricSettings() ?: return@launch
                        if (biometricAuthenticator.getEnrollmentStatus() == BiometricManager.BIOMETRIC_SUCCESS) {
                            enableFingerprintFeature()
                        }
                    }
                    return@launch
                }

                refreshFingerprintFeatureFlag()
                errorMessage.value = when (status) {
                    BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> "Biometric status unknown"
                    BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> "Biometric error unsupported"
                    BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "biometric error hw unavailable"
                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "biometric error none enrolled"
                    BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "biometric error no hardware"
                    BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> "biometric error security update required"
                    null -> return@launch
                    else -> "Unknown code $status"
                }
            } catch (e: Throwable) {
                tokenRepository.saveEncryptedRefreshToken(null)
                (fingerprintEnabled as MutableLiveData).value = previousEnabled
                throw e
            }
        }
    }

    private suspend fun enableFingerprintFeature() {
        val cipher = biometricAuthenticator.confirmFingerprint(
            ConfirmType.Encrypt,
            title = "Enable fingerprint feature"
        )?.cryptoObject?.cipher
        if (cipher == null) {
            refreshFingerprintFeatureFlag()
            return
        }

        val refreshToken = tokenRepository.getRefreshToken()
            ?: throw RuntimeException("Refresh token is not set yet, please re-login")
        val (encryptedRefreshToken, iv) = appCrypto.encrypt(cipher, refreshToken)

        tokenRepository.saveEncryptedRefreshToken(encryptedRefreshToken)
        tokenRepository.saveRefreshTokenIV(iv)
        tokenRepository.saveRefreshToken(null)
    }

    private suspend fun disableFingerprintFeature() {
        val cipher = biometricAuthenticator.confirmFingerprint(
            ConfirmType.Decrypt,
            title = "Disable fingerprint feature",
            iv = tokenRepository.getRefreshTokenIV(),
        )?.cryptoObject?.cipher
        if (cipher == null) {
            refreshFingerprintFeatureFlag()
            return
        }
        val refreshToken = appCrypto.decrypt(
            cipher,
            tokenRepository.getEncryptedRefreshToken()
        )
        tokenRepository.saveRefreshToken(refreshToken)
        tokenRepository.saveEncryptedRefreshToken(null)
        tokenRepository.saveRefreshTokenIV(null)
    }

    private fun refreshFingerprintFeatureFlag() {
        (fingerprintEnabled as MutableLiveData).value = fingerprintEnabled.value
    }

}