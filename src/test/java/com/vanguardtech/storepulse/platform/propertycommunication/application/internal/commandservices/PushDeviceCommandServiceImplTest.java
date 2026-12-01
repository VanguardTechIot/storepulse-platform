package com.vanguardtech.storepulse.platform.propertycommunication.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates.PushDevice;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RegisterPushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands.RemovePushDeviceCommand;
import com.vanguardtech.storepulse.platform.propertycommunication.infrastructure.persistence.jpa.repositories.PushDeviceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PushDeviceCommandServiceImplTest {

    @Mock
    private PushDeviceRepository pushDeviceRepository;

    @InjectMocks
    private PushDeviceCommandServiceImpl service;

    @Test
    void registersANewPhone() {
        when(pushDeviceRepository.findByToken("token-a")).thenReturn(Optional.empty());
        when(pushDeviceRepository.save(any(PushDevice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var device = service.handle(new RegisterPushDeviceCommand(5L, " token-a "));

        assertEquals("token-a", device.getToken());
        assertTrue(device.belongsTo(5L));
    }

    @Test
    void movesAPhoneToTheTenantThatSignedInLast() {
        var device = new PushDevice(5L, "token-a");
        when(pushDeviceRepository.findByToken("token-a")).thenReturn(Optional.of(device));
        when(pushDeviceRepository.save(device)).thenReturn(device);

        service.handle(new RegisterPushDeviceCommand(8L, "token-a"));

        assertTrue(device.belongsTo(8L));
    }

    @Test
    void removesOnlyThePhonesOfTheTenant() {
        var device = new PushDevice(5L, "token-a");
        when(pushDeviceRepository.findByToken("token-a")).thenReturn(Optional.of(device));

        service.handle(new RemovePushDeviceCommand(8L, "token-a"));
        verify(pushDeviceRepository, never()).delete(device);

        service.handle(new RemovePushDeviceCommand(5L, "token-a"));
        verify(pushDeviceRepository).delete(device);
    }

    @Test
    void refusesABlankToken() {
        assertThrows(IllegalArgumentException.class, () -> new PushDevice(5L, " "));
    }
}
