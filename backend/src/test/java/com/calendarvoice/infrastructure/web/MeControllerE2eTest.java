package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MeControllerE2eTest extends AbstractE2eTest {

    @Test
    void should_reportAnonymous_whenGoogleLoginIsNotConfigured() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.loginAvailable").value(false));
    }
}
