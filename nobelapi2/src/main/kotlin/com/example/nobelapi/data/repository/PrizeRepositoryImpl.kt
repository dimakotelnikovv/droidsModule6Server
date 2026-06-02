package com.example.nobelapi.data.repository

import com.example.nobelapi.data.database.DatabaseFactory.dbQuery
import com.example.nobelapi.data.database.PrizeTable
import com.example.nobelapi.domain.model.Prize
import com.example.nobelapi.domain.repository.PrizeRepository
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll

class PrizeRepositoryImpl : PrizeRepository {
    override suspend fun getAllPrizes(): List<Prize> = dbQuery {
        PrizeTable.selectAll()
            .map { row ->
                Prize(
                    id = row[PrizeTable.id],
                    awardYear = row[PrizeTable.awardYear],
                    category = row[PrizeTable.category],
                    fullName = row[PrizeTable.fullName],
                    motivation = row[PrizeTable.motivation],
                    detailLink = row[PrizeTable.detailLink]
                )
            }
    }

    override suspend fun getPrizeById(id: Int): Prize? = dbQuery {
        PrizeTable.select { PrizeTable.id eq id }
            .map { row ->
                Prize(
                    id = row[PrizeTable.id],
                    awardYear = row[PrizeTable.awardYear],
                    category = row[PrizeTable.category],
                    fullName = row[PrizeTable.fullName],
                    motivation = row[PrizeTable.motivation],
                    detailLink = row[PrizeTable.detailLink]
                )
            }
            .firstOrNull()
    }

    override suspend fun savePrizes(prizes: List<Prize>) = dbQuery {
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

    override suspend fun isTableEmpty(): Boolean = dbQuery {
        PrizeTable.selectAll().empty()
    }
}

