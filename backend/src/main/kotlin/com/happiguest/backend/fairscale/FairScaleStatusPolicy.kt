package com.happiguest.backend.fairscale

internal object FairScaleStatusPolicy {
    private val terminal =
        setOf(
            "SUCCEEDED",
            "PAID",
            "CAPTURED",
            "FAILED",
            "EXPIRED",
            "REVERSED",
            "REFUNDED",
        )
    private val rank =
        mapOf(
            "CREATED" to 10,
            "PENDING" to 20,
            "PROCESSING" to 30,
            "SUCCEEDED" to 40,
            "PAID" to 40,
            "CAPTURED" to 40,
            "FAILED" to 40,
            "EXPIRED" to 40,
            "REVERSED" to 50,
            "REFUNDED" to 50,
        )

    fun shouldApply(
        current: String,
        incoming: String,
    ): Boolean {
        val currentValue = current.trim().uppercase()
        val incomingValue = incoming.trim().uppercase()
        if (currentValue == incomingValue) return true
        if (currentValue in terminal) return false
        return (rank[incomingValue] ?: 0) >= (rank[currentValue] ?: 0)
    }
}
