package com.example.nobelapi.data.client

import com.example.nobelapi.domain.model.Prize
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import org.slf4j.LoggerFactory

object NobelApiClient {
    private val logger = LoggerFactory.getLogger(NobelApiClient::class.java)

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    @Serializable
    private data class NobelPrize(
        val awardYear: String,
        val category: String,
        val laureates: List<NobelLaureate>? = null
    )

    @Serializable
    private data class NobelLaureate(
        val fullName: FullName? = null,
        val motivation: String? = null,
        val id: String
    )

    @Serializable
    private data class FullName(
        val en: String? = null
    )

    suspend fun fetchPrizes(): List<Prize> {
        return try {
            logger.info("Fetching prizes from Nobel API...")
            val responseText = client.get("https://api.nobelprize.org/2.1/nobelPrizes") {
                parameter("limit", 100)
            }.bodyAsText()

            logger.info("Raw API response length: ${responseText.length}")

            val json = Json { ignoreUnknownKeys = true }
            val root = json.parseToJsonElement(responseText)

            val prizesArray = when {
                root is JsonObject && root.containsKey("nobelPrizes") -> {
                    logger.info("Found 'nobelPrizes' field")
                    root["nobelPrizes"]!!.jsonArray
                }
                root is JsonObject && root.containsKey("prizes") -> {
                    logger.info("Found 'prizes' field")
                    root["prizes"]!!.jsonArray
                }
                root is JsonArray -> {
                    logger.info("Response is direct array")
                    root
                }
                else -> {
                    logger.error("Unknown response format: $root")
                    return emptyList()
                }
            }

            logger.info("Number of prizes received: ${prizesArray.size}")

            prizesArray.mapNotNull { element ->
                val prizeObj = element.jsonObject
                val awardYear = prizeObj["awardYear"]?.jsonPrimitive?.content
                val category = prizeObj["category"]?.jsonPrimitive?.content

                if (awardYear == null || category == null) {
                    logger.warn("Skipping prize with missing year/category: $prizeObj")
                    return@mapNotNull null
                }

                // Берём первого лауреата для упрощённого представления
                val laureatesArray = prizeObj["laureates"]?.jsonArray
                val firstLaureate = laureatesArray?.firstOrNull()?.jsonObject
                val fullName = firstLaureate
                    ?.get("fullName")?.jsonObject
                    ?.get("en")?.jsonPrimitive?.content
                    ?: "Unknown"
                val motivation = firstLaureate
                    ?.get("motivation")?.jsonPrimitive?.content
                    ?: ""

                Prize(
                    id = 0,
                    awardYear = awardYear,
                    category = category,
                    fullName = fullName,
                    motivation = motivation,
                    detailLink = "https://www.nobelprize.org/prizes/$category/$awardYear/"
                )
            }
        } catch (e: Exception) {
            logger.error("Failed to fetch prizes from API", e)
            // Fallback: тестовые данные, чтобы сервер не оставался пустым
            listOf(
                Prize(0, "1901", "physics", "Wilhelm Conrad Röntgen", "Discovery of X-rays", "https://www.nobelprize.org/prizes/physics/1901/"),
                Prize(0, "1901", "chemistry", "Jacobus Henricus van 't Hoff", "Laws of chemical dynamics", "https://www.nobelprize.org/prizes/chemistry/1901/"),
                Prize(0, "1902", "physics", "Hendrik Antoon Lorentz", "Influence of magnetism upon radiation", "https://www.nobelprize.org/prizes/physics/1902/")
            )
        }
    }
}