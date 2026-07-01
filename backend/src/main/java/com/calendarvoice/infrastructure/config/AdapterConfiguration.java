package com.calendarvoice.infrastructure.config;

import com.calendarvoice.application.CancelAppointment;
import com.calendarvoice.application.DetectConflicts;
import com.calendarvoice.application.ListUpcomingAppointments;
import com.calendarvoice.application.RescheduleAppointment;
import com.calendarvoice.application.ScheduleAppointment;
import com.calendarvoice.application.SchedulingLock;
import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.domain.conversation.SchedulingAssistant;
import com.calendarvoice.domain.conversation.SpeechSynthesizer;
import com.calendarvoice.domain.conversation.SpeechTranscriber;
import com.calendarvoice.infrastructure.assistant.AgendaTools;
import com.calendarvoice.infrastructure.assistant.ElevenLabsSpeechSynthesizer;
import com.calendarvoice.infrastructure.assistant.MistralVoxtralTranscriber;
import com.calendarvoice.infrastructure.assistant.OpenAiSpeechSynthesizer;
import com.calendarvoice.infrastructure.assistant.SpringAiAssistant;
import com.calendarvoice.infrastructure.persistence.InMemoryAgenda;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;

/**
 * Sélection des adapters par configuration :
 *   calendarvoice.agenda = in-memory | google     (google : Phase 3)
 */
@Configuration
public class AdapterConfiguration {

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "in-memory", matchIfMissing = true)
    Agenda inMemoryAgenda() {
        return new InMemoryAgenda();
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "in-memory", matchIfMissing = true)
    SchedulingLock sharedSchedulingLock() {
        Object lock = new Object();
        return () -> lock;
    }

    @Bean
    SchedulingAssistant springAiAssistant(ChatModel chatModel,
                                          ScheduleAppointment scheduleAppointment,
                                          RescheduleAppointment rescheduleAppointment,
                                          CancelAppointment cancelAppointment,
                                          ListUpcomingAppointments listUpcomingAppointments,
                                          DetectConflicts detectConflicts,
                                          @Value("${calendarvoice.timezone}") String timezone) {
        return new SpringAiAssistant(
                ChatClient.builder(chatModel).build(),
                () -> new AgendaTools(scheduleAppointment, rescheduleAppointment, cancelAppointment,
                        listUpcomingAppointments, detectConflicts),
                ZoneId.of(timezone));
    }

    @Bean
    SpeechTranscriber mistralVoxtralTranscriber(
            @Value("${spring.ai.mistralai.api-key}") String apiKey,
            @Value("${calendarvoice.transcription.model}") String model,
            @Value("${calendarvoice.transcription.base-url}") String baseUrl) {
        return new MistralVoxtralTranscriber(apiKey, model, baseUrl);
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.tts.provider", havingValue = "openai", matchIfMissing = true)
    SpeechSynthesizer openAiSpeechSynthesizer(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${calendarvoice.tts.openai.model}") String model,
            @Value("${calendarvoice.tts.openai.voice}") String voice) {
        return new OpenAiSpeechSynthesizer(apiKey, model, voice);
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.tts.provider", havingValue = "elevenlabs")
    SpeechSynthesizer elevenLabsSpeechSynthesizer(
            @Value("${calendarvoice.tts.elevenlabs.api-key}") String apiKey,
            @Value("${calendarvoice.tts.elevenlabs.voice-id}") String voiceId,
            @Value("${calendarvoice.tts.elevenlabs.model}") String model) {
        return new ElevenLabsSpeechSynthesizer(apiKey, voiceId, model);
    }
}
