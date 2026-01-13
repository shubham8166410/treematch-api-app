package com.example.treematch.service

import com.example.treematch.domain.AnswerRequest
import com.example.treematch.domain.MatchResponse
import com.example.treematch.domain.QuestionResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.junit.jupiter.SpringExtension

@ExtendWith(SpringExtension::class)
@SpringBootTest
class QuizServiceTest @Autowired constructor(
    private val service: QuizService
) {

    @Test
    fun `begin returns first question`() {
        val resp = service.begin()
        assertEquals(1, resp.question.step_id)
        assertTrue(resp.question.question.isNotBlank())
        assertTrue(resp.question.answers.isNotEmpty())
    }

    @Test
    fun `answer returns next question for a non-terminal step`() {
        val begin = service.begin()
        val next = service.answer(AnswerRequest(begin.question.step_id, begin.question.answers[0]))
        assertTrue(next is QuestionResponse || next is MatchResponse)
    }

    @Test
    fun `answer can reach a match`() {
        val r1 = service.answer(AnswerRequest(1, "garden"))
        assertTrue(r1 is QuestionResponse)
        val r2 = service.answer(AnswerRequest(5, "no"))
        assertTrue(r2 is MatchResponse)
        val match = (r2 as MatchResponse).match
        assertEquals("Eucalyptus", match.name)
    }
}
