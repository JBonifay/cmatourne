package com.calendarvoice.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record SpeechRequest(@NotBlank String text) {
}
