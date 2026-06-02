package com.example.nobelapi.config

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.*
import java.time.Instant

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val realm: String,
) {
    val algorithm: Algorithm = Algorithm.HMAC256(secret)
}

fun jwtConfig(): JwtConfig {
    val secret = "my-super-secret-key-for-jwt-that-is-at-least-32-chars"
    return JwtConfig(
        secret = secret,
        issuer = "nobel-api",
        realm = "Access to Nobel Prize API"
    )
}

fun generateToken(username: String, config: JwtConfig): String {
    // Токен будет действителен до 31 декабря 2027 года 23:59:59 UTC
    val expiryDate = Date.from(Instant.parse("2027-12-31T23:59:59Z"))
    return JWT.create()
        .withSubject(username)
        .withIssuer(config.issuer)
        .withIssuedAt(Date())
        .withExpiresAt(expiryDate)
        .sign(config.algorithm)
}