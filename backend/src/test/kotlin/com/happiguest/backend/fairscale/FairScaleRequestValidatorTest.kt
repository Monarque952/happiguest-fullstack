package com.happiguest.backend.fairscale

import com.happiguest.backend.common.ApiException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FairScaleRequestValidatorTest {
    @Test
    fun `normalizes subscription fields and removes duplicate add ons`() {
        val result =
            FairScaleRequestValidator.subscription(
                FairScaleCheckoutRequest(" plan ", " usd ", " monthly ", " cd ", " 0812 ", listOf(" A ", "A", "")),
            )

        assertEquals("plan", result.planCode)
        assertEquals("USD", result.currency)
        assertEquals("MONTHLY", result.billingPeriod)
        assertEquals("CD", result.country)
        assertEquals("0812", result.phone)
        assertEquals(listOf("A"), result.addOnCodes)
    }

    @Test
    fun `rejects invalid order line quantities and amounts`() {
        assertFailsWith<ApiException> {
            FairScaleRequestValidator.order(
                FairScaleOrderCheckoutRequest(
                    orderRef = "order-1",
                    currency = "USD",
                    country = "CD",
                    phone = "0812",
                    lineItems = listOf(FairScaleOrderLine("SKU", "Invitation", 0, -1)),
                ),
            )
        }
    }

    @Test
    fun `normalizes order fields`() {
        val result =
            FairScaleRequestValidator.order(
                FairScaleOrderCheckoutRequest(
                    orderRef = " order-1 ",
                    currency = " usd ",
                    country = " cd ",
                    phone = " 0812 ",
                    lineItems = listOf(FairScaleOrderLine(" SKU ", " Invitation ", 1, 100)),
                ),
            )

        assertEquals("order-1", result.orderRef)
        assertEquals("USD", result.currency)
        assertEquals("CD", result.country)
        assertEquals("0812", result.phone)
        assertEquals("SKU", result.lineItems.single().code)
        assertEquals("Invitation", result.lineItems.single().name)
    }
}
