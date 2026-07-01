package com.calendarvoice.infrastructure.google;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * Calendrier Google ciblé par l'utilisateur courant, porté par sa session HTTP :
 * aucune persistance, retombe sur « primary » après un redémarrage
 * (le navigateur ré-applique alors son choix mémorisé en localStorage).
 */
public class SelectedCalendar {

    static final String SESSION_ATTRIBUTE = "calendarvoice.selected-calendar";
    static final String DEFAULT_CALENDAR = "primary";

    public String id() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return DEFAULT_CALENDAR;
        }
        Object selected = attributes.getAttribute(SESSION_ATTRIBUTE, RequestAttributes.SCOPE_SESSION);
        return selected == null ? DEFAULT_CALENDAR : selected.toString();
    }

    public void select(String calendarId) {
        RequestContextHolder.currentRequestAttributes()
                .setAttribute(SESSION_ATTRIBUTE, calendarId, RequestAttributes.SCOPE_SESSION);
    }
}
