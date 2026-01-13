package com.example.treematch.domain

data class QuizData(
    val questions: List<QuestionDef>,
    val steps: List<StepDef>,
    val results: List<ResultDef>
)

data class QuestionDef(
    val id: Int,
    val question: String,
    val validation: List<String>
)

data class ResultDef(
    val id: Int,
    val name: String,
    val description: String
)

data class StepDef(
    val id: Int,
    val question_id: Int? = null,
    val answers: Map<String, Int>? = null,
    val result_id: Int? = null
)

data class QuestionResponse(val question: QuestionDto)

data class QuestionDto(
    val step_id: Int,
    val question: String,
    val answers: List<String>
)

data class MatchResponse(val match: MatchDto)

data class MatchDto(
    val name: String,
    val description: String
)

data class AnswerRequest(
    val step_id: Int,
    @field:jakarta.validation.constraints.NotBlank(message = "answer must not be blank")
    val answer: String
)
