package com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands;

public record RemovePushDeviceCommand(Long userId, String token) {
}
