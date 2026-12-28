package com.happiguest.backend.commerce

import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.time.Instant
import java.util.Base64

class PawaPayCallbackVerifier {
    fun verify(
        method: String,
        callbackUrl: String,
        headers: Map<String, String>,
        rawBody: ByteArray,
        publicKeys: Map<String, String>,
        now: Long = Instant.now().epochSecond,
    ): Boolean {
        val digest = Regex("sha-512=:([^:]+):").find(headers["content-digest"].orEmpty())?.groupValues?.get(1) ?: return false
        val expectedDigest = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-512").digest(rawBody))
        if (digest != expectedDigest) return false
        val input = Regex("(?:^|,)\\s*sig-pp=(\\(([^)]*)\\)([^,]*?))(?=\\s*(?:,|$))").find(headers["signature-input"].orEmpty()) ?: return false
        val signature = Regex("(?:^|,)\\s*sig-pp=:([^:]+):").find(headers["signature"].orEmpty())?.groupValues?.get(1) ?: return false
        val params = input.groupValues[1]
        val components = input.groupValues[2].split(' ').map { it.trim('"') }
        val metadata = input.groupValues[3]
        val algorithm = Regex(";alg=\"([^\"]+)\"").find(metadata)?.groupValues?.get(1) ?: return false
        val keyId = Regex(";keyid=\"([^\"]+)\"").find(metadata)?.groupValues?.get(1) ?: return false
        val expires =
            Regex(";expires=(\\d+)")
                .find(metadata)
                ?.groupValues
                ?.get(1)
                ?.toLongOrNull() ?: return false
        if (algorithm != "ecdsa-p256-sha256" || expires <= now) return false
        val target = URI.create(callbackUrl)
        val authority = target.authority ?: return false
        val derived = mapOf("@method" to method, "@authority" to authority, "@path" to (target.rawPath.ifBlank { "/" }), "@query" to target.rawQuery?.let { "?$it" })
        val required = setOf("@method", "@authority", "@path", "content-digest") + if (target.rawQuery == null) emptySet() else setOf("@query")
        if (!components.containsAll(required)) return false
        val base =
            buildList {
                for (component in components) {
                    val value = if (component.startsWith('@')) derived[component] else headers[component]
                    if (value == null) return false
                    add("\"$component\": $value")
                }
                add("\"@signature-params\": $params")
            }.joinToString("\n")
        val pem = publicKeys[keyId] ?: return false
        val der = pem.replace(Regex("-----[A-Z ]+-----|\\s"), "")
        val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(der)))
        val verifier = Signature.getInstance("SHA256withECDSA")
        verifier.initVerify(key)
        verifier.update(base.toByteArray(StandardCharsets.UTF_8))
        return verifier.verify(Base64.getDecoder().decode(signature))
    }
}
