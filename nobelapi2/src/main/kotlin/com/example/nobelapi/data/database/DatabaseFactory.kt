package com.example.nobelapi.data.database

import com.example.nobelapi.data.client.NobelApiClient
import com.example.nobelapi.domain.model.Prize
import org.mindrot.jbcrypt.BCrypt
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

object DatabaseFactory {
    private fun initHikari(): HikariDataSource {
        val config = HikariConfig().apply {
            jdbcUrl = "jdbc:postgresql://ep-shiny-cherry-al8g3sl1.c-3.eu-central-1.aws.neon.tech/neondb?sslmode=require"
            username = "neondb_owner"
            password = "npg_8vPBwTp9dARh"
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 10
            minimumIdle = 1
            idleTimeout = 300000
            maxLifetime = 600000  // 10 минут (было 30 минут)
            connectionTimeout = 30000
            connectionTestQuery = "SELECT 1"  // проверка активности
            validationTimeout = 5000
            leakDetectionThreshold = 10000
        }
        return HikariDataSource(config)
    }

    // Helper to run suspended DB operations inside Exposed's suspended transaction
    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }

    fun init() {
        val dataSource = initHikari()
        Database.connect(dataSource)
        // Ensure tables exist
        transaction {
            SchemaUtils.create(UserTable, PrizeTable, UserPrizeTable)
        }

        // Load prizes from the external API if table is empty
        transaction {
            val empty = PrizeTable.selectAll().empty()
            if (empty) {
                val prizes = runBlocking { NobelApiClient.fetchPrizes() }
                prizes.forEach { prize ->
                    PrizeTable.insert {
                        it[awardYear] = prize.awardYear
                        it[category] = prize.category
                        it[fullName] = prize.fullName
                        it[motivation] = prize.motivation
                        it[detailLink] = prize.detailLink
                    }
                }
            }
        }

        // Create default admin user if none exists
        transaction {
            val usersEmpty = UserTable.selectAll().empty()
            if (usersEmpty) {
                val adminHash = BCrypt.hashpw("admin", BCrypt.gensalt())
                UserTable.insert {
                    it[username] = "admin"
                    it[passwordHash] = adminHash
                    it[role] = "ADMIN"
                }
            }
        }
    }
}








