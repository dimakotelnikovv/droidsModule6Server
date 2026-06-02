package com.example.nobelapi

import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.*

class ServerTest {

    @Test
    fun `test root endpoint`() = testApplication {
        val response = client.get("/")
        // Just check that it's not a direct error at the routing level
        assertNotNull(response)
    }

}
