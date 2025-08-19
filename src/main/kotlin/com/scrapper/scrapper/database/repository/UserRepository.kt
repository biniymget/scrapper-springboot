package com.scrapper.scrapper.database.repository

import com.scrapper.scrapper.database.model.User
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Component

@Component
interface UserRepository : MongoRepository<User, ObjectId> {

    fun findByEmail(email : String) : User?

}