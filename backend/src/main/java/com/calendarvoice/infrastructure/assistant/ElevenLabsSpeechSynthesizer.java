package com.calendarvoice.infrastructure.assistant;

import com.calendarvoice.domain.conversation.SpeechAudio;
import com.calendarvoice.domain.conversation.SpeechSynthesisFailedException;
import com.calendarvoice.domain.conversation.SpeechSynthesizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * Adapter de synthèse vocale via l'API ElevenLabs (voix premium, multilingue).
 * Appelle POST /v1/text-to-speech/{voiceId} et renvoie le MP3.
 */
public class ElevenLabsSpeechSynthesizer implements SpeechSynthesizer {

    private static final Logger log = LoggerFactory.getLogger(ElevenLabsSpeechSynthesizer.class);

    private static final String BASE_URL = "https://api.elevenlabs.io";
    private static final String OUTPUT_FORMAT = "mp3_44100_128";
    private static final String MP3 = "audio/mpeg";

    private final RestClient restClient;
    private final String voiceId;
    private final String model;

    public ElevenLabsSpeechSynthesizer(String apiKey, String voiceId, String model) {
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("xi-api-key", apiKey)
                .build();
        this.voiceId = voiceId;
        this.model = model;
    }

    @Override
    public SpeechAudio synthesize(String text) {
        try {
            byte[] audio = restClient.post()
                    .uri(uri -> uri.path("/v1/text-to-speech/{voiceId}")
                            .queryParam("output_format", OUTPUT_FORMAT)
                            .build(voiceId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("text", text, "model_id", model))
                    .retrieve()
                    .body(byte[].class);
            if (audio == null || audio.length == 0) {
                throw new SpeechSynthesisFailedException("Le service de synthèse a renvoyé un audio vide.", null);
            }
            return new SpeechAudio(audio, MP3);
        } catch (RestClientException e) {
            log.warn("La synthèse vocale ElevenLabs a échoué", e);
            throw new SpeechSynthesisFailedException(
                    "Le service de synthèse vocale est indisponible pour le moment.", e);
        }
    }
}
