package com.example.biometricsample.data.api

import com.example.biometricsample.data.local.SecureCache
import com.example.biometricsample.data.model.LoginRequest
import com.example.biometricsample.data.model.PaymentRequest
import com.example.biometricsample.data.model.RefreshTokenRequest
import com.example.biometricsample.data.model.SecureKeys
import com.example.biometricsample.data.model.TokenDTO
import com.example.biometricsample.shared.AppCrypto
import org.json.JSONObject

class SimulationApiService(
    private val cache: SecureCache,
    private val appCrypto: AppCrypto,
) : ApiService {
    override suspend fun login(req: LoginRequest): TokenDTO {
        return TokenDTO(
            accessToken = "access_token" + req.username.hashCode(),
            refreshToken = "refresh_token" + req.password.hashCode()
        )
    }

    override suspend fun payment(req: PaymentRequest) {
        verifyAccessToken()
        val isSuccess = appCrypto.verifySignature(
            JSONObject()
                .put("amount", req.amount)
                .put("recipient", req.recipient)
                .put("timestamp", req.timestamp)
                .put("nonce", req.nonce)
                .toString(),
            req.signature ?: throw RuntimeException("Signature is null"),
            req.pub ?: throw RuntimeException("Public key is null"),
        )
        if (!isSuccess) {
            throw RuntimeException("Signature is invalid")
        }
    }

    private fun verifyAccessToken() {
        if (cache.getString(SecureKeys.ACCESS_TOKEN.name, null).isNullOrBlank())
            throw RuntimeException("Please login first")
    }

    override suspend fun renewAccessToken(request: RefreshTokenRequest): String {
        verifyAccessToken()
        return "new_access_token" + request.refreshToken.hashCode()
    }
}