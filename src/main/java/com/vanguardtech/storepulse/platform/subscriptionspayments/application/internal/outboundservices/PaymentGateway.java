package com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices;

import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.CheckoutSession;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.Money;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PaymentCard;

import java.util.Map;

public interface PaymentGateway {

    CheckoutSession startCheckout(Money amount, String description, String successUrl, String cancelUrl,
                                  Map<String, String> metadata);

    CheckoutResult fetchCheckout(String sessionId);

    record CheckoutResult(boolean paid, Map<String, String> metadata, String reference, PaymentCard card) {
    }
}
