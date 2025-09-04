package fr.crisdev

import fr.crisdev.model.User
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ApplicationTest {

    @Test
    fun testRootOk() = testApplication {
        application {
            module()
        }
        client.get("/").apply {
            assertEquals(HttpStatusCode.OK, status)
        }
    }

    @Test
    fun usersOk() = testApplication {
        application {
            module()
        }
        val response = client.get("/users")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun usersSortedAscendingOk() = testApplication {
        application {
            module()
        }
        val response = client.get("/users/sorted/asc")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun usersSortedDescendingOk() = testApplication {
        application {
            module()
        }
        val response = client.get("/users/sorted/desc")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun invalidOrderBadRequest() = testApplication {
        application {
            module()
        }
        val response = client.get("/users/sorted/invalid")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun emptyOrderBadRequest() = testApplication {
        application {
            module()
        }
        val response = client.get("/users/sorted")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun findUserOk() = testApplication {
        application {
            module()
        }
        client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.get("/users/Trinity")
        val result = response.body<User>()

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Trinity", result.name)
    }

    @Test
    fun addUserOk() = testApplication {
        application {
            module()
        }
        client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response1 = client.post("/users") {
            header(
                HttpHeaders.ContentType,
                ContentType.Application.Json
            )
            setBody(
                User(
                    "Cypher",
                    "cypher@live.fr",
                    102
                )
            )
        }

        assertEquals(HttpStatusCode.Created, response1.status)

        val response2 = client.get("/users")
        assertEquals(HttpStatusCode.OK, response2.status)

        val userNames = response2
            .body<List<User>>()
            .map { it.name }

        assertContains(userNames, "Cypher")
    }
}
