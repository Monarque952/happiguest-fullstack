package com.happiguest.backend.commerce

import java.util.UUID

/** Provider references are opaque. Only verified provider events may settle an order. */
interface PaymentProvider {
    val name: String

    fun initiate(orderId: UUID): String
}

/** No funds move through this provider. It is never enabled in production. */
class SandboxPaymentProvider : PaymentProvider {
    override val name = "SANDBOX"

    override fun initiate(orderId: UUID): String = "sandbox-$orderId"
}
