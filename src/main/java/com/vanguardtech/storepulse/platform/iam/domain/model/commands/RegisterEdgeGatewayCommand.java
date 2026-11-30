package com.vanguardtech.storepulse.platform.iam.domain.model.commands;

import com.vanguardtech.storepulse.platform.iam.domain.model.valueobjects.EdgeApiKey;

/**
 * Registers the edge gateway of the gallery that an administrator manages. Nothing changes when
 * a gateway already uses the key, so it can run on every start.
 *
 * @param name               name of the gateway
 * @param administratorEmail sign-in email of the administrator of the gallery
 * @param apiKey             key the gateway sends
 */
public record RegisterEdgeGatewayCommand(String name, String administratorEmail, EdgeApiKey apiKey) {
}
