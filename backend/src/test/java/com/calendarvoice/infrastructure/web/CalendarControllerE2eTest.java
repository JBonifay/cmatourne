package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import org.junit.jupiter.api.Test;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CalendarControllerE2eTest extends AbstractE2eTest {

    @Test
    void should_exposeSingleDemoCalendar_whenAgendaIsInMemory() throws Exception {
        mockMvc.perform(get("/api/calendars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("primary"))
                .andExpect(jsonPath("$[0].selected").value(true));
    }

    @Test
    void should_acceptSelection_whenAgendaIsInMemory() throws Exception {
        mockMvc.perform(put("/api/calendars/selected")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"id": "primary"}
                                """))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_rejectSelection_withoutCalendarId() throws Exception {
        mockMvc.perform(put("/api/calendars/selected")
                        .contentType(APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
