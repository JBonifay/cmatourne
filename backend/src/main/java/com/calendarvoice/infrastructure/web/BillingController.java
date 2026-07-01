package com.calendarvoice.infrastructure.web;

import com.calendarvoice.infrastructure.billing.StripeBillingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final ObjectProvider<StripeBillingService> billing;

    public BillingController(ObjectProvider<StripeBillingService> billing) {
        this.billing = billing;
    }

    @GetMapping("/status")
    public Map<String, Object> status(@AuthenticationPrincipal OAuth2User user) {
        StripeBillingService stripe = billing.getIfAvailable();
        if (stripe == null) {
            return Map.of("enabled", false, "active", true);
        }
        String email = requireEmail(user);
        return Map.of("enabled", true, "active", stripe.hasActiveSubscription(email));
    }

    @PostMapping("/checkout-session")
    public Map<String, String> checkoutSession(@AuthenticationPrincipal OAuth2User user,
                                               HttpServletRequest request) {
        StripeBillingService stripe = billing.getIfAvailable();
        if (stripe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La facturation n'est pas activée");
        }
        String baseUrl = UriComponentsBuilder.fromUriString(request.getRequestURL().toString())
                .replacePath(null).replaceQuery(null).build().toUriString();
        return Map.of("url", stripe.createCheckoutSessionUrl(requireEmail(user), baseUrl));
    }

    private static String requireEmail(OAuth2User user) {
        Object email = user == null ? null : user.getAttributes().get("email");
        if (email == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Connexion Google requise");
        }
        return email.toString();
    }
}
