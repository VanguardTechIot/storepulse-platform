package com.vanguardtech.storepulse.platform.assets.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * {@code resourceId} must be linked to a unit of the administrator's gallery. {@code type}, for
 * example {@code SMOKE_NODE}, is required when the node did not report it.
 */
public record RegisterDetectedIoTDeviceResource(@NotNull @Positive Long resourceId, String type) {
}
