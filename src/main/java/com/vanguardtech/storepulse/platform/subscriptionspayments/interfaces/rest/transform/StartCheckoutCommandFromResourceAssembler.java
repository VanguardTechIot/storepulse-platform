package com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.transform;

import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.StartCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.GalleryId;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.resources.StartCheckoutResource;

public class StartCheckoutCommandFromResourceAssembler {

    private StartCheckoutCommandFromResourceAssembler() {
    }

    public static StartCheckoutCommand toCommandFromResource(StartCheckoutResource resource) {
        return new StartCheckoutCommand(new GalleryId(resource.galleryId()), resource.monitoredUnitCount(),
                resource.planId(), resource.billingCycle(), resource.successUrl(), resource.cancelUrl());
    }
}
