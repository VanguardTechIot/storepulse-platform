package com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.resources;

import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.BillingCycle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record StartCheckoutResource(@NotNull Long galleryId, @NotNull @PositiveOrZero Integer monitoredUnitCount,
                                    @NotNull Long planId, @NotNull BillingCycle billingCycle,
                                    @NotBlank String successUrl, @NotBlank String cancelUrl) {
}
