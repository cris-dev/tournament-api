package fr.crisdev.db

import fr.crisdev.model.User
import fr.crisdev.model.UserRepository

class DatabaseUserRepository(private val service: UserService) : UserRepository {

    override suspend fun allUsers(): List<User> = service.readAll()

    override suspend fun allUsersSortedAscending() = allUsers().sortedBy { it.score }
    override suspend fun allUsersSortedDescending() = allUsers().sortedByDescending { it.score }

    override suspend fun findUser(name: String): User? = service.read(name)

    override suspend fun addUser(user: User): Boolean {
        if(findUser(user.name) != null) {
            throw IllegalStateException("Cannot duplicate user names!")
        }
        return service.create(user)
    }

    override suspend fun updateUser(name: String, user: User): Boolean = service.update(name, user)

    override suspend fun removeUser(name: String): Boolean = service.delete(name)
    override suspend fun removeAll(): Long = service.deleteAll()
}