package com.happiguest.backend

import com.happiguest.backend.access.AccessControlService
import com.happiguest.backend.access.accessRoutes
import com.happiguest.backend.audit.AuditService
import com.happiguest.backend.audit.auditRoutes
import com.happiguest.backend.auth.AuthService
import com.happiguest.backend.auth.JwtService
import com.happiguest.backend.auth.authRoutes
import com.happiguest.backend.checkins.CheckInService
import com.happiguest.backend.checkins.checkInRoutes
import com.happiguest.backend.commerce.CommerceService
import com.happiguest.backend.commerce.FeatureFlagService
import com.happiguest.backend.commerce.SandboxPayments
import com.happiguest.backend.commerce.commerceRoutes
import com.happiguest.backend.commerce.featureFlagRoutes
import com.happiguest.backend.commerce.sandboxWebhookRoutes
import com.happiguest.backend.common.ApiException
import com.happiguest.backend.common.ErrorBody
import com.happiguest.backend.common.ErrorPayload
import com.happiguest.backend.common.parseUuidOrThrow
import com.happiguest.backend.common.requestId
import com.happiguest.backend.common.withRequestId
import com.happiguest.backend.config.AppConfig
import com.happiguest.backend.database.DatabaseFactory
import com.happiguest.backend.events.JdbcEventService
import com.happiguest.backend.events.eventRoutes
import com.happiguest.backend.fairscale.FairScaleBillingService
import com.happiguest.backend.fairscale.FairScaleClient
import com.happiguest.backend.fairscale.fairScaleRoutes
import com.happiguest.backend.invitations.InvitationService
import com.happiguest.backend.invitations.invitationImportRoutes
import com.happiguest.backend.invitations.invitationRoutes
import com.happiguest.backend.memberships.JdbcMembershipService
import com.happiguest.backend.memberships.membershipRoutes
import com.happiguest.backend.onboarding.OnboardingService
import com.happiguest.backend.onboarding.SmtpContactDelivery
import com.happiguest.backend.onboarding.onboardingRoutes
import com.happiguest.backend.operations.EventPlanningService
import com.happiguest.backend.operations.P5OperationsService
import com.happiguest.backend.operations.eventPlanningRoutes
import com.happiguest.backend.operations.p5OperationsRoutes
import com.happiguest.backend.organizations.JdbcOrganizationService
import com.happiguest.backend.organizations.organizationRoutes
import com.happiguest.backend.platform.LegacyEventBootstrap
import com.happiguest.backend.publicrsvp.PublicRsvpService
import com.happiguest.backend.publicrsvp.organizerPublicRsvpRoutes
import com.happiguest.backend.publicrsvp.publicRsvpRoutes
import com.happiguest.backend.statistics.StatisticsService
import com.happiguest.backend.statistics.statisticsRoutes
import com.happiguest.backend.tables.TableService
import com.happiguest.backend.tables.tableRoutes
import com.happiguest.backend.tickets.PublicTicketService
import com.happiguest.backend.tickets.TicketCheckInService
import com.happiguest.backend.tickets.TicketService
import com.happiguest.backend.tickets.publicTicketRoutes
import com.happiguest.backend.tickets.ticketRoutes
import com.happiguest.backend.unifiedqr.UnifiedQrCrypto
import com.happiguest.backend.unifiedqr.UnifiedQrService
import com.happiguest.backend.users.UserService
import com.happiguest.backend.users.userRoutes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.auth.authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import java.util.UUID

fun Application.module(
    config: AppConfig = AppConfig.fromEnvironment(),
    database: DatabaseFactory = DatabaseFactory(config),
) {
    if (!database.isConnected()) database.connect()
    LegacyEventBootstrap(database).ensure(config)
    monitor.subscribe(ApplicationStopped) { database.close() }
    val authService = AuthService(database, config)
    authService.bootstrapAdmin()
    val invitationService = InvitationService(database)
    val tableService = TableService(database)
    val accessControlService = AccessControlService(database, config.guestWebOrigin)
    val checkInService = CheckInService(database, accessControlService)
    val userService = UserService(database)
    val auditService = AuditService(database)
    val statisticsService = StatisticsService(database)
    val membershipService = JdbcMembershipService(database)
    val eventPlanningService = EventPlanningService(database)
    val organizationService = JdbcOrganizationService(database)
    val eventService = JdbcEventService(database)
    val publicRsvpService = PublicRsvpService(database, guestWebOrigin = config.guestWebOrigin)
    val unifiedQrService = UnifiedQrService(database, config.guestWebOrigin, UnifiedQrCrypto(config.unifiedQrEncryptionKey))
    val fairScale =
        FairScaleBillingService(
            database,
            FairScaleClient(config.fairScaleBaseUrl, config.fairScaleInternalKey, config.fairScaleTenantCode),
            config.fairScaleWebhookSecret,
        )
    val legacyEventId = config.legacyEventId?.let { parseUuidOrThrow(it, "LEGACY_EVENT_ID") }

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            },
        )
    }
    install(CallLogging) {
        mdc("requestId") { applicationCall -> applicationCall.requestId() }
        format { call ->
            val status = call.response.status()?.value ?: 0
            "${call.request.httpMethod.value} $status requestId=${call.requestId()}"
        }
    }
    install(CORS) {
        config.corsAllowedOrigins.forEach { origin ->
            val uri = java.net.URI.create(origin)
            require(uri.scheme == "http" || uri.scheme == "https") { "CORS origin must use HTTP or HTTPS" }
            require(!uri.host.isNullOrBlank()) { "CORS origin must contain a host" }
            allowHost(uri.authority, schemes = listOf(uri.scheme))
        }
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowHeader("X-Event-ID")
        allowHeader("X-Request-ID")
        allowHeader("Idempotency-Key")
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Patch)
        allowMethod(HttpMethod.Delete)
        allowNonSimpleContentTypes = true
    }
    install(io.ktor.server.auth.Authentication) {
        jwt("auth-jwt") {
            verifier(JwtService(config).verifier())
            validate { credential ->
                if (credential.payload.subject != null &&
                    credential.payload.getClaim("role").asString() != null
                ) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }
    install(StatusPages) {
        exception<ApiException> { call, error ->
            val id = call.requestId()
            call.withRequestId(id)
            call.respond(
                HttpStatusCode.fromValue(error.status),
                ErrorBody(ErrorPayload(error.code.name, error.message, id)),
            )
        }
        exception<BadRequestException> { call, _ ->
            val id = call.requestId()
            call.withRequestId(id)
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorBody(ErrorPayload("VALIDATION_ERROR", "Le corps de la requête est invalide.", id)),
            )
        }
        exception<Throwable> { call, _ ->
            val id = call.requestId()
            call.application.log.error("Unhandled request failure requestId=$id")
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorBody(ErrorPayload("INTERNAL_ERROR", "Une erreur interne est survenue.", id)),
            )
        }
    }

    routing {
        publicRsvpRoutes(publicRsvpService)
        publicTicketRoutes(PublicTicketService(database))
        organizerPublicRsvpRoutes(publicRsvpService, database, unifiedQrService)
        val sandboxEnabled = config.environment == "test" && System.getenv("COMMERCE_SANDBOX_ENABLED") == "true"
        commerceRoutes(CommerceService(database, sandboxEnabled), database)
        ticketRoutes(TicketService(database, config.guestWebOrigin), database)
        featureFlagRoutes(FeatureFlagService(database), database)
        if (sandboxEnabled) {
            val secret = System.getenv("COMMERCE_SANDBOX_WEBHOOK_SECRET")
            if (secret != null && secret.length >= 32) sandboxWebhookRoutes(SandboxPayments(database, true), secret)
        }
        authRoutes(authService, database)
        onboardingRoutes(OnboardingService(database, SmtpContactDelivery()))
        tableRoutes(tableService, database, legacyEventId)
        invitationRoutes(invitationService, database, legacyEventId)
        invitationImportRoutes(database, unifiedQrService)
        accessRoutes(accessControlService, checkInService, TicketCheckInService(database, accessControlService), database)
        checkInRoutes(checkInService, database, legacyEventId)
        userRoutes(userService, database)
        auditRoutes(auditService, database, legacyEventId)
        statisticsRoutes(statisticsService, database, legacyEventId)
        membershipRoutes(membershipService, database)
        eventPlanningRoutes(eventPlanningService, database)
        p5OperationsRoutes(P5OperationsService(database), database)
        organizationRoutes(organizationService, eventService, database)
        eventRoutes(eventService, database)
        fairScaleRoutes(fairScale, database)
        get("/health") { call.respond(mapOf("status" to "ok")) }
        get("/openapi.yaml") {
            call.respondText(
                this@module::class.java.classLoader
                    .getResource("openapi/happiguest.yaml")!!
                    .readText(),
                ContentType.Text.Plain,
            )
        }
        get("/ready") {
            if (database.healthCheck()) {
                call.respond(mapOf("status" to "ready"))
            } else {
                call.respond(HttpStatusCode.ServiceUnavailable, mapOf("status" to "not_ready"))
            }
        }
    }
}

fun main() {
    val config = AppConfig.fromEnvironment()
    embeddedServer(Netty, port = config.port) {
        module(config)
    }.start(wait = true)
}
