package com.vanguardtech.storepulse.platform.assets.domain.model.commands;

/**
 * Rejects a detected node of the administrator's gallery.
 *
 * @param detectedIoTDeviceId detected node
 * @param administratorId     administrator of the gallery
 */
public record RejectDetectedIoTDeviceCommand(Long detectedIoTDeviceId, Long administratorId) {
}
