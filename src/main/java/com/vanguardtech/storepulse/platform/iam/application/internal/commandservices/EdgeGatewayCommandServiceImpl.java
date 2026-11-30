package com.vanguardtech.storepulse.platform.iam.application.internal.commandservices;

import com.vanguardtech.storepulse.platform.iam.application.internal.outboundservices.acl.ExternalPropertyManagementService;
import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.EdgeGateway;
import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.UserAccount;
import com.vanguardtech.storepulse.platform.iam.domain.model.commands.RegisterEdgeGatewayCommand;
import com.vanguardtech.storepulse.platform.iam.domain.model.queries.GetUserAccountByEmailQuery;
import com.vanguardtech.storepulse.platform.iam.domain.services.EdgeGatewayCommandService;
import com.vanguardtech.storepulse.platform.iam.domain.services.UserQueryService;
import com.vanguardtech.storepulse.platform.iam.infrastructure.persistence.jpa.repositories.EdgeGatewayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Implementation of the use cases that change edge gateways. */
@Service
@RequiredArgsConstructor
public class EdgeGatewayCommandServiceImpl implements EdgeGatewayCommandService {

    private final EdgeGatewayRepository edgeGatewayRepository;
    private final UserQueryService userQueryService;
    private final ExternalPropertyManagementService externalPropertyManagementService;

    @Override
    public Optional<EdgeGateway> handle(RegisterEdgeGatewayCommand command) {
        var existing = edgeGatewayRepository.findByApiKeyHash(command.apiKey().hash());
        if (existing.isPresent()) return existing;
        return userQueryService.handle(new GetUserAccountByEmailQuery(command.administratorEmail()))
                .filter(UserAccount::isGalleryAdministrator)
                .flatMap(administrator -> externalPropertyManagementService.fetchGalleryIdByAdministratorId(administrator.getId()))
                .map(galleryId -> edgeGatewayRepository.save(new EdgeGateway(command.name(), galleryId, command.apiKey())));
    }
}
