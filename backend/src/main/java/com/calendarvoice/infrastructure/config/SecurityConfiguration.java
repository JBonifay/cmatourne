package com.calendarvoice.infrastructure.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

@Configuration
public class SecurityConfiguration {

    private static final String GOOGLE_CLIENT_ID_PROPERTY =
            "spring.security.oauth2.client.registration.google.client-id";

    /** Avec des credentials Google : login OAuth2 obligatoire pour l'API. */
    @Bean
    @ConditionalOnProperty(GOOGLE_CLIENT_ID_PROPERTY)
    SecurityFilterChain googleSecuredChain(HttpSecurity http) throws Exception {
        http
                // session cookie + SPA : cookie XSRF-TOKEN lisible par Angular,
                // qui le renvoie en header X-XSRF-TOKEN sur les requêtes mutantes
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/me").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                // pas de redirection HTML pour l'API : 401 que le front sait interpréter
                .exceptionHandling(exceptions -> exceptions.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
                .oauth2Login(login -> login.defaultSuccessUrl("/app", true))
                .logout(logout -> logout.logoutUrl("/api/logout").logoutSuccessUrl("/"));
        return http.build();
    }

    /** Sans credentials Google (dev, démo in-memory) : tout est ouvert, pas de session authentifiée à protéger. */
    @Bean
    @ConditionalOnProperty(name = GOOGLE_CLIENT_ID_PROPERTY, havingValue = "never-matches", matchIfMissing = true)
    SecurityFilterChain openChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
        return http.build();
    }

    /**
     * Pattern officiel Spring Security pour les SPA : protection BREACH sur le token
     * rendu, résolution brute du header, et chargement forcé pour que le cookie soit émis.
     */
    private static final class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

        private final CsrfTokenRequestHandler plain = new CsrfTokenRequestAttributeHandler();
        private final CsrfTokenRequestHandler xor = new XorCsrfTokenRequestAttributeHandler();

        @Override
        public void handle(HttpServletRequest request, HttpServletResponse response,
                           Supplier<CsrfToken> csrfToken) {
            xor.handle(request, response, csrfToken);
            csrfToken.get();
        }

        @Override
        public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
            String headerValue = request.getHeader(csrfToken.getHeaderName());
            return (StringUtils.hasText(headerValue) ? plain : xor)
                    .resolveCsrfTokenValue(request, csrfToken);
        }
    }
}
