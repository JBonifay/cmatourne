package com.calendarvoice.infrastructure.web;

import com.calendarvoice.AbstractE2eTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TranscriptionControllerE2eTest extends AbstractE2eTest {

    @Test
    void should_transcribeAudio_whenClipIsValid() throws Exception {
        MockMultipartFile audio = new MockMultipartFile(
                "audio", "clip.webm", "audio/webm", "donnees-audio".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/transcription").file(audio))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Planifie une prise de sang mardi à 15h"));
    }

    @Test
    void should_rejectRequest_whenAudioIsEmpty() throws Exception {
        MockMultipartFile audio = new MockMultipartFile(
                "audio", "clip.webm", "audio/webm", new byte[0]);

        mockMvc.perform(multipart("/api/transcription").file(audio))
                .andExpect(status().isBadRequest());
    }
}
