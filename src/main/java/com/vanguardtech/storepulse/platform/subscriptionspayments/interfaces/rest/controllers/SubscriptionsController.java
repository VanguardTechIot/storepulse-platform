package com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.controllers;

import com.vanguardtech.storepulse.platform.shared.domain.exceptions.ResourceNotFoundException;
import com.vanguardtech.storepulse.platform.subscriptionspayments.application.internal.outboundservices.acl.ExternalIamService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.exceptions.SubscriptionsError;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.aggregates.Subscription;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.CancelRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ConfirmCheckoutCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.commands.ReactivateRenewalCommand;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.queries.GetPaymentsBySubscriptionIdQuery;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.queries.GetSubscriptionByGalleryIdQuery;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.queries.GetSubscriptionByIdQuery;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.model.valueobjects.GalleryId;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.services.SubscriptionCommandService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.domain.services.SubscriptionQueryService;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.resources.CheckoutSessionResource;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.resources.PaymentResource;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.resources.StartCheckoutResource;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.resources.SubscriptionResource;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.transform.PaymentResourceFromEntityAssembler;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.transform.StartCheckoutCommandFromResourceAssembler;
import com.vanguardtech.storepulse.platform.subscriptionspayments.interfaces.rest.transform.SubscriptionResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions")
public class SubscriptionsController {

    private final SubscriptionCommandService subscriptionCommandService;
    private final SubscriptionQueryService subscriptionQueryService;
    private final ExternalIamService externalIamService;

    @Operation(summary = "Get the subscription of a gallery of the authenticated administrator")
    @GetMapping
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public SubscriptionResource getSubscriptionByGalleryId(@RequestParam Long galleryId) {
        return subscriptionQueryService.handle(new GetSubscriptionByGalleryIdQuery(new GalleryId(galleryId)))
                .filter(this::isOwnedByAuthenticatedAdministrator)
                .map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity)
                .orElseThrow(() -> new ResourceNotFoundException(SubscriptionsError.SUBSCRIPTION_NOT_FOUND));
    }

    @Operation(summary = "Start the Stripe Checkout payment of a plan",
            description = "Answers the URL of the Stripe payment page. 404 gallery_not_found when the gallery is "
                    + "not the administrator's and 409 gateway_unavailable when Stripe does not answer.")
    @PostMapping("/checkout-sessions")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutSessionResource startCheckout(@Valid @RequestBody StartCheckoutResource resource) {
        var session = subscriptionCommandService.handle(
                StartCheckoutCommandFromResourceAssembler.toCommandFromResource(resource));
        return new CheckoutSessionResource(session.id(), session.url());
    }

    @Operation(summary = "Confirm a Stripe Checkout payment and activate the subscription",
            description = "Answers 409 payment_rejected when Stripe has not received the payment.")
    @PostMapping("/checkout-sessions/{sessionId}/confirmation")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public SubscriptionResource confirmCheckout(@PathVariable String sessionId) {
        return SubscriptionResourceFromEntityAssembler.toResourceFromEntity(
                subscriptionCommandService.handle(new ConfirmCheckoutCommand(sessionId)));
    }

    @Operation(summary = "Cancel the automatic renewal")
    @PostMapping("/{subscriptionId}/cancel-renewal")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public SubscriptionResource cancelRenewal(@PathVariable Long subscriptionId) {
        return SubscriptionResourceFromEntityAssembler.toResourceFromEntity(
                subscriptionCommandService.handle(new CancelRenewalCommand(subscriptionId)));
    }

    @Operation(summary = "Reactivate the automatic renewal")
    @PostMapping("/{subscriptionId}/reactivate-renewal")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public SubscriptionResource reactivateRenewal(@PathVariable Long subscriptionId) {
        return SubscriptionResourceFromEntityAssembler.toResourceFromEntity(
                subscriptionCommandService.handle(new ReactivateRenewalCommand(subscriptionId)));
    }

    @Operation(summary = "Get the payments of a subscription of the authenticated administrator, most recent first")
    @GetMapping("/{subscriptionId}/payments")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public List<PaymentResource> getPaymentsBySubscriptionId(@PathVariable Long subscriptionId) {
        subscriptionQueryService.handle(new GetSubscriptionByIdQuery(subscriptionId))
                .filter(this::isOwnedByAuthenticatedAdministrator)
                .orElseThrow(() -> new ResourceNotFoundException(SubscriptionsError.SUBSCRIPTION_NOT_FOUND));
        return subscriptionQueryService.handle(new GetPaymentsBySubscriptionIdQuery(subscriptionId)).stream()
                .map(PaymentResourceFromEntityAssembler::toResourceFromEntity).toList();
    }

    /** Another administrator's subscription is answered as not found. */
    private boolean isOwnedByAuthenticatedAdministrator(Subscription subscription) {
        var administratorId = externalIamService.fetchAuthenticatedAdministratorId()
                .orElseThrow(() -> new AccessDeniedException("Not an active gallery administrator"));
        return subscription.getGalleryAdministratorId().equals(administratorId);
    }
}