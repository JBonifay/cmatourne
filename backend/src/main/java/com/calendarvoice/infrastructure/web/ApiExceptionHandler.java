package com.calendarvoice.infrastructure.web;

import com.calendarvoice.domain.appointment.AppointmentNotFoundException;
import com.calendarvoice.domain.appointment.ScheduleConflict;
import com.calendarvoice.domain.appointment.ScheduleConflictException;
import com.calendarvoice.domain.conversation.SpeechSynthesisFailedException;
import com.calendarvoice.domain.conversation.TranscriptionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ScheduleConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> onConflict(ScheduleConflictException e) {
        List<Map<String, String>> conflicts = e.conflicts().stream()
                .map(this::describe)
                .toList();
        return Map.of("error", e.getMessage(), "conflicts", conflicts);
    }

    @ExceptionHandler(AppointmentNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> onNotFound(AppointmentNotFoundException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> onInvalidInput(IllegalArgumentException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(TranscriptionFailedException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, String> onTranscriptionFailed(TranscriptionFailedException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(SpeechSynthesisFailedException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, String> onSpeechSynthesisFailed(SpeechSynthesisFailedException e) {
        return Map.of("error", e.getMessage());
    }

    private Map<String, String> describe(ScheduleConflict conflict) {
        return Map.of(
                "id", conflict.appointmentId().value(),
                "title", conflict.title().value(),
                "start", conflict.slot().start().toString(),
                "end", conflict.slot().end().toString());
    }
}
