package fr.crisdev

import fr.crisdev.model.User
import fr.crisdev.model.UserRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(repository: UserRepository) {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "Error: $cause", status = HttpStatusCode.InternalServerError)
        }
    }
    routing {
        // Static plugin. Try to access `/static/index.html`
        staticResources("/static", "static")

        get("/") {
            call.respondText("Welcome to Tournament API")
        }

        route("/users") {
            get {
                call.respond(repository.allUsers())
            }

            get("/sorted/{order?}") {
                val order = call.parameters["order"]
                val users = when (order) {
                    "asc" -> repository.allUsersSortedAscending()
                    "desc" -> repository.allUsersSortedDescending()
                    else -> {
                        call.respond(HttpStatusCode.BadRequest)
                        return@get
                    }
                }
                call.respond(users)
            }

            get("/{name}") {
                val name = call.parameters["name"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@get
                }

                val user = repository.findUser(name)
                if (user != null) {
                    call.respond(user)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }

            get("/{name}/rank") {
                val name = call.parameters["name"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@get
                }

                val user = repository.findUser(name)
                if (user != null) {
                    val rank = repository.allUsersSortedDescending().indexOfFirst { it.name == user.name } + 1
                    call.respondText("User \"${user.name}\" has rank $rank", status = HttpStatusCode.OK)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }

            post {
                try {
                    val user = call.receive<User>()
                    repository.addUser(user)
                    call.respond(HttpStatusCode.Created)
                } catch (ex: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest)
                } catch (ex: IllegalStateException) {
                    call.respond(HttpStatusCode.BadRequest)
                }
            }

            put("/{name}") {
                val name = call.parameters["name"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@put
                }

                val user = call.receive<User>()
                if (repository.updateUser(name, user)) {
                    call.respond(HttpStatusCode.OK)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }

            delete("/{name}") {
                val name = call.parameters["name"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@delete
                }

                if (repository.removeUser(name)) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            }

            delete {
                val deletedCount = repository.removeAll()
                call.respondText("Number of deletions: $deletedCount", status = HttpStatusCode.OK)
            }
        }
    }
}
