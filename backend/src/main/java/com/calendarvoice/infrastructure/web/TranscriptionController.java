package com.calendarvoice.infrastructure.web;

import com.calendarvoice.application.TranscribeSpeech;
import com.calendarvoice.domain.conversation.AudioClip;
import com.calendarvoice.domain.conversation.Transcript;
import com.calendarvoice.infrastructure.web.dto.TranscriptionResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Reçoit l'audio enregistré par le navigateur (MediaRecorder) et renvoie sa
 * transcription. Le texte rejoint ensuite le flux /api/conversation côté front.
 */
@RestController
@RequestMapping("/api/transcription")
public class TranscriptionController {

    private static final String DEFAULT_MEDIA_TYPE = "audio/webm";

    private final TranscribeSpeech transcribeSpeech;

    public TranscriptionController(TranscribeSpeech transcribeSpeech) {
        this.transcribeSpeech = transcribeSpeech;
    }

    @PostMapping
    public TranscriptionResponse transcribe(@RequestParam("audio") MultipartFile audio) {
        if (audio.isEmpty()) {
            throw new IllegalArgumentException("L'extrait audio est vide.");
        }
        Transcript transcript = transcribeSpeech.execute(new AudioClip(bytes(audio), mediaType(audio)));
        return TranscriptionResponse.from(transcript);
    }

    private static byte[] bytes(MultipartFile audio) {
        try {
            return audio.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String mediaType(MultipartFile audio) {
        String contentType = audio.getContentType();
        return contentType == null || contentType.isBlank() ? DEFAULT_MEDIA_TYPE : contentType;
    }
}
