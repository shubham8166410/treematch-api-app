package com.example.treematch.controller

import com.example.treematch.domain.AnswerRequest
import com.example.treematch.service.QuizService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class QuizController(
    private val service: QuizService
) {

    @GetMapping("/begin", produces = [MediaType.APPLICATION_JSON_VALUE])
    fun begin() = service.begin()

    @PostMapping("/answer", consumes = [MediaType.APPLICATION_JSON_VALUE], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun answer(@Valid @RequestBody req: AnswerRequest): Any = service.answer(req)
}
