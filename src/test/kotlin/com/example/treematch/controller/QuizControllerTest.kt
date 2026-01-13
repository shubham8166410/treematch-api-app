package com.example.treematch.controller

import org.hamcrest.Matchers.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class QuizControllerTest {

    @Autowired
    lateinit var mvc: MockMvc

    @Test
    fun `GET begin returns question structure`() {
        mvc.perform(get("/api/begin"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.question.step_id", `is`(1)))
            .andExpect(jsonPath("$.question.question", not(isEmptyOrNullString())))
            .andExpect(jsonPath("$.question.answers", isA<List<*>>(List::class.java)))
    }

    @Test
    fun `POST answer returns match for a terminal path`() {
        // step 1: garden -> step 5
        mvc.perform(
            post("/api/answer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"step_id\":1,\"answer\":\"garden\"}")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.question.step_id", `is`(5)))

        // step 5: no -> step 23 => match eucalyptus
        mvc.perform(
            post("/api/answer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"step_id\":5,\"answer\":\"no\"}")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.match.name", `is`("Eucalyptus")))
            .andExpect(jsonPath("$.match.description", not(isEmptyOrNullString())))
    }

    @Test
    fun `POST answer validates bad answer`() {
        mvc.perform(
            post("/api/answer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"step_id\":1,\"answer\":\"INVALID\"}")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error", not(isEmptyOrNullString())))
    }
}
