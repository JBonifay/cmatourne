package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BillingControllerE2eTest extends AbstractE2eTest {

    @Test
    void should_reportBillingDisabled_whenStripeIsNotConfigured() throws Exception {
        mockMvc.perform(get("/api/billing/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void should_rejectCheckout_whenStripeIsNotConfigured() throws Exception {
        mockMvc.perform(post("/api/billing/checkout-session"))
                .andExpect(status().isNotFound());
    }
}
