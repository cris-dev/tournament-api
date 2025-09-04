package fr.crisdev.model

class FakeUserRepository : UserRepository {
    private val users = mutableListOf(
        User("Neo", "neo@free.fr", 245),
        User("Trinity", "trinity@gmail.com", 94),
        User("Morpheus", "morpheus@outlook.fr", 168),
        User("Tank", "tank@yahoo.com", 27)
    )

    override suspend fun allUsers(): List<User> = users

    override suspend fun allUsersSortedAscending() = users.sortedBy { it.score }
    override suspend fun allUsersSortedDescending() = users.sortedByDescending { it.score }

    override suspend fun findUser(name: String) = users.find {
        it.name.equals(name, ignoreCase = true)
    }

    override suspend fun addUser(user: User): Boolean {
        if (findUser(user.name) != null) {
            throw IllegalStateException("Cannot duplicate user names!")
        }
        return users.add(user)
    }

    override suspend fun updateUser(name: String, user: User): Boolean {
        val index = users.indexOfFirst {
            it.name.equals(name, ignoreCase = true)
        }
        if (index > -1) {
            users[index] = user
            return true
        }
        return false
    }

    override suspend fun removeUser(name: String): Boolean {
        return users.removeIf {
            it.name.equals(name, ignoreCase = true)
        }
    }

    override suspend fun removeAll(): Long {
        val deletedCount = users.size.toLong()
        users.clear()
        return deletedCount
    }
}