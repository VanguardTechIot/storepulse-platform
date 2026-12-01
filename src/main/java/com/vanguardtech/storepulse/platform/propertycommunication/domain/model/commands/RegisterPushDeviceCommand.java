package com.vanguardtech.storepulse.platform.propertycommunication.domain.model.commands;

public record RegisterPushDeviceCommand(Long userId, String token) {
}
