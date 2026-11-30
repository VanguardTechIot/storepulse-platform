package com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentCardTest {

    @Test
    void showsTheBrandAndTheLastFourDigits() {
        assertEquals("Visa •••• 4821", new PaymentCard("Visa", "4821").label());
    }
}
