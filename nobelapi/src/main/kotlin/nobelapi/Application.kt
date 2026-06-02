package com.example.nobelapi

import com.example.nobelapi.config.jwtConfig
import com.example.nobelapi.data.InMemoryDataStore
import com.example.nobelapi.data.repository.NobelPrizeRepositoryImpl
import com.example.nobelapi.domain.repository.NobelPrizeRepository
import com.example.nobelapi.domain.usecase.*
import com.example.nobelapi.plugins.configurePlugins
import com.example.nobelapi.routes.authRouting
import com.example.nobelapi.routes.prizeRouting
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.routing
import com.example.configureRouting

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Репозиторий (слой данных)
    val repository: NobelPrizeRepository = NobelPrizeRepositoryImpl(InMemoryDataStore)

    // Use case'ы
    val getAllPrizes = GetAllPrizesUseCase(repository)
    val getPrizeDetails = GetPrizeDetailsUseCase(repository)
    val getLaureatesByPrize = GetLaureatesByPrizeUseCase(repository)
    val validateUser = ValidateUserUseCase(InMemoryDataStore)

    // Настройка JWT (используем секрет из конфига)
    val jwtConfig = jwtConfig()

    // Подключаем плагины и маршруты
    configurePlugins(jwtConfig)
    // add default routes (/, /static, etc.)
    configureRouting()
    routing {
        authRouting(validateUser, jwtConfig)
        prizeRouting(getAllPrizes, getPrizeDetails, getLaureatesByPrize)
    }
}