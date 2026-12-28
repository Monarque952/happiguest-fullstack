package com.happiguest.backend.fairscale

import kotlinx.serialization.Serializable

@Serializable
data class FairScaleCheckoutRequest(
    val planCode: String,
    val currency: String,
    val billingPeriod: String,
    val country: String,
    val phone: String,
    val addOnCodes: List<String> = emptyList(),
)

@Serializable
data class FairScaleCheckoutResponse(
    val billingId: String,
    val organizationId: String,
    val planCode: String,
    val billingPeriod: String,
    val amountMinor: String,
    val currency: String,
    val status: String,
    val fairscaleSubscriptionId: String,
    val fairscaleInvoiceId: String,
    val fairscalePaymentIntentId: String,
)

@Serializable
data class FairScaleBillingStatus(
    val billingId: String,
    val status: String,
    val fairscaleSubscriptionId: String? = null,
    val fairscaleInvoiceId: String? = null,
    val fairscalePaymentIntentId: String? = null,
)
