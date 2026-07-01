package com.calendarvoice.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record ConversationRequest(@NotBlank String message, List<@Valid TurnDto> history) {

    public record TurnDto(
            @NotBlank @Pattern(regexp = "USER|ASSISTANT") String speaker,
            @NotBlank String text) {
    }
}
