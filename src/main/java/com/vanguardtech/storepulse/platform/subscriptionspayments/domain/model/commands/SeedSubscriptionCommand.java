package com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands;

import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.AdministratorId;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.BillingCycle;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.GalleryId;

public record SeedSubscriptionCommand(GalleryId galleryId, AdministratorId administratorId, Long planId,
                                      BillingCycle billingCycle, int monitoredUnitCount) {
}
