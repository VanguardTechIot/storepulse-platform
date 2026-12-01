package com.vanguardtech.storepulse.platform.propertycommunication.interfaces.rest.controllers;

import com.vanguardtech.storepulse.platform.propertycommunication.application.internal.outboundservices.acl.ExternalIamService;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RegisterPushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RemovePushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.services.PushDeviceCommandService;
import com.vanguardtech.storepulse.platform.propertycommunication.interfaces.rest.resources.RegisterPushDeviceResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/push-devices")
@Tag(name = "Push Devices", description = "Phones of the tenants that receive push notifications")
public class PushDevicesController {

    private final PushDeviceCommandService pushDeviceCommandService;
    private final ExternalIamService externalIamService;

    public PushDevicesController(PushDeviceCommandService pushDeviceCommandService,
                                 ExternalIamService externalIamService) {
        this.pushDeviceCommandService = pushDeviceCommandService;
        this.externalIamService = externalIamService;
    }

    @Operation(summary = "Register the phone of the authenticated tenant to receive push notifications")
    @PostMapping
    @PreAuthorize("hasRole('TENANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void registerDevice(@Valid @RequestBody RegisterPushDeviceResource resource) {
        pushDeviceCommandService.handle(new RegisterPushDeviceCommand(externalIamService.fetchAuthenticatedUserId(),
                resource.token()));
    }

    @Operation(summary = "Stop sending push notifications to a phone of the authenticated tenant")
    @DeleteMapping("/{token}")
    @PreAuthorize("hasRole('TENANT')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeDevice(@PathVariable String token) {
        pushDeviceCommandService.handle(new RemovePushDeviceCommand(externalIamService.fetchAuthenticatedUserId(),
                token));
    }
}
