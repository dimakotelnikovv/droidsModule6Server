package com.example.nobelapi.data.repository

import com.example.nobelapi.data.database.DatabaseFactory.dbQuery
import com.example.nobelapi.data.database.UserPrizeTable
import com.example.nobelapi.data.database.UserTable
import com.example.nobelapi.domain.model.User
import com.example.nobelapi.domain.repository.UserRepository
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll

class UserRepositoryImpl : UserRepository {
    override suspend fun findByUsername(username: String): User? = dbQuery {
        UserTable.select { UserTable.username eq username }
            .map { row ->
                User(
                    id = row[UserTable.id],
                    username = row[UserTable.username],
                    passwordHash = row[UserTable.passwordHash],
                    role = row[UserTable.role]
                )
            }
            .firstOrNull()
    }

    override suspend fun findById(id: Int): User? = dbQuery {
        UserTable.select { UserTable.id eq id }
            .map { row ->
                User(
                    id = row[UserTable.id],
                    username = row[UserTable.username],
                    passwordHash = row[UserTable.passwordHash],
                    role = row[UserTable.role]
                )
            }
            .firstOrNull()
    }

    override suspend fun createUser(username: String, passwordHash: String, role: String): User = dbQuery {
        val id = UserTable.insert {
            it[this.username] = username
            it[this.passwordHash] = passwordHash
            it[this.role] = role
        } get UserTable.id
        User(id = id, username = username, passwordHash = passwordHash, role = role)
    }

    override suspend fun addFavoritePrize(userId: Int, prizeId: Int): Unit = dbQuery {
        val exists = UserPrizeTable.select {
            (UserPrizeTable.userId eq userId) and (UserPrizeTable.prizeId eq prizeId)
        }.any()
        if (!exists) {
            UserPrizeTable.insert {
                it[this.userId] = userId
                it[this.prizeId] = prizeId
                it[addedAt] = java.time.Instant.now().toString()
            }
        }
    }

    override suspend fun removeFavoritePrize(userId: Int, prizeId: Int): Unit = dbQuery {
        val condition = (UserPrizeTable.userId eq userId).and(UserPrizeTable.prizeId eq prizeId)
        UserPrizeTable.deleteWhere { condition }
    }

    override suspend fun getFavoritePrizeIds(userId: Int): List<Int> = dbQuery {
        UserPrizeTable.select { UserPrizeTable.userId eq userId }
            .map { it[UserPrizeTable.prizeId] }
    }
}








