package com.vanguardtech.storepulse.platform.assets.domain.model.commands;

import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.IoTDeviceType;

/**
 * Records that an edge gateway detected a node that it does not know.
 *
 * @param serialNumber identifier the node reports
 * @param type         function of the node, or {@code null} when the node does not report it
 * @param galleryId    gallery of the edge gateway
 */
public record RecordIoTDeviceDetectionCommand(String serialNumber, IoTDeviceType type, Long galleryId) {
    public RecordIoTDeviceDetectionCommand {
        if (serialNumber == null || serialNumber.isBlank())
            throw new IllegalArgumentException("Serial number is required");
    }
}
