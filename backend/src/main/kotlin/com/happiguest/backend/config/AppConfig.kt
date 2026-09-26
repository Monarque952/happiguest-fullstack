package com.happiguest.backend.config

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
    val bootstrapAdminUsername: String?,
    val bootstrapAdminPassword: String?,
    val bootstrapAdminDisplayName: String?,
    val legacyEventId: String?,
    val legacyEventBootstrapConfirm: Boolean,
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
                refreshTokenTtlDays = env["REFRESH_TOKEN_TTL_DAYS"]?.toLongOrNull() ?: 7,
                bootstrapAdminUsername = env["BOOTSTRAP_ADMIN_USERNAME"],
                bootstrapAdminPassword = env["BOOTSTRAP_ADMIN_PASSWORD"],
                bootstrapAdminDisplayName = env["BOOTSTRAP_ADMIN_DISPLAY_NAME"],
                legacyEventId = env["LEGACY_EVENT_ID"],
                legacyEventBootstrapConfirm = env["LEGACY_EVENT_BOOTSTRAP_CONFIRM"]?.toBooleanStrictOrNull() ?: false,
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
    }
}
