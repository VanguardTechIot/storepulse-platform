package com.vanguardtech.storepulse.platform.propertycommunication.domain.services;

import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.PushDevice;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RegisterPushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RemovePushDeviceCommand;

public interface PushDeviceCommandService {
    PushDevice handle(RegisterPushDeviceCommand command);
    void handle(RemovePushDeviceCommand command);
}
