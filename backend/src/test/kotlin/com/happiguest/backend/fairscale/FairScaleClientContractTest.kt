package com.happiguest.backend.fairscale

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FairScaleClientContractTest {
    @Test
    fun `commerce order uses only the FairScale internal contract`() {
        val requests = CopyOnWriteArrayList<RecordedRequest>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val body = exchange.requestBody.bufferedReader().use { it.readText() }
            requests +=
                RecordedRequest(
                    method = exchange.requestMethod,
                    path = exchange.requestURI.path,
                    internalKey = exchange.requestHeaders.getFirst("x-fairscale-internal-key"),
                    tenant = exchange.requestHeaders.getFirst("x-fairscale-tenant"),
                    body = body,
                )
            val response =
                when (exchange.requestURI.path) {
                    "/v1/commerce-orders" -> """{"orderId":"ord-1","invoiceId":"inv-1","totalMinor":"3000","currency":"CDF"}"""
                    "/v1/invoices/inv-1/pay" -> """{"id":"pi-1","status":"PROCESSING"}"""
                    else -> "{}"
                }
            respond(
                exchange,
                200,
                response,
            )
        }
        server.start()

        try {
            val result =
                FairScaleClient(
                    baseUrl = "http://127.0.0.1:${server.address.port}",
                    internalKey = "test-fairscale-internal-key",
                    tenantCode = "happiguest",
                ).checkoutOrder(
                    externalRef = "happiguest:organization:org-1:order:order-1",
                    request =
                        FairScaleOrderCheckoutRequest(
                            orderRef = "order-1",
                            currency = "CDF",
                            country = "CD",
                            phone = "+243810000000",
                            lineItems = listOf(FairScaleOrderLine("private-invitation", "Invitation", 1, 3000)),
                        ),
                    customerExternalId = "org-1",
                    idempotencyKey = "happiguest:org-1:order:order-1",
                )

            assertEquals("ord-1", result.orderId)
            assertEquals("inv-1", result.invoiceId)
            assertEquals("pi-1", result.paymentIntentId)
            assertEquals("PROCESSING", result.status)
            assertEquals(2, requests.size)
            requests.forEach { request ->
                assertEquals("test-fairscale-internal-key", request.internalKey)
                assertEquals("happiguest", request.tenant)
                assertFalse(request.body.contains("PawaPay", ignoreCase = true))
                assertFalse(request.body.contains("depositId", ignoreCase = true))
            }
            assertEquals("/v1/commerce-orders", requests[0].path)
            assertEquals("/v1/invoices/inv-1/pay", requests[1].path)
            assertTrue(requests[1].body.contains("idempotencyKey"))
        } finally {
            server.stop(0)
        }
    }

    private fun respond(
        exchange: HttpExchange,
        status: Int,
        body: String,
    ) {
        val bytes = body.toByteArray()
        exchange.responseHeaders.add("Content-Type", "application/json")
        exchange.sendResponseHeaders(status, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private data class RecordedRequest(
        val method: String,
        val path: String,
        val internalKey: String?,
        val tenant: String?,
        val body: String,
    )
}
