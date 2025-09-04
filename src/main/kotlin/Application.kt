package fr.crisdev

import fr.crisdev.db.DatabaseUserRepository
import fr.crisdev.db.UserService
import fr.crisdev.db.connectToMongoDB
import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    val mongoDatabase = connectToMongoDB()
    val repository = DatabaseUserRepository(UserService(mongoDatabase))
//    val repository = FakeUserRepository()

    configureSerialization()
    configureMonitoring()
    configureHTTP()
    configureRouting(repository)
}
