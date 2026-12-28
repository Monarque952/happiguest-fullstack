package com.happiguest.backend.fairscale

import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorCode

internal object FairScaleRequestValidator {
    fun subscription(request: FairScaleCheckoutRequest): FairScaleCheckoutRequest {
        val normalized =
            request.copy(
                planCode = request.planCode.trim(),
                currency = request.currency.trim().uppercase(),
                billingPeriod = request.billingPeriod.trim().uppercase(),
                country = request.country.trim().uppercase(),
                phone = request.phone.trim(),
                addOnCodes =
                    request.addOnCodes
                        .map(String::trim)
                        .filter(String::isNotBlank)
                        .distinct(),
            )
        if (normalized.planCode.isBlank() || normalized.planCode.length > 120 ||
            normalized.currency.length != 3 || normalized.billingPeriod.isBlank() || normalized.billingPeriod.length > 30 ||
            normalized.country.length !in 2..3 || normalized.phone.isBlank() ||
            normalized.addOnCodes.any { it.length > 120 }
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Paramètres de paiement invalides.")
        }
        return normalized
    }

    fun order(request: FairScaleOrderCheckoutRequest): FairScaleOrderCheckoutRequest {
        val normalized =
            request.copy(
                orderRef = request.orderRef.trim(),
                currency = request.currency.trim().uppercase(),
                country = request.country.trim().uppercase(),
                phone = request.phone.trim(),
                lineItems =
                    request.lineItems.map {
                        it.copy(code = it.code.trim(), name = it.name.trim())
                    },
            )
        if (normalized.orderRef.isBlank() || normalized.orderRef.length > 200 ||
            normalized.currency.length != 3 || normalized.country.length !in 2..3 || normalized.phone.isBlank() ||
            normalized.lineItems.isEmpty() ||
            normalized.lineItems.any {
                it.code.isBlank() || it.code.length > 120 ||
                    it.name.isBlank() || it.name.length > 255 ||
                    it.quantity <= 0 || it.unitAmountMinor < 0
            }
        ) {
            throw ApiException(400, ErrorCode.VALIDATION_ERROR, "Commande et lignes de facturation invalides.")
        }
        return normalized
    }
}
