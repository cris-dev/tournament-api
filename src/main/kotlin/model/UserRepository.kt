package fr.crisdev.model

interface UserRepository {
    suspend fun allUsers(): List<User>
    suspend fun allUsersSortedAscending(): List<User>
    suspend fun allUsersSortedDescending(): List<User>
    suspend fun findUser(name: String): User?
    suspend fun addUser(user: User): Boolean
    suspend fun updateUser(name: String, user: User): Boolean
    suspend fun removeUser(name: String): Boolean
    suspend fun removeAll(): Long
}