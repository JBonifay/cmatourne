package com.calendarvoice.infrastructure.billing;

import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.param.CustomerListParams;
import com.stripe.param.SubscriptionListParams;
import com.stripe.param.checkout.SessionCreateParams;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stripe est la seule source de vérité de l'abonnement (aucune base locale) :
 * le statut est relu depuis l'API et mis en cache brièvement.
 */
public class StripeBillingService {

    private static final long STATUS_CACHE_MILLIS = 60_000;

    private record CachedStatus(boolean active, long expiresAtMillis) {
    }

    private final StripeClient stripe;
    private final String priceId;
    private final long trialDays;
    private final Map<String, CachedStatus> statusByEmail = new ConcurrentHashMap<>();

    public StripeBillingService(String apiKey, String priceId, long trialDays) {
        this.stripe = new StripeClient(apiKey);
        this.priceId = priceId;
        this.trialDays = trialDays;
    }

    public boolean hasActiveSubscription(String email) {
        CachedStatus cached = statusByEmail.get(email);
        long now = System.currentTimeMillis();
        if (cached != null && now < cached.expiresAtMillis()) {
            return cached.active();
        }
        boolean active = fetchActiveSubscription(email);
        statusByEmail.put(email, new CachedStatus(active, now + STATUS_CACHE_MILLIS));
        return active;
    }

    public String createCheckoutSessionUrl(String email, String baseUrl) {
        try {
            SessionCreateParams.Builder params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                    .setCustomerEmail(email)
                    .addLineItem(SessionCreateParams.LineItem.builder()
                            .setPrice(priceId)
                            .setQuantity(1L)
                            .build())
                    .setSuccessUrl(baseUrl + "/app?subscribed=1")
                    .setCancelUrl(baseUrl + "/");
            if (trialDays > 0) {
                params.setSubscriptionData(SessionCreateParams.SubscriptionData.builder()
                        .setTrialPeriodDays(trialDays)
                        .build());
            }
            // l'abonnement vient peut-être de changer : on oublie le cache de cet utilisateur
            statusByEmail.remove(email);
            return stripe.checkout().sessions().create(params.build()).getUrl();
        } catch (StripeException e) {
            throw new BillingException("Échec de création de la session de paiement Stripe", e);
        }
    }

    private boolean fetchActiveSubscription(String email) {
        try {
            // liste filtrée par email et non Customer.search : le search est éventuellement
            // cohérent et ne voit pas un customer créé à l'instant (paywall juste après paiement)
            var customers = stripe.customers().list(CustomerListParams.builder()
                    .setEmail(email)
                    .setLimit(10L)
                    .build());
            for (Customer customer : customers.getData()) {
                // un abonnement en période d'essai (trialing) donne aussi accès
                var subscriptions = stripe.subscriptions().list(SubscriptionListParams.builder()
                        .setCustomer(customer.getId())
                        .setStatus(SubscriptionListParams.Status.ALL)
                        .setLimit(10L)
                        .build());
                boolean usable = subscriptions.getData().stream()
                        .anyMatch(s -> "active".equals(s.getStatus()) || "trialing".equals(s.getStatus()));
                if (usable) {
                    return true;
                }
            }
            return false;
        } catch (StripeException e) {
            throw new BillingException("Échec de vérification de l'abonnement Stripe", e);
        }
    }
}
