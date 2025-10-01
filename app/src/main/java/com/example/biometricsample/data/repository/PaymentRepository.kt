package com.example.biometricsample.data.repository

import com.example.biometricsample.data.api.ApiService
import com.example.biometricsample.data.model.PaymentRequest
import org.json.JSONObject
import java.util.UUID

class PaymentRepository(
    private val apiService: ApiService,
) {
    fun createPaymentRequest(amount: Long, recipient: String): Pair<PaymentRequest, String> {
        val timestamp = System.currentTimeMillis()
        val nonce = UUID.randomUUID().toString()
        val payload = JSONObject()
            .put("amount", amount)
            .put("recipient", recipient)
            .put("timestamp", timestamp)
            .put("nonce", nonce)
            .toString()
        return PaymentRequest(amount, recipient, timestamp, nonce, null, null) to payload
    }

    suspend fun requestPay(request: PaymentRequest) {
        apiService.payment(request)
    }

}