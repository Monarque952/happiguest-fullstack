package com.happiguest.backend.onboarding

import jakarta.mail.Authenticator
import jakarta.mail.Message
import jakarta.mail.PasswordAuthentication
import jakarta.mail.Session
import jakarta.mail.Transport
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage
import java.util.Properties

class SmtpContactDelivery(
    private val env: Map<String, String> = System.getenv(),
) : ContactDelivery {
    override fun send(
        email: String,
        purpose: String,
        token: String,
    ) {
        val host = env["ONBOARDING_SMTP_HOST"] ?: error("SMTP unavailable")
        val from = env["ONBOARDING_SMTP_FROM"] ?: error("SMTP unavailable")
        val origin = env["ONBOARDING_WEB_ORIGIN"] ?: error("Onboarding origin unavailable")
        require(java.net.URI(origin).scheme == "https")
        val props =
            Properties().apply {
                put("mail.smtp.host", host)
                put("mail.smtp.port", env["ONBOARDING_SMTP_PORT"] ?: "587")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.starttls.required", "true")
                put("mail.smtp.ssl.checkserveridentity", "true")
                put("mail.smtp.connectiontimeout", "10000")
                put("mail.smtp.timeout", "10000")
            }
        val user = env["ONBOARDING_SMTP_USER"]
        val auth =
            if (user != null) {
                props["mail.smtp.auth"] = "true"
                object : Authenticator() {
                    override fun getPasswordAuthentication() = PasswordAuthentication(user, env["ONBOARDING_SMTP_PASSWORD"] ?: error("SMTP password unavailable"))
                }
            } else {
                null
            }
        val session = Session.getInstance(props, auth)
        val message =
            MimeMessage(session).apply {
                setFrom(InternetAddress(from))
                setRecipient(Message.RecipientType.TO, InternetAddress(email))
                setSubject("HappiGuest - verification du compte", "UTF-8")
                setText("Ouvrez ce lien dans les 30 minutes : ${origin.trimEnd('/')}/onboarding?mode=${if (purpose == "SIGNUP") "verify" else "reset"}#token=$token", "UTF-8")
            }
        Transport.send(message)
    }
}
