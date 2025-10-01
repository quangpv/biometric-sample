package com.example.biometricsample.data.repository

import com.example.biometricsample.data.api.ApiService
import com.example.biometricsample.data.model.LoginRequest
import com.example.biometricsample.data.model.RefreshTokenRequest
import com.example.biometricsample.data.model.TokenDTO

class LoginRepository(
    private val apiService: ApiService,
) {

    suspend fun login(username: String, password: String): TokenDTO {
        return apiService.login(LoginRequest(username, password))
    }

    suspend fun renewAccessToken(refreshToken: String): String {
        return apiService.renewAccessToken(RefreshTokenRequest(refreshToken))
    }
}