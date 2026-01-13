package com.example.treematch.service

import com.example.treematch.domain.AnswerRequest
import com.example.treematch.domain.MatchDto
import com.example.treematch.domain.MatchResponse
import com.example.treematch.domain.QuestionDto
import com.example.treematch.domain.QuestionResponse
import com.example.treematch.exception.BadRequestException
import com.example.treematch.repository.QuizRepository
import org.springframework.stereotype.Service

@Service
class QuizService(
    private val repo: QuizRepository
) {

    fun begin(): QuestionResponse {
        return toQuestionResponse(repo.getBeginStepId())
    }

    fun answer(req: AnswerRequest): Any {
        val step = repo.getStep(req.step_id)
        val qid = step.question_id ?: throw BadRequestException("Step ${req.step_id} is not a question step")

        val question = repo.getQuestion(qid)
        if (!question.validation.contains(req.answer)) {
            throw BadRequestException("Invalid answer '${req.answer}' for step ${req.step_id}")
        }

        val answersMap = step.answers ?: throw BadRequestException("Step ${req.step_id} has no answers map")
        val nextStepId = answersMap[req.answer]
            ?: throw BadRequestException("Answer '${req.answer}' is not mapped to a next step for step ${req.step_id}")

        val next = repo.getStep(nextStepId)
        return if (next.result_id != null) {
            val result = repo.getResult(next.result_id)
            MatchResponse(MatchDto(result.name, result.description))
        } else {
            toQuestionResponse(nextStepId)
        }
    }

    private fun toQuestionResponse(stepId: Int): QuestionResponse {
        val step = repo.getStep(stepId)
        val qid = step.question_id ?: throw BadRequestException("Step $stepId is not a question step")
        val question = repo.getQuestion(qid)
        return QuestionResponse(
            QuestionDto(
                step_id = step.id,
                question = question.question,
                answers = question.validation
            )
        )
    }
}
