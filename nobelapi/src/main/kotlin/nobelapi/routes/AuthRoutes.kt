package com.example.nobelapi.routes

import com.example.nobelapi.config.JwtConfig
import com.example.nobelapi.config.generateToken
import com.example.nobelapi.domain.model.LoginRequest
import com.example.nobelapi.domain.model.LoginResponse
import com.example.nobelapi.domain.usecase.ValidateUserUseCase
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRouting(validateUser: ValidateUserUseCase, jwtConfig: JwtConfig) {
    route("/auth") {
        post("/login") {
            val request = call.receive<LoginRequest>()
            val isValid = validateUser(request.username, request.password)
            if (!isValid) {
                call.respond(HttpStatusCode.Unauthorized, "Invalid username or password")
                return@post
            }
            val token = generateToken(request.username, jwtConfig)
            call.respond(HttpStatusCode.OK, LoginResponse(token))
        }
    }
}