package com.vanguardtech.storepulse.platform.assets.domain.services;

import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.Asset;
import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.DetectedIoTDevice;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RecordIoTDeviceDetectionCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RegisterDetectedIoTDeviceCommand;
import com.vanguardtech.storepulse.platform.assets.domain.model.commands.RejectDetectedIoTDeviceCommand;

import java.util.Optional;

public interface DetectedIoTDeviceCommandService {

    /** @return the detection, or empty when the node is already an IoT device */
    Optional<DetectedIoTDevice> handle(RecordIoTDeviceDetectionCommand command);

    /** Answers 400 without a type, 404 detected_iot_device_not_found or resource_not_found and 409 detected_iot_device_already_handled. */
    Optional<Asset> handle(RegisterDetectedIoTDeviceCommand command);

    /** Answers 404 detected_iot_device_not_found and 409 detected_iot_device_already_handled. */
    Optional<DetectedIoTDevice> handle(RejectDetectedIoTDeviceCommand command);
}
