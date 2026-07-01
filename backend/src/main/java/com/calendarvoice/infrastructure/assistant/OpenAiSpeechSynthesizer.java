package com.calendarvoice.infrastructure.assistant;

import com.calendarvoice.domain.conversation.SpeechAudio;
import com.calendarvoice.domain.conversation.SpeechSynthesisFailedException;
import com.calendarvoice.domain.conversation.SpeechSynthesizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * Adapter de synthèse vocale via l'API OpenAI (voix française native).
 * Appelle POST /v1/audio/speech et renvoie le MP3 ; le navigateur le lit via
 * un élément {@code <audio>}, ce qui donne la même voix sur tous les navigateurs
 * (là où la Web Speech API tombait sur des voix robotiques type espeak).
 */
public class OpenAiSpeechSynthesizer implements SpeechSynthesizer {

    private static final Logger log = LoggerFactory.getLogger(OpenAiSpeechSynthesizer.class);

    private static final String BASE_URL = "https://api.openai.com";
    private static final String MP3 = "audio/mpeg";

    private final RestClient restClient;
    private final String model;
    private final String voice;

    public OpenAiSpeechSynthesizer(String apiKey, String model, String voice) {
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.model = model;
        this.voice = voice;
    }

    @Override
    public SpeechAudio synthesize(String text) {
        try {
            byte[] audio = restClient.post()
                    .uri("/v1/audio/speech")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "model", model,
                            "input", text,
                            "voice", voice,
                            "response_format", "mp3"))
                    .retrieve()
                    .body(byte[].class);
            if (audio == null || audio.length == 0) {
                throw new SpeechSynthesisFailedException("Le service de synthèse a renvoyé un audio vide.", null);
            }
            return new SpeechAudio(audio, MP3);
        } catch (RestClientException e) {
            log.warn("La synthèse vocale OpenAI a échoué", e);
            throw new SpeechSynthesisFailedException(
                    "Le service de synthèse vocale est indisponible pour le moment.", e);
        }
    }
}
