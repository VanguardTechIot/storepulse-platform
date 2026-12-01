package com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects;

public record PaymentCard(String brand, String lastFourDigits) {

    public String label() {
        return brand + " •••• " + lastFourDigits;
    }
}
