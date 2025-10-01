package com.example.biometricsample.data.repository

import com.example.biometricsample.data.local.SecureCache
import com.example.biometricsample.data.model.SecureKeys

class TokenRepository(
    private val secureCache: SecureCache,
) {
    fun getRefreshToken(): String? {
        return secureCache.getString(SecureKeys.REFRESH_TOKEN.name, null)
    }

    fun getEncryptedRefreshToken(): String {
        return secureCache.getString(SecureKeys.ENCRYPTED_REFRESH_TOKEN.name, "") ?: ""
    }

    fun getRefreshTokenIV(): String? {
        return secureCache.getString(SecureKeys.IV.name, null)
    }

    fun saveEncryptedRefreshToken(encryptedRefreshToken: String?) {
        secureCache.putString(SecureKeys.ENCRYPTED_REFRESH_TOKEN.name, encryptedRefreshToken)
    }

    fun saveRefreshToken(refreshToken: String?) {
        secureCache.putString(SecureKeys.REFRESH_TOKEN.name, refreshToken)
    }

    fun saveAccessToken(accessToken: String?) {
        secureCache.putString(SecureKeys.ACCESS_TOKEN.name, accessToken)
    }

    fun saveRefreshTokenIV(iv: String?) {
        secureCache.putString(SecureKeys.IV.name, iv)
    }

    fun clearAll() {
        saveAccessToken(null)
        saveRefreshToken(null)
        saveEncryptedRefreshToken(null)
        saveRefreshTokenIV(null)
    }
}