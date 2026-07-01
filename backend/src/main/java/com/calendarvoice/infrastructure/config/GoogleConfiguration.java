package com.calendarvoice.infrastructure.config;

import com.calendarvoice.domain.appointment.Agenda;
import com.calendarvoice.application.SchedulingLock;
import com.calendarvoice.infrastructure.google.GoogleCalendarAgenda;
import com.calendarvoice.infrastructure.google.GoogleCalendarClients;
import com.calendarvoice.infrastructure.google.GoogleCalendarDirectory;
import com.calendarvoice.infrastructure.google.SelectedCalendar;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;

import java.time.ZoneId;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class GoogleConfiguration {

    @Bean
    @ConditionalOnProperty("spring.security.oauth2.client.registration.google.client-id")
    OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository registrations,
            OAuth2AuthorizedClientRepository authorizedClients) {
        DefaultOAuth2AuthorizedClientManager manager =
                new DefaultOAuth2AuthorizedClientManager(registrations, authorizedClients);
        manager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder()
                .authorizationCode()
                .refreshToken()
                .build());
        return manager;
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "google")
    GoogleCalendarClients googleCalendarClients(OAuth2AuthorizedClientManager authorizedClientManager) {
        return new GoogleCalendarClients(authorizedClientManager);
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "google")
    SelectedCalendar selectedCalendar() {
        return new SelectedCalendar();
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "google")
    GoogleCalendarDirectory googleCalendarDirectory(GoogleCalendarClients clients, SelectedCalendar selected) {
        return new GoogleCalendarDirectory(clients, selected);
    }

    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "google")
    Agenda googleCalendarAgenda(GoogleCalendarClients clients, SelectedCalendar selected,
                                @Value("${calendarvoice.timezone}") String timezone) {
        return new GoogleCalendarAgenda(clients, selected, ZoneId.of(timezone));
    }

    /** Un verrou par utilisateur : les calendriers Google sont indépendants entre comptes. */
    @Bean
    @ConditionalOnProperty(name = "calendarvoice.agenda", havingValue = "google")
    SchedulingLock perUserSchedulingLock() {
        ConcurrentHashMap<String, Object> locks = new ConcurrentHashMap<>();
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String key = authentication == null ? "anonymous" : authentication.getName();
            return locks.computeIfAbsent(key, unused -> new Object());
        };
    }
}
