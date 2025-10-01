package com.example.biometricsample.data.model

data class PaymentRequest(
    val amount: Long,
    val recipient: String,
    val timestamp: Long,
    val nonce: String,
    val signature: String? = null,
    val pub: String? = null,
)