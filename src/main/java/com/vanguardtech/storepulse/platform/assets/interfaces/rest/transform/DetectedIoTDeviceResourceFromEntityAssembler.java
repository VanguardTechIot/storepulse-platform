package com.vanguardtech.storepulse.platform.assets.interfaces.rest.transform;

import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.DetectedIoTDevice;
import com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources.DetectedIoTDeviceResource;

public class DetectedIoTDeviceResourceFromEntityAssembler {

    public static DetectedIoTDeviceResource toResourceFromEntity(DetectedIoTDevice detection) {
        return new DetectedIoTDeviceResource(
                detection.getId(),
                detection.getSerialNumber(),
                detection.getType() == null ? null : detection.getType().name(),
                detection.getStatus().name(),
                detection.getCreatedAt(),
                detection.getLastDetectedAt());
    }
}
