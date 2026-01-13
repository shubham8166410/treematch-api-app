package com.example.treematch.exception

open class ApiException(message: String) : RuntimeException(message)

class QuizDataException(message: String) : ApiException(message)

class BadRequestException(message: String) : ApiException(message)
