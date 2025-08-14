package com.scrapper.scrapper.database.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("Users")

data class User (
    @Id val id : ObjectId = ObjectId.get(),
    val email : String,
    val hashedPassword : String,
)