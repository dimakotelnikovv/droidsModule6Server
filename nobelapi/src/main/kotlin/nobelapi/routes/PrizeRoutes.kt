package com.example.nobelapi.routes

import com.example.nobelapi.domain.usecase.GetAllPrizesUseCase
import com.example.nobelapi.domain.usecase.GetLaureatesByPrizeUseCase
import com.example.nobelapi.domain.usecase.GetPrizeDetailsUseCase
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.prizeRouting(
    getAllPrizes: GetAllPrizesUseCase,
    getPrizeDetails: GetPrizeDetailsUseCase,
    getLaureates: GetLaureatesByPrizeUseCase
) {
    authenticate("jwt") {
        route("/prizes") {
            get {
                val prizes = getAllPrizes()
                call.respond(prizes)
            }

            get("/{year}/{category}") {
                val year = call.parameters["year"] ?: throw NoSuchElementException("Missing year")
                val category = call.parameters["category"] ?: throw NoSuchElementException("Missing category")
                val prize = getPrizeDetails(year, category)
                    ?: throw NoSuchElementException("Prize not found for year=$year and category=$category")
                call.respond(prize)
            }

            get("/{year}/{category}/laureates") {
                val year = call.parameters["year"] ?: throw NoSuchElementException("Missing year")
                val category = call.parameters["category"] ?: throw NoSuchElementException("Missing category")
                val laureates = getLaureates(year, category)
                    ?: throw NoSuchElementException("Prize not found for year=$year and category=$category")
                call.respond(laureates)
            }
        }
    }
}