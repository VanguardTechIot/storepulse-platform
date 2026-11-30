package com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.PaymentGateway;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.acl.ExternalIamService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.acl.ExternalPropertyManagementService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.Payment;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.Subscription;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.SubscriptionPlan;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.CancelRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ConfirmCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.StartCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.AdministratorId;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.BillingCycle;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.CheckoutSession;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.GalleryId;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PaymentCard;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PaymentStatus;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.PlanCode;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.SubscriptionStatus;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.repositories.PaymentRepository;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.repositories.SubscriptionPlanRepository;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.repositories.SubscriptionRepository;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.BusinessRuleException;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionCommandServiceImplTest {

    private static final GalleryId GALLERY = new GalleryId(1L);
    private static final AdministratorId ADMINISTRATOR = new AdministratorId(1L);

    @Mock
    private SubscriptionPlanRepository planRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private ExternalIamService externalIamService;

    @Mock
    private ExternalPropertyManagementService externalPropertyManagementService;

    @InjectMocks
    private SubscriptionCommandServiceImpl service;

    private static final Map<String, String> CHECKOUT_METADATA =
            Map.of("subscriptionId", "1", "planId", "1", "billingCycle", "MONTHLY");

    private static StartCheckoutCommand startCheckout() {
        return new StartCheckoutCommand(GALLERY, 10, 1L, BillingCycle.MONTHLY,
                "https://storepulse.pe/subscription", "https://storepulse.pe/subscription");
    }

    private static SubscriptionPlan basicPlan() {
        var plan = new SubscriptionPlan(PlanCode.BASIC, 30, BigDecimal.valueOf(290), BigDecimal.valueOf(2900), List.of());
        ReflectionTestUtils.setField(plan, "id", 1L);
        return plan;
    }

    private Subscription givenAPendingSubscriptionOfTheAdministrator() {
        when(externalIamService.fetchAuthenticatedAdministratorId()).thenReturn(Optional.of(ADMINISTRATOR));
        var subscription = new Subscription(GALLERY, ADMINISTRATOR, basicPlan(), BillingCycle.MONTHLY, 10);
        when(subscriptionRepository.findById(1L)).thenReturn(Optional.of(subscription));
        return subscription;
    }

    @Test
    void rejectsAUserThatIsNotAnActiveAdministrator() {
        when(externalIamService.fetchAuthenticatedAdministratorId()).thenReturn(Optional.empty());

        var error = assertThrows(BusinessRuleException.class, () -> service.handle(startCheckout()));
        assertEquals("administrator_not_active", error.getMessage());
    }

    @Test
    void hidesTheSubscriptionOfAnotherAdministrator() {
        when(externalIamService.fetchAuthenticatedAdministratorId()).thenReturn(Optional.of(new AdministratorId(2L)));
        when(subscriptionRepository.findById(1L)).thenReturn(Optional.of(new Subscription(GALLERY, ADMINISTRATOR,
                new SubscriptionPlan(PlanCode.BASIC, 30, BigDecimal.valueOf(290), BigDecimal.valueOf(2900), List.of()),
                BillingCycle.MONTHLY, 10)));

        var error = assertThrows(ResourceNotFoundException.class, () -> service.handle(new CancelRenewalCommand(1L)));
        assertEquals("subscription_not_found", error.getMessage());
    }

    @Test
    void rejectsAGalleryOfAnotherAdministrator() {
        when(externalIamService.fetchAuthenticatedAdministratorId()).thenReturn(Optional.of(ADMINISTRATOR));
        when(planRepository.findById(1L)).thenReturn(Optional.of(basicPlan()));
        when(externalPropertyManagementService.isGalleryOfAdministrator(GALLERY, ADMINISTRATOR)).thenReturn(false);

        var error = assertThrows(ResourceNotFoundException.class, () -> service.handle(startCheckout()));
        assertEquals("gallery_not_found", error.getMessage());
    }

    @Test
    void rejectsAnUnknownPlan() {
        when(externalIamService.fetchAuthenticatedAdministratorId()).thenReturn(Optional.of(ADMINISTRATOR));
        when(planRepository.findById(1L)).thenReturn(Optional.empty());

        var error = assertThrows(ResourceNotFoundException.class, () -> service.handle(startCheckout()));
        assertEquals("plan_not_found", error.getMessage());
    }

    @Test
    void startsTheCheckoutOfThePlanPrice() {
        when(externalIamService.fetchAuthenticatedAdministratorId()).thenReturn(Optional.of(ADMINISTRATOR));
        when(planRepository.findById(1L)).thenReturn(Optional.of(basicPlan()));
        when(externalPropertyManagementService.isGalleryOfAdministrator(GALLERY, ADMINISTRATOR)).thenReturn(true);
        when(subscriptionRepository.findByGalleryId(GALLERY)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any())).thenAnswer(invocation -> {
            Subscription saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });
        when(paymentGateway.startCheckout(any(), anyString(), anyString(), anyString(), anyMap()))
                .thenReturn(new CheckoutSession("cs_1", "https://checkout.stripe.com/c/pay/cs_1"));

        var session = service.handle(startCheckout());

        assertEquals("https://checkout.stripe.com/c/pay/cs_1", session.url());
        verify(paymentGateway).startCheckout(eq(basicPlan().priceFor(BillingCycle.MONTHLY)), anyString(),
                anyString(), anyString(), eq(CHECKOUT_METADATA));
    }

    @Test
    void activatesTheSubscriptionWhenTheCheckoutIsPaid() {
        givenAPendingSubscriptionOfTheAdministrator();
        when(planRepository.findById(1L)).thenReturn(Optional.of(basicPlan()));
        when(subscriptionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentGateway.fetchCheckout("cs_1")).thenReturn(new PaymentGateway.CheckoutResult(true,
                CHECKOUT_METADATA, "pi_1", new PaymentCard("Visa", "4242")));

        var subscription = service.handle(new ConfirmCheckoutCommand("cs_1"));

        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        assertEquals("Visa •••• 4242", subscription.getPaymentMethodLabel());
        var payment = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(payment.capture());
        assertEquals(PaymentStatus.ACCEPTED, payment.getValue().getStatus());
        assertEquals("pi_1", payment.getValue().getGatewayReference());
    }

    @Test
    void rejectsACheckoutThatWasNotPaid() {
        var subscription = givenAPendingSubscriptionOfTheAdministrator();
        when(paymentGateway.fetchCheckout("cs_2")).thenReturn(new PaymentGateway.CheckoutResult(false,
                CHECKOUT_METADATA, null, null));

        var error = assertThrows(BusinessRuleException.class, () -> service.handle(new ConfirmCheckoutCommand("cs_2")));

        assertEquals("payment_rejected", error.getMessage());
        assertEquals(SubscriptionStatus.PENDING_PAYMENT, subscription.getStatus());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void doesNotChargeTwiceTheSameCheckout() {
        givenAPendingSubscriptionOfTheAdministrator();
        when(paymentGateway.fetchCheckout("cs_1")).thenReturn(new PaymentGateway.CheckoutResult(true,
                CHECKOUT_METADATA, "pi_1", new PaymentCard("Visa", "4242")));
        when(paymentRepository.existsByGatewayReference("pi_1")).thenReturn(true);

        service.handle(new ConfirmCheckoutCommand("cs_1"));

        verify(paymentRepository, never()).save(any());
    }
}