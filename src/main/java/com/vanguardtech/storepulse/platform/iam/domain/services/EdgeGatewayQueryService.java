package com.vanguardtech.storepulse.platform.iam.domain.services;

import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.EdgeGateway;
import com.vanguardtech.storepulse.platform.iam.domain.model.queries.GetEdgeGatewayByApiKeyQuery;

import java.util.Optional;

/** Use cases that read edge gateways. */
public interface EdgeGatewayQueryService {

    /** @return the gateway that owns the key, or empty when the key is unknown */
    Optional<EdgeGateway> handle(GetEdgeGatewayByApiKeyQuery query);
}
