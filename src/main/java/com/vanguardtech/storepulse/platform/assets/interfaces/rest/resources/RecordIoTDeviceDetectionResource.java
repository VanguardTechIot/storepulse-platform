package com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;

/** Node the edge gateway detected: its serial number and, when the node reports it, its type. */
public record RecordIoTDeviceDetectionResource(@NotBlank String serialNumber, String type) {
}
