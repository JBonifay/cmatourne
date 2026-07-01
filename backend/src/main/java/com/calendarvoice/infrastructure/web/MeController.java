package com.calendarvoice.infrastructure.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * État de connexion pour le front. `loginAvailable` distingue le mode démo
 * (pas de Google configuré : l'app est ouverte) du mode réel (login requis).
 */
@RestController
public class MeController {

    private final boolean loginAvailable;

    public MeController(
            @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId) {
        this.loginAvailable = !googleClientId.isBlank();
    }

    @GetMapping("/api/me")
    public Map<String, Object> me(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return Map.of("authenticated", false, "loginAvailable", loginAvailable);
        }
        return Map.of(
                "authenticated", true,
                "loginAvailable", loginAvailable,
                "email", String.valueOf(user.getAttributes().getOrDefault("email", "")),
                "name", String.valueOf(user.getAttributes().getOrDefault("name", "")));
    }
}
