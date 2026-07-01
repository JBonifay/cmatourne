package com.calendarvoice.infrastructure.web;

import com.calendarvoice.application.SynthesizeSpeech;
import com.calendarvoice.domain.conversation.SpeechAudio;
import com.calendarvoice.infrastructure.web.dto.SpeechRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reçoit le texte d'une réponse et renvoie sa lecture audio (MP3),
 * jouée par le navigateur. Remplace la synthèse vocale navigateur, de qualité
 * inégale selon l'OS.
 */
@RestController
@RequestMapping("/api/speech")
public class SpeechController {

    private final SynthesizeSpeech synthesizeSpeech;

    public SpeechController(SynthesizeSpeech synthesizeSpeech) {
        this.synthesizeSpeech = synthesizeSpeech;
    }

    @PostMapping
    public ResponseEntity<byte[]> speak(@Valid @RequestBody SpeechRequest request) {
        SpeechAudio audio = synthesizeSpeech.execute(request.text());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(audio.mediaType()))
                .body(audio.data());
    }
}
