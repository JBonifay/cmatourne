package com.calendarvoice.infrastructure.config;

import com.calendarvoice.infrastructure.billing.StripeBillingService;
import com.calendarvoice.infrastructure.web.SubscriptionRequiredInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnProperty(name = "calendarvoice.billing", havingValue = "stripe")
public class BillingConfiguration {

    @Bean
    StripeBillingService stripeBillingService(@Value("${STRIPE_API_KEY}") String apiKey,
                                              @Value("${STRIPE_PRICE_ID}") String priceId,
                                              @Value("${STRIPE_TRIAL_DAYS:14}") long trialDays) {
        return new StripeBillingService(apiKey, priceId, trialDays);
    }

    @Bean
    WebMvcConfigurer subscriptionGate(StripeBillingService billing) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new SubscriptionRequiredInterceptor(billing))
                        .addPathPatterns("/api/conversation", "/api/transcription", "/api/speech");
            }
        };
    }
}
