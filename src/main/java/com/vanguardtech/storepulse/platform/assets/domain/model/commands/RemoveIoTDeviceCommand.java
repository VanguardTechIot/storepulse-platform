package com.vanguardtech.storepulse.platform.assets.domain.model.commands;

/**
 * Removes a device of the administrator's gallery. Its node is detected again as a new node the
 * next time it connects to the edge gateway; the telemetry already received is kept.
 *
 * @param iotDeviceId     device to remove
 * @param administratorId administrator of the gallery
 */
public record RemoveIoTDeviceCommand(Long iotDeviceId, Long administratorId) {
    public RemoveIoTDeviceCommand {
        if (iotDeviceId == null || iotDeviceId <= 0)
            throw new IllegalArgumentException("IoT device id must be a positive number");
    }
}
