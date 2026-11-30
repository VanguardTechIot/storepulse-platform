package com.vanguardtech.storepulse.platform.iam.application.internal.outboundservices.acl;

import com.vanguardtech.storepulse.platform.propertymanagement.interfaces.acl.PropertyManagementContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Reads from Property Management the gallery an administrator manages. */
@Service("iamExternalPropertyManagementService")
public class ExternalPropertyManagementService {

    private final PropertyManagementContextFacade propertyManagementContextFacade;

    public ExternalPropertyManagementService(PropertyManagementContextFacade propertyManagementContextFacade) {
        this.propertyManagementContextFacade = propertyManagementContextFacade;
    }

    public Optional<Long> fetchGalleryIdByAdministratorId(Long administratorId) {
        return propertyManagementContextFacade.fetchGalleryIdByAdministratorId(administratorId);
    }
}
