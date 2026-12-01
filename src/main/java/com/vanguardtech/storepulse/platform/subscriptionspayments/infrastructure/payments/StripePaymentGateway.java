package com.vanguardtech.storepulse.platform.subscriptionspayments.infrastructure.payments;

import com.stripe.StripeClient;
import com.stripe.exception.InvalidRequestException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionRetrieveParams;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.BusinessRuleException;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.ResourceNotFoundException;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.PaymentGateway;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.exceptions.SubscriptionsError;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.CheckoutSession;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.Money;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PaymentCard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class StripePaymentGateway implements PaymentGateway {

    private static final String PAID = "paid";
    private static final String SESSION_ID_PARAMETER = "session_id={CHECKOUT_SESSION_ID}";

    private final String secretKey;
    private StripeClient client;

    public StripePaymentGateway(@Value("${storepulse.stripe.secret-key:}") String secretKey) {
        this.secretKey = secretKey;
    }

    @Override
    public CheckoutSession startCheckout(Money amount, String description, String successUrl, String cancelUrl,
                                         Map<String, String> metadata) {
        var params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl + (successUrl.contains("?") ? "&" : "?") + SESSION_ID_PARAMETER)
                .setCancelUrl(cancelUrl)
                .putAllMetadata(metadata)
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency(amount.currency().toLowerCase(Locale.ROOT))
                                .setUnitAmount(amount.amount().movePointRight(2).longValueExact())
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName(description)
                                        .build())
                                .build())
                        .build())
                .build();
        try {
            var session = client().v1().checkout().sessions().create(params);
            return new CheckoutSession(session.getId(), session.getUrl());
        } catch (StripeException exception) {
            throw new BusinessRuleException(SubscriptionsError.GATEWAY_UNAVAILABLE);
        }
    }

    @Override
    public CheckoutResult fetchCheckout(String sessionId) {
        var params = SessionRetrieveParams.builder().addExpand("payment_intent.latest_charge").build();
        try {
            var session = client().v1().checkout().sessions().retrieve(sessionId, params);
            return new CheckoutResult(PAID.equals(session.getPaymentStatus()), session.getMetadata(),
                    session.getPaymentIntent(), cardOf(session));
        } catch (InvalidRequestException exception) {
            throw new ResourceNotFoundException(SubscriptionsError.SUBSCRIPTION_NOT_FOUND);
        } catch (StripeException exception) {
            throw new BusinessRuleException(SubscriptionsError.GATEWAY_UNAVAILABLE);
        }
    }

    private PaymentCard cardOf(Session session) {
        return Optional.ofNullable(session.getPaymentIntentObject())
                .map(paymentIntent -> paymentIntent.getLatestChargeObject())
                .map(charge -> charge.getPaymentMethodDetails())
                .map(details -> details.getCard())
                .map(card -> new PaymentCard(brandOf(card.getBrand()), card.getLast4()))
                .orElse(null);
    }

    private static String brandOf(String brand) {
        if (brand == null || brand.isBlank()) return "Card";
        return switch (brand) {
            case "amex" -> "Amex";
            case "mastercard" -> "Mastercard";
            case "visa" -> "Visa";
            default -> brand.substring(0, 1).toUpperCase(Locale.ROOT) + brand.substring(1);
        };
    }

    private synchronized StripeClient client() {
        if (secretKey == null || secretKey.isBlank())
            throw new BusinessRuleException(SubscriptionsError.GATEWAY_UNAVAILABLE);
        if (client == null) client = new StripeClient(secretKey);
        return client;
    }
}
