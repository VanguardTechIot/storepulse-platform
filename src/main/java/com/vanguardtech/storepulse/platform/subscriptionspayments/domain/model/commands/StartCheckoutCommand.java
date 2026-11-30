package com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands;

import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.BillingCycle;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.GalleryId;

public record StartCheckoutCommand(GalleryId galleryId, int monitoredUnitCount, Long planId, BillingCycle billingCycle,
                                   String successUrl, String cancelUrl) {
}
