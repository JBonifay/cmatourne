package com.calendarvoice.infrastructure.google;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

/**
 * Construit un client Google Calendar authentifié avec le token OAuth
 * de l'utilisateur courant (rafraîchi automatiquement si nécessaire).
 */
public class GoogleCalendarClients {

    private final OAuth2AuthorizedClientManager authorizedClients;

    public GoogleCalendarClients(OAuth2AuthorizedClientManager authorizedClients) {
        this.authorizedClients = authorizedClients;
    }

    public Calendar forCurrentUser() {
        Authentication principal = SecurityContextHolder.getContext().getAuthentication();
        OAuth2AuthorizedClient client = authorizedClients.authorize(
                OAuth2AuthorizeRequest.withClientRegistrationId("google").principal(principal).build());
        if (client == null) {
            throw new CalendarAccessException("Aucun accès Google Calendar autorisé pour l'utilisateur courant", null);
        }
        String token = client.getAccessToken().getTokenValue();
        return new Calendar.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                request -> request.getHeaders().setAuthorization("Bearer " + token))
                .setApplicationName("cmatourne")
                .build();
    }
}
