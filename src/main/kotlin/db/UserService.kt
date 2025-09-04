package fr.crisdev.db

import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.Filters
import fr.crisdev.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bson.Document

class UserService(private val database: MongoDatabase) {
    var collection: MongoCollection<Document>

    init {
        database.createCollection("users")
        collection = database.getCollection("users")
    }

    // Create new user
    suspend fun create(user: User): Boolean = withContext(Dispatchers.IO) {
        collection.insertOne(user.toDocument()).insertedId != null
    }

    // Read all users
    suspend fun readAll(): List<User> = withContext(Dispatchers.IO) {
        collection.find().toList().map { User.fromDocument(it) }
    }

    // Read a user
    suspend fun read(name: String): User? = withContext(Dispatchers.IO) {
        collection.find(Filters.eq("name", name)).first()?.let(User.Companion::fromDocument)
    }

    // Update a user
    suspend fun update(name: String, user: User): Boolean = withContext(Dispatchers.IO) {
        collection.findOneAndReplace(Filters.eq("name", name), user.toDocument()) != null
    }

    // Delete all users
    suspend fun deleteAll(): Long = withContext(Dispatchers.IO) {
        collection.deleteMany(Filters.empty()).deletedCount
    }

    // Delete a user
    suspend fun delete(name: String): Boolean = withContext(Dispatchers.IO) {
        collection.findOneAndDelete(Filters.eq("name", name)) != null
    }
}