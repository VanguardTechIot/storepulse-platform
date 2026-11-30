package com.vanguardtech.storepulse.platform.iam.application.internal.queryservices;

import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.EdgeGateway;
import com.vanguardtech.storepulse.platform.iam.domain.model.queries.GetEdgeGatewayByApiKeyQuery;
import com.vanguardtech.storepulse.platform.iam.domain.model.valueobjects.EdgeApiKey;
import com.vanguardtech.storepulse.platform.iam.domain.services.EdgeGatewayQueryService;
import com.vanguardtech.storepulse.platform.iam.infrastructure.persistence.jpa.repositories.EdgeGatewayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Implementation of the use cases that read edge gateways. */
@Service
@RequiredArgsConstructor
public class EdgeGatewayQueryServiceImpl implements EdgeGatewayQueryService {

    private final EdgeGatewayRepository edgeGatewayRepository;

    @Override
    public Optional<EdgeGateway> handle(GetEdgeGatewayByApiKeyQuery query) {
        try {
            return edgeGatewayRepository.findByApiKeyHash(new EdgeApiKey(query.apiKey()).hash());
        } catch (IllegalArgumentException malformedKey) {
            return Optional.empty();
        }
    }
}
