package com.calendarvoice.infrastructure.assistant;

import com.calendarvoice.domain.conversation.AudioClip;
import com.calendarvoice.domain.conversation.SpeechTranscriber;
import com.calendarvoice.domain.conversation.Transcript;
import com.calendarvoice.domain.conversation.TranscriptionFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/**
 * Adapter de transcription via l'API Mistral Voxtral (hébergée en UE).
 * Appelle POST /v1/audio/transcriptions en multipart ; la transcription
 * côté serveur permet la commande vocale sur tous les navigateurs, là où
 * la Web Speech API n'est disponible que sur Chrome et Edge.
 */
public class MistralVoxtralTranscriber implements SpeechTranscriber {

    private static final Logger log = LoggerFactory.getLogger(MistralVoxtralTranscriber.class);

    private static final Map<String, String> EXTENSIONS = Map.of(
            "audio/webm", "webm",
            "audio/ogg", "ogg",
            "audio/mp4", "mp4",
            "audio/mpeg", "mp3",
            "audio/wav", "wav",
            "audio/x-wav", "wav");

    private final RestClient restClient;
    private final String model;

    public MistralVoxtralTranscriber(String apiKey, String model, String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.model = model;
    }

    @Override
    public Transcript transcribe(AudioClip clip) {
        MultipartBodyBuilder body = new MultipartBodyBuilder();
        body.part("model", model);
        body.part("language", "fr");
        body.part("file", fileResource(clip))
                .contentType(baseType(clip.mediaType()));

        try {
            TranscriptionResponse response = restClient.post()
                    .uri("/v1/audio/transcriptions")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body.build())
                    .retrieve()
                    .body(TranscriptionResponse.class);
            return new Transcript(response == null ? null : response.text());
        } catch (RestClientException e) {
            log.warn("La transcription Voxtral a échoué", e);
            throw new TranscriptionFailedException(
                    "Le service de transcription est indisponible pour le moment.", e);
        }
    }

    /** ByteArrayResource nommé : un nom de fichier est requis pour la partie multipart « file ». */
    private static ByteArrayResource fileResource(AudioClip clip) {
        String filename = "audio." + EXTENSIONS.getOrDefault(baseType(clip.mediaType()).toString(), "webm");
        return new ByteArrayResource(clip.data()) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
    }

    /** Retire d'éventuels paramètres (« audio/webm;codecs=opus » → « audio/webm »). */
    private static MediaType baseType(String mediaType) {
        MediaType parsed = MediaType.parseMediaType(mediaType);
        return new MediaType(parsed.getType(), parsed.getSubtype());
    }

    private record TranscriptionResponse(String text) {
    }
}
