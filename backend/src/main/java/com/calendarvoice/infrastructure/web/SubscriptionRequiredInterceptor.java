package com.calendarvoice.infrastructure.web;

import com.calendarvoice.infrastructure.billing.StripeBillingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * Sans abonnement actif, l'assistant (la partie coûteuse) répond 402 ;
 * le front affiche alors le paywall.
 */
public class SubscriptionRequiredInterceptor implements HandlerInterceptor {

    private final StripeBillingService billing;

    public SubscriptionRequiredInterceptor(StripeBillingService billing) {
        this.billing = billing;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = email(authentication);
        if (email != null && billing.hasActiveSubscription(email)) {
            return true;
        }
        response.setStatus(402);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"Abonnement requis\"}");
        return false;
    }

    private static String email(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User user)) {
            return null;
        }
        Object email = user.getAttributes().get("email");
        return email == null ? null : email.toString();
    }
}
