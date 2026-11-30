package com.vanguardtech.storepulse.platform.assets.application.internal.outboundservices.acl;

import com.vanguardtech.storepulse.platform.propertymanagement.interfaces.acl.PropertyManagementContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Reads from Property Management the gallery of an administrator and the resources linked to its units. */
@Service("assetsExternalPropertyManagementService")
public class ExternalPropertyManagementService {

    private final PropertyManagementContextFacade propertyManagementContextFacade;

    public ExternalPropertyManagementService(PropertyManagementContextFacade propertyManagementContextFacade) {
        this.propertyManagementContextFacade = propertyManagementContextFacade;
    }

    public Optional<Long> fetchGalleryIdOfAdministrator(Long administratorId) {
        return propertyManagementContextFacade.fetchGalleryIdByAdministratorId(administratorId);
    }

    public List<Long> fetchResourceIdsOfAdministrator(Long administratorId) {
        return fetchGalleryIdOfAdministrator(administratorId)
                .map(this::fetchResourceIdsOfGallery)
                .orElseGet(List::of);
    }

    public List<Long> fetchResourceIdsOfGallery(Long galleryId) {
        return propertyManagementContextFacade.fetchResourceIdsByGalleryId(galleryId);
    }

    public boolean isResourceOfAdministrator(Long resourceId, Long administratorId) {
        return fetchResourceIdsOfAdministrator(administratorId).contains(resourceId);
    }
}