package com.example.biometricsample.screen.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.biometricsample.data.repository.LoginRepository
import com.example.biometricsample.data.repository.SettingsRepository
import com.example.biometricsample.data.repository.TokenRepository
import com.example.biometricsample.shared.AppCrypto
import com.example.biometricsample.shared.BaseViewModel
import com.example.biometricsample.shared.BiometricAuthenticator
import com.example.biometricsample.shared.ConfirmType
import com.example.biometricsample.shared.DialogNavigator
import com.example.biometricsample.shared.ScreenNavigator

class LoginViewModel(
    private val dialogNavigator: DialogNavigator,
    private val settingsRepository: SettingsRepository,
    private val loginRepository: LoginRepository,
    private val screenNavigator: ScreenNavigator,
    private val biometricAuthenticator: BiometricAuthenticator,
    private val appCrypto: AppCrypto,
    private val tokenRepository: TokenRepository,
) : BaseViewModel() {

    private val _isPending = MutableLiveData(false)

    val isPending: LiveData<Boolean> get() = _isPending

    fun loginByFingerprint() {
        launch {
            if (!settingsRepository.isFingerprintEnabled()) {
                dialogNavigator.showRequireLoginWithAccount()
                return@launch
            }

            if (appCrypto.isKeyActivated()) {
                if (appCrypto.isKeyChanged()
                    || !biometricAuthenticator.isEnrolled()
                ) {
                    tokenRepository.clearAll()
                    dialogNavigator.showRequireLoginAfterFingerprintChanged()
                    return@launch
                }
            }
            _isPending.value = true
            try {
                val cipher = biometricAuthenticator.confirmFingerprint(
                    ConfirmType.Decrypt,
                    "Login with fingerprint",
                    iv = tokenRepository.getRefreshTokenIV()
                )?.cryptoObject?.cipher ?: return@launch
                val refreshToken = appCrypto.decrypt(
                    cipher, tokenRepository.getEncryptedRefreshToken()
                )
                val accessToken = loginRepository.renewAccessToken(refreshToken)
                tokenRepository.saveAccessToken(accessToken)
                screenNavigator.navigateToHome()
            } finally {
                _isPending.value = false
            }
        }
    }

    fun loginByAccount(username: String, password: String) {
        launch {
            _isPending.value = true
            try {
                val token = loginRepository.login(username, password)
                tokenRepository.saveAccessToken(token.accessToken)
                tokenRepository.saveRefreshToken(token.refreshToken)
                appCrypto.deleteKeys()
                tokenRepository.saveEncryptedRefreshToken(null)
                tokenRepository.saveRefreshTokenIV(null)
                screenNavigator.navigateToHome()
            } finally {
                _isPending.value = false
            }
        }
    }
}