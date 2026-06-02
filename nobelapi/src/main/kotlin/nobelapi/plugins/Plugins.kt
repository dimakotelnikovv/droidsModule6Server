package com.example.nobelapi.plugins

import com.example.nobelapi.config.JwtConfig
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.callloging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.http.*
import kotlinx.serialization.json.Json

fun Application.configurePlugins(jwtConfig: JwtConfig) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        })
    }

    install(CallLogging) {
        level = org.slf4j.event.Level.INFO
        filter { call -> call.request.uri.startsWith("/") }
    }

    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }

    install(StatusPages) {
        exception<AuthenticationException> { call, cause ->
            call.respond(HttpStatusCode.Unauthorized, "Unauthorized: ${cause.message}")
        }
        exception<NoSuchElementException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, "Resource not found: ${cause.message}")
        }
        exception<Throwable> { call, cause ->
            call.respond(HttpStatusCode.InternalServerError, "Internal server error")
        }
    }

    install(Authentication) {
        jwt("jwt") {
            realm = jwtConfig.realm
            val jwtVerifier = com.auth0.jwt.JWT.require(jwtConfig.algorithm)
                .withIssuer(jwtConfig.issuer)
                .acceptLeeway(5)
                .build()
            verifier(jwtVerifier)
            validate { credential ->
                val username = credential.payload.subject
                if (username != null) JWTPrincipal(credential.payload) else null
            }
        }
    }
}

class AuthenticationException(message: String) : RuntimeException(message)