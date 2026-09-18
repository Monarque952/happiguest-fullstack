package com.happiguest.data.remote

class RemoteApiException(
    val code: String,
    val statusCode: Int,
    override val message: String,
    val requestId: String? = null,
) : Exception(message)

class RemoteNetworkException(cause: Throwable) : Exception("Impossible de joindre le serveur HappiGuest.", cause)

