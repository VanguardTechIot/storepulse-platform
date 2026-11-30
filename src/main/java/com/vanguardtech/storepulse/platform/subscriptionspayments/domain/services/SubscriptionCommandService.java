package com.vanguardtech.storepulse.platform.subscriptionspayments.domain.services;

import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.Subscription;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.CancelRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ConfirmCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ReactivateRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.SeedSubscriptionCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.SeedSubscriptionPlansCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.StartCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.CheckoutSession;

public interface SubscriptionCommandService {

    CheckoutSession handle(StartCheckoutCommand command);

    Subscription handle(ConfirmCheckoutCommand command);

    Subscription handle(SeedSubscriptionCommand command);

    Subscription handle(CancelRenewalCommand command);

    Subscription handle(ReactivateRenewalCommand command);

    void handle(SeedSubscriptionPlansCommand command);
}
