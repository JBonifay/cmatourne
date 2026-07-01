package com.calendarvoice.infrastructure.web.dto;

import com.calendarvoice.domain.conversation.Transcript;

public record TranscriptionResponse(String text) {

    public static TranscriptionResponse from(Transcript transcript) {
        return new TranscriptionResponse(transcript.text());
    }
}
