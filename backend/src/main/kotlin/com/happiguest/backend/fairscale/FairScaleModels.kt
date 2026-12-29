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

@Serializable
data class FairScaleOrderLine(
    val code: String,
    val name: String,
    val quantity: Int,
    val unitAmountMinor: Long,
)

@Serializable
data class FairScaleOrderCheckoutRequest(
    val orderRef: String,
    val currency: String,
    val country: String,
    val phone: String,
    val lineItems: List<FairScaleOrderLine>,
)

@Serializable
data class FairScaleOrderCheckoutResponse(
    val billingId: String,
    val organizationId: String,
    val orderRef: String,
    val amountMinor: String,
    val currency: String,
    val status: String,
    val fairscaleInvoiceId: String,
    val fairscalePaymentIntentId: String,
)

@Serializable
data class FairScaleQuoteCheckoutRequest(
    val quoteId: String,
    val country: String,
    val phone: String,
)

@Serializable
data class FairScaleBillingSummary(
    val billingId: String,
    val planCode: String,
    val billingPeriod: String,
    val amountMinor: String,
    val currency: String,
    val status: String,
    val createdAt: String,
)
