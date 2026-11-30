package com.vanguardtech.storepulse.platform.monitoring.application.internal.outboundservices.acl;

import com.vanguardtech.storepulse.platform.propertymanagement.interfaces.acl.PropertyManagementContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;

/** Reads from Property Management the resources linked to the units of a gallery. */
@Service("monitoringExternalPropertyManagementService")
public class ExternalPropertyManagementService {

    private final PropertyManagementContextFacade propertyManagementContextFacade;

    public ExternalPropertyManagementService(PropertyManagementContextFacade propertyManagementContextFacade) {
        this.propertyManagementContextFacade = propertyManagementContextFacade;
    }

    public List<Long> fetchResourceIdsByGalleryId(Long galleryId) {
        return propertyManagementContextFacade.fetchResourceIdsByGalleryId(galleryId);
    }
}
