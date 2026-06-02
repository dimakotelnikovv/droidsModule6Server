package com.example.nobelapi.routing

import com.example.nobelapi.domain.usecase.*
import com.example.nobelapi.plugins.AuthenticationException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.prizeRouting(
    getUserProfileUseCase: GetUserProfileUseCase,
    getPrizesUseCase: GetPrizesUseCase,
    getFavoritePrizesUseCase: GetFavoritePrizesUseCase,
    addFavoritePrizeUseCase: AddFavoritePrizeUseCase,
    removeFavoritePrizeUseCase: RemoveFavoritePrizeUseCase
) {
    authenticate("jwt") {
        // Получить профиль текущего пользователя
        get("/users/me") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.subject?.toIntOrNull()
                ?: throw AuthenticationException("Invalid user ID")
            val user = getUserProfileUseCase(userId)
            if (user == null) call.respond(HttpStatusCode.NotFound, "User not found")
            else call.respond(user)
        }

        // Список всех премий
        get("/prizes") {
            val prizes = getPrizesUseCase()
            call.respond(prizes)
        }

        // Список избранных премий текущего пользователя
        get("/users/me/prizes") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.subject?.toIntOrNull()
                ?: throw AuthenticationException("Invalid user ID")
            val favorites = getFavoritePrizesUseCase(userId)
            call.respond(favorites)
        }

        // Добавить премию в избранное
        post("/users/me/prizes/{prizeId}") {
            val prizeId = call.parameters["prizeId"]?.toIntOrNull()
                ?: throw NoSuchElementException("Invalid prizeId")
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.subject?.toIntOrNull()
                ?: throw AuthenticationException("Invalid user ID")
            val success = addFavoritePrizeUseCase(userId, prizeId)
            if (success) call.respond(HttpStatusCode.Created, "Added")
            else call.respond(HttpStatusCode.BadRequest, "Prize not found")
        }

        // Удалить премию из избранного
        delete("/users/me/prizes/{prizeId}") {
            val prizeId = call.parameters["prizeId"]?.toIntOrNull()
                ?: throw NoSuchElementException("Invalid prizeId")
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.subject?.toIntOrNull()
                ?: throw AuthenticationException("Invalid user ID")
            removeFavoritePrizeUseCase(userId, prizeId)
            call.respond(HttpStatusCode.OK, "Removed")
        }
    }
}