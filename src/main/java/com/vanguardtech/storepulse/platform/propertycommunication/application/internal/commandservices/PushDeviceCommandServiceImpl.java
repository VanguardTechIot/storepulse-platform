package com.vanguardtech.storepulse.platform.propertycommunication.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.PushDevice;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RegisterPushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RemovePushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.services.PushDeviceCommandService;
import com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.persistence.jpa.repositories.PushDeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PushDeviceCommandServiceImpl implements PushDeviceCommandService {

    private final PushDeviceRepository pushDeviceRepository;

    public PushDeviceCommandServiceImpl(PushDeviceRepository pushDeviceRepository) {
        this.pushDeviceRepository = pushDeviceRepository;
    }

    @Override
    @Transactional
    public PushDevice handle(RegisterPushDeviceCommand command) {
        var device = pushDeviceRepository.findByToken(command.token().trim())
                .map(found -> {
                    found.assignTo(command.userId());
                    return found;
                })
                .orElseGet(() -> new PushDevice(command.userId(), command.token()));
        return pushDeviceRepository.save(device);
    }

    @Override
    @Transactional
    public void handle(RemovePushDeviceCommand command) {
        pushDeviceRepository.findByToken(command.token().trim())
                .filter(device -> device.belongsTo(command.userId()))
                .ifPresent(pushDeviceRepository::delete);
    }
}
