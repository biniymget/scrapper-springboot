package com.scrapper.scrapper.controller

import com.scrapper.scrapper.database.model.Note
import com.scrapper.scrapper.database.repository.NoteRepository
import org.bson.types.ObjectId
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant


@RestController
@RequestMapping("/api/notes")
class NoteController(
    private val noteRepository: NoteRepository
) {

    data class NoteRequest(
        val id: String?,
        val title: String,
        val content: String,
        val color: String,

        )

    data class NoteResponse(
        val id: String, val title: String, val content: String, val color: String
    )


    @PostMapping
    fun save(
        @RequestBody body: NoteRequest
    ): NoteResponse {

        val note = noteRepository.save(
            Note(id = body.id?.let { ObjectId(it) } ?: ObjectId.get(),
            title = body.title,
            content = body.content,
            color = body.color,
            createdAt = Instant.now(),
            ownerId = ObjectId()))

        return NoteResponse(
            id = note.id.toHexString(),
            title = note.title,
            content = note.content,
            color = note.color
        )
    }

    @GetMapping
    fun findByOwnerId(
        @RequestParam(required = true) ownerId: String
    ): List<NoteResponse> {

        return noteRepository.findByOwnerId(ObjectId(ownerId)).map {
            NoteResponse(
                id = it.id.toHexString(), title = it.title, content = it.content, color = it.color
            )
        }
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: String
    ) {
        noteRepository.deleteById(ObjectId(id))
    }
}