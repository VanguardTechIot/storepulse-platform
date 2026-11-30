package com.vanguardtech.storepulse.platform.assets.interfaces.rest.controllers;

import com.vanguardtech.storepulse.platform.assets.application.internal.outboundservices.acl.ExternalIamService;
import com.vanguardtech.storepulse.platform.assets.application.internal.outboundservices.acl.ExternalPropertyManagementService;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RecordIoTDeviceDetectionCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RegisterDetectedIoTDeviceCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RejectDetectedIoTDeviceCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.queries.GetPendingDetectedIoTDevicesByGalleryIdQuery;
import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.IoTDeviceType;
import com.vanguardtech.storepulse.platform.assets.domain.services.DetectedIoTDeviceCommandService;
import com.vanguardtech.storepulse.platform.assets.domain.services.DetectedIoTDeviceQueryService;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources.DetectedIoTDeviceResource;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources.IoTDeviceResource;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources.RecordIoTDeviceDetectionResource;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources.RegisterDetectedIoTDeviceResource;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.transform.DetectedIoTDeviceResourceFromEntityAssembler;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.transform.IoTDeviceResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/detected-iot-devices")
@Tag(name = "Detected IoT Devices", description = "Nodes detected by the edge gateway that wait to be registered")
public class DetectedIoTDevicesController {

    private final DetectedIoTDeviceCommandService detectedIoTDeviceCommandService;
    private final DetectedIoTDeviceQueryService detectedIoTDeviceQueryService;
    private final ExternalIamService externalIamService;
    private final ExternalPropertyManagementService externalPropertyManagementService;

    public DetectedIoTDevicesController(DetectedIoTDeviceCommandService detectedIoTDeviceCommandService,
                                        DetectedIoTDeviceQueryService detectedIoTDeviceQueryService,
                                        ExternalIamService externalIamService,
                                        ExternalPropertyManagementService externalPropertyManagementService) {
        this.detectedIoTDeviceCommandService = detectedIoTDeviceCommandService;
        this.detectedIoTDeviceQueryService = detectedIoTDeviceQueryService;
        this.externalIamService = externalIamService;
        this.externalPropertyManagementService = externalPropertyManagementService;
    }

    @Operation(summary = "Report a node that the edge gateway does not know",
            description = "Edge gateway only (X-Edge-Key). Answers 204 when the node is already an IoT device.")
    @PostMapping
    @PreAuthorize("hasRole('EDGE_GATEWAY')")
    public ResponseEntity<DetectedIoTDeviceResource> recordDetection(@Valid @RequestBody RecordIoTDeviceDetectionResource resource) {
        var command = new RecordIoTDeviceDetectionCommand(resource.serialNumber(), toType(resource.type()),
                externalIamService.fetchAuthenticatedEdgeGatewayGalleryId());
        return detectedIoTDeviceCommandService.handle(command)
                .map(DetectedIoTDeviceResourceFromEntityAssembler::toResourceFromEntity)
                .map(detection -> ResponseEntity.status(HttpStatus.ACCEPTED).body(detection))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Operation(summary = "Get the detected nodes of the administrator's gallery that wait to be registered")
    @GetMapping
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public ResponseEntity<List<DetectedIoTDeviceResource>> getPendingDetections() {
        var galleryId = externalPropertyManagementService.fetchGalleryIdOfAdministrator(
                externalIamService.fetchAuthenticatedAdministratorId());
        var detections = galleryId
                .map(id -> detectedIoTDeviceQueryService.handle(new GetPendingDetectedIoTDevicesByGalleryIdQuery(id)))
                .orElseGet(List::of).stream()
                .map(DetectedIoTDeviceResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(detections);
    }

    @Operation(summary = "Register a detected node as an IoT device of a resource",
            description = "Answers 400 when no type is known, 404 detected_iot_device_not_found or resource_not_found and 409 detected_iot_device_already_handled.")
    @PostMapping("/{detectedIoTDeviceId}/registration")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public ResponseEntity<IoTDeviceResource> registerDetection(@PathVariable Long detectedIoTDeviceId,
                                                               @Valid @RequestBody RegisterDetectedIoTDeviceResource resource) {
        var command = new RegisterDetectedIoTDeviceCommand(detectedIoTDeviceId, resource.resourceId(),
                toType(resource.type()), externalIamService.fetchAuthenticatedAdministratorId());
        return detectedIoTDeviceCommandService.handle(command)
                .map(IoTDeviceResourceFromEntityAssembler::toResourceFromEntity)
                .map(device -> ResponseEntity.status(HttpStatus.CREATED).body(device))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @Operation(summary = "Reject a detected node",
            description = "Answers 404 detected_iot_device_not_found and 409 detected_iot_device_already_handled.")
    @PostMapping("/{detectedIoTDeviceId}/rejection")
    @PreAuthorize("hasRole('GALLERY_ADMINISTRATOR')")
    public ResponseEntity<DetectedIoTDeviceResource> rejectDetection(@PathVariable Long detectedIoTDeviceId) {
        var command = new RejectDetectedIoTDeviceCommand(detectedIoTDeviceId, externalIamService.fetchAuthenticatedAdministratorId());
        return detectedIoTDeviceCommandService.handle(command)
                .map(DetectedIoTDeviceResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    private static IoTDeviceType toType(String type) {
        return type == null || type.isBlank() ? null : IoTDeviceType.valueOf(type.trim().toUpperCase());
    }
}
