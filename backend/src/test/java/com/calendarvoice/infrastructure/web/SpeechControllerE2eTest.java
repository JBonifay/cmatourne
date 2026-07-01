package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SpeechControllerE2eTest extends AbstractE2eTest {

    @Test
    void should_returnMp3Audio_whenTextIsValid() throws Exception {
        mockMvc.perform(post("/api/speech")
                        .contentType(APPLICATION_JSON)
                        .content("{\"text\": \"Bonjour, c'est noté.\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "audio/mpeg"));
    }

    @Test
    void should_rejectRequest_whenTextIsBlank() throws Exception {
        mockMvc.perform(post("/api/speech")
                        .contentType(APPLICATION_JSON)
                        .content("{\"text\": \"  \"}"))
                .andExpect(status().isBadRequest());
    }
}
