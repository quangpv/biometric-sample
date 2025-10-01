package com.example.biometricsample.data.api

import com.example.biometricsample.data.model.LoginRequest
import com.example.biometricsample.data.model.PaymentRequest
import com.example.biometricsample.data.model.RefreshTokenRequest
import com.example.biometricsample.data.model.TokenDTO

interface ApiService {
    suspend fun login(req: LoginRequest): TokenDTO
    suspend fun payment(req: PaymentRequest)
    suspend fun renewAccessToken(request: RefreshTokenRequest): String
}

