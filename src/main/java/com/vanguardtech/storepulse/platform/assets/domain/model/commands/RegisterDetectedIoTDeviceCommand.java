package com.vanguardtech.storepulse.platform.assets.domain.model.commands;

import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.IoTDeviceType;

/**
 * Registers a detected node as an IoT device of a resource of the administrator's gallery.
 *
 * @param detectedIoTDeviceId detected node
 * @param resourceId          stand or common area where it is installed
 * @param type                function the administrator chooses, or {@code null} to keep the one the node reported
 * @param administratorId     administrator of the gallery
 */
public record RegisterDetectedIoTDeviceCommand(Long detectedIoTDeviceId, Long resourceId, IoTDeviceType type,
                                               Long administratorId) {
    public RegisterDetectedIoTDeviceCommand {
        if (resourceId == null || resourceId <= 0)
            throw new IllegalArgumentException("Resource ID must be a positive number");
    }
}
