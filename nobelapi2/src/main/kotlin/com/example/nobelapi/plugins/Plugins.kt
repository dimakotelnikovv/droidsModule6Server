package com.example.nobelapi.plugins

import com.example.nobelapi.config.JwtConfig
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.callloging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import com.auth0.jwt.JWT

fun Application.configurePlugins(jwtConfig: JwtConfig) {
    install(ContentNegotiation) {
        json(Json { prettyPrint = true; ignoreUnknownKeys = true })
    }
    install(CallLogging) {
        level = org.slf4j.event.Level.INFO
    }
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }
    install(StatusPages) {
        exception<AuthenticationException> { call, cause ->
            call.respond(HttpStatusCode.Unauthorized, cause.message ?: "Unauthorized")
        }
        exception<NoSuchElementException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, cause.message ?: "Not found")
        }
        exception<Throwable> { call, cause ->
            call.respond(HttpStatusCode.InternalServerError, cause.message ?: "Internal error")
        }
    }
    install(Authentication) {
        jwt("jwt") {
            realm = jwtConfig.realm
            // Create a JWT verifier that checks signature and issuer
            val jwtVerifier = JWT.require(jwtConfig.algorithm)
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











