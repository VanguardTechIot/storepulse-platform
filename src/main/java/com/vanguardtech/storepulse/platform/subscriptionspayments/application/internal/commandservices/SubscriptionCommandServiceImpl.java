package com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.shared.domain.exceptions.BusinessRuleException;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.ResourceNotFoundException;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.PaymentGateway;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.acl.ExternalIamService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.acl.ExternalPropertyManagementService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.exceptions.SubscriptionsError;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.Payment;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.Subscription;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.SubscriptionPlan;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.CancelRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ConfirmCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ReactivateRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.SeedSubscriptionCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.SeedSubscriptionPlansCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.StartCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.AdministratorId;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.BillingCycle;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.CheckoutSession;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PaymentMethod;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PaymentStatus;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PlanCode;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.repositories.PaymentRepository;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.repositories.SubscriptionPlanRepository;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.repositories.SubscriptionRepository;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.services.SubscriptionCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;
    private final ExternalIamService externalIamService;
    private final ExternalPropertyManagementService externalPropertyManagementService;

    private static final String SUBSCRIPTION_KEY = "subscriptionId";
    private static final String PLAN_KEY = "planId";
    private static final String BILLING_CYCLE_KEY = "billingCycle";
    private static final String CHECKOUT_LABEL = "Stripe Checkout";
    private static final String INITIAL_SUBSCRIPTION_LABEL = "Suscripción inicial";

    @Override
    public CheckoutSession handle(StartCheckoutCommand command) {
        var administratorId = authenticatedAdministratorId();
        var plan = findPlan(command.planId());
        if (!externalPropertyManagementService.isGalleryOfAdministrator(command.galleryId(), administratorId))
            throw new ResourceNotFoundException(SubscriptionsError.GALLERY_NOT_FOUND);
        var subscription = subscriptionRepository.findByGalleryId(command.galleryId())
                .map(existing -> ownedBy(existing, administratorId))
                .orElseGet(() -> subscriptionRepository.save(new Subscription(command.galleryId(),
                        administratorId, plan, command.billingCycle(), command.monitoredUnitCount())));
        return paymentGateway.startCheckout(plan.priceFor(command.billingCycle()),
                "StorePulse %s %s".formatted(plan.getCode().name(), command.billingCycle().name()),
                command.successUrl(), command.cancelUrl(),
                Map.of(SUBSCRIPTION_KEY, subscription.getId().toString(),
                        PLAN_KEY, plan.getId().toString(),
                        BILLING_CYCLE_KEY, command.billingCycle().name()));
    }

    @Override
    public Subscription handle(ConfirmCheckoutCommand command) {
        var administratorId = authenticatedAdministratorId();
        var checkout = paymentGateway.fetchCheckout(command.sessionId());
        var subscription = Optional.ofNullable(checkout.metadata().get(SUBSCRIPTION_KEY))
                .map(Long::valueOf)
                .flatMap(subscriptionRepository::findById)
                .map(existing -> ownedBy(existing, administratorId))
                .orElseThrow(() -> new ResourceNotFoundException(SubscriptionsError.SUBSCRIPTION_NOT_FOUND));
        if (!checkout.paid()) throw new BusinessRuleException(SubscriptionsError.PAYMENT_REJECTED);
        if (paymentRepository.existsByGatewayReference(checkout.reference())) return subscription;

        var plan = findPlan(Long.valueOf(checkout.metadata().get(PLAN_KEY)));
        var cycle = BillingCycle.valueOf(checkout.metadata().get(BILLING_CYCLE_KEY));
        var label = checkout.card() != null ? checkout.card().label() : CHECKOUT_LABEL;
        var now = Instant.now();
        paymentRepository.save(new Payment(subscription.getId(),
                "F001-%06d".formatted(now.toEpochMilli() % 1_000_000), plan.getId(), cycle, plan.priceFor(cycle),
                PaymentMethod.CREDIT_CARD, label, PaymentStatus.ACCEPTED, checkout.reference()));
        subscription.activate(plan, cycle, label, now);
        return subscriptionRepository.save(subscription);
    }

    @Override
    public Subscription handle(SeedSubscriptionCommand command) {
        var plan = findPlan(command.planId());
        var subscription = subscriptionRepository.findByGalleryId(command.galleryId())
                .orElseGet(() -> new Subscription(command.galleryId(), command.administratorId(), plan,
                        command.billingCycle(), command.monitoredUnitCount()));
        subscription.activate(plan, command.billingCycle(), INITIAL_SUBSCRIPTION_LABEL, Instant.now());
        return subscriptionRepository.save(subscription);
    }

    @Override
    public Subscription handle(CancelRenewalCommand command) {
        return update(command.subscriptionId(), Subscription::cancelRenewal);
    }

    @Override
    public Subscription handle(ReactivateRenewalCommand command) {
        return update(command.subscriptionId(), Subscription::reactivateRenewal);
    }

    @Override
    public void handle(SeedSubscriptionPlansCommand command) {
        if (planRepository.count() > 0) return;
        List.of(
                        new SubscriptionPlan(PlanCode.BASIC, 30, BigDecimal.valueOf(290), BigDecimal.valueOf(2900),
                                List.of("security_incidents", "energy_submetering", "notification_center")),
                        new SubscriptionPlan(PlanCode.COMMERCIAL, 100, BigDecimal.valueOf(690), BigDecimal.valueOf(6900),
                                List.of("everything_basic", "water_telemetry", "billing_per_unit", "tenant_communication")),
                        new SubscriptionPlan(PlanCode.CORPORATE, null, BigDecimal.valueOf(1490), BigDecimal.valueOf(14900),
                                List.of("everything_commercial", "multiple_galleries", "advanced_reports")))
                .forEach(planRepository::save);
    }

    private Subscription update(Long subscriptionId, Consumer<Subscription> change) {
        var subscription = subscriptionRepository.findById(subscriptionId)
                .map(existing -> ownedBy(existing, authenticatedAdministratorId()))
                .orElseThrow(() -> new ResourceNotFoundException(SubscriptionsError.SUBSCRIPTION_NOT_FOUND));
        change.accept(subscription);
        return subscriptionRepository.save(subscription);
    }

    private SubscriptionPlan findPlan(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException(SubscriptionsError.PLAN_NOT_FOUND));
    }

    private AdministratorId authenticatedAdministratorId() {
        return externalIamService.fetchAuthenticatedAdministratorId()
                .orElseThrow(() -> new BusinessRuleException(SubscriptionsError.ADMINISTRATOR_NOT_ACTIVE));
    }

    /** Another administrator's subscription is answered as not found, so its existence is not revealed. */
    private static Subscription ownedBy(Subscription subscription, AdministratorId administratorId) {
        if (!subscription.getGalleryAdministratorId().equals(administratorId))
            throw new ResourceNotFoundException(SubscriptionsError.SUBSCRIPTION_NOT_FOUND);
        return subscription;
    }
}