package com.calendarvoice;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.conversation.AssistantReply;
import com.calendarvoice.domain.conversation.SchedulingAssistant;
import com.calendarvoice.domain.conversation.SpeechAudio;
import com.calendarvoice.domain.conversation.SpeechSynthesizer;
import com.calendarvoice.domain.conversation.SpeechTranscriber;
import com.calendarvoice.domain.conversation.Transcript;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

/**
 * Base des tests E2E : un test par controller, contexte Spring complet + MockMvc.
 */
@SpringBootTest(properties = {"calendarvoice.agenda=in-memory"})
@AutoConfigureMockMvc
@Import(AbstractE2eTest.StubAssistantConfiguration.class)
public abstract class AbstractE2eTest {

    /**
     * Doublure de l'assistant LLM : répète l'énoncé sans appeler l'API Mistral.
     */
    @TestConfiguration
    static class StubAssistantConfiguration {

        @Bean
        @Primary
        SchedulingAssistant stubSchedulingAssistant() {
            return (utterance, history) -> new AssistantReply(
                    "J'ai bien entendu : « %s »".formatted(utterance.text()), List.of());
        }

        /** Doublure de la transcription : renvoie un texte fixe sans appeler l'API Voxtral. */
        @Bean
        @Primary
        SpeechTranscriber stubSpeechTranscriber() {
            return clip -> new Transcript("Planifie une prise de sang mardi à 15h");
        }

        /** Doublure de la synthèse : renvoie un MP3 factice sans appeler l'API OpenAI. */
        @Bean
        @Primary
        SpeechSynthesizer stubSpeechSynthesizer() {
            return text -> new SpeechAudio(new byte[]{1, 2, 3}, "audio/mpeg");
        }
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    Agenda agenda;

    @BeforeEach
    void resetAgenda() {
        // le contexte Spring (et son agenda singleton) est partagé entre classes de test
        if (agenda instanceof InMemoryAgenda inMemoryAgenda) {
            inMemoryAgenda.clear();
        }
    }
}
