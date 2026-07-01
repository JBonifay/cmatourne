package com.calendarvoice.infrastructure.google;

public class CalendarAccessException extends RuntimeException {

    public CalendarAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
