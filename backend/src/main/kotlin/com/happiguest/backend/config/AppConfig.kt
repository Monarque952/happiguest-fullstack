package com.happiguest.backend.config

import java.net.URI

data class AppConfig(
    val environment: String,
    val port: Int,
    val databaseUrl: String,
    val databaseUser: String,
    val databasePassword: String,
    val migrationDatabaseUser: String,
    val migrationDatabasePassword: String,
    val jwtSecret: String,
    val jwtIssuer: String,
    val jwtAudience: String,
    val accessTokenTtlMinutes: Long,
    val refreshTokenTtlDays: Long,
    val loginRateLimitMaxFailures: Int,
    val loginRateLimitWindowSeconds: Long,
    val corsAllowedOrigins: Set<String>,
    val bootstrapAdminUsername: String?,
    val bootstrapAdminPassword: String?,
    val bootstrapAdminDisplayName: String?,
    val legacyEventId: String?,
    val legacyEventBootstrapConfirm: Boolean,
    val guestWebOrigin: String,
    val fairScaleBaseUrl: String,
    val fairScaleInternalKey: String,
    val fairScaleTenantCode: String,
    val fairScaleWebhookSecret: String,
    val unifiedQrEncryptionKey: String,
) {
    companion object {
        fun fromEnvironment(env: Map<String, String> = System.getenv()): AppConfig {
            val environment = env["APP_ENV"] ?: "development"
            val secret =
                env["JWT_SECRET"] ?: if (environment == "development") {
                    "development-only-change-me"
                } else {
                    error("JWT_SECRET must be configured outside development")
                }
            require(environment == "development" || secret.length >= 32) {
                "JWT_SECRET must be at least 32 characters outside development"
            }
            val databaseUrl = env.requiredOutsideDevelopment("DATABASE_URL", "jdbc:postgresql://localhost:5432/happiguest")
            val databaseUser = env.requiredOutsideDevelopment("DATABASE_USER", "happiguest")
            val databasePassword = env.requiredOutsideDevelopment("DATABASE_PASSWORD", "happiguest")
            val migrationDatabaseUser = env.requiredOutsideDevelopment("MIGRATION_DATABASE_USER", databaseUser)
            val migrationDatabasePassword = env.requiredOutsideDevelopment("MIGRATION_DATABASE_PASSWORD", databasePassword)
            val corsAllowedOrigins =
                env["CORS_ALLOWED_ORIGINS"]
                    ?.split(",")
                    ?.map(String::trim)
                    ?.filter(String::isNotBlank)
                    ?.toSet()
                    ?: emptySet()
            require("*" !in corsAllowedOrigins) { "CORS_ALLOWED_ORIGINS cannot contain wildcard origins" }
            val fairScaleBaseUrl = env["FAIRSCALE_BASE_URL"] ?: "https://fairscale.monarquegrp.com"
            val fairScaleInternalKey = env["FAIRSCALE_INTERNAL_KEY"] ?: ""
            val fairScaleTenantCode = env["FAIRSCALE_TENANT_CODE"] ?: "happiguest"
            val fairScaleWebhookSecret = env["FAIRSCALE_WEBHOOK_SECRET"] ?: ""
            validateFairScaleProductionConfiguration(
                environment,
                fairScaleBaseUrl,
                fairScaleInternalKey,
                fairScaleTenantCode,
                fairScaleWebhookSecret,
            )
            return AppConfig(
                environment = environment,
                port = env["PORT"]?.toIntOrNull() ?: 8080,
                databaseUrl = databaseUrl,
                databaseUser = databaseUser,
                databasePassword = databasePassword,
                migrationDatabaseUser = migrationDatabaseUser,
                migrationDatabasePassword = migrationDatabasePassword,
                jwtSecret = secret,
                jwtIssuer = env["JWT_ISSUER"] ?: "happiguest-backend",
                jwtAudience = env["JWT_AUDIENCE"] ?: "happiguest-android",
                accessTokenTtlMinutes = env["ACCESS_TOKEN_TTL_MINUTES"]?.toLongOrNull() ?: 15,
                refreshTokenTtlDays = env["REFRESH_TOKEN_TTL_DAYS"]?.toLongOrNull() ?: 30,
                loginRateLimitMaxFailures = env["LOGIN_RATE_LIMIT_MAX_FAILURES"]?.toIntOrNull() ?: 10,
                loginRateLimitWindowSeconds = env["LOGIN_RATE_LIMIT_WINDOW_SECONDS"]?.toLongOrNull() ?: 60,
                corsAllowedOrigins = corsAllowedOrigins,
                bootstrapAdminUsername = env["BOOTSTRAP_ADMIN_USERNAME"],
                bootstrapAdminPassword = env["BOOTSTRAP_ADMIN_PASSWORD"],
                bootstrapAdminDisplayName = env["BOOTSTRAP_ADMIN_DISPLAY_NAME"],
                legacyEventId = env["LEGACY_EVENT_ID"],
                legacyEventBootstrapConfirm = env["LEGACY_EVENT_BOOTSTRAP_CONFIRM"]?.toBooleanStrictOrNull() ?: false,
                guestWebOrigin = env["GUEST_WEB_ORIGIN"] ?: "https://invite.happinesskolwezi.com",
                fairScaleBaseUrl = fairScaleBaseUrl,
                fairScaleInternalKey = fairScaleInternalKey,
                fairScaleTenantCode = fairScaleTenantCode,
                fairScaleWebhookSecret = fairScaleWebhookSecret,
                unifiedQrEncryptionKey = env["UNIFIED_QR_ENCRYPTION_KEY"] ?: secret,
            )
        }

        private fun Map<String, String>.requiredOutsideDevelopment(
            key: String,
            developmentDefault: String,
        ): String {
            val value = this[key]
            if (!value.isNullOrBlank()) return value
            if ((this["APP_ENV"] ?: "development") == "development") return developmentDefault
            throw IllegalArgumentException("$key must be configured outside development")
        }

        private fun validateFairScaleProductionConfiguration(
            environment: String,
            baseUrl: String,
            internalKey: String,
            tenantCode: String,
            webhookSecret: String,
        ) {
            if (environment == "development" || environment == "test") return

            val uri = URI.create(baseUrl.trim())
            require(uri.scheme == "https" && !uri.host.isNullOrBlank()) {
                "FAIRSCALE_BASE_URL must be an HTTPS URL outside development and test"
            }
            require(internalKey.length >= 32) {
                "FAIRSCALE_INTERNAL_KEY must contain at least 32 characters outside development and test"
            }
            require(tenantCode.matches(Regex("[a-z0-9][a-z0-9_-]{1,63}"))) {
                "FAIRSCALE_TENANT_CODE has an invalid format"
            }
            require(webhookSecret.length >= 32) {
                "FAIRSCALE_WEBHOOK_SECRET must contain at least 32 characters outside development and test"
            }
        }
    }
}
