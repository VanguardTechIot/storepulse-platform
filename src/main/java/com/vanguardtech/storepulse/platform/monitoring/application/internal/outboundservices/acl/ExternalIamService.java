package com.vanguardtech.storepulse.platform.monitoring.application.internal.outboundservices.acl;

import com.vanguardtech.storepulse.platform.iam.interfaces.acl.IamContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Reads from Identity and Access Management whether an edge gateway sent the request. */
@Service("monitoringExternalIamService")
public class ExternalIamService {

    private final IamContextFacade iamContextFacade;

    public ExternalIamService(IamContextFacade iamContextFacade) {
        this.iamContextFacade = iamContextFacade;
    }

    /** @return the gallery of the edge gateway, or empty when a user sent the request */
    public Optional<Long> fetchAuthenticatedEdgeGatewayGalleryId() {
        return iamContextFacade.fetchAuthenticatedEdgeGatewayGalleryId();
    }
}
