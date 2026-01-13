package com.example.treematch.repository

import com.example.treematch.domain.QuestionDef
import com.example.treematch.domain.ResultDef
import com.example.treematch.domain.StepDef

interface QuizRepository {
    fun getStep(stepId: Int): StepDef
    fun getQuestion(questionId: Int): QuestionDef
    fun getResult(resultId: Int): ResultDef
    fun getBeginStepId(): Int
}
