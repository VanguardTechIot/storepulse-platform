package com.vanguardtech.storepulse.platform.iam.domain.services;

import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.EdgeGateway;
import com.vanguardtech.storepulse.platform.iam.domain.model.commands.RegisterEdgeGatewayCommand;

import java.util.Optional;

/** Use cases that change edge gateways. */
public interface EdgeGatewayCommandService {

    /**
     * @return the gateway that uses the key, or empty when the administrator or its gallery does
     * not exist yet
     */
    Optional<EdgeGateway> handle(RegisterEdgeGatewayCommand command);
}
