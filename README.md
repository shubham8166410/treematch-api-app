# Tree Match Quiz API

A Spring Boot + Kotlin service that drives a decision-tree style quiz: users answer a sequence of questions and receive a tree recommendation as the result. 
The goal of this implementation is to stay simple, readable, and production-friendly.

---

## Contents
- [Tech Stack](#tech-stack)
- [How It Works](#how-it-works)
- [Startup Validation](#startup-validation)
- [API Reference](#api-reference)
- [Local Development](#local-development)
- [Testing](#testing)
- [Production Hardening Ideas](#production-hardening-ideas)
- [Use of AI Assistance](#use-of-ai-assistance)

---

## Tech Stack
- Kotlin 1.9
- Spring Boot 3
- Maven
- JUnit 5 & MockMvc

---

## How It Works
1. Quiz data is defined in `src/main/resources/questions.json`.
2. On startup, the JSON is loaded into memory via `InMemoryQuizRepository`.
3. Each quiz **step** references a question or a final result.
4. `QuizService` exposes two operations:
   - `begin()` → returns the first question.
   - `answer(step_id, answer)` → validates the answer and either returns the next question or the final match.

```jsonc
// Example question step
{
  "id": 1,
  "question_id": 1,
  "answers": {
    "courtyard": 2,
    "garden": 5,
    "farm": 8
  }
}
```

---

## Startup Validation
The application aborts startup if quiz data is inconsistent. Checks include:
- Duplicate IDs for questions, steps, or results.
- Questions without text or without allowed answers.
- Steps that reference missing questions/results or point to non-existent next steps.
- Steps that simultaneously reference both a question and a result.
- Begin step (`id = 1`) must exist and reference a valid question.

---

## API Reference
### 1. Start Quiz
`GET /api/begin`

**Response**
```json
{
  "question": {
    "step_id": 1,
    "question": "Where will the tree be planted?",
    "answers": ["garden", "balcony"]
  }
}
```

### 2. Answer Question
`POST /api/answer`

**Request Body**
```json
{
  "step_id": 1,
  "answer": "garden"
}
```

**Responses**
- `200 OK` with `question` when another question follows.
- `200 OK` with `match` when the quiz ends.
- `400 Bad Request` if the step or answer is invalid.

---

## Local Development
```bash
mvn clean package
mvn spring-boot:run
```
Server boots on `http://localhost:8080`.

---

## Testing
```bash
mvn test
```
Covers happy paths, invalid inputs, controller wiring, and config validation.

---

## Production Hardening Ideas
- **Configuration Storage**: Store quiz definitions in a DB or versioned file store so updates do not require redeploys.
- **Versioning**: Support multiple quiz versions so in-progress sessions finish safely.
- **Observability**: Emit structured logs and basic metrics for answer distribution and completion rates.
- **Validation Pipeline**: Run the same JSON validation in CI/CD to block bad data before deployment.
- **API Contract**: Formalize error payloads and version endpoints for backward compatibility.

---

## Use of AI Assistance
AI tooling was used sparingly to draft some tests and tighten wording. Core logic, structure, and verification remain manual engineering work; AI acted only as a productivity aid.
