package com.example.treematch.repository

import com.example.treematch.config.QuizProperties
import com.example.treematch.domain.QuizData
import com.example.treematch.domain.QuestionDef
import com.example.treematch.domain.ResultDef
import com.example.treematch.domain.StepDef
import com.example.treematch.exception.QuizDataException
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import java.io.File

@Component
class InMemoryQuizRepository(
    private val objectMapper: ObjectMapper,
    private val props: QuizProperties
) : QuizRepository {

    private val questionsById: Map<Int, QuestionDef>
    private val resultsById: Map<Int, ResultDef>
    private val stepsById: Map<Int, StepDef>

    private val beginStepId: Int

    init {
        val data = loadQuizData()
        validateQuizData(data)

        questionsById = data.questions.associateBy { it.id }
        resultsById = data.results.associateBy { it.id }
        stepsById = data.steps.associateBy { it.id }

        beginStepId = 1
    }

    private fun loadQuizData(): QuizData {
        val path = props.dataPath?.trim()
        return if (!path.isNullOrBlank()) {
            val file = File(path)
            if (!file.exists() || !file.isFile) {
                throw QuizDataException("quiz.dataPath does not exist or is not a file: $path")
            }
            objectMapper.readValue(file, QuizData::class.java)
        } else {
            val resource = ClassPathResource("questions.json")
            if (!resource.exists()) {
                throw QuizDataException("questions.json not found on classpath")
            }
            resource.inputStream.use { objectMapper.readValue(it, QuizData::class.java) }
        }
    }

    private fun validateQuizData(data: QuizData) {
        if (data.questions.isEmpty()) throw QuizDataException("No questions found")
        if (data.steps.isEmpty()) throw QuizDataException("No steps found")
        if (data.results.isEmpty()) throw QuizDataException("No results found")

        requireUnique(data.questions.map { it.id }, "question")
        requireUnique(data.steps.map { it.id }, "step")
        requireUnique(data.results.map { it.id }, "result")

        val questionIds = data.questions.map { it.id }.toSet()
        val stepIds = data.steps.map { it.id }.toSet()
        val resultIds = data.results.map { it.id }.toSet()

        data.questions.forEach { q ->
            if (q.question.isBlank()) throw QuizDataException("Question ${q.id} has blank question text")
            if (q.validation.isEmpty()) throw QuizDataException("Question ${q.id} has empty validation list")
            if (q.validation.any { it.isBlank() }) throw QuizDataException("Question ${q.id} has blank validation value")
        }

        data.steps.forEach { s ->
            val isQuestionStep = s.question_id != null
            val isResultStep = s.result_id != null
            if (isQuestionStep == isResultStep) {
                throw QuizDataException("Step ${s.id} must have exactly one of question_id or result_id")
            }

            if (isQuestionStep) {
                val qid = s.question_id!!
                if (!questionIds.contains(qid)) throw QuizDataException("Step ${s.id} references missing question_id $qid")
                val answers = s.answers ?: throw QuizDataException("Step ${s.id} has question_id but no answers map")
                if (answers.isEmpty()) throw QuizDataException("Step ${s.id} answers map is empty")

                val question = data.questions.first { it.id == qid }
                answers.keys.forEach { ans ->
                    if (!question.validation.contains(ans)) {
                        throw QuizDataException("Step ${s.id} answer '$ans' not in validation list for question $qid")
                    }
                }
                answers.values.forEach { nextId ->
                    if (!stepIds.contains(nextId)) throw QuizDataException("Step ${s.id} points to missing next step $nextId")
                }
            }

            if (isResultStep) {
                val rid = s.result_id!!
                if (!resultIds.contains(rid)) throw QuizDataException("Step ${s.id} references missing result_id $rid")
                if (s.answers != null || s.question_id != null) {
                    // already covered by XOR check, but keep explicit
                    throw QuizDataException("Step ${s.id} is a result step and must not have question_id/answers")
                }
            }
        }

        val begin = data.steps.firstOrNull { it.id == 1 } ?: throw QuizDataException("Missing begin step id=1")
        if (begin.question_id == null) throw QuizDataException("Begin step id=1 must be a question step")
    }

    private fun requireUnique(ids: List<Int>, label: String) {
        val duplicates = ids.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
        if (duplicates.isNotEmpty()) {
            throw QuizDataException("Duplicate $label ids: ${duplicates.joinToString(",")}")
        }
    }

    override fun getStep(stepId: Int): StepDef {
        return stepsById[stepId] ?: throw QuizDataException("Unknown step_id $stepId")
    }

    override fun getQuestion(questionId: Int): QuestionDef {
        return questionsById[questionId] ?: throw QuizDataException("Unknown question_id $questionId")
    }

    override fun getResult(resultId: Int): ResultDef {
        return resultsById[resultId] ?: throw QuizDataException("Unknown result_id $resultId")
    }

    override fun getBeginStepId(): Int = beginStepId
}
