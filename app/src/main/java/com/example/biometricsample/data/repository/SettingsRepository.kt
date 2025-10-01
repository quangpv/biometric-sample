package com.example.biometricsample.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.biometricsample.data.model.SecureKeys
import com.example.biometricsample.data.local.SecureCache

class SettingsRepository(
    private val secureCache: SecureCache,
) {

    fun isFingerprintEnabled(): Boolean {
        return !secureCache.getString(SecureKeys.ENCRYPTED_REFRESH_TOKEN.name, null).isNullOrBlank()
    }

    fun getFingerprintEnabledLive(): LiveData<Boolean> {
        return secureCache.getStringLiveData(SecureKeys.ENCRYPTED_REFRESH_TOKEN.name, null).map {
            !it.isNullOrBlank()
        }
    }
}