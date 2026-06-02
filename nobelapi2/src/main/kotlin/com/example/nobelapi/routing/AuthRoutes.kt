package com.example.nobelapi.routing

import com.example.nobelapi.config.JwtConfig
import com.example.nobelapi.config.generateToken
import com.example.nobelapi.domain.model.LoginRequest
import com.example.nobelapi.domain.model.LoginResponse
import com.example.nobelapi.domain.usecase.LoginUseCase
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRouting(loginUseCase: LoginUseCase, jwtConfig: JwtConfig) {
    route("/auth") {
        post("/login") {
            val request = call.receive<LoginRequest>()
            val user = loginUseCase(request.username, request.password)
            if (user == null) {
                call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
                return@post
            }
            // В subject кладём ID пользователя (как строку)
            val token = generateToken(user.id.toString(), jwtConfig)
            call.respond(HttpStatusCode.OK, LoginResponse(token))
        }
    }
}