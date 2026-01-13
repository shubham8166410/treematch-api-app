package com.example.treematch.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "quiz")
data class QuizProperties(
    /**
     * Optional path to questions.json on disk.
     * If blank, we load from classpath:questions.json
     */
    var dataPath: String? = null
)
