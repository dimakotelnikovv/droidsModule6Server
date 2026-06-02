package com.example.nobelapi.config

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.*

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val realm: String,
    val tokenExpirationMinutes: Long = 30
) {
    val algorithm: Algorithm = Algorithm.HMAC256(secret)
}

fun jwtConfig(): JwtConfig {
    // В реальном приложении секрет обычно берут из окружения
    val secret = "my-super-secret-key-for-jwt-that-is-at-least-32-chars"
    return JwtConfig(
        secret = secret,
        issuer = "nobel-api",
        realm = "Access to Nobel Prize API"
    )
}

fun generateToken(username: String, config: JwtConfig): String {
    return JWT.create()
        .withSubject(username)
        .withIssuer(config.issuer)
        .withIssuedAt(Date())
        .withExpiresAt(Date(System.currentTimeMillis() + config.tokenExpirationMinutes * 60 * 1000))
        .sign(config.algorithm)
}