package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ConversationControllerE2eTest extends AbstractE2eTest {

    @Test
    void should_replyToUtterance_whenMessageIsValid() throws Exception {
        mockMvc.perform(post("/api/conversation")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Planifie une prise de sang mardi à 15h pour Madame Colette",
                                  "history": [
                                    {"speaker": "USER", "text": "Bonjour"},
                                    {"speaker": "ASSISTANT", "text": "Bonjour, que puis-je faire ?"}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value(org.hamcrest.Matchers.containsString("Madame Colette")))
                .andExpect(jsonPath("$.actions").isEmpty());
    }

    @Test
    void should_rejectRequest_whenMessageIsBlank() throws Exception {
        mockMvc.perform(post("/api/conversation")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"message": "  ", "history": []}
                                """))
                .andExpect(status().isBadRequest());
    }
}
