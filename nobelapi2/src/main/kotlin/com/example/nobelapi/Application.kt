package com.example.nobelapi

import com.example.nobelapi.config.jwtConfig
import com.example.nobelapi.data.client.NobelApiClient
import com.example.nobelapi.data.database.DatabaseFactory
import com.example.nobelapi.data.repository.PrizeRepositoryImpl
import com.example.nobelapi.data.repository.UserRepositoryImpl
import com.example.nobelapi.domain.repository.PrizeRepository
import com.example.nobelapi.domain.repository.UserRepository
import com.example.nobelapi.domain.usecase.*
import com.example.nobelapi.plugins.configurePlugins
import com.example.nobelapi.plugins.configureSwagger
import com.example.nobelapi.routing.authRouting
import com.example.nobelapi.routing.prizeRouting
import com.example.nobelapi.utils.PasswordHasher
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()

    val userRepository: UserRepository = UserRepositoryImpl()
    val prizeRepository: PrizeRepository = PrizeRepositoryImpl()

    val loginUseCase = LoginUseCase(userRepository, PasswordHasher)
    val getUserProfileUseCase = GetUserProfileUseCase(userRepository)
    val getPrizesUseCase = GetPrizesUseCase(prizeRepository)
    val getFavoritePrizesUseCase = GetFavoritePrizesUseCase(prizeRepository, userRepository)
    val addFavoritePrizeUseCase = AddFavoritePrizeUseCase(prizeRepository, userRepository)
    val removeFavoritePrizeUseCase = RemoveFavoritePrizeUseCase(prizeRepository, userRepository)

    val jwtConfig = jwtConfig()

    configurePlugins(jwtConfig)
    configureSwagger()

    routing {
        authRouting(loginUseCase, jwtConfig)
        prizeRouting(
            getUserProfileUseCase,
            getPrizesUseCase,
            getFavoritePrizesUseCase,
            addFavoritePrizeUseCase,
            removeFavoritePrizeUseCase
        )
    }
}

