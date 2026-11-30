package com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources;

import java.time.Instant;

public record DetectedIoTDeviceResource(Long id, String serialNumber, String type, String status,
                                        Instant firstDetectedAt, Instant lastDetectedAt) {
}
